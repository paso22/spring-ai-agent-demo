package ge.paso22.springaiagentdemo.profile;

import java.util.UUID;
import org.springframework.stereotype.Service;

/** The Profile module: extracts drafts and stores the single saved Profile. */
@Service
public class ProfileService {

  private final ProfileExtractor extractor;
  private final ProfileRepository repository;

  ProfileService(ProfileExtractor extractor, ProfileRepository repository) {
    this.extractor = extractor;
    this.repository = repository;
  }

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

  private static Profile withFreshIds(Profile p) {
    return new Profile(
        p.contact(),
        p.summary(),
        p.roles().stream()
            .map(
                r ->
                    new Profile.Role(
                        newId(),
                        r.employer(),
                        r.title(),
                        r.start(),
                        r.end(),
                        r.current(),
                        r.achievements().stream()
                            .map(a -> new Profile.Achievement(newId(), a.text()))
                            .toList()))
            .toList(),
        p.skills().stream().map(s -> new Profile.Skill(newId(), s.name(), s.years())).toList(),
        p.education(),
        p.certifications(),
        p.projects().stream()
            .map(pr -> new Profile.Project(newId(), pr.name(), pr.description(), pr.technologies()))
            .toList());
  }

  private static String newId() {
    return UUID.randomUUID().toString();
  }
}
