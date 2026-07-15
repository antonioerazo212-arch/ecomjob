package com.ecomjob.notificationworker.service.template;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecomjob.notificationworker.NotificationChannel;
import com.ecomjob.notificationworker.model.NotificationRequest;
import com.ecomjob.notificationworker.model.NotificationType;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EmailTemplateRendererTest {

    private final EmailTemplateRenderer renderer = new EmailTemplateRenderer();

    @Test
    void rendersAccountVerificationTemplate() {
        NotificationRequest request = new NotificationRequest(
                NotificationChannel.EMAIL,
                "user@example.com",
                NotificationType.ACCOUNT_VERIFICATION,
                Map.of(
                        "username", "Antonio",
                        "verificationUrl", "https://ecomjob.test/verify?token=abc"
                )
        );

        RenderedEmailTemplate rendered = renderer.render(request);

        assertThat(rendered.subject()).isEqualTo("Verifica tu cuenta en Ecomjob");
        assertThat(rendered.html()).contains("Hola Antonio");
        assertThat(rendered.html()).contains("https://ecomjob.test/verify?token=abc");
        assertThat(rendered.html()).doesNotContain("{{verificationUrl}}");
    }
}
