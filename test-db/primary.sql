CREATE DATABASE documents CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin;

CREATE TABLE documents.documents (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB;

CREATE USER 'sample_writer'@'%' IDENTIFIED BY 'local-writer-only';
CREATE USER 'sample_reader'@'%' IDENTIFIED BY 'local-reader-only';
CREATE USER 'sample_replication'@'%' IDENTIFIED BY 'local-replication-only';

GRANT SELECT, UPDATE ON documents.documents TO 'sample_writer'@'%';
GRANT SELECT ON documents.documents TO 'sample_reader'@'%';
GRANT REPLICATION SLAVE ON *.* TO 'sample_replication'@'%';

INSERT INTO documents.documents (id, title) VALUES
    (1, 'Initial title'),
    (-9223372036854775808, 'Minimum ID'),
    (9223372036854775806, 'Adjacent ID'),
    (9223372036854775807, 'Maximum ID');
