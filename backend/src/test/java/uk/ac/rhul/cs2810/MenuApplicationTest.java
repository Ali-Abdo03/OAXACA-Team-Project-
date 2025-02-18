package uk.ac.rhul.cs2810;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class MenuApplicationTest {

    @Test
    void contextLoads() {
        // The test will fail if the context cannot be loaded.
    }
}
