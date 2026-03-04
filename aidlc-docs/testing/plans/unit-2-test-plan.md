# Unit 2: Session & User API Contracts — Test Plan

## Scope
SessionController (7 endpoints), UserController (5 endpoints), SessionFactory, UserFactory

## Approach
Since controllers use `new` to instantiate dependencies (no Spring DI), we'll use:
- Standalone MockMvc setup with controller instances
- Reflection to replace the `final` field dependencies with mocks
- This avoids modifying production code while enabling full API contract testing

## Steps

- [ ] 2.1 Create TestUtils.java — reflection helper to inject mocks into final fields
- [ ] 2.2 Create SessionControllerTest.java — 11 API contract tests
- [ ] 2.3 Create UserControllerTest.java — 7 API contract tests
- [ ] 2.4 Create SessionFactoryTest.java — business logic tests
- [ ] 2.5 Create UserFactoryTest.java — business logic tests
- [ ] 2.6 Build and verify all tests pass
