package ge.paso22.springaiagentdemo.profile;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

/** Stores the single Profile as one JSON document. */
@Repository
class ProfileRepository {

  private final JdbcClient jdbc;
  private final JsonMapper json;

  ProfileRepository(JdbcClient jdbc, JsonMapper json) {
    this.jdbc = jdbc;
    this.json = json;
  }

  Optional<Profile> find() {
    return jdbc.sql("SELECT document FROM profile WHERE id = 1")
        .query(String.class)
        .optional()
        .map(document -> json.readValue(document, Profile.class));
  }

  void save(Profile profile) {
    jdbc.sql(
            """
            INSERT INTO profile (id, document) VALUES (1, :document)
            ON CONFLICT (id) DO UPDATE SET document = excluded.document
            """)
        .param("document", json.writeValueAsString(profile))
        .update();
  }
}
