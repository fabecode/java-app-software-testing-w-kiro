# Technology Stack

## Programming Languages
- Java 8 (sourceCompatibility 1.8) — Backend REST API
- JavaScript (ES5) — Frontend AngularJS application

## Frameworks
- Spring Boot 1.4.0.RELEASE — Web framework, auto-configuration, embedded Tomcat
- AngularJS 1.x — Frontend SPA framework (static assets in public/)

## Infrastructure
- AWS Elastic Beanstalk — Application hosting (Corretto 8 on Amazon Linux 2)
- AWS DynamoDB — NoSQL data persistence (5 tables)
- AWS SNS — Email notifications
- AWS IAM — Access control for DynamoDB and SNS

## Build Tools
- Gradle — Build system (via gradlew wrapper)
- Spring Boot Gradle Plugin 1.4.0 — Fat JAR packaging
- Spring Dependency Management Plugin 0.5.4 — BOM management
- JUnit Platform Gradle Plugin 1.0.0 — Test execution

## Testing Tools
- JUnit Jupiter 5.0.3 — Unit test framework
- Spring Boot Starter Test — Test utilities (included but minimally used)

## Key Libraries
- AWS SDK for Java 1.11.761 (BOM) — DynamoDB, SNS clients
- Jackson Databind 2.8.11 — JSON serialization
- SLF4J/Logback — Logging (via Spring Boot)
