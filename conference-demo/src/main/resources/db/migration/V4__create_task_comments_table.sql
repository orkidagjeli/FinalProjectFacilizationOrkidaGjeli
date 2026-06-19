CREATE TABLE task_comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    text VARCHAR(1000) NOT NULL,

    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_task_comments_task
        FOREIGN KEY (task_id) REFERENCES tasks(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_task_comments_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);