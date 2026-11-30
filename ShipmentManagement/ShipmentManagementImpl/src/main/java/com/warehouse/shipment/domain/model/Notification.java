package com.warehouse.shipment.domain.model;

public final class Notification {
    private final String subject;
    private final String recipient;
    private final String body;

    public Notification(final String subject, final String recipient, final String body) {
        this.subject = subject;
        this.recipient = recipient;
        this.body = body;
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

    public static NotificationBuilder builder() {
        return new NotificationBuilder();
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
