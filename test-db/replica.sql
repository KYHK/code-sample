CHANGE REPLICATION SOURCE TO
    SOURCE_HOST = 'primary',
    SOURCE_USER = 'sample_replication',
    SOURCE_PASSWORD = 'local-replication-only',
    SOURCE_AUTO_POSITION = 1,
    GET_SOURCE_PUBLIC_KEY = 1;

START REPLICA;
SET PERSIST super_read_only = ON;
