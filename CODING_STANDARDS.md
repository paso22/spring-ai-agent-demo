# Coding standards

Judgement calls the reviewer enforces on every diff. The build enforces the mechanical rules: `config/checkstyle.xml` (one type per file, no hand-written bean constructors, names of three letters or more) and `ArchitectureTest`.

## Lombok over boilerplate

- **Beans derive in methods, not constructors.** A bean that needs something built from a dependency keeps the dependency as a `private final` field and builds it in a method.
- **Accessors use `@Getter` and `@Setter`.** Never hand-write a plain getter or setter on a class. Records are exempt: their accessors are already generated.

## Validate required inputs

- **Every non-optional input parameter is validated.** Request bodies carry Bean Validation constraints (`@NotBlank`, `@NotNull`, …) on their required fields and are taken with `@Valid`; nested records and list elements are cascaded with `@Valid` (e.g. `List<@Valid Role>`). Optional fields carry no constraint. An invalid request must be rejected with a 400 before any model call or write happens.

## Descriptive names

- **Names say what they hold, unabbreviated**: `exception`, `databaseFile`, `request`, never `exc`, `dbFile` or `req`. This covers lambda parameters too.

## Architecture (ADR-0003)

- **Framework code stays in the `agent` adapter.** `ArchitectureTest` enforces the mechanical part. What the reviewer checks: a feature needing a model step declares a small interface in its own package, worded in the glossary's terms (e.g. `ProfileExtractor`), and the `agent` package implements it. Don't add ports for things that don't vary (storage, REST).
