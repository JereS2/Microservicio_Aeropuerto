CREATE TABLE pasajes (
    idPasaje BIGINT AUTO_INCREMENT PRIMARY KEY,
    origenPasaje VARCHAR(255) NOT NULL,
    destinoPasaje VARCHAR(255) NOT NULL,
    precioPasaje DECIMAL(10,2) NOT NULL,
    clase VARCHAR(50) NOT NULL,
    fechaPasaje DATE NOT NULL,
    cantidadPasajes INT NOT NULL,
    estadoPasaje BOOLEAN NOT NULL DEFAULT FALSE
);
