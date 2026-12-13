package ge.paso22.springaiagentdemo.agent;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Which model each step uses, under {@code copilot.models.*}. */
@ConfigurationProperties("copilot.models")
public record ModelProperties(@DefaultValue("claude-sonnet-5-5") String extraction) {

  public String modelFor(ModelStep step) {
    return switch (step) {
      case EXTRACTION -> extraction;
    };
  }
}
