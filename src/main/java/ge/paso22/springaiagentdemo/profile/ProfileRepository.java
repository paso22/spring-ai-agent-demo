package ge.paso22.springaiagentdemo.profile;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

/** Stores the single Profile as one JSON document. */
@Repository
@RequiredArgsConstructor
class ProfileRepository {

  private final JdbcClient jdbc;
  private final JsonMapper jsonMapper;

  Optional<Profile> find() {
    return jdbc.sql("SELECT document FROM profile WHERE id = 1")
        .query(String.class)
        .optional()
        .map(document -> jsonMapper.readValue(document, Profile.class));
  }

  void save(Profile profile) {
    jdbc.sql(
            """
            INSERT INTO profile (id, document) VALUES (1, :document)
            ON CONFLICT (id) DO UPDATE SET document = excluded.document
            """)
        .param("document", jsonMapper.writeValueAsString(profile))
        .update();
  }
}
