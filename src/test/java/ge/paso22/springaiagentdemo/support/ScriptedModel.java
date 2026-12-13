package ge.paso22.springaiagentdemo.support;

import ge.paso22.springaiagentdemo.agent.ModelStep;
import ge.paso22.springaiagentdemo.agent.StepModels;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;

/** Fake model boundary: returns prepared replies per step, in order, and never calls the network. */
public class ScriptedModel implements StepModels {

  private final Map<ModelStep, Deque<String>> replies = new EnumMap<>(ModelStep.class);

  public synchronized void reply(ModelStep step, String text) {
    replies.computeIfAbsent(step, unscriptedStep -> new ArrayDeque<>()).add(text);
  }

  @Override
  public ChatClient.Builder chatClient(ModelStep step) {
    return ChatClient.builder(new ScriptedChatModel(() -> nextReply(step)));
  }

  private synchronized String nextReply(ModelStep step) {
    Deque<String> queue = replies.get(step);
    if (queue == null || queue.isEmpty()) {
      throw new IllegalStateException("No scripted reply left for step " + step);
    }
    return queue.poll();
  }
}
