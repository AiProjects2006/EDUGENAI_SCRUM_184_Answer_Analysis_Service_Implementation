# Answer Analysis Service

Java Spring Boot microservice running on port `8091` that evaluates student activity submissions (`MCQ`, `TRUE_FALSE`, `FILL_BLANK`, `SHORT_ANSWER`, `MATCHING`, `SORTING`, `DRAG_DROP`, `HOTSPOT`, `POLL`, and rubric/manual-review `ESSAY`, `PROBLEM_SOLVING`, `APPLICATION_BASED`) and forwards verified scores to **Progress Tracking Service (`8088`)**.

## Endpoints

- `GET /health` and `GET /api/answer-analysis/health`
- `POST /api/answer-analysis/analyze` and `POST /api/v1/answer-analysis/analyze` (routed through API Gateway `:8087`)

## Downstream Integration

- `progress.service.base-url` (default `http://localhost:8088`): forwards map completions to `POST /api/v1/progress/activity-map/level-complete` and practice completions to `POST /api/v1/progress/record` when `syncProgress` is enabled.
