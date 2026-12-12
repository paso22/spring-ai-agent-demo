package ge.paso22.springaiagentdemo.support;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Base for tests at the HTTP seam: the full context through MockMvc, a fresh temporary SQLite file
 * per test, and the model replaced by {@link ScriptedModel}.
 */
@SpringBootTest(properties = "spring.ai.anthropic.api-key=not-used-in-tests")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public abstract class ApiTest {

  @Autowired protected MockMvcTester mvc;

  @Autowired protected ScriptedModel model;

  @DynamicPropertySource
  static void temporaryDatabase(DynamicPropertyRegistry registry) {
    TemporaryDatabase.register(registry);
  }

  @TestConfiguration
  static class ScriptedModelConfig {

    @Bean
    @Primary
    ScriptedModel scriptedModel() {
      return new ScriptedModel();
    }
  }
}
