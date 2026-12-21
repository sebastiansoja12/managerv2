package com.warehouse.process.infrastructure.adapter.primary;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import com.warehouse.commonassets.identificator.TraceId;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

@Component
public class TraceIdProvider {

    private final ObjectProvider<Tracer> tracer;

    public TraceIdProvider(final ObjectProvider<Tracer> tracer) {
        this.tracer = tracer;
    }

    public TraceId currentTraceId() {
        final Tracer currentTracer = this.tracer.getIfAvailable();
        final Span span = currentTracer != null ? currentTracer.currentSpan() : null;
        return span != null ? new TraceId(span.context().traceId()) : null;
    }
}
