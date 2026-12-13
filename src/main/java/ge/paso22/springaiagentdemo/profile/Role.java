package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Objects;

/** A position held; {@code end} is null while {@code current}. Dates are as written, e.g. 2021-03. */
public record Role(
    String id,
    @NotBlank String employer,
    @NotBlank String title,
    @NotBlank String start,
    String end,
    boolean current,
    List<@Valid Achievement> achievements) {

  public Role {
    achievements = Objects.requireNonNullElse(achievements, List.of());
  }
}
