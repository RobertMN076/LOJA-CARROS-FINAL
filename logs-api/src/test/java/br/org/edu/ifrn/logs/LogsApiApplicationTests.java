package br.org.edu.ifrn.logs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:loja_logs_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never",
    "spring.rabbitmq.dynamic=false",
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "spring.rabbitmq.listener.direct.auto-startup=false",
    "app.jwt.secret=dGVzdGUtc2VtYW5hLTMtY2hhdmUtZGVtby1zZW1wcmUtbG9uZ2E=",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.username=guest",
    "spring.rabbitmq.password=guest"
})
class LogsApiApplicationTests {

    @Test
    void contextLoads() {
    }

}
