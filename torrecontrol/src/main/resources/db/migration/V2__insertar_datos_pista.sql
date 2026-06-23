-- Pistas iniciales del aeropuerto (datos de ejemplo)
INSERT INTO pista (codigoPista, longitudMetros, estadoPista, capacidadOperaciones) VALUES
('09L', 3800, true,  1),   -- Pista principal, orientación 090° izquierda
('27R', 3800, true,  1),   -- Pista paralela, orientación 270° derecha
('18C', 2500, true,  1),   -- Pista central, orientación 180°
('36C', 2500, false, 1);   -- Pista en mantenimiento, orientación 360°
