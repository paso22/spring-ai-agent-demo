# Coding standards

Rules the reviewer enforces on every diff. Tooling-enforced rules don't belong here.

## Lombok over boilerplate

- **Dependency injection uses `@RequiredArgsConstructor`.** Declare collaborators as `private final` fields and annotate the class; never hand-write an injection constructor. A bean that needs to derive something from its dependencies keeps the dependency as a field and derives it in a method, rather than doing the work in a hand-written constructor.
- **Accessors use `@Getter` and `@Setter`.** Never hand-write a plain getter or setter on a class. Records are exempt: their accessors are already generated.

## One type per file

- **Every class, record, interface and enum gets its own file.** Never declare a type inside another type's file, nested or alongside it. This includes small request/response records, Spring `@TestConfiguration` classes (pull them in with `@Import`) and private helpers.

## Validate required inputs

- **Every non-optional input parameter is validated.** Request bodies carry Bean Validation constraints (`@NotBlank`, `@NotNull`, …) on their required fields and are taken with `@Valid`; nested records and list elements are cascaded with `@Valid` (e.g. `List<@Valid Role>`). Optional fields carry no constraint. An invalid request must be rejected with a 400 before any model call or write happens.

## Descriptive names

- **No single-letter or abbreviated names.** Variables, parameters, lambda parameters and caught exceptions are named for what they hold (`role`, `achievement`, `exception`, `databaseFile`), never `r`, `a`, `e`, `db` or `pr`. Short real words such as `id` are fine.

## Architecture (ADR-0003)

- **Framework code stays in the `agent` adapter.** `ArchitectureTest` enforces the mechanical part. What the reviewer checks: a feature needing a model step declares a small interface in its own package, worded in the glossary's terms (e.g. `ProfileExtractor`), and the `agent` package implements it. Don't add ports for things that don't vary (storage, REST).
