package ge.paso22.springaiagentdemo.profile;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

/** No Profile has been saved yet; onboarding comes first. */
public class ProfileNotFoundException extends ErrorResponseException {

  public ProfileNotFoundException() {
    super(
        HttpStatus.NOT_FOUND,
        ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND, "No Profile has been saved yet. Extract and save one first."),
        null);
  }
}
