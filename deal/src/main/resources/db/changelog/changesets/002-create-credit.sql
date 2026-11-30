--liquibase formatted sql

--changeset author:002-create-credit

CREATE TABLE credit (
                        credit_id         UUID          PRIMARY KEY,
                        amount            DECIMAL,
                        term              INT,
                        monthly_payment   DECIMAL,
                        rate              DECIMAL,
                        psk               DECIMAL,
                        payment_schedule  JSONB,
                        insurance_enabled BOOLEAN,
                        salary_client     BOOLEAN
);