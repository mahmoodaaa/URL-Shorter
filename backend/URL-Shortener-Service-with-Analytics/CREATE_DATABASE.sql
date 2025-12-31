-- SQL Script to create the database for URL Shortener Service
-- Run this in pgAdmin or psql

-- Create database
CREATE DATABASE url_shortener_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'English_United States.1252'
    LC_CTYPE = 'English_United States.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE url_shortener_db
    IS 'Database for URL Shortener Service with Analytics';

-- Connect to the database
\c url_shortener_db

-- The tables will be created automatically by Hibernate when you run the Spring Boot application

