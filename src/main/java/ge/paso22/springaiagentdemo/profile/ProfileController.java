package ge.paso22.springaiagentdemo.profile;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
class ProfileController {

  private final ProfileService profiles;

  @GetMapping
  Profile get() {
    return profiles.get();
  }

  @PutMapping
  Profile save(@Valid @RequestBody Profile profile) {
    return profiles.save(profile);
  }

  @PostMapping("/draft")
  Profile extractDraft(@Valid @RequestBody ExtractionRequest request) {
    return profiles.extractDraft(request.baseCv(), request.notes());
  }
}
