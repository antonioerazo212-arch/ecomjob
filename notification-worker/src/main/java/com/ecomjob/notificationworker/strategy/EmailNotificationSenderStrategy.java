package com.ecomjob.notificationworker.strategy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.NotificationRequest;

@Component
public class EmailNotificationSenderStrategy implements NotificationSenderStrategy {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationSenderStrategy(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Override
    public NotificationChannel supportedChannel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(NotificationRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(request.recipient());
        message.setSubject(request.subject());
        message.setText(request.message());
        message.setFrom(fromAddress);
        mailSender.send(message);
    }
}
