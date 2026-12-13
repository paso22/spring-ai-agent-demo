# ORM or Spring Data instead of JdbcClient with SQLite?

Researched 2026-12-13 against the real build: Spring Boot 4.2.0, Java 25, `sqlite-jdbc`. Sources are the managed jars in `~/.m2` (inspected with `unzip -l` / `javap`), the official docs and the source on GitHub.

## Answer

The spec is **right as written but too broad**. Spring Data JDBC 4.2.0 really does ship no SQLite dialect, and an app with no dialect fails at startup. Spring documents three ways to plug in your own `JdbcDialect`, so it can be made to work for roughly 30–50 lines of unsupported code. **JPA/Hibernate does support SQLite.** `hibernate-community-dialects` ships an `SQLiteDialect`, Boot 4.2.0 manages the jar at the same version as Hibernate (7.4.15.Final), and it is auto-detected. It is community-maintained, though, and Hibernate's CI does not test it. jOOQ's open-source edition has `SQLDialect.SQLITE`. MyBatis has no dialect layer because you write the SQL yourself. For a single JSON document plus one Applications table with JSON columns, `JdbcClient` is still the cheapest option. Hibernate is the only realistic ORM if one is wanted.

## Managed versions (from the Boot 4.2.0 BOM)

File: `~/.m2/repository/org/springframework/boot/spring-boot-dependencies/4.2.0/spring-boot-dependencies-4.2.0.pom`

| Property / artifact | Managed version | Where |
|---|---|---|
| `spring-data-bom.version` | 2026.1.0, which gives `spring-data-jdbc` / `spring-data-relational` **4.2.0** | BOM line 195; `spring-data-bom-2026.1.0.pom` lines 86–98 |
| `hibernate.version` | **7.4.15.Final** | BOM line 71 |
| `hibernate-community-dialects` | **managed**, `${hibernate.version}` | BOM lines 751–755 |
| `jooq.version` | **3.21.9** | BOM line 113 |
| `sqlite-jdbc.version` | 3.53.4.0 | BOM line 208 |
| MyBatis | **not managed** (0 matches for "mybatis" in the BOM) | grep of the BOM |

## 1. Spring Data JDBC (4.2.0)

- **No SQLite dialect ships.**
  - `spring-data-relational-4.2.0.jar` contains `AnsiDialect`, `HsqlDbDialect`, `MariaDbDialect`, `MySqlDialect`, `OracleDialect`, `PostgresDialect` and `SqlServerDialect` under `org/springframework/data/relational/core/dialect/`.
  - `spring-data-jdbc-4.2.0.jar` contains `JdbcDb2Dialect`, `JdbcH2Dialect`, `JdbcHsqlDbDialect`, `JdbcMariaDbDialect`, `JdbcMySqlDialect`, `JdbcOracleDialect`, `JdbcPostgresDialect` and `JdbcSqlServerDialect`.
  - Neither jar has anything for SQLite (`unzip -l` of both jars).
  - The reference docs list the supported databases as DB2, H2, HSQLDB, MariaDB, SQL Server, MySQL, Oracle and PostgreSQL: https://docs.spring.io/spring-data/relational/reference/jdbc/getting-started.html
- **What happens at startup.**
  - `DialectResolver$DefaultDialectProvider.getDialect(Connection)` lower-cases `DatabaseMetaData.getDatabaseProductName()` and checks it against `hsql`, `h2`, `mysql`, `mariadb`, `postgresql`, `microsoft`, `db2` and `oracle`. If nothing matches, it logs `Couldn't determine Dialect for "%s"` (from `javap -c` of the 4.2.0 jar).
  - `DialectResolver` then throws `NoDialectException`: "Cannot determine a dialect for %s; Please provide a Dialect" (`javap -c`).
  - The docs say the same: "If you use a database for which no dialect is available, then your application won't start up." (getting-started page above, "Dialects" section)
- **Boot's dialect property does not help.**
  - Boot's `spring.data.jdbc.dialect` is bound to the enum `DataJdbcDatabaseDialect`, whose values are DB2, H2, HSQL, MARIA, MYSQL, ORACLE, POSTGRESQL and SQL_SERVER. There is no SQLite value: https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-data-jdbc/src/main/java/org/springframework/boot/data/jdbc/autoconfigure/DataJdbcDatabaseDialect.java
- **A custom dialect is supported and documented.** There are three hooks:
  1. A `META-INF/spring.factories` entry `org.springframework.data.jdbc.core.dialect.DialectResolver$JdbcDialectProvider=<your provider>`. This is a documented 3-step recipe (getting-started page, "Dialects"). The 4.2.0 jar registers its own default provider the same way (`META-INF/spring.factories` in the jar).
  2. Overriding `AbstractJdbcConfiguration.jdbcDialect(NamedParameterJdbcOperations)` (same page).
  3. A `@Bean JdbcDialect`. Boot's auto-configuration declares `jdbcDialect` as `@Bean @ConditionalOnMissingBean`, so a user bean replaces it: https://github.com/spring-projects/spring-boot/blob/v4.2.0/module/spring-boot-data-jdbc/src/main/java/org/springframework/boot/data/jdbc/autoconfigure/DataJdbcRepositoriesAutoConfiguration.java. Boot's docs recommend a `JdbcDialect` bean anyway when using AOT: https://docs.spring.io/spring-boot/reference/data/sql.html
- **How much code a custom dialect takes.**
  - `Dialect` has only three abstract methods: `limit()`, `lock()` and `getSelectContext()`. `AbstractDialect` already provides `getSelectContext()`. `JdbcDialect` adds only default methods. (`javap` of the 4.2.0 jars)
  - So a SQLite dialect is one class that extends `AbstractDialect`, implements `JdbcDialect`, renders `LIMIT n OFFSET m`, and returns a no-op lock clause, because SQLite has no `SELECT ... FOR UPDATE`. That is roughly 30–50 lines.
  - Spring supports the extension point but not the dialect. You own it, and nobody tests it against SQLite. This size is an estimate; I did not build one.
- **Fit for JSON columns.**
  - Spring Data JDBC stores nested entities and collections in **separate tables** with back-reference foreign keys.
  - Storing a value as one JSON text column needs a `@WritingConverter` / `@ReadingConverter` pair per type, registered via `userConverters()` or a `JdbcCustomConversions` bean.
  - Converters work only at the property level ("single values ... to single values").
  - Source: https://docs.spring.io/spring-data/relational/reference/jdbc/mapping.html

## 2. JPA / Hibernate (7.4.15.Final)

- **A SQLite dialect exists and Boot manages it.**
  - `hibernate-community-dialects-7.4.15.Final.jar` contains `org.hibernate.community.dialect.SQLiteDialect`, `SQLiteSqlAstTranslator` and `identity/SQLiteIdentityColumnSupport` (`unzip -l`).
  - It is the same version as `hibernate-core`, managed by the Boot BOM (lines 751–755). So it supports exactly the Hibernate version Boot 4.2 uses.
- **It is auto-detected.**
  - The jar registers `CommunityDialectResolver` via `META-INF/services/org.hibernate.engine.jdbc.dialect.spi.DialectResolver`.
  - `CommunityDatabase` matches the product name `SQLite` (`javap -c` of `CommunityDatabase$1`).
  - So with the jar on the classpath, `spring.jpa.database-platform` should not be needed. This is inferred from the bytecode; I did not run it.
- **Support level.**
  - "The Hibernate ORM CI does not run any test against these dialects." "The Hibernate team will not address issues reported against these dialect[s]." They are "maintained on a best-effort basis by vendors or individuals." The SQLite row lists the minimum version as "N/A": https://docs.hibernate.org/stable/orm/dialect/ (page for 7.4.18.Final)
  - It is still actively touched. The latest commits to `SQLiteDialect.java` are HHH-21326 and HHH-18422 on 2026-12-01 and HHH-21175 on 2026-11-19: https://github.com/hibernate/hibernate-orm/commits/main/hibernate-community-dialects/src/main/java/org/hibernate/community/dialect/SQLiteDialect.java
- **Known limits** (from `javap -c` of the 7.4.15 `SQLiteDialect`):
  - **ALTER TABLE:** `hasAlterTable()` returns `false`, and `dropConstraints()` returns `false`.
  - **Foreign keys:** `getAddForeignKeyConstraintString` and `getDropForeignKeyString` throw "No add/drop foreign key syntax supported by SQLiteDialect". `AbstractSchemaMigrator.applyForeignKeys` skips FKs when `hasAlterTable()` is false.
  - **Consequence:** `ddl-auto=update` cannot add FKs or alter tables. Use hand-written DDL (as today) with `ddl-auto=none`.
  - **Identity generation:** `SQLiteIdentityColumnSupport` emits the column type `integer` and reads keys with `select last_insert_rowid()`. `GenerationType.IDENTITY` works.
  - **Locking:** the dialect overrides `getLockingSupport()` / `getLockingClauseStrategy()`. SQLite locks the whole database, not rows (constant `SQLITE_LOCKED`).
- **JSON column mapping.**
  - `SQLiteDialect` has no JSON-specific type (no JSON references in its bytecode).
  - Hibernate core falls back to `JsonAsStringJdbcType.VARCHAR_INSTANCE` for dialects that do not register a JSON type (`MetadataBuildingProcess`, `javap -c`, hibernate-core 7.4.15). So `@JdbcTypeCode(SqlTypes.JSON)` on a record or collection field is stored as text.
  - Hibernate 7.4.15 includes `Jackson3JsonFormatMapper` (`org/hibernate/type/format/jackson/`), which matches Boot 4's Jackson 3 (`tools.jackson`).
  - JSON *query* functions such as `json_value` are not verified for SQLite.

## 3. jOOQ (3.21.9) and MyBatis

- **jOOQ:**
  - `SQLDialect` in the open-source `jooq-3.21.9.jar` includes `SQLITE`, alongside H2, POSTGRES, MYSQL and others (`javap`).
  - Boot auto-configures jOOQ's dialect and "can only auto-configure dialects supported by the open source version of jOOQ", which includes SQLite: https://docs.spring.io/spring-boot/reference/data/sql.html
  - jOOQ is a type-safe SQL DSL, not an ORM. Code generation from the schema is optional build tooling.
- **MyBatis:**
  - MyBatis is a SQL mapper. You write the SQL, so there is no dialect to be missing. Vendor-specific statements are selected via `databaseIdProvider`: https://mybatis.org/mybatis-3/configuration.html#databaseIdProvider
  - `mybatis-spring-boot-starter` 4.0 targets Spring Boot "4.0+" and Java 17+: https://mybatis.org/spring-boot-starter/mybatis-spring-boot-autoconfigure/
  - The Boot BOM does not manage it, so you pin the version yourself.

## 4. Fit for this app

The storage shape comes from `.scratch/job-application-copilot/spec.md` ("Storage and durability"):

- One `profile` row with a single JSON text `document`.
- An `applications` table with JSON columns for state, Fit Report, Drafts, Violations, Feedback history and usage.

Today `ProfileRepository` is 33 lines: `JdbcClient` plus `JsonMapper` plus an `ON CONFLICT` upsert. See `src/main/java/ge/paso22/springaiagentdemo/profile/ProfileRepository.java`.

This shape is document storage. It has no relations for an ORM to manage, so an ORM's main benefit (mapping object graphs to joined tables) goes unused. What remains is JSON (de)serialisation, which `JsonMapper` already does in one line.

| Option | Works with SQLite? | Setup cost vs JdbcClient | JSON-document fit | Risk |
|---|---|---|---|---|
| **JdbcClient (current)** | Yes, plain JDBC | None | Good: `JsonMapper` read/write per column, about 30 lines per repository | Low. Hand-written SQL, but there is very little of it |
| **Spring Data JDBC** | Only with a home-made `JdbcDialect` | Add the starter, a dialect class (about 30–50 lines) and its registration, plus a reading/writing converter pair per JSON-mapped type | Weak: by default it wants nested values in child tables, and JSON needs per-type converters | Medium. The dialect is yours and untested upstream. Also, `ON CONFLICT` upserts do not fit its insert-or-update-by-id model |
| **JPA / Hibernate** | Yes, `SQLiteDialect` in the Boot-managed `hibernate-community-dialects` | Add `spring-boot-starter-data-jpa` and the community-dialects jar, entities, `ddl-auto=none` and hand-written schema | Good: `@JdbcTypeCode(SqlTypes.JSON)` stores records as text via Jackson 3 | Medium. Community dialect not tested by Hibernate CI, no ALTER/FK DDL, plus the heavier runtime (persistence context, dirty checking) |
| **jOOQ** | Yes, `SQLDialect.SQLITE` in the open-source edition, managed 3.21.9 | Add the starter. Code generation is optional but is where the value is | Neutral: JSON columns are text, so you still map them with Jackson | Low to medium. More build tooling than the app needs |
| **MyBatis** | Yes, SQL is yours | Add an unmanaged starter (4.0) and XML or annotation mappers | Neutral: same JSON handling as JdbcClient, via a `TypeHandler` | Low. Adds a version to pin and offers little over JdbcClient |

**Suggested spec wording:** "SQLite through Spring's `JdbcClient`. Spring Data JDBC ships no SQLite dialect, and Hibernate's SQLite dialect is community-maintained; neither adds value for JSON-document rows."
