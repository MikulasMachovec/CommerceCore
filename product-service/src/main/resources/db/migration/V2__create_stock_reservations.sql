
CREATE TABLE stock_reservations (
                                    id BINARY(16) NOT NULL,
                                    order_id BINARY(16) NOT NULL,

                                    status VARCHAR(20) NOT NULL
                                        DEFAULT 'RESERVED',

                                    created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                                    updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                    CONSTRAINT pk_stock_reservations
                                        PRIMARY KEY (id),

                                    CONSTRAINT uk_stock_reservations_order
                                        UNIQUE (order_id),

                                    CONSTRAINT chk_stock_reservations_status
                                        CHECK (status IN (
                                                          'RESERVED',
                                                          'CONFIRMED',
                                                          'RELEASED'
                                            ))
) ENGINE = InnoDB;


CREATE TABLE stock_reservation_items (
                                         id BINARY(16) NOT NULL,

                                         reservation_id BINARY(16) NOT NULL,
                                         product_id BINARY(16) NOT NULL,

                                         quantity INT NOT NULL,
                                         product_name VARCHAR(150) NOT NULL,
                                         unit_price DECIMAL(12, 2) NOT NULL,

                                         CONSTRAINT pk_stock_reservation_items
                                             PRIMARY KEY (id),

                                         CONSTRAINT fk_reservation_items_reservation
                                             FOREIGN KEY (reservation_id)
                                                 REFERENCES stock_reservations(id),

                                         CONSTRAINT fk_reservation_items_product
                                             FOREIGN KEY (product_id)
                                                 REFERENCES products(id),

                                         CONSTRAINT uk_reservation_items_product
                                             UNIQUE (reservation_id, product_id),

                                         CONSTRAINT chk_reservation_items_quantity
                                             CHECK (quantity > 0),

                                         CONSTRAINT chk_reservation_items_price
                                             CHECK (unit_price > 0)
) ENGINE = InnoDB;
