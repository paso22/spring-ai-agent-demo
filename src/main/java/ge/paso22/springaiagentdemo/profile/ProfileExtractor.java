package ge.paso22.springaiagentdemo.profile;

/** Turns a Base CV plus optional notes into a Profile. Ids are left to the caller. */
public interface ProfileExtractor {

  Profile extract(String baseCv, String notes);
}
