package com.warehouse.e2e.shipment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

final class StubGeocodingProvider {

    private static final String PATH = "/geocode";

    private static final String NO_MATCHES = "{\"results\": []}";

    private final HttpServer server;

    private final AtomicInteger requests = new AtomicInteger();

    private volatile int status = 200;

    private StubGeocodingProvider(final HttpServer server) {
        this.server = server;
    }

    static StubGeocodingProvider started() {
        try {
            final StubGeocodingProvider provider = new StubGeocodingProvider(
                    HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0));
            provider.server.createContext(PATH, provider::respond);
            provider.server.start();
            return provider;
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort() + PATH;
    }

    void findNoAddress() {
        this.requests.set(0);
        this.status = 200;
    }

    void beUnavailable() {
        this.requests.set(0);
        this.status = 503;
    }

    int requestCount() {
        return requests.get();
    }

    void stop() {
        server.stop(0);
    }

    private void respond(final HttpExchange exchange) throws IOException {
        requests.incrementAndGet();
        final byte[] body = NO_MATCHES.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
