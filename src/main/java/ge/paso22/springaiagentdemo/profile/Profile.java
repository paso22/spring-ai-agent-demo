package ge.paso22.springaiagentdemo.profile;

import java.util.List;

/**
 * The candidate's complete record of facts, and the source of truth for every generated document.
 * Roles, Achievements, skills and projects carry stable ids so other documents can cite them.
 */
public record Profile(
    Contact contact,
    String summary,
    List<Role> roles,
    List<Skill> skills,
    List<Education> education,
    List<Certification> certifications,
    List<Project> projects) {

  public Profile {
    roles = nullToEmpty(roles);
    skills = nullToEmpty(skills);
    education = nullToEmpty(education);
    certifications = nullToEmpty(certifications);
    projects = nullToEmpty(projects);
  }

  public record Contact(
      String name, String email, String phone, String location, List<String> links) {

    public Contact {
      links = nullToEmpty(links);
    }
  }

  /** A position held; {@code end} is null while {@code current}. Dates are as written, e.g. 2021-03. */
  public record Role(
      String id,
      String employer,
      String title,
      String start,
      String end,
      boolean current,
      List<Achievement> achievements) {

    public Role {
      achievements = nullToEmpty(achievements);
    }
  }

  public record Achievement(String id, String text) {}

  public record Skill(String id, String name, Integer years) {}

  public record Education(String institution, String qualification, String start, String end) {}

  public record Certification(String name, String issuer, String year) {}

  public record Project(String id, String name, String description, List<String> technologies) {

    public Project {
      technologies = nullToEmpty(technologies);
    }
  }

  private static <T> List<T> nullToEmpty(List<T> list) {
    return list == null ? List.of() : list;
  }
}
