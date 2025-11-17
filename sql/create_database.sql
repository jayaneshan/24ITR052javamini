mysql -u root -p << 'EOF'
DROP DATABASE IF EXISTS blood_donation;
CREATE DATABASE blood_donation;
USE blood_donation;

-- Users
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('donor', 'staff') NOT NULL
);

-- Donors
CREATE TABLE donors (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    age INT,
    gender VARCHAR(10),
    phone VARCHAR(15),
    address TEXT,
    last_donation_date DATE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Donations
CREATE TABLE donations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    donor_id INT,
    blood_group VARCHAR(5),
    units INT DEFAULT 1,
    donation_date DATE,
    center VARCHAR(100),
    FOREIGN KEY (donor_id) REFERENCES donors(id)
);

-- Inventory
CREATE TABLE inventory (
    blood_group VARCHAR(5) PRIMARY KEY,
    total_units INT DEFAULT 0
);

-- Requests
CREATE TABLE requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    blood_group VARCHAR(5),
    units_needed INT,
    hospital VARCHAR(100),
    urgency ENUM('Normal', 'Urgent'),
    status ENUM('Pending', 'Fulfilled') DEFAULT 'Pending',
    request_date DATE
);

-- Initialize inventory
INSERT INTO inventory (blood_group, total_units) VALUES
('A+', 0), ('A-', 0), ('B+', 0), ('B-', 0),
('AB+', 0), ('AB-', 0), ('O+', 0), ('O-', 0);

-- Default staff
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'staff');
EOF
