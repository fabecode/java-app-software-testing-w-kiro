# Build Instructions

## Prerequisites
- Java 11+ (tests run on Java 11; production code targets Java 8)
- No AWS credentials required — all AWS dependencies are mocked in tests

## Build & Test Command
```bash
./gradlew clean junitPlatformTest
```

## Expected Output
- 105 tests found
- 105 tests successful
- 0 tests failed
- BUILD SUCCESSFUL

## Build Changes Made
- `gradle/wrapper/gradle-wrapper.properties`: Updated from Gradle 2.7 → 5.6.4 (required for Java 11 compatibility)
- `build.gradle`: Added `mockito-core:2.23.4` and `javax.xml.bind:jaxb-api:2.3.1` test dependencies

## Troubleshooting

### "Could not determine java version"
The Gradle wrapper version must support your Java version. Gradle 5.6.4 supports Java 8-12. If using Java 17+, upgrade to Gradle 7.x+.

### "NoClassDefFoundError: javax/xml/bind"
The `jaxb-api` dependency is needed for Java 11+ since `javax.xml.bind` was removed. Already added to build.gradle.

### AWS credential warnings in test output
These are harmless — they come from the Model classes initializing DynamoDB clients at field level. The tests mock these classes, so the warnings don't affect test execution.
