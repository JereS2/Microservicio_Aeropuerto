-- Crea la tabla avion en la base de datos al arrancar la aplicación por primera vez
CREATE TABLE avion (
    idAvion BIGINT AUTO_INCREMENT PRIMARY KEY, -- ID único, se genera solo
    modeloAvion VARCHAR(100) NOT NULL,         -- Nombre del modelo del avión
    horasVuelo DOUBLE NOT NULL,                -- Horas totales voladas
    estadoAvion BOOLEAN NOT NULL,             -- true = disponible, false = no disponible
    capacidadPasajeros INT NOT NULL            -- Cuántos pasajeros puede llevar
);
