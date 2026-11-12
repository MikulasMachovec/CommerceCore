
CREATE TABLE users (
                       id BINARY(16) NOT NULL,

                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,

                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,

                       role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
                       status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                       created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                       updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                       CONSTRAINT pk_users PRIMARY KEY (id),
                       CONSTRAINT uk_users_email UNIQUE (email),

                       CONSTRAINT chk_users_role
                           CHECK (role IN ('CUSTOMER', 'ADMIN')),

                       CONSTRAINT chk_users_status
                           CHECK (status IN ('ACTIVE', 'DISABLED'))
) ENGINE = InnoDB;
