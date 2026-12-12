package ge.paso22.springaiagentdemo.support;

import ge.paso22.springaiagentdemo.model.ModelStep;
import ge.paso22.springaiagentdemo.model.StepModels;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

/** Fake model boundary: returns prepared replies per step, in order, and never calls the network. */
public class ScriptedModel implements StepModels {

  private final Map<ModelStep, Deque<String>> replies = new EnumMap<>(ModelStep.class);

  public synchronized void reply(ModelStep step, String text) {
    replies.computeIfAbsent(step, s -> new ArrayDeque<>()).add(text);
  }

  @Override
  public ChatClient.Builder chatClient(ModelStep step) {
    return ChatClient.builder(new StepChatModel(step));
  }

  private synchronized String nextReply(ModelStep step) {
    Deque<String> queue = replies.get(step);
    if (queue == null || queue.isEmpty()) {
      throw new IllegalStateException("No scripted reply left for step " + step);
    }
    return queue.poll();
  }

  private class StepChatModel implements ChatModel {

    private final ModelStep step;

    StepChatModel(ModelStep step) {
      this.step = step;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
      return new ChatResponse(List.of(new Generation(new AssistantMessage(nextReply(step)))));
    }
  }
}
