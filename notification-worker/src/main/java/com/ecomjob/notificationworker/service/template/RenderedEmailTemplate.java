package com.ecomjob.notificationworker.service.template;

public record RenderedEmailTemplate(
        String subject,
        String html
) {
}
