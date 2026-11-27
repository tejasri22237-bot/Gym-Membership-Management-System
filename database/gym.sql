CREATE DATABASE IF NOT EXISTS gym_management;
USE gym_management;

CREATE TABLE IF NOT EXISTS member (
    member_id INT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    age INT NOT NULL,
    contact VARCHAR(20) NOT NULL,
    registration_date DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS plan (
    plan_id INT PRIMARY KEY,
    plan_name VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL,
    fee DECIMAL(10,2) NOT NULL,
    facilities VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS membership (
    membership_id INT PRIMARY KEY,
    member_id INT NOT NULL,
    plan_id INT NOT NULL,
    start_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    FOREIGN KEY (member_id) REFERENCES member(member_id),
    FOREIGN KEY (plan_id) REFERENCES plan(plan_id)
);

CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT PRIMARY KEY,
    member_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    check_in TIME NOT NULL,
    check_out TIME NULL,
    FOREIGN KEY (member_id) REFERENCES member(member_id)
);

CREATE TABLE IF NOT EXISTS trainer (
    trainer_id INT PRIMARY KEY,
    trainer_name VARCHAR(80) NOT NULL,
    specialization VARCHAR(100),
    contact VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS trainer_assignment (
    assignment_id INT PRIMARY KEY,
    member_id INT NOT NULL,
    trainer_id INT NOT NULL,
    assigned_date DATE NOT NULL,
    FOREIGN KEY (member_id) REFERENCES member(member_id),
    FOREIGN KEY (trainer_id) REFERENCES trainer(trainer_id)
);

-- Optional sample data
INSERT INTO plan VALUES
(1,'Monthly',30,1000.00,'Gym access'),
(2,'Quarterly',90,2700.00,'Gym access and group classes'),
(3,'Yearly',365,9000.00,'Full gym facilities')
ON DUPLICATE KEY UPDATE plan_name=VALUES(plan_name);
