-- M22: foto, video, productos del catálogo de la app y receta del día.
-- imagen y video: nombre de un recurso del APK (receta_cioccolato, video_don_saco_roto_1)
-- o un camino de M20 (/media/<uuid>.<ext>). NULL = sin foto / sin video.
ALTER TABLE recetas ADD COLUMN imagen VARCHAR(200);
ALTER TABLE recetas ADD COLUMN video VARCHAR(200);
-- ids del catálogo de la app separados por coma (ej. ariba-choc,decor-up).
ALTER TABLE recetas ADD COLUMN productos VARCHAR(300);
ALTER TABLE recetas ADD COLUMN receta_del_dia BOOLEAN NOT NULL DEFAULT FALSE;

-- El nombre del producto que había en producto_martini pasa a su id del catálogo.
-- Un nombre que no está en el catálogo queda sin productos.
UPDATE recetas SET productos = CASE LOWER(TRIM(producto_martini))
        WHEN 'ariba' THEN 'ariba-choc'
        WHEN 'caravella' THEN 'caravella-cream'
        WHEN 'decor up' THEN 'decor-up'
        WHEN 'orasì' THEN 'orasi-barista'
        WHEN 'orasi' THEN 'orasi-barista'
        WHEN 'maxime' THEN 'maxime-butter'
        ELSE NULL
    END
WHERE producto_martini IS NOT NULL;

ALTER TABLE recetas DROP COLUMN producto_martini;
