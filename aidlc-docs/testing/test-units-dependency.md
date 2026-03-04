# Test Units — Dependency Matrix

| Unit | Depends On | Reason |
|------|-----------|--------|
| Unit 1 | None | Pure logic + test infrastructure setup — no external dependencies |
| Unit 2 | Unit 1 | Uses Spring test config (mock beans) created in Unit 1 |
| Unit 3 | Unit 1 | Uses Spring test config; GameFactory cross-references SessionController |
| Unit 4 | Unit 1 | Uses Spring test config; MoveFactory depends on GameController, StateController, RulesFactory |

Units 2, 3, and 4 are independent of each other — they only share the test infrastructure from Unit 1.
