package com.warehouse.eventoutbox.consumption;

import java.lang.reflect.Type;
import java.util.Optional;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.converter.ConversionException;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.util.TypeUtils;

import com.warehouse.eventoutbox.integration.registry.IntegrationEventDefinition;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class IntegrationEventMessageConverter extends StringJacksonJsonMessageConverter {

    private final JsonMapper jsonMapper;
    private final IntegrationEventTypeResolver typeResolver;

    public IntegrationEventMessageConverter(final JsonMapper jsonMapper,
                                            final IntegrationEventTypeResolver typeResolver) {
        super(jsonMapper);
        this.jsonMapper = jsonMapper;
        this.typeResolver = typeResolver;
    }

    @Override
    protected Object extractAndConvertValue(final ConsumerRecord<?, ?> record, final Type type) {
        final Optional<Class<?>> resolvedEventClass = resolvedEventClass(record, type);
        if (resolvedEventClass.isPresent() && record.value() instanceof final String json) {
            try {
                return this.jsonMapper.readValue(json, resolvedEventClass.get());
            } catch (final JacksonException exception) {
                throw new ConversionException("Failed to convert from JSON", record, exception);
            }
        }
        return super.extractAndConvertValue(record, resolvedEventClass.<Type>map(eventClass -> eventClass)
                .orElse(type));
    }

    private Optional<Class<?>> resolvedEventClass(final ConsumerRecord<?, ?> record, final Type parameterType) {
        return this.typeResolver.resolve(record.headers())
                .<Class<?>>map(IntegrationEventDefinition::eventClass)
                .filter(eventClass -> parameterType == null || TypeUtils.isAssignable(parameterType, eventClass));
    }
}
