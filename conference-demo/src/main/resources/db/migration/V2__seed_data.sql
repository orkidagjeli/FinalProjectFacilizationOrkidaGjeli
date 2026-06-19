INSERT INTO users (username, email, password, created_at)
VALUES ('admin', 'admin@test.com', '$2a$10$sdnijg4gtruwkZmRLwWr5O6kV/sEru0mY3R829G53aVf2mbk.Vd0y', CURRENT_TIMESTAMP);
INSERT INTO users (username, email, password, created_at)
VALUES ('admin1', 'orkidagjeli15@gmail.com', '$2a$10$sdnijg4gtruwkZmRLwWr5O6kV/sEru0mY3R829G53aVf2mbk.Vd0y', CURRENT_TIMESTAMP);

INSERT INTO projects (name, description, created_at, owner_id)
VALUES ('Demo Project', 'Initial project', CURRENT_TIMESTAMP, 1);


 -- PROJECTS
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project1', 'Initial project1', CURRENT_TIMESTAMP, 1);
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project2', 'Initial project1', CURRENT_TIMESTAMP, 1);
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project3', 'Initial project1', CURRENT_TIMESTAMP, 1);
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project4', 'Initial project1', CURRENT_TIMESTAMP, 1);
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project5', 'Initial project1', CURRENT_TIMESTAMP, 1);
 INSERT INTO projects (name, description, created_at, owner_id)
 VALUES ('Demo Project6', 'Initial project1', CURRENT_TIMESTAMP, 1);
  INSERT INTO projects (name, description, created_at, owner_id)
  VALUES ('Demo Project7', 'Initial project1', CURRENT_TIMESTAMP, 1);
   INSERT INTO projects (name, description, created_at, owner_id)
   VALUES ('Demo Project8', 'Initial project1', CURRENT_TIMESTAMP, 1);
    INSERT INTO projects (name, description, created_at, owner_id)
    VALUES ('Demo Project9', 'Initial project1', CURRENT_TIMESTAMP, 1);
     INSERT INTO projects (name, description, created_at, owner_id)
     VALUES ('Demo Project10', 'Initial project1', CURRENT_TIMESTAMP, 1);

--Task
INSERT INTO tasks (title, description, status, priority, due_date, created_at, project_id, assignee_id)
VALUES
('Setup backend', 'Initialize Spring Boot structure', 'TODO', 'HIGH', CURRENT_DATE, CURRENT_TIMESTAMP, 1, 1),

('Design UI', 'Create dashboard layout', 'IN_PROGRESS', 'MEDIUM', CURRENT_DATE, CURRENT_TIMESTAMP, 1, 1),

('Fix bugs', 'Resolve login issues', 'TODO', 'HIGH', DATEADD('DAY', 1, CURRENT_DATE), CURRENT_TIMESTAMP, 1, 1),

('Write tests', 'Add unit tests for services', 'COMPLETED', 'LOW', CURRENT_DATE, CURRENT_TIMESTAMP, 1, 1);

SELECT *
FROM users
