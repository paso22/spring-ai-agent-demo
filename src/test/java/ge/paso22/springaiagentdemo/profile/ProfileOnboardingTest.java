package ge.paso22.springaiagentdemo.profile;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import ge.paso22.springaiagentdemo.agent.ModelStep;
import ge.paso22.springaiagentdemo.support.ApiTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

class ProfileOnboardingTest extends ApiTest {

  static final String EXTRACTED_PROFILE =
      """
      {
        "contact": {"name": "Ada Lovelace", "email": "ada@example.com", "phone": "+44 20 0000",
                    "location": "London", "links": ["https://ada.dev"]},
        "summary": "Backend engineer with a taste for analytical engines.",
        "roles": [
          {"employer": "Acme", "title": "Software Engineer", "start": "2021-03", "end": null,
           "current": true,
           "achievements": [{"text": "Cut checkout latency by 40%"},
                            {"text": "Mentored two junior engineers"}]},
          {"employer": "Globex", "title": "Junior Developer", "start": "2018-06", "end": "2021-02",
           "current": false,
           "achievements": [{"text": "Built the invoicing service"}]}
        ],
        "skills": [{"name": "Java", "years": 6}, {"name": "Kotlin", "years": null}],
        "education": [{"institution": "University of London", "qualification": "BSc Mathematics",
                       "start": "2014", "end": "2017"}],
        "certifications": [{"name": "AWS Solutions Architect", "issuer": "Amazon", "year": "2022"}],
        "projects": [{"name": "Difference Engine", "description": "Mechanical calculator emulator",
                      "technologies": ["Java", "JavaFX"]}]
      }
      """;

  @Test
  void extractingABaseCvReturnsADraftProfileWithStableIdsAndSavesNothing() throws Exception {
    model.reply(ModelStep.EXTRACTION, EXTRACTED_PROFILE);

    var draft =
        mvc.post()
            .uri("/profile/draft")
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                """
                {"baseCv": "Ada Lovelace, Software Engineer at Acme...",
                 "notes": "Also mentored two juniors at Acme."}
                """)
            .exchange();

    assertThat(draft)
        .hasStatusOk()
        .bodyJson()
        .satisfies(
            json -> {
              json.assertThat().extractingPath("$.contact.name").isEqualTo("Ada Lovelace");
              json.assertThat().extractingPath("$.summary").asString().contains("analytical");
              json.assertThat().extractingPath("$.roles[0].employer").isEqualTo("Acme");
              json.assertThat().extractingPath("$.roles[0].current").isEqualTo(true);
              json.assertThat()
                  .extractingPath("$.roles[1].achievements[0].text")
                  .isEqualTo("Built the invoicing service");
              json.assertThat().extractingPath("$.skills[0].years").isEqualTo(6);
              json.assertThat()
                  .extractingPath("$.education[0].qualification")
                  .isEqualTo("BSc Mathematics");
              json.assertThat()
                  .extractingPath("$.certifications[0].name")
                  .isEqualTo("AWS Solutions Architect");
              json.assertThat()
                  .extractingPath("$.projects[0].technologies")
                  .asArray()
                  .containsExactly("Java", "JavaFX");
            });

    List<String> ids = JsonPath.read(draft.getResponse().getContentAsString(), "$..id");
    // 2 roles + 3 Achievements + 2 skills + 1 project
    assertThat(ids).hasSize(8).doesNotContainNull().doesNotHaveDuplicates();

    assertThat(mvc.get().uri("/profile")).hasStatus(HttpStatus.NOT_FOUND);
  }

  @Test
  void savingAProfileStoresItAndFetchingReturnsExactlyWhatWasSaved() {
    var reviewed =
        """
        {
          "contact": {"name": "Ada Lovelace", "email": "ada@example.com", "phone": null,
                      "location": "London", "links": []},
          "summary": "Backend engineer.",
          "roles": [
            {"id": "role-1", "employer": "Acme", "title": "Software Engineer", "start": "2021-03",
             "end": null, "current": true,
             "achievements": [{"id": "ach-1", "text": "Cut checkout latency by 40%"}]}
          ],
          "skills": [{"id": "skill-1", "name": "Java", "years": 6}],
          "education": [{"institution": "University of London", "qualification": "BSc Mathematics",
                         "start": "2014", "end": "2017"}],
          "certifications": [],
          "projects": [{"id": "proj-1", "name": "Difference Engine", "description": "Emulator",
                        "technologies": ["Java"]}]
        }
        """;

    assertThat(
            mvc.put()
                .uri("/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reviewed))
        .hasStatusOk();

    assertThat(mvc.get().uri("/profile")).hasStatusOk().bodyJson().isStrictlyEqualTo(reviewed);
  }

  @Test
  void extractingWithoutABaseCvIsRejected() {
    assertThat(
            mvc.post()
                .uri("/profile/draft")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"baseCv": "  ", "notes": "Only notes."}
                    """))
        .hasStatus(HttpStatus.BAD_REQUEST)
        .bodyJson()
        .extractingPath("$.detail")
        .asString()
        .contains("Invalid request content");
  }

  @Test
  void savingAProfileWithARoleMissingItsEmployerIsRejectedAndNothingIsSaved() {
    assertThat(
            mvc.put()
                .uri("/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "contact": {"name": "Ada Lovelace"},
                      "roles": [{"title": "Software Engineer", "start": "2021-03",
                                 "current": true, "achievements": []}]
                    }
                    """))
        .hasStatus(HttpStatus.BAD_REQUEST);

    assertThat(mvc.get().uri("/profile")).hasStatus(HttpStatus.NOT_FOUND);
  }

  @Test
  void fetchingBeforeAnyProfileIsSavedIsNotFound() {
    assertThat(mvc.get().uri("/profile"))
        .hasStatus(HttpStatus.NOT_FOUND)
        .bodyJson()
        .extractingPath("$.detail")
        .asString()
        .contains("No Profile");
  }
}
