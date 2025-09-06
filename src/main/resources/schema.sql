CREATE TABLE Cars
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    brand         VARCHAR(100)   NOT NULL,
    model         VARCHAR(100)   NOT NULL,
    year          INT            NOT NULL,
    type          VARCHAR(20)    NOT NULL,
    price_per_day DECIMAL(10, 2) NOT NULL,
    CHECK (type IN ('SEDAN', 'SUV', 'VAN'))
);

CREATE TABLE Reservations
(
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_date     DATE           NOT NULL,
    end_date       DATE           NOT NULL,
    amount_of_days INT            NOT NULL,
    price          DECIMAL(10, 2) NOT NULL,
    user_id        BIGINT         NOT NULL,
    car_id         BIGINT         NOT NULL,
    FOREIGN KEY (car_id) REFERENCES car (id) ON DELETE CASCADE
);