package ge.paso22.springaiagentdemo.profile;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
class ProfileController {

  private final ProfileService profiles;

  ProfileController(ProfileService profiles) {
    this.profiles = profiles;
  }

  @GetMapping
  Profile get() {
    return profiles.get();
  }

  @PutMapping
  Profile save(@RequestBody Profile profile) {
    return profiles.save(profile);
  }

  @PostMapping("/draft")
  Profile extractDraft(@RequestBody ExtractionRequest request) {
    return profiles.extractDraft(request.baseCv(), request.notes());
  }

  record ExtractionRequest(String baseCv, String notes) {}
}
