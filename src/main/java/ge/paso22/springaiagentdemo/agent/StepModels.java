package ge.paso22.springaiagentdemo.agent;

import org.springframework.ai.chat.client.ChatClient;

/** The model boundary: hands out a chat client preconfigured with each step's model. */
public interface StepModels {

  ChatClient.Builder chatClient(ModelStep step);
}
