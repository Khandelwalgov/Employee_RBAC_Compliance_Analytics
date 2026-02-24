CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,      -- UNIQUE is vital for authentication
    password CHAR(60) NOT NULL,                -- BCrypt always produces exactly 60 chars
    is_enabled BOOLEAN DEFAULT TRUE,           -- Default to active
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- Audit field
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP -- Audit field
);

CREATE TABLE roles (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL UNIQUE -- ROLE_ADMIN, ROLE_MANAGER, etc.
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

CREATE TABLE locations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    timezone_id VARCHAR(50) NOT NULL, -- e.g., 'Asia/Kolkata'
    is_remote_allowed BOOLEAN DEFAULT FALSE
);

CREATE TABLE holidays (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    location_id INT NOT NULL,
    holiday_date DATE NOT NULL,
    description VARCHAR(255),
    FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE employees (
    id BINARY(16) PRIMARY KEY, -- Using UUID for Enterprise standard
    user_id BIGINT UNIQUE,
    manager_id BINARY(16),
    location_id INT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    designation VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (manager_id) REFERENCES employees(id),
    FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE attendance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    employee_id BINARY(16) NOT NULL,
    work_date DATE NOT NULL,
    check_in TIMESTAMP NULL,
    check_out TIMESTAMP NULL,
    work_mode ENUM('WFO', 'WFH', 'LEAVE') NOT NULL,
    duration_minutes INT DEFAULT 0,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);

CREATE TABLE delegations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_manager_id BINARY(16) NOT NULL,
    to_manager_id BINARY(16) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    FOREIGN KEY (from_manager_id) REFERENCES employees(id),
    FOREIGN KEY (to_manager_id) REFERENCES employees(id)
);

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    action VARCHAR(255) NOT NULL, -- e.g., 'EMPLOYEE_PROMOTED'
    performed_by VARCHAR(50),      -- The username
    target_id VARCHAR(100),       -- ID of the modified entity
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    details TEXT                  -- Old value vs New value JSON
);

