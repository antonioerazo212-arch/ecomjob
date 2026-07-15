package com.ecomjob.notificationworker.strategy;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.model.NotificationRequest;
import com.ecomjob.notificationworker.model.NotificationSelectorType;
import com.ecomjob.notificationworker.model.NotificationType;
import com.ecomjob.notificationworker.service.template.EmailTemplateRenderer;
import com.ecomjob.notificationworker.service.template.RenderedEmailTemplate;
import jakarta.mail.internet.MimeMessage;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailNotificationSenderStrategy implements NotificationSenderStrategy {

    private final JavaMailSender mailSender;
    private final EmailTemplateRenderer templateRenderer;
    private final String fromAddress;

    public EmailNotificationSenderStrategy(
            JavaMailSender mailSender,
            EmailTemplateRenderer templateRenderer,
            @Value("${spring.mail.username}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.templateRenderer = templateRenderer;
        this.fromAddress = fromAddress;
    }

    @Override
    public List<NotificationSelectorType> supportedTypes() {
        return List.of(
                new NotificationSelectorType(NotificationType.ACCOUNT_VERIFICATION, NotificationChannel.EMAIL),
                new NotificationSelectorType(NotificationType.PASSWORD_RESET, NotificationChannel.EMAIL),
                new NotificationSelectorType(NotificationType.WELCOME, NotificationChannel.EMAIL)
        );
    }

    @Override
    public void send(NotificationRequest request) {
        RenderedEmailTemplate template = templateRenderer.render(request);
        try {
            log.info("sending email type:{}",request.notificationType());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setTo(request.recipient());
            helper.setSubject(template.subject());
            helper.setText(template.html(), true);
            helper.setFrom(fromAddress);
            mailSender.send(message);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to send email notification to " + request.recipient(), exception);
        }
    }
}
