package ge.paso22.springaiagentdemo.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
class ScriptedModelConfig {

  @Bean
  @Primary
  ScriptedModel scriptedModel() {
    return new ScriptedModel();
  }
}
