CREATE TABLE tienda (
    id_tienda INT PRIMARY KEY AUTO_INCREMENT,
    nombre_tienda VARCHAR(100) NOT NULL,
    ubicacion_tienda VARCHAR(255) NOT NULL,
    id_personal INT NOT NULL -- Este es el ID del microservicio de Personal
);