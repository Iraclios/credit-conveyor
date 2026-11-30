--liquibase formatted sql

--changeset author:003-create-statement

CREATE TABLE statement (
                           statement_id  UUID         PRIMARY KEY,
                           client_id     UUID         NOT NULL UNIQUE REFERENCES client (client_id),
                           credit_id     UUID         UNIQUE REFERENCES credit (credit_id),
                           status        VARCHAR(32),
                           creation_date TIMESTAMP,
                           applied_offer JSONB,
                           sign_date     TIMESTAMP,
                           ses_code      VARCHAR(255),
                           status_history JSONB
);