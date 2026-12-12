package ge.paso22.springaiagentdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SpringAiAgentDemoApplication {

  public static void main(String[] args) {
    SpringApplication.run(SpringAiAgentDemoApplication.class, args);
  }
}
