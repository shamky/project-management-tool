# Database and authorization
```mermaid
erDiagram
 USERS ||--o{ PROJECT_MEMBERS : joins
 PROJECTS ||--o{ PROJECT_MEMBERS : contains
 PROJECTS ||--o{ TASKS : contains
 USERS ||--o{ TASKS : creates
 TASKS ||--o{ TASK_ASSIGNMENTS : has
 PROJECT_MEMBERS ||--o{ TASK_ASSIGNMENTS : receives
```
Owner: all operations except ownership transfer. Manager: project updates, task management, adding/removing regular members. Member: read project, create task, update status of assigned tasks. All roles can read summaries. User deletion and ownership transfer are excluded. Unique membership and assignment pairs prevent duplicates. Same-project assignment is enforced by service checks and project locking; direct SQL writes must respect this invariant.
