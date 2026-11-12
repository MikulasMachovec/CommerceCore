
CREATE TABLE products (
                          id BINARY(16) NOT NULL,

                          name VARCHAR(150) NOT NULL,
                          description TEXT,

                          sku VARCHAR(100) NOT NULL,

                          price DECIMAL(12, 2) NOT NULL,
                          currency CHAR(3) NOT NULL DEFAULT 'EUR',

                          stock_quantity INT NOT NULL DEFAULT 0,

                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                          created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                          updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                          CONSTRAINT pk_products
                              PRIMARY KEY (id),

                          CONSTRAINT uk_products_sku
                              UNIQUE (sku),

                          CONSTRAINT chk_products_price
                              CHECK (price > 0),

                          CONSTRAINT chk_products_stock
                              CHECK (stock_quantity >= 0),

                          CONSTRAINT chk_products_currency
                              CHECK (currency = 'EUR'),

                          CONSTRAINT chk_products_status
                              CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE = InnoDB;
