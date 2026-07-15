package com.ecomjob.notificationworker.service.template;

import com.ecomjob.notificationworker.model.NotificationRequest;
import com.ecomjob.notificationworker.model.NotificationType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

@Component
public class EmailTemplateRenderer {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.-]+)\\s*}}");

    private static final Map<NotificationType, TemplateDefinition> TEMPLATES = Map.of(
            NotificationType.ACCOUNT_VERIFICATION,
            new TemplateDefinition(
                    "templates/email/account-verification.html",
                    "Verifica tu cuenta en Ecomjob"
            ),
            NotificationType.PASSWORD_RESET,
            new TemplateDefinition(
                    "templates/email/password-reset.html",
                    "Restablece tu contrasena en Ecomjob"
            ),
            NotificationType.WELCOME,
            new TemplateDefinition(
                    "templates/email/welcome.html",
                    "Bienvenido a Ecomjob"
            )
    );

    public RenderedEmailTemplate render(NotificationRequest request) {
        TemplateDefinition template = TEMPLATES.get(request.notificationType());
        if (template == null) {
            throw new IllegalArgumentException("No email template found for type: " + request.notificationType());
        }

        String html = loadTemplate(template.path());
        return new RenderedEmailTemplate(
                template.subject(),
                replacePlaceholders(html, request.data())
        );
    }

    private String loadTemplate(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load email template: " + path, exception);
        }
    }

    private String replacePlaceholders(String template, Map<String, Object> data) {
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuilder rendered = new StringBuilder();

        while (matcher.find()) {
            String key = matcher.group(1);
            String value = data == null || data.get(key) == null ? "" : data.get(key).toString();
            matcher.appendReplacement(rendered, Matcher.quoteReplacement(HtmlUtils.htmlEscape(value)));
        }

        matcher.appendTail(rendered);
        return rendered.toString();
    }

    private record TemplateDefinition(String path, String subject) {
    }
}
