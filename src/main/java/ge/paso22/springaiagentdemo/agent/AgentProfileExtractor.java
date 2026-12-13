package ge.paso22.springaiagentdemo.agent;

import ge.paso22.springaiagentdemo.profile.Profile;
import ge.paso22.springaiagentdemo.profile.ProfileExtractor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.stereotype.Component;

/** Extracts a Profile with a Spring AI Agent over the extraction step's model. */
@Component
@RequiredArgsConstructor
class AgentProfileExtractor implements ProfileExtractor {

  private static final String INSTRUCTIONS =
      """
      You extract a candidate's Profile from their Base CV and optional notes.
      Record only facts stated in the input; never infer, embellish or add anything.
      Split each role's history into short, single-fact Achievements.
      Copy employers, titles and dates exactly as written. Set "current" to true and "end" to
      null for a role the candidate still holds. Treat the notes as equally authoritative facts
      that may be missing from the Base CV. Leave every "id" field null.
      """;

  private final StepModels models;

  @Override
  public Profile extract(String baseCv, String notes) {
    var input = "Base CV:\n" + baseCv;
    if (notes != null && !notes.isBlank()) {
      input += "\n\nNotes:\n" + notes;
    }
    return agent().result(input).output();
  }

  private Agent<String, Profile> agent() {
    return ChatClientAgent.builder(
            models.chatClient(ModelStep.EXTRACTION).defaultSystem(INSTRUCTIONS).build())
        .name("profile-extraction")
        .outputType(Profile.class)
        .build();
  }
}
