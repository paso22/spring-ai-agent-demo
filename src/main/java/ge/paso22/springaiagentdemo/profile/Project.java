package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Objects;

public record Project(String id, @NotBlank String name, String description, List<String> technologies) {

  public Project {
    technologies = Objects.requireNonNullElse(technologies, List.of());
  }
}
