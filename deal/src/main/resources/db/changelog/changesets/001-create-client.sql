--liquibase formatted sql

--changeset author:001-create-client

CREATE TABLE client (
                        client_id   UUID         PRIMARY KEY,
                        last_name   VARCHAR(255),
                        first_name  VARCHAR(255),
                        middle_name VARCHAR(255),
                        birth_date  DATE,
                        email       VARCHAR(255),
                        passport_id JSONB
);