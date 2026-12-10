# Change Log

## 2026-12-09 – Security facade: effective menu entries over role and view

- What: `fSecurityMenus` returns the menu entries whose view a role of a user of the query or a role of the query
  reaches directly or through a usecase.
- Result: One criteria query with `EXISTS` predicates keeps the filters, the ordering and the pagination; the
  access and visibility flags of the view remain with the consumer.
- Evidence: `EffectiveSecurityMenusIT` on an in-memory database – 10 tests, 0 failures; both ITs together –
  21 tests, 0 failures.
- Files: JeeslSecurityFacadeBean, JeeslSecurityUsecase, EffectiveSecurityMenusIT, persistence.xml,
  FR-002-security-facade.

## 2026-11-23 – Security facade: effective actions over role, usecase and view

- What: `fSecurityActions` selects the actions of the user roles and of the query roles and honours the action filter.
- Result: One criteria query with `EXISTS` predicates returns each action once; filters and pagination remain.
- Evidence: `EffectiveSecurityActionsIT` on an in-memory database – 11 tests, 0 failures.
- Files: JeeslSecurityFacadeBean, EffectiveSecurityActionsIT, SecurityTestUser, persistence.xml, pom.xml,
  FR-002-security-facade.

## 2026-10-13 – Build: minimum Maven version enforced centrally

- What: Moved `requireMavenVersion` into the aggregator `org.jeesl.bom:bom` and raised it to 3.6.3; dropped the
  module pins and the duplicate rule of `connectors`, and named the governing decisions.
- Result: All 45 modules enforce the version with `maven-enforcer-plugin` 1.4.1; `jsf` skips the check.
- Evidence: `mvn -o validate` – BUILD SUCCESS, 45 modules.
- Files: pom.xml, connectors/pom.xml, maven/pom.xml, README.md, the ADR-0002 and ADR-0003 files, doc/changelog.md.

## 2026-10-13 – Decisions: renumbering of the decision repository

- What: Renumbered ADR-0002 to ADR-0001, ADR-0001 to ADR-0004, and ADR-0004 to ADR-0002 on instruction;
  renamed the three files and replaced every reference.
- Result: The decision files, the index, and the change log carry the new numbers; no file name of the previous
  numbering remains.
- Files: doc/decisions/ADR-0001-java-compile-level.md, doc/decisions/ADR-0002-maven-build.md,
  doc/decisions/ADR-0004-package-javax-jakarta-variants.md, doc/status.md, doc/changelog.md.

## 2026-10-12 – Build: one compiler version from the BOM for every module

- What: Removed the version of `maven-compiler-plugin` from the module `xml`; the decisions name the version
  from `org.jeesl.bom:bom`, and ADR-0004 records the test run.
- Result: All modules compile with 3.16.0; the `xml` tests pass.
- Evidence: `mvn -o clean install -DskipTests` and `mvn -o -pl xml test` on JDK 11 – 0 failures.
- Files: xml/pom.xml, doc/decisions/ADR-0004-package-javax-jakarta-variants.md,
  doc/decisions/ADR-0001-java-compile-level.md, doc/changelog.md.

## 2026-10-11 – Decisions: ADR-0002 for Maven as build tool

- What: Adopted the build-tool decision of another project as ADR-0002, renumbered it from ADR-0002 of the
  source project, replaced the source-project references, and set the status to `proposed`.
- Result: The decision is recorded as a draft; the index lists it.
- Evidence: `mvn -o -N validate` on JDK 11 – `[SUCCESS]`.
- Files: doc/decisions/ADR-0002-maven-build.md, doc/requirements/architecture.md, doc/status.md, doc/changelog.md.

## 2026-10-10 – FR-001 implemented: reusable CLI option handling for the entry points

- What: The client entry points register the `config` option and read the configuration through the
  handler; `config2` resolves `exlp` and the handler's public methods carry Javadoc.
- Result: Acceptance "all findings addressed" (review: 0 findings, 2 notes); FR-001 verified.
- Evidence: `mvn -o -pl util,client test` on JDK 11 – BUILD SUCCESS, 156 tests.
- Files: the handler, the three entry points, the tests, architecture.md, FR-001, doc/status.md, doc/changelog.md.

## 2026-10-10 – Requirements: remove the redundant Decided Questions of FR-001

- What: Removed the FR-001 Decided Questions that repeat facts already carried by `## Requirement`,
  `## Scope`, the acceptance criteria, or the YAML header, on instruction; renumbered the remaining entry.
- Result: FR-001 keeps one Decided Question.
- Evidence: The line width, duplicate, and attribute checks on FR-001 – no match.
- Files: doc/requirements/functional/FR-001-cli-support.md, doc/changelog.md.

## 2026-10-10 – Tests: every test class runs on JUnit 5

- What: Migrated the JUnit 4 test classes of `test`, `util`, `report`, and `xml` to JUnit 5 and removed every
  `junit:junit` dependency.
- Result: No source imports `org.junit.*`; the six test modules run green.
- Evidence: `mvn -o -pl test,util,xml,jsf,client,doc,report test` on JDK 11 – BUILD SUCCESS, 0 failures and
  0 errors.
- Files: test/, util/, report/, xml/, the module POMs, README.md, doc/decisions/ADR-0003-test-strategy.md.

## 2026-10-10 – Tests: maven test base initializes the target directory and logs via log4j2

- What: `AbstractUtilsMavenTst` dereferenced an unassigned `fTarget` in `initFile`; the assignment and the
  `setfTarget` helper were added, and `maven/pom.xml` gained the `log4j-slf4j2-impl` test dependency.
- Result: The maven test run is green.
- Evidence: `mvn -o -pl maven clean test` on JDK 11 – 9 tests, 0 failures, 0 errors, 4 skipped.
- Files: maven/pom.xml, maven/src/test/java/net/sf/ahtutils/test/AbstractUtilsMavenTst.java, doc/changelog.md.

## 2026-10-10 – Tests: doc test base uses the JUnit 5 assertEquals argument order

- What: `AbstractUtilsDocTest` passed the message first in its three `Assertions.assertEquals` calls; the
  arguments were reordered, and `TestOfxStatusTableFactory` initializes its `config` field in `init()`.
- Result: The doc test run is green.
- Evidence: `mvn -o -pl doc clean test` on JDK 11 – 23 tests, 0 failures, 0 errors, 7 skipped.
- Files: doc/src/test/java/net/sf/ahtutils/, doc/changelog.md.

## 2026-10-10 – Tests: logging initialization moved to log4j2

- What: Replaced the log4j 1.x `LoggerInit` in the test bases of `test`, `util`, `client`, `maven`, `jsf`,
  `doc`, and `report` with `LoggerBootstrap` (log4j 2).
- Result: The `NoClassDefFoundError` of `org.apache.log4j.Logger` is gone; the `util` and `client` runs are
  green.
- Evidence: `mvn -o -pl util clean test` on JDK 11 – 118 tests; `mvn -o -pl client clean test` – 33 tests,
  0 failures, 0 errors.
- Files: the test bases of the seven modules, util/, doc/changelog.md.

## 2026-10-10 – Build: drop the JUnit 4 ignore listener and the redundant surefire block

- What: Removed the JUnit 4 `RunListener` `PrintIgnoreRunListener` and its surefire configuration in
  `util/pom.xml`; the root `pom.xml` is the only place that names `maven-surefire-plugin`.
- Result: Every `jar` module inherits the plugin from the root.
- Evidence: `mvn -pl util clean test` on JDK 11 – 59 tests through the inherited plugin; `mvn -pl test
  compile` – BUILD SUCCESS.
- Files: test/ (removed `PrintIgnoreRunListener`), util/pom.xml, doc/changelog.md.

## 2026-10-10 – Build: maven-surefire-plugin raised to 3.6.0

- What: Raised `maven-surefire-plugin` to 3.6.0 in the root `pom.xml` and dropped the version override in
  `util/pom.xml`.
- Result: The `xml` module is green and the JUnit 5 test programs run.
- Evidence: `mvn -pl xml test` on JDK 11 – 274 tests, 0 failures, 0 errors, BUILD SUCCESS.
- Files: pom.xml, util/pom.xml, README.md, the ADR-0004 and ADR-0003 files, doc/changelog.md.

## 2026-10-10 – Tests: ADR-0003 for the test strategy

- What: Adapted the test strategy of another project and recorded it as ADR-0003: test programs run with
  JUnit 5. Removed the references of the source project and set the status to `proposed`.
- Result: The decision is recorded as a draft; the index lists it.
- Evidence: `client/pom.xml` and `util/pom.xml` bind `junit-jupiter-api` in the test scope.
- Files: doc/decisions/ADR-0003-test-strategy.md, doc/status.md, doc/changelog.md.

## 2026-10-10 – Requirements: FR-001 for the CLI option handler

- What: Recorded FR-001 on the reusable help, logging and configuration handling of the entry points.
- Result: Review "Approval recommended" (0 findings against the recommendation, 2 notes); approved on instruction.
- Evidence: The five repository patterns – no match; the line width and duplicate checks – no match.
- Files: doc/requirements/functional/FR-001-cli-support.md, doc/status.md, doc/changelog.md.

## 2026-10-08 – XML/Build: ADR-0004 and ADR-0001 implemented

- What: Implemented ADR-0004 (the `xml` classifiers `javax`, `jakarta`, and `tests`) and ADR-0001 (`release`
  `8` in the root `pom.xml`).
- Result: The reactor builds; the ADR-0004 findings `F1`, `F3`, and two notes stay open.
- Evidence: `mvn -DskipTests clean install` on JDK 11 – all modules build; `mvn -pl xml test` – 274 test
  programs (20 pre-existing failures as on JDK 8).
- Files: xml/pom.xml, pom.xml, README.md, architecture.md, the two ADR files, changelog.md.

## 2026-10-08 – XML: ADR-0004 revised and accepted

- What: ADR-0004 revised and accepted on instruction (open points, profiles, surefire, evidence).
- Result: Review "Approval not recommended" (3 findings, 8 notes); accepted on instruction with F1
  (another repository), F3 (consumption) and two notes open.
- Evidence: Probe with POM packaging: no `resources` goal; `mvn test` resolves `jakarta` to the javax
  classes.
- Files: doc/decisions/ADR-0004-package-javax-jakarta-variants.md, doc/status.md, doc/changelog.md.

## 2026-10-08 – Build: ADR-0001 corrected and accepted

- What: ADR-0001 corrected: the `xml` values and the evidence lines.
- Result: Review "Approval recommended" (0 findings against the recommendation, 0 notes); ADR-0001 precedes
  ADR-0004 on instruction and is accepted.
- Evidence: `mvn test-compile` with the value `8` on JDK 11 – [SUCCESS]; `List.of` under `--release 8` fails;
  the review patterns and the line width – no match.
- Files: doc/decisions/ADR-0001-java-compile-level.md, doc/status.md, doc/changelog.md.

## 2026-10-08 – Build: ADR-0001 for the Java 8 compile level

- What: Imported ADR-0003 of the EXLP project as ADR-0001: every module compiles against the Java 8 API.
- Result: Review "Approval recommended" (0 findings against the recommendation, 1 note).
  ADR-0001 is recorded as proposed; the index lists it.
- Evidence: On JDK 11, `release` 8 rejects `List.of`;
  `source` and `target` 1.8 compile it with class-file version 52.
- Files: doc/decisions/ADR-0001-java-compile-level.md, doc/status.md, doc/changelog.md.

## 2026-10-08 – XML: decision and index for the JAXB variants

- What: Recorded ADR-0004 on the two JAXB variants of `jeesl-xml`, created the index and the activity
  log, and set the decision to proposed on instruction.
- Result: Review "Approval recommended" (0 findings against the recommendation, 2 notes decided); the
  decision is recorded and the index lists it.
- Evidence: Section order and line width without a match.
- Files: doc/decisions/ADR-0004-package-javax-jakarta-variants.md, doc/status.md, doc/changelog.md.
