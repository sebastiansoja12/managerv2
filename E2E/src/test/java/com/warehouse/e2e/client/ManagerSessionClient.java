package com.warehouse.e2e.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Set;

import com.warehouse.e2e.base.E2EUser;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class ManagerSessionClient {

    private static final String CSRF_HEADER = "X-XSRF-TOKEN";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final String baseUrl;
    private final CookieManager cookieManager;
    private final HttpClient httpClient;
    private String bearerToken;

    public ManagerSessionClient(final String baseUrl) {
        this.baseUrl = baseUrl;
        this.cookieManager = new CookieManager();
        this.httpClient = HttpClient.newBuilder().cookieHandler(cookieManager).build();
    }

    public static ManagerSessionClient anonymous(final String baseUrl) {
        return new ManagerSessionClient(baseUrl);
    }

    public static ManagerSessionClient loggedIn(final String baseUrl, final E2EUser user) {
        return new ManagerSessionClient(baseUrl).login(user.username(), E2EUser.PASSWORD);
    }

    public ManagerSessionClient login(final String username, final String password) {
        return authenticate("/auth/login", username, password);
    }

    public ManagerSessionClient loginPlatformOwner(final String username, final String password) {
        return authenticate("/platform/auth/login", username, password);
    }

    public ManagerSessionClient withBearer(final String token) {
        this.bearerToken = token;
        return this;
    }

    public HttpResponse<String> get(final String path) {
        return send(request(path).GET());
    }

    public HttpResponse<String> post(final String path, final String body) {
        return exchange("POST", path, body);
    }

    public HttpResponse<String> put(final String path, final String body) {
        return exchange("PUT", path, body);
    }

    public HttpResponse<String> patch(final String path, final String body) {
        return exchange("PATCH", path, body);
    }

    public HttpResponse<String> delete(final String path) {
        return exchange("DELETE", path, null);
    }

    public HttpResponse<String> exchange(final String method, final String path, final String body) {
        final HttpRequest.Builder builder = request(path);
        if (!SAFE_METHODS.contains(method)) {
            builder.header(CSRF_HEADER, csrfToken());
        }
        if (body == null) {
            return send(builder.method(method, HttpRequest.BodyPublishers.noBody()));
        }
        return send(builder.header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body)));
    }

    public HttpResponse<String> exchangeWithoutCsrf(final String method, final String path, final String body) {
        return send(request(path)
                .header("Content-Type", "application/json")
                .method(method, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)));
    }

    public JsonNode json(final HttpResponse<String> response) {
        return json(response.body());
    }

    public JsonNode json(final String body) {
        return JSON_MAPPER.readTree(body);
    }

    private ManagerSessionClient authenticate(final String loginPath, final String username, final String password) {
        final HttpResponse<String> response = post(loginPath,
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
        if (response.statusCode() != 204) {
            throw new IllegalStateException("Login of " + username + " failed with " + response.statusCode()
                    + ": " + response.body());
        }
        return this;
    }

    private HttpRequest.Builder request(final String path) {
        final HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path));
        if (bearerToken != null) {
            builder.header("Authorization", "Bearer " + bearerToken);
        }
        return builder;
    }

    private String csrfToken() {
        return json(send(request("/auth/csrf").GET())).get("token").asString();
    }

    private HttpResponse<String> send(final HttpRequest.Builder requestBuilder) {
        try {
            return httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
