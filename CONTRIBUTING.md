# Contributing

## Workflow

Branch from `master` using `feature/<short-description>`, `fix/<short-description>`,
`chore/<short-description>` or `docs/<short-description>`. Use Conventional Commits,
for example `feat(business): add business registration` or `fix(identity): reject duplicate email`.
Open a pull request targeting `master`, complete the PR template, inspect the reports and
resolve review conversations. Do not merge until every required check succeeds.

## Local quality checks

Install JDK 25 and set `JAVA_HOME`; use a running Docker daemon for PostgreSQL Testcontainers.
No local PostgreSQL or application secrets are needed for tests. The wrapper downloads Maven
3.10.2 and validates its archive checksum on first download. On Windows replace `./mvnw` with
`.\mvnw.cmd`:

```shell
./mvnw --version
./mvnw spotless:apply
./mvnw spotless:check
./mvnw -B -ntp clean verify
./mvnw -B -ntp dependency:tree
./mvnw -B -ntp -Psecurity-scan org.owasp:dependency-check-maven:13.1.0:check
```

`verify` runs Enforcer, compilation, JUnit Jupiter and Mockito unit tests, Failsafe `*IT`
PostgreSQL container tests, Spotless, Checkstyle, PMD, SpotBugs and JaCoCo. Spring Boot
4.2 manages JUnit Jupiter 6 (the successor to JUnit 5), Mockito and Testcontainers;
do not override their versions independently. The integration test starts its own disposable
database, runs the actual Flyway migration and validates constraints. Docker/image-download
failures fail the test, not skip it.

The initial JaCoCo bundle gate is 60% lines and 50% branches. Reports are in
`target/site/jacoco/`; unit and integration test results are in `target/surefire-reports/`
and `target/failsafe-reports/`. Branch coverage can be vacuous when the bundle has no
branches; add meaningful decision/edge-case tests as business logic arrives. Raise the
thresholds in small increments as measured coverage improves, rather than excluding business
logic. Lombok-generated methods are marked with `@lombok.Generated` for JaCoCo filtering.

Spotless applies Google Java Format to `src/main/java` and `src/test/java`; Checkstyle
checks imports and basic correctness without duplicating formatting rules. PMD uses the
focused correctness, maintainability and security rules in `config/pmd/ruleset.xml`;
SpotBugs reports medium-and-higher bytecode findings. See `target/site/`,
`target/reports/` for HTML analysis reports, `target/pmd.xml`, `target/checkstyle-result.xml`
and `target/spotbugsXml.xml`. If a check fails, inspect the
report, fix the cause, and rerun `clean verify`. A suppression must name only the specific
rule and smallest applicable class/method/line, include a justification, and be reviewed;
the SpotBugs filter demonstrates the narrowly scoped injected `JdbcTemplate` exception.
Never disable a rule globally just to make the build pass.

## Dependency and security gates

Enforcer requires Java 25, Maven 3.9.9 through 3.x, and dependency convergence. Use
`./mvnw -Prelease verify` for release builds: this also rejects snapshot dependencies,
including transitives. The Spring Boot BOM manages framework and test dependency versions.

OWASP Dependency-Check is mandatory in CI and runs separately with a default CVSS threshold
of 7.0. Override only with an approved reason, e.g.
`-Ddependency-check.failBuildOnCVSS=8.0`. It fails on scanning errors as well as vulnerabilities:
look for NVD/CISA/network/update errors in the log versus vulnerability entries in the
HTML/JSON report. Retry an outage; never bypass the required check. False positives need
evidence-backed, narrowly scoped, reviewed suppressions.

For faster NVD updates create a repository Actions secret named `NVD_API_KEY` from
https://nvd.nist.gov/developers/request-an-api-key under **Settings → Secrets and variables →
Actions → New repository secret**. CI supplies it to trusted `master` pushes and
same-repository pull requests, excluding Dependabot. Fork and Dependabot pull requests still
run the scan without the key and may be slower or rate-limited. Same-repository PR authors
must be trusted to execute code with repository secrets. A missing key or NVD outage is not
made successful by retries; fix the secret or service issue and rerun the check.
For local use set `NVD_API_KEY` in the environment and add
`-DnvdApiKeyEnvironmentVariable=NVD_API_KEY` to the scan command; never put the key in
the command line or Maven debug logs. Dependency-Check checks for updates on every scan and
uses its normal data freshness interval. The daily, versioned cache is immutable: a
successful scan saves a cache on a miss, while later runs restore and update their own copy.
Only a successful job saves a cache; failed or incomplete updates are not saved. Cache
scope is governed by GitHub branch restrictions, so PR caches cannot seed `master`. Scans
are serialized; queued jobs can wait for an earlier NVD update to finish.
GitHub dependency review requires the dependency graph and supported repository licensing
(public repositories or appropriate GitHub Advanced Security); CodeQL requires code scanning
to be enabled and available for the repository. Gitleaks action v3 is free for personal
accounts; organization accounts require a license. The secret scan redacts findings and does
not post comments or upload findings artifacts. Revoke and rotate exposed credentials.

## Protecting `master` (repository administrator)

Repository files do not enable protection. After the workflows have run at least once on
`master` and a pull request, go to **Settings → Rules → Rulesets → New ruleset → New branch
ruleset**. Name it, set enforcement to **Active**, target **Include default branch**
(`master`), and leave the bypass list empty unless genuinely required.

Enable **Restrict deletions**, **Block force pushes**, **Require a pull request before
merging**, and **Require conversation resolution** in the PR settings. Set required approvals
to **0** for the current solo-maintained project. Enable **Require status checks to pass**,
then select these job checks (use the exact labels offered by GitHub after their first run):

- `Build, test and quality`
- `Dependency security`
- `Analyze Java`
- `Gitleaks`
- `Review dependencies`

Save the ruleset and verify it applies to `master`; rule UI labels and displayed check names
can vary by GitHub version. Review the actual PR checks before enforcing, particularly the
PR-only dependency review. Do not grant unnecessary bypass permissions.

## Frontend

No frontend project exists yet. When React/TypeScript source and its real package manifest
are introduced, add CI checks for ESLint, Prettier, TypeScript type checking, the chosen unit
test framework and a production build, using the project's lockfile and package manager.
