package ge.paso22.springaiagentdemo.profile;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** The Profile module: extracts drafts and stores the single saved Profile. */
@Service
@RequiredArgsConstructor
public class ProfileService {

  private final ProfileExtractor extractor;
  private final ProfileRepository repository;

  /** Extracts a draft Profile with fresh ids. Nothing is saved. */
  public Profile extractDraft(String baseCv, String notes) {
    return withFreshIds(extractor.extract(baseCv, notes));
  }

  /** The saved Profile. */
  public Profile get() {
    return repository.find().orElseThrow(ProfileNotFoundException::new);
  }

  /** Saves the Profile, replacing any saved before. */
  public Profile save(Profile profile) {
    repository.save(profile);
    return profile;
  }

  private static Profile withFreshIds(Profile profile) {
    return new Profile(
        profile.contact(),
        profile.summary(),
        profile.roles().stream()
            .map(
                role ->
                    new Role(
                        newId(),
                        role.employer(),
                        role.title(),
                        role.start(),
                        role.end(),
                        role.current(),
                        role.achievements().stream()
                            .map(achievement -> new Achievement(newId(), achievement.text()))
                            .toList()))
            .toList(),
        profile.skills().stream()
            .map(skill -> new Skill(newId(), skill.name(), skill.years()))
            .toList(),
        profile.education(),
        profile.certifications(),
        profile.projects().stream()
            .map(
                project ->
                    new Project(
                        newId(), project.name(), project.description(), project.technologies()))
            .toList());
  }

  private static String newId() {
    return UUID.randomUUID().toString();
  }
}
