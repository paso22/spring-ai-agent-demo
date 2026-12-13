package ge.paso22.springaiagentdemo.agent;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class AnthropicStepModels implements StepModels {

  private final ChatModel chatModel;
  private final ModelProperties properties;

  @Override
  public ChatClient.Builder chatClient(ModelStep step) {
    return ChatClient.builder(chatModel)
        .defaultOptions(AnthropicChatOptions.builder().model(properties.modelFor(step)));
  }
}
