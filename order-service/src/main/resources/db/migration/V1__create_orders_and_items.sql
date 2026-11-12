
CREATE TABLE orders (
                        id BINARY(16) NOT NULL,
                        user_id BINARY(16) NOT NULL,

                        status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                        total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
                        currency CHAR(3) NOT NULL DEFAULT 'EUR',

                        created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                        updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                        CONSTRAINT pk_orders
                            PRIMARY KEY (id),

                        CONSTRAINT chk_orders_status
                            CHECK (status IN (
                                              'PENDING',
                                              'PLACED',
                                              'PROCESSING',
                                              'COMPLETED',
                                              'CANCELLED',
                                              'FAILED'
                                )),

                        CONSTRAINT chk_orders_total
                            CHECK (total_amount >= 0),

                        CONSTRAINT chk_orders_currency
                            CHECK (currency = 'EUR'),

                        INDEX idx_orders_user_created (user_id, created_at)
) ENGINE = InnoDB;


CREATE TABLE order_items (
                             id BINARY(16) NOT NULL,

                             order_id BINARY(16) NOT NULL,
                             product_id BINARY(16) NOT NULL,

                             product_name VARCHAR(150) NOT NULL,
                             unit_price DECIMAL(12, 2) NOT NULL,
                             quantity INT NOT NULL,
                             line_total DECIMAL(12, 2) NOT NULL,

                             CONSTRAINT pk_order_items
                                 PRIMARY KEY (id),

                             CONSTRAINT fk_order_items_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id),

                             CONSTRAINT chk_order_items_price
                                 CHECK (unit_price > 0),

                             CONSTRAINT chk_order_items_quantity
                                 CHECK (quantity > 0),

                             CONSTRAINT chk_order_items_line_total
                                 CHECK (line_total > 0),

                             INDEX idx_order_items_order (order_id)
) ENGINE = InnoDB;
