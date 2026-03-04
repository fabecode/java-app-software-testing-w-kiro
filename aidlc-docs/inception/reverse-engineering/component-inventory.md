# Component Inventory

## Application Packages
- `scorekeep` — Monolithic package containing all application code (controllers, factories, models, domain objects, game engine, utilities)

## Infrastructure Packages
- `template.yml` — CloudFormation — Elastic Beanstalk, DynamoDB tables, SNS topic, IAM roles
- `.ebextensions/` — Elastic Beanstalk configuration extensions

## Shared Packages
- None (all code is in a single package)

## Test Packages
- `src/test/java/scorekeep` — Unit tests (TicTacToeTest only)

## Frontend
- `public/` — AngularJS SPA (controllers, services, HTML views, CSS)

## Total Count
- **Total Packages**: 1 (monolithic)
- **Application**: 1 (scorekeep)
- **Infrastructure**: 1 (CloudFormation template)
- **Shared**: 0
- **Test**: 1 (minimal — 1 test file, 2 tests)
- **Frontend**: 1 (AngularJS static assets)
- **Total Source Files**: 36 Java files + 12 JS files + 7 HTML files
