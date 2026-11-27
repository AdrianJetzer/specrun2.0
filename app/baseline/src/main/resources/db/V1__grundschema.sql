-- Shiftboard baseline schema. Times are local text in the team's time zone.
CREATE TABLE teams (
    id BIGINT PRIMARY KEY,
    key VARCHAR(32) NOT NULL,
    name VARCHAR(100) NOT NULL,
    zone VARCHAR(64) NOT NULL
);

CREATE TABLE users (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(200) NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    team_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL
);

CREATE TABLE shifts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    team_id BIGINT NOT NULL,
    assignee_id BIGINT,
    start_local VARCHAR(32) NOT NULL,
    end_local VARCHAR(32) NOT NULL,
    kind VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE schema_version (
    version INT NOT NULL
);
