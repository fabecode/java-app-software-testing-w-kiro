# Post-Upgrade Verification

## Upgrade Path
Java 8 → Java 21, Spring Boot 1.4.0 → 3.x (includes javax → jakarta migration)

## Step 1: Run the Same Tests After Upgrade
```bash
./gradlew clean junitPlatformTest
```

Expected: All 105 tests should pass. Any failures are potential regressions.

## Step 2: Triage Failures

### Expected Changes (Not Regressions)
These are known breaking changes in the upgrade path — update tests accordingly:

- `javax.*` → `jakarta.*` namespace: Exception classes using `@ResponseStatus` from `org.springframework.web.bind.annotation` should still work, but if any `javax.servlet` references exist, they need updating
- Jackson defaults may change: Date serialization format, null handling, collection ordering
- `@RequestMapping` behavior: Spring Boot 3.x may handle path matching differently (trailing slashes, etc.)
- CORS configuration: `SimpleCORSFilter` may need updating for Spring Boot 3.x security defaults
- Reflection access: `Class.forName()` in MoveFactory may need `--add-opens` JVM flags under Java 21's module system

### Real Regressions (Fix Required)
If a test fails and it's NOT one of the expected changes above, it's a real regression:

- API contract test fails with wrong status code → endpoint routing changed
- JSON response shape changed → serialization regression
- Business logic test fails → code behavior changed unexpectedly
- 404/400 error handling changed → exception mapping regression

## Step 3: Build System Updates Needed for Upgrade

1. Upgrade Gradle wrapper to 8.x+ (required for Java 21)
2. Switch from `apply plugin: 'spring-boot'` to `plugins { id 'org.springframework.boot' version '3.x' }`
3. Replace `compile`/`testCompile` with `implementation`/`testImplementation` (Gradle 7+ requirement)
4. Update `org.junit.platform.gradle.plugin` to built-in `useJUnitPlatform()` in test task
5. Update JUnit 5 to latest (5.10+)
6. Update Mockito to latest (5.x)
7. Remove `javax.xml.bind:jaxb-api` dependency (no longer needed with Jakarta)

## Step 4: Known Code Changes Required

1. All `@DynamoDBTable` annotations reference `com.amazonaws` SDK v1 — if migrating to SDK v2, these need updating
2. `MoveFactory` reflection: `Class.forName("scorekeep." + rulesName)` — verify this works under Java 21 module system
3. `Sns` static client initialization — may need updating for SDK v2 builder pattern
4. `SimpleCORSFilter` — Spring Boot 3.x has built-in CORS support, consider replacing
