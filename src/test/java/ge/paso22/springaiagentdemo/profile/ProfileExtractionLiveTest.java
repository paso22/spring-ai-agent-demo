package ge.paso22.springaiagentdemo.profile;

import static org.assertj.core.api.Assertions.assertThat;

import ge.paso22.springaiagentdemo.support.LiveApiTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

class ProfileExtractionLiveTest extends LiveApiTest {

  @Test
  void extractsAStructuredDraftProfileFromARealBaseCv() {
    var draft =
        mvc.post()
            .uri("/profile/draft")
            .contentType(MediaType.APPLICATION_JSON)
            .content(
                JsonMapper.shared()
                    .writeValueAsString(
                        Map.of(
                            "baseCv",
                            """
                            Ada Lovelace
                            ada@example.com | London

                            Experience
                            Software Engineer, Acme (Mar 2021 - present)
                            - Cut checkout latency by 40%
                            - Mentored two junior engineers

                            Skills: Java (6 years), Kotlin

                            Education: BSc Mathematics, University of London
                            """,
                            "notes",
                            "I also built a Difference Engine emulator in Java as a side project.")));

    assertThat(draft)
        .hasStatusOk()
        .bodyJson()
        .satisfies(
            json -> {
              json.assertThat().extractingPath("$.contact.name").isEqualTo("Ada Lovelace");
              json.assertThat().extractingPath("$.roles[0].employer").isEqualTo("Acme");
              json.assertThat().extractingPath("$.roles[0].current").isEqualTo(true);
              json.assertThat().extractingPath("$.roles[0].id").isNotNull();
              json.assertThat().extractingPath("$.roles[0].achievements").asArray().isNotEmpty();
              json.assertThat().extractingPath("$.skills").asArray().hasSizeGreaterThanOrEqualTo(2);
              json.assertThat().extractingPath("$.projects").asArray().isNotEmpty();
            });
  }
}
