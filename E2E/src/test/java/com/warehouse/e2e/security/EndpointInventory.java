package com.warehouse.e2e.security;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.warehouse.auth.AccessUserControl;

public final class EndpointInventory {

    public static final String SAMPLE_IDENTIFIER = "999999991";

    private EndpointInventory() {
    }

    public static List<Endpoint> collect(final RequestMappingHandlerMapping handlerMapping) {
        return handlerMapping.getHandlerMethods().entrySet().stream()
                .flatMap(entry -> endpoints(entry.getKey(), entry.getValue()))
                .distinct()
                .sorted(Comparator.comparing(Endpoint::pattern).thenComparing(Endpoint::method))
                .toList();
    }

    private static Stream<Endpoint> endpoints(final RequestMappingInfo mappingInfo, final HandlerMethod handlerMethod) {
        final Set<RequestMethod> declaredMethods = mappingInfo.getMethodsCondition().getMethods();
        final Set<RequestMethod> methods = declaredMethods.isEmpty() ? Set.of(RequestMethod.GET) : declaredMethods;
        final String handler = handlerMethod.getBeanType().getSimpleName() + "#" + handlerMethod.getMethod().getName();
        final AccessUserControl accessRule = Optional.ofNullable(
                        AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), AccessUserControl.class))
                .orElseGet(() -> AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getBeanType(),
                        AccessUserControl.class));
        return mappingInfo.getPatternValues().stream()
                .flatMap(pattern -> methods.stream()
                        .map(method -> new Endpoint(method.name(), pattern, handler, accessRule)));
    }

    public record Endpoint(String method, String pattern, String handler, AccessUserControl accessRule) {

        public String samplePath() {
            return pattern
                    .replaceAll("\\{\\*[^}]+}", "x")
                    .replaceAll("\\{[^}]+}", SAMPLE_IDENTIFIER)
                    .replace("/**", "/x")
                    .replace("*", "x");
        }

        public boolean requiresBody() {
            return Set.of("POST", "PUT", "PATCH").contains(method);
        }

        public boolean isStateChanging() {
            return !Set.of("GET", "HEAD", "OPTIONS").contains(method);
        }

        @Override
        public String toString() {
            return method + " " + pattern + " (" + handler + ")";
        }
    }
}
