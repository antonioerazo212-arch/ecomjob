package com.ecomjob.notification;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "jwt.secret=01234567890123456789012345678901",
        "jwt.issuer=test-issuer",
        "jwt.audience=test-audience",
        "spring.cloud.consul.enabled=false",
        "spring.cloud.consul.discovery.enabled=false"
})
class NotificationApplicationTests {

    @Test
    void contextLoads() {
    }

}
