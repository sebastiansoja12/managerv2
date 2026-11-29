package com.warehouse.mail.domain.vo;

import java.util.Objects;

public final class Notification {
    private final String subject;
    private final String recipient;
    private final String body;

    Notification(final String subject,
                 final String recipient,
                 final String body) {
        this.subject = subject;
        this.recipient = recipient;
        this.body = body;
    }

    public static NotificationBuilder builder() {
        return new NotificationBuilder();
    }

    public String getSubject() {
        return subject;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getBody() {
        return body;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Notification other)) {
            return false;
        }
        return Objects.equals(subject, other.subject)
                && Objects.equals(recipient, other.recipient)
                && Objects.equals(body, other.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subject, recipient, body);
    }

    @Override
    public String toString() {
        return "Notification(subject=" + subject
                + ", recipient=" + recipient
                + ", body=" + body + ")";
    }

    public static class NotificationBuilder {

        private String subject;
        private String recipient;
        private String body;

        NotificationBuilder() {
        }

        public NotificationBuilder subject(final String subject) {
            this.subject = subject;
            return this;
        }

        public NotificationBuilder recipient(final String recipient) {
            this.recipient = recipient;
            return this;
        }

        public NotificationBuilder body(final String body) {
            this.body = body;
            return this;
        }

        public Notification build() {
            return new Notification(subject, recipient, body);
        }
    }
}
