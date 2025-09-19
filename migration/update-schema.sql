CREATE TABLE platform_admins
(
    admin_id      VARCHAR(255) NOT NULL,
    username      VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(255) NULL,
    last_name     VARCHAR(255) NULL,
    `role`        VARCHAR(255) NOT NULL,
    permissions   JSON NULL,
    status        VARCHAR(255) NULL,
    created_at    datetime NULL,
    updated_at    datetime NULL,
    last_login    datetime NULL,
    CONSTRAINT pk_platform_admins PRIMARY KEY (admin_id)
);

CREATE TABLE schools
(
    school_id               VARCHAR(255) NOT NULL,
    school_code             VARCHAR(20)  NOT NULL,
    name                    VARCHAR(255) NOT NULL,
    address                 TEXT NULL,
    city                    VARCHAR(255) NULL,
    state                   VARCHAR(255) NULL,
    country                 VARCHAR(255) NULL,
    postal_code             VARCHAR(50) NULL,
    contact_email           VARCHAR(255) NULL,
    contact_phone           VARCHAR(50) NULL,
    logo_url                VARCHAR(255) NULL,
    website_url             VARCHAR(255) NULL,
    established_year YEAR         NULL,
    school_type             VARCHAR(255) NULL,
    registration_number     VARCHAR(255) NULL,
    current_subscription_id VARCHAR(255) NULL,
    status                  VARCHAR(255) NULL,
    onboarding_completed    BIT(1) NULL,
    created_by              VARCHAR(255) NULL,
    created_at              datetime NULL,
    updated_at              datetime NULL,
    CONSTRAINT pk_schools PRIMARY KEY (school_id)
);

ALTER TABLE platform_admins
    ADD CONSTRAINT uc_platform_admins_email UNIQUE (email);

ALTER TABLE platform_admins
    ADD CONSTRAINT uc_platform_admins_username UNIQUE (username);

ALTER TABLE schools
    ADD CONSTRAINT uc_schools_school_code UNIQUE (school_code);