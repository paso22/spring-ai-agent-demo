package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Objects;

public record Contact(
    @NotBlank String name,
    String email,
    String phone,
    String location,
    List<String> links) {

  public Contact {
    links = Objects.requireNonNullElse(links, List.of());
  }
}
