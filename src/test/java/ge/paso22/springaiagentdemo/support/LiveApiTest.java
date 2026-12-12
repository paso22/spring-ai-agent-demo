package ge.paso22.springaiagentdemo.support;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Base for opt-in tests at the HTTP seam against the real model. Excluded by default; run with
 * {@code ./mvnw test -Plive} and {@code ANTHROPIC_API_KEY} set.
 */
@Tag("live")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public abstract class LiveApiTest {

  @Autowired protected MockMvcTester mvc;

  @BeforeAll
  static void requireApiKey() {
    var key = System.getenv("ANTHROPIC_API_KEY");
    assumeTrue(key != null && !key.isBlank(), "ANTHROPIC_API_KEY is not set");
  }

  @DynamicPropertySource
  static void temporaryDatabase(DynamicPropertyRegistry registry) {
    TemporaryDatabase.register(registry);
  }
}
