-- Crea la tabla pista: cada registro representa una pista de aterrizaje/despegue del aeropuerto
CREATE TABLE pista (
    idPista              BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigoPista          VARCHAR(10) NOT NULL,        -- Código OACI (ej: 09L, 27R, 18C)
    longitudMetros       INT NOT NULL,                -- Longitud en metros (mín. 800 m)
    estadoPista          BOOLEAN NOT NULL,            -- true = operativa, false = en mantenimiento
    capacidadOperaciones INT NOT NULL                 -- Operaciones simultáneas que soporta
);
