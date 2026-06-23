DROP TABLE IF EXISTS personal;

CREATE TABLE personal (
    id_personal INT AUTO_INCREMENT PRIMARY KEY,
    nombre_personal VARCHAR(100) NOT NULL,
    edad_personal INT NOT NULL,
    tipo_personal VARCHAR(50) NOT NULL
);