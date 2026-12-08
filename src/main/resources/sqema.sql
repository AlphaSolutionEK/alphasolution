CREATE TABLE task (
                      id INT AUTO_INCREMENT PRIMARY KEY,
                      subproject_id INT NOT NULL,
                      name VARCHAR(100) NOT NULL,
                      description TEXT,
                      estimated_hours DECIMAL(8,2) NOT NULL,
                      start_date DATE NOT NULL,
                      end_date DATE NOT NULL,
                      status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',

                      FOREIGN KEY (subproject_id) REFERENCES subproject(id)
                          ON DELETE CASCADE,

                      CHECK (estimated_hours >= 0),
                      CHECK (end_date >= start_date),
                      CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED'))
);