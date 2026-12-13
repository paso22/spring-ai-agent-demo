package ge.paso22.springaiagentdemo.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.test.context.DynamicPropertyRegistry;

/** Points the context at a fresh SQLite file. */
final class TemporaryDatabase {

  private TemporaryDatabase() {}

  static void register(DynamicPropertyRegistry registry) {
    try {
      Path databaseFile = Files.createTempFile("copilot-test-", ".db");
      databaseFile.toFile().deleteOnExit();
      registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + databaseFile);
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }
}
