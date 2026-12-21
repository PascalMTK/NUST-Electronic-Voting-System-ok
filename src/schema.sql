-- NUST Electronic Voting System - MySQL/MariaDB schema
-- Run this once against a fresh `voting_system` database (see README.md).
-- Older databases are upgraded automatically at app startup (SchemaUpdater).

CREATE DATABASE IF NOT EXISTS voting_system;
USE voting_system;

CREATE TABLE admins (
    admin_id      INT AUTO_INCREMENT PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    password_hash CHAR(64) NOT NULL
);

CREATE TABLE students (
    student_number VARCHAR(20) PRIMARY KEY,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    password_hash  CHAR(64) NOT NULL,
    -- Password recovery: a question chosen at sign-up and a salted hash of
    -- the answer (see PasswordUtil.hashAnswer). NULL for older accounts.
    security_question    VARCHAR(255) NULL,
    security_answer_hash CHAR(64) NULL
);

-- One row per election / vote type an admin creates (e.g. "SRC Election").
CREATE TABLE elections (
    election_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    description TEXT,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' -- ACTIVE | CLOSED
);

-- A candidate application, scoped to one election. Also doubles as the
-- candidate's own login (student_number + password_hash).
CREATE TABLE candidates (
    candidate_id   INT AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(20) NOT NULL,
    password_hash  CHAR(64) NOT NULL,
    name           VARCHAR(150) NOT NULL,
    position       VARCHAR(100),
    course         VARCHAR(150),
    year_of_study  VARCHAR(20),
    slogan         VARCHAR(255),
    bio            TEXT,
    photo_path     VARCHAR(500),
    status         VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING | APPROVED | REJECTED
    election_id    INT NOT NULL,
    security_question    VARCHAR(255) NULL,
    security_answer_hash CHAR(64) NULL,
    FOREIGN KEY (election_id) REFERENCES elections(election_id)
);

-- One vote = one student in one election. The (student_number, election_id)
-- unique key is what VoteDAO relies on to enforce one vote per student per
-- election (checked with SELECT ... FOR UPDATE inside a transaction).
CREATE TABLE votes (
    vote_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_number VARCHAR(20) NOT NULL,
    candidate_id   INT NOT NULL,
    election_id    INT NOT NULL,
    UNIQUE KEY uq_student_election (student_number, election_id),
    FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id),
    FOREIGN KEY (election_id) REFERENCES elections(election_id)
);

-- There is no admin sign-up screen by design, so seed the first admin
-- account by hand. MySQL's SHA2(x, 256) produces the same lowercase hex
-- digest as Implementation.data.PasswordUtil.hash(), so the app can
-- authenticate against a row inserted this way.
-- INSERT INTO admins (first_name, last_name, password_hash)
-- VALUES ('Jane', 'Doe', SHA2('choose-a-password', 256));

