package ge.paso22.springaiagentdemo.model;

import org.springframework.ai.anthropic.AnthropicChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

@Component
class AnthropicStepModels implements StepModels {

  private final ChatModel chatModel;
  private final ModelProperties properties;

  AnthropicStepModels(ChatModel chatModel, ModelProperties properties) {
    this.chatModel = chatModel;
    this.properties = properties;
  }

  @Override
  public ChatClient.Builder chatClient(ModelStep step) {
    return ChatClient.builder(chatModel)
        .defaultOptions(AnthropicChatOptions.builder().model(properties.modelFor(step)));
  }
}
