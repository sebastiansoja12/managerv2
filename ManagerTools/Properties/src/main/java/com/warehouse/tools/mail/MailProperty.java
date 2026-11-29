package com.warehouse.tools.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mail")
public class MailProperty {
    private String message;
    private String subject;

    public String getMessage() {
        return message;
    }

    public String getSubject() {
        return subject;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setSubject(final String subject) {
        this.subject = subject;
    }
}
