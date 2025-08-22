-- Database initialization script for batch processing application
-- This script will be executed when the PostgreSQL container starts

-- Create additional schemas if needed
-- CREATE SCHEMA IF NOT EXISTS batch_schema;

-- Grant necessary permissions
GRANT ALL PRIVILEGES ON DATABASE batch_processing TO batch_user;

-- The tables will be created automatically by JPA/Hibernate
-- when the Spring Boot application starts
