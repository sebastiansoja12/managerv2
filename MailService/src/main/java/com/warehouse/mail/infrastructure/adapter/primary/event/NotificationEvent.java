package com.warehouse.mail.infrastructure.adapter.primary.event;

public class NotificationEvent {
    private NotificationDto notification;

    public NotificationEvent(final NotificationDto notification) {
        this.notification = notification;
    }

    public NotificationDto getNotification() {
        return notification;
    }

    public static NotificationEventBuilder builder() {
        return new NotificationEventBuilder();
    }

    public static class NotificationEventBuilder {

        private NotificationDto notification;

        NotificationEventBuilder() {
        }

        public NotificationEventBuilder notification(final NotificationDto notification) {
            this.notification = notification;
            return this;
        }

        public NotificationEvent build() {
            return new NotificationEvent(notification);
        }
    }
}
