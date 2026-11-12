
CREATE TABLE order_requests (
                                id BINARY(16) NOT NULL,

                                user_id BINARY(16) NOT NULL,
                                idempotency_key VARCHAR(100) NOT NULL,
                                request_hash CHAR(64) NOT NULL,

                                order_id BINARY(16),

                                status VARCHAR(20) NOT NULL
                                    DEFAULT 'PROCESSING',

                                created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                                updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                CONSTRAINT pk_order_requests
                                    PRIMARY KEY (id),

                                CONSTRAINT uk_order_requests_user_key
                                    UNIQUE (user_id, idempotency_key),

                                CONSTRAINT fk_order_requests_order
                                    FOREIGN KEY (order_id)
                                        REFERENCES orders(id),

                                CONSTRAINT chk_order_requests_status
                                    CHECK (status IN (
                                                      'PROCESSING',
                                                      'COMPLETED',
                                                      'FAILED'
                                        )),

                                CONSTRAINT chk_order_requests_hash
                                    CHECK (request_hash REGEXP '^[0-9a-f]{64}$'),

    INDEX idx_order_requests_order (order_id)
) ENGINE = InnoDB;
