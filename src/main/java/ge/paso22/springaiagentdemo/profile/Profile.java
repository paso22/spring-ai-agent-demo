package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;

/**
 * The candidate's complete record of facts, and the source of truth for every generated document.
 * Roles, Achievements, skills and projects carry stable ids so other documents can cite them.
 */
public record Profile(
    @NotNull @Valid Contact contact,
    String summary,
    List<@Valid Role> roles,
    List<@Valid Skill> skills,
    List<@Valid Education> education,
    List<@Valid Certification> certifications,
    List<@Valid Project> projects) {

  public Profile {
    roles = Objects.requireNonNullElse(roles, List.of());
    skills = Objects.requireNonNullElse(skills, List.of());
    education = Objects.requireNonNullElse(education, List.of());
    certifications = Objects.requireNonNullElse(certifications, List.of());
    projects = Objects.requireNonNullElse(projects, List.of());
  }
}
