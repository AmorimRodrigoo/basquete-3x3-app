package _x3play.main;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Teste de contexto completo requer instância PostgreSQL ativa")
class MainApplicationTests {

    @Test
    void contextLoads() {
    }
}
