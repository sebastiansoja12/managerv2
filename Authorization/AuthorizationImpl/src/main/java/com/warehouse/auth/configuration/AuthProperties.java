package com.warehouse.auth.configuration;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Objects;

@ConfigurationProperties("auth")
public class AuthProperties {

    private Cookie cookie = new Cookie();

    private Cors cors = new Cors();

    private Login login = new Login();

    private RateLimit rateLimit = new RateLimit();

    public AuthProperties() {
    }

    public static class RateLimit {
        private boolean enabled = true;
        private Duration window = Duration.ofSeconds(10);
        private int maxAuthenticatedRequests = 300;
        private int maxAnonymousRequests = 60;

        public boolean isEnabled() {
            return enabled;
        }

        public Duration getWindow() {
            return window;
        }

        public int getMaxAuthenticatedRequests() {
            return maxAuthenticatedRequests;
        }

        public int getMaxAnonymousRequests() {
            return maxAnonymousRequests;
        }

        public void setEnabled(final boolean enabled) {
            this.enabled = enabled;
        }

        public void setWindow(final Duration window) {
            this.window = window;
        }

        public void setMaxAuthenticatedRequests(final int maxAuthenticatedRequests) {
            this.maxAuthenticatedRequests = maxAuthenticatedRequests;
        }

        public void setMaxAnonymousRequests(final int maxAnonymousRequests) {
            this.maxAnonymousRequests = maxAnonymousRequests;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof RateLimit other)) {
                return false;
            }
            return enabled == other.enabled
                    && maxAuthenticatedRequests == other.maxAuthenticatedRequests
                    && maxAnonymousRequests == other.maxAnonymousRequests
                    && Objects.equals(window, other.window);
        }

        @Override
        public int hashCode() {
            return Objects.hash(enabled, window, maxAuthenticatedRequests, maxAnonymousRequests);
        }

        @Override
        public String toString() {
            return "AuthProperties.RateLimit(enabled=" + enabled
                    + ", window=" + window
                    + ", maxAuthenticatedRequests=" + maxAuthenticatedRequests
                    + ", maxAnonymousRequests=" + maxAnonymousRequests + ")";
        }
    }

    public static class Login {
        private int maxFailedAttempts = 10;
        private int maxFailedAttemptsPerClient = 100;
        private Duration lockDuration = Duration.ofMinutes(15);

        public Login() {
        }

        public int getMaxFailedAttempts() {
            return maxFailedAttempts;
        }

        public int getMaxFailedAttemptsPerClient() {
            return maxFailedAttemptsPerClient;
        }

        public Duration getLockDuration() {
            return lockDuration;
        }

        public void setMaxFailedAttempts(final int maxFailedAttempts) {
            this.maxFailedAttempts = maxFailedAttempts;
        }

        public void setMaxFailedAttemptsPerClient(final int maxFailedAttemptsPerClient) {
            this.maxFailedAttemptsPerClient = maxFailedAttemptsPerClient;
        }

        public void setLockDuration(final Duration lockDuration) {
            this.lockDuration = lockDuration;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Login other)) {
                return false;
            }
            return maxFailedAttempts == other.maxFailedAttempts
                    && maxFailedAttemptsPerClient == other.maxFailedAttemptsPerClient
                    && Objects.equals(lockDuration, other.lockDuration);
        }

        @Override
        public int hashCode() {
            return Objects.hash(maxFailedAttempts, maxFailedAttemptsPerClient, lockDuration);
        }

        @Override
        public String toString() {
            return "AuthProperties.Login(maxFailedAttempts=" + maxFailedAttempts
                    + ", maxFailedAttemptsPerClient=" + maxFailedAttemptsPerClient
                    + ", lockDuration=" + lockDuration + ")";
        }
    }

    public static class Cookie {
        private String accessName = "AUTH-TOKEN";
        private String refreshName = "REFRESH-TOKEN";
        private String platformOwnerAccessName = "PLATFORM-AUTH-TOKEN";
        private String platformOwnerRefreshName = "PLATFORM-REFRESH-TOKEN";
        private String platformOwnerRefreshPath = "/v1/api/platform/auth";
        private String accessPath = "/";
        private String refreshPath = "/v1/api/auth";
        private String domain;
        private boolean secure;
        private String sameSite = "Lax";

        public Cookie() {
        }

        public String getAccessName() {
            return accessName;
        }

        public String getRefreshName() {
            return refreshName;
        }

        public String getPlatformOwnerAccessName() {
            return platformOwnerAccessName;
        }

        public String getPlatformOwnerRefreshName() {
            return platformOwnerRefreshName;
        }

        public String getPlatformOwnerRefreshPath() {
            return platformOwnerRefreshPath;
        }

        public String getAccessPath() {
            return accessPath;
        }

        public String getRefreshPath() {
            return refreshPath;
        }

        public String getDomain() {
            return domain;
        }

        public boolean isSecure() {
            return secure;
        }

        public String getSameSite() {
            return sameSite;
        }

        public void setAccessName(final String accessName) {
            this.accessName = accessName;
        }

        public void setRefreshName(final String refreshName) {
            this.refreshName = refreshName;
        }

        public void setPlatformOwnerAccessName(final String platformOwnerAccessName) {
            this.platformOwnerAccessName = platformOwnerAccessName;
        }

        public void setPlatformOwnerRefreshName(final String platformOwnerRefreshName) {
            this.platformOwnerRefreshName = platformOwnerRefreshName;
        }

        public void setPlatformOwnerRefreshPath(final String platformOwnerRefreshPath) {
            this.platformOwnerRefreshPath = platformOwnerRefreshPath;
        }

        public void setAccessPath(final String accessPath) {
            this.accessPath = accessPath;
        }

        public void setRefreshPath(final String refreshPath) {
            this.refreshPath = refreshPath;
        }

        public void setDomain(final String domain) {
            this.domain = domain;
        }

        public void setSecure(final boolean secure) {
            this.secure = secure;
        }

        public void setSameSite(final String sameSite) {
            this.sameSite = sameSite;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Cookie other)) {
                return false;
            }
            return Objects.equals(accessName, other.accessName)
                    && Objects.equals(refreshName, other.refreshName)
                    && Objects.equals(platformOwnerAccessName, other.platformOwnerAccessName)
                    && Objects.equals(platformOwnerRefreshName, other.platformOwnerRefreshName)
                    && Objects.equals(platformOwnerRefreshPath, other.platformOwnerRefreshPath)
                    && Objects.equals(accessPath, other.accessPath)
                    && Objects.equals(refreshPath, other.refreshPath)
                    && Objects.equals(domain, other.domain)
                    && secure == other.secure
                    && Objects.equals(sameSite, other.sameSite);
        }

        @Override
        public int hashCode() {
            return Objects.hash(accessName, refreshName, platformOwnerAccessName, platformOwnerRefreshName, platformOwnerRefreshPath, accessPath, refreshPath, domain, secure, sameSite);
        }

        @Override
        public String toString() {
            return "AuthProperties.Cookie(accessName=" + accessName
                    + ", refreshName=" + refreshName
                    + ", platformOwnerAccessName=" + platformOwnerAccessName
                    + ", platformOwnerRefreshName=" + platformOwnerRefreshName
                    + ", platformOwnerRefreshPath=" + platformOwnerRefreshPath
                    + ", accessPath=" + accessPath
                    + ", refreshPath=" + refreshPath
                    + ", domain=" + domain
                    + ", secure=" + secure
                    + ", sameSite=" + sameSite + ")";
        }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:3000", "https://managerv2gui.onrender.com",
                "https://neighbors-billing-ownership-houston.trycloudflare.com");
        private List<String> allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        private List<String> allowedHeaders = List.of("Content-Type", "X-XSRF-TOKEN", "X-Correlation-ID", "X-Requested-With",
                "SOAPAction", "X-Acting-Department", "X-DEVICE-PAIR-KEY");
        private List<String> exposedHeaders = List.of("X-Correlation-ID");
        private long maxAgeSeconds = 3600;

        public Cors() {
        }

        public List<String> getAllowedOrigins() {
            return allowedOrigins;
        }

        public List<String> getAllowedMethods() {
            return allowedMethods;
        }

        public List<String> getAllowedHeaders() {
            return allowedHeaders;
        }

        public List<String> getExposedHeaders() {
            return exposedHeaders;
        }

        public long getMaxAgeSeconds() {
            return maxAgeSeconds;
        }

        public void setAllowedOrigins(final List<String> allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }

        public void setAllowedMethods(final List<String> allowedMethods) {
            this.allowedMethods = allowedMethods;
        }

        public void setAllowedHeaders(final List<String> allowedHeaders) {
            this.allowedHeaders = allowedHeaders;
        }

        public void setExposedHeaders(final List<String> exposedHeaders) {
            this.exposedHeaders = exposedHeaders;
        }

        public void setMaxAgeSeconds(final long maxAgeSeconds) {
            this.maxAgeSeconds = maxAgeSeconds;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Cors other)) {
                return false;
            }
            return Objects.equals(allowedOrigins, other.allowedOrigins)
                    && Objects.equals(allowedMethods, other.allowedMethods)
                    && Objects.equals(allowedHeaders, other.allowedHeaders)
                    && Objects.equals(exposedHeaders, other.exposedHeaders)
                    && maxAgeSeconds == other.maxAgeSeconds;
        }

        @Override
        public int hashCode() {
            return Objects.hash(allowedOrigins, allowedMethods, allowedHeaders, exposedHeaders, maxAgeSeconds);
        }

        @Override
        public String toString() {
            return "AuthProperties.Cors(allowedOrigins=" + allowedOrigins
                    + ", allowedMethods=" + allowedMethods
                    + ", allowedHeaders=" + allowedHeaders
                    + ", exposedHeaders=" + exposedHeaders
                    + ", maxAgeSeconds=" + maxAgeSeconds + ")";
        }
    }

    public Cookie getCookie() {
        return cookie;
    }

    public Cors getCors() {
        return cors;
    }

    public Login getLogin() {
        return login;
    }

    public RateLimit getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(final RateLimit rateLimit) {
        this.rateLimit = rateLimit;
    }

    public void setCookie(final Cookie cookie) {
        this.cookie = cookie;
    }

    public void setCors(final Cors cors) {
        this.cors = cors;
    }

    public void setLogin(final Login login) {
        this.login = login;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AuthProperties other)) {
            return false;
        }
        return Objects.equals(cookie, other.cookie)
                && Objects.equals(cors, other.cors)
                && Objects.equals(login, other.login)
                && Objects.equals(rateLimit, other.rateLimit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cookie, cors, login, rateLimit);
    }

    @Override
    public String toString() {
        return "AuthProperties(cookie=" + cookie
                + ", cors=" + cors
                + ", login=" + login
                + ", rateLimit=" + rateLimit + ")";
    }
}
