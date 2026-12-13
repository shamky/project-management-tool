CREATE TABLE
  users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at DATETIME (6) NOT NULL
  );

CREATE TABLE
  projects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(2000),
    created_at DATETIME (6) NOT NULL,
    updated_at DATETIME (6) NOT NULL
  );

CREATE TABLE
  project_members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(16) NOT NULL,
    created_at DATETIME (6) NOT NULL,
    UNIQUE (project_id, user_id),
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users (id),
    CHECK (role IN ('OWNER', 'MANAGER', 'MEMBER'))
  );

CREATE TABLE
  tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    project_id BIGINT NOT NULL,
    created_by BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(16) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    due_date DATE,
    created_at DATETIME (6) NOT NULL,
    updated_at DATETIME (6) NOT NULL,
    FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES users (id),
    CHECK (status IN ('TODO', 'IN_PROGRESS', 'DONE')),
    CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    INDEX ix_task_filter (project_id, status, priority),
    INDEX ix_task_due (project_id, due_date)
  );

CREATE TABLE
  task_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    project_member_id BIGINT NOT NULL,
    created_at DATETIME (6) NOT NULL,
    UNIQUE (task_id, project_member_id),
    FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    FOREIGN KEY (project_member_id) REFERENCES project_members (id) ON DELETE CASCADE
  );