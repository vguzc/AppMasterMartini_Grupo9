-- M16: receta oficial (publicada por un CHEF o ADMIN) o de la comunidad (CLIENTE).
ALTER TABLE recetas ADD COLUMN oficial BOOLEAN NOT NULL DEFAULT FALSE;

-- Las 5 recetas semilla de V2 son oficiales. Se identifican por título y fecha
-- para no marcar recetas que los usuarios ya hayan creado en una base existente.
UPDATE recetas SET oficial = TRUE
WHERE (titulo = 'Bombones de chocolate amargo con relleno de frambuesa' AND fecha_creacion = '2026-11-10 10:00:00')
   OR (titulo = 'Torta mousse de avellana' AND fecha_creacion = '2026-11-15 09:30:00')
   OR (titulo = 'Croissants decorados con glaseado de cacao' AND fecha_creacion = '2026-11-20 08:00:00')
   OR (titulo = 'Gelato de pistacho siciliano' AND fecha_creacion = '2026-11-25 15:00:00')
   OR (titulo = 'Quiche de verduras asadas' AND fecha_creacion = '2026-11-28 12:00:00');
