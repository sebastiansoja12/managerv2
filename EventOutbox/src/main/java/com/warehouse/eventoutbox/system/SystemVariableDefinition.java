package com.warehouse.eventoutbox.system;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

import org.springframework.boot.convert.DurationStyle;

/**
 * A platform-wide variable the platform owner may change at runtime. A module declares it as a Spring bean next to
 * the code that reads it; the platform panel lists every declared definition and validates values with
 * {@link #parse(String)}. Values travel as text on {@link SystemVariableTopics#SYSTEM_VARIABLES}; code reads the
 * typed value with {@link SystemVariables#get(SystemVariableDefinition)}.
 *
 * @param <T> the type code works with
 */
public final class SystemVariableDefinition<T> {

    private final SystemVariableKey key;
    private final SystemVariableType type;
    private final String description;
    private final List<String> allowedValues;
    private final T defaultValue;
    private final Function<String, T> parser;
    private final Function<T, String> formatter;

    private SystemVariableDefinition(final SystemVariableKey key,
                                     final SystemVariableType type,
                                     final String description,
                                     final List<String> allowedValues,
                                     final T defaultValue,
                                     final Function<String, T> parser,
                                     final Function<T, String> formatter) {
        this.key = Objects.requireNonNull(key, "key");
        this.type = type;
        this.description = description;
        this.allowedValues = List.copyOf(allowedValues);
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.parser = parser;
        this.formatter = formatter;
    }

    public static <E extends Enum<E>> SystemVariableDefinition<E> ofEnum(final String key,
                                                                         final Class<E> enumType,
                                                                         final E defaultValue,
                                                                         final String description) {
        final List<String> names = Arrays.stream(enumType.getEnumConstants()).map(Enum::name).toList();
        return new SystemVariableDefinition<>(new SystemVariableKey(key), SystemVariableType.ENUM, description, names,
                defaultValue, value -> {
                    final String normalized = value.trim().toUpperCase(Locale.ROOT);
                    if (!names.contains(normalized)) {
                        throw new IllegalArgumentException("must be one of " + names);
                    }
                    return Enum.valueOf(enumType, normalized);
                }, Enum::name);
    }

    public static SystemVariableDefinition<Boolean> ofBoolean(final String key,
                                                              final boolean defaultValue,
                                                              final String description) {
        return new SystemVariableDefinition<>(new SystemVariableKey(key), SystemVariableType.BOOLEAN, description,
                List.of("true", "false"), defaultValue, value -> switch (value.trim().toLowerCase(Locale.ROOT)) {
                    case "true" -> true;
                    case "false" -> false;
                    default -> throw new IllegalArgumentException("must be true or false");
                }, String::valueOf);
    }

    public static SystemVariableDefinition<Integer> ofInteger(final String key,
                                                              final int defaultValue,
                                                              final int min,
                                                              final int max,
                                                              final String description) {
        return new SystemVariableDefinition<>(new SystemVariableKey(key), SystemVariableType.INTEGER, description,
                List.of(), defaultValue, value -> {
                    final int parsed;
                    try {
                        parsed = Integer.parseInt(value.trim());
                    } catch (final NumberFormatException exception) {
                        throw new IllegalArgumentException("must be a whole number", exception);
                    }
                    if (parsed < min || parsed > max) {
                        throw new IllegalArgumentException("must be between " + min + " and " + max);
                    }
                    return parsed;
                }, String::valueOf);
    }

    public static SystemVariableDefinition<Duration> ofDuration(final String key,
                                                                final Duration defaultValue,
                                                                final String description) {
        return new SystemVariableDefinition<>(new SystemVariableKey(key), SystemVariableType.DURATION, description,
                List.of(), defaultValue, value -> {
                    final Duration parsed;
                    try {
                        parsed = DurationStyle.detectAndParse(value.trim());
                    } catch (final IllegalArgumentException exception) {
                        throw new IllegalArgumentException("must be a duration such as 30s, 5m or PT1H", exception);
                    }
                    if (parsed.isNegative()) {
                        throw new IllegalArgumentException("must not be negative");
                    }
                    return parsed;
                }, Duration::toString);
    }

    public static SystemVariableDefinition<String> ofString(final String key,
                                                            final String defaultValue,
                                                            final int maxLength,
                                                            final String description) {
        return new SystemVariableDefinition<>(new SystemVariableKey(key), SystemVariableType.STRING, description,
                List.of(), defaultValue, value -> {
                    if (value.length() > maxLength) {
                        throw new IllegalArgumentException("must not be longer than " + maxLength + " characters");
                    }
                    return value;
                }, Function.identity());
    }

    /**
     * @throws IllegalArgumentException with a message naming the variable when the value is not valid
     */
    public T parse(final String value) {
        if (value == null) {
            throw new IllegalArgumentException(key.value() + " must not be empty");
        }
        try {
            return parser.apply(value);
        } catch (final IllegalArgumentException exception) {
            throw new IllegalArgumentException(key.value() + " " + exception.getMessage(), exception);
        }
    }

    /** The canonical text form stored and published for a valid value. */
    public String normalize(final String value) {
        return formatter.apply(parse(value));
    }

    public String defaultText() {
        return formatter.apply(defaultValue);
    }

    public SystemVariableKey key() {
        return key;
    }

    public SystemVariableType type() {
        return type;
    }

    public String description() {
        return description;
    }

    public List<String> allowedValues() {
        return allowedValues;
    }

    public T defaultValue() {
        return defaultValue;
    }
}
