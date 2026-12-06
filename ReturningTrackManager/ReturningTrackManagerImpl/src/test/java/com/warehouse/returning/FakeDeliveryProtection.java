package com.warehouse.returning;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public final class FakeDeliveryProtection {

    private static final String BASE_PATH = "/v1/api/return-tokens/";

    private final HttpServer server;
    private final Map<String, Deque<CannedResponse>> responses = new ConcurrentHashMap<>();
    private final List<RecordedRequest> requests = new CopyOnWriteArrayList<>();

    private FakeDeliveryProtection(final HttpServer server) {
        this.server = server;
    }

    public static FakeDeliveryProtection start() {
        try {
            final HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            final FakeDeliveryProtection deliveryProtection = new FakeDeliveryProtection(server);
            server.createContext(BASE_PATH, deliveryProtection::handle);
            server.start();
            return deliveryProtection;
        } catch (final IOException exception) {
            throw new IllegalStateException("Fake delivery protection could not be started", exception);
        }
    }

    public String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    public void stop() {
        server.stop(0);
    }

    public void reset() {
        responses.clear();
        requests.clear();
    }

    public FakeDeliveryProtection respond(final String operation, final int status, final String body) {
        responses.computeIfAbsent(BASE_PATH + operation, path -> new ArrayDeque<>())
                .addLast(new CannedResponse(status, body));
        return this;
    }

    public List<RecordedRequest> requests(final String operation) {
        return requests.stream()
                .filter(request -> request.path().equals(BASE_PATH + operation))
                .toList();
    }

    private void handle(final HttpExchange exchange) throws IOException {
        final String path = exchange.getRequestURI().getPath();
        requests.add(new RecordedRequest(path,
                exchange.getRequestHeaders().getFirst("Authorization"),
                new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
        final Deque<CannedResponse> queued = responses.get(path);
        final CannedResponse response = queued == null || queued.isEmpty()
                ? new CannedResponse(404, "")
                : queued.pollFirst();
        final byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(response.status(), body.length == 0 ? -1 : body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    public record RecordedRequest(String path, String authorization, String body) {
    }

    private record CannedResponse(int status, String body) {
    }
}
