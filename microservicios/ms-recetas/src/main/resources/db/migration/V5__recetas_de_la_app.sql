-- M22: las 10 recetas que la app tenía escritas en RecetasDescubreRepositoryLocal, con ids
-- explícitos desde 100 (la Torta Bianca conserva el 100). Tabla id antiguo -> nuevo en docs/PROGRESO.md.
-- Las de Master Martini son oficiales y sin autor (solo un ADMIN las edita o borra); las de
-- Don Saco Roto y Valentina Soto son de la comunidad, sin autor_id y con su nombre en autor_nombre.
-- imagen y video son nombres de recursos del APK (R.drawable / R.raw).

-- Las 5 recetas semilla de V2 reciben foto (se identifican por título y fecha, como en V3).
UPDATE recetas SET imagen = 'receta_cioccolato'
WHERE titulo = 'Bombones de chocolate amargo con relleno de frambuesa' AND fecha_creacion = '2026-11-10 10:00:00';
UPDATE recetas SET imagen = 'receta_pasteleria'
WHERE titulo = 'Torta mousse de avellana' AND fecha_creacion = '2026-11-15 09:30:00';
UPDATE recetas SET imagen = 'receta_frozen'
WHERE titulo = 'Croissants decorados con glaseado de cacao' AND fecha_creacion = '2026-11-20 08:00:00';
UPDATE recetas SET imagen = 'receta_gelato'
WHERE titulo = 'Gelato de pistacho siciliano' AND fecha_creacion = '2026-11-25 15:00:00';
UPDATE recetas SET imagen = 'receta_foodservice'
WHERE titulo = 'Quiche de verduras asadas' AND fecha_creacion = '2026-11-28 12:00:00';

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (100, 'Torta Bianca de Chocolate Blanco Ariba & Frutos Rojos',
        'Entremet sedoso de chocolate blanco marfil con crema montada Decor Up y acidez fresca de frambuesas y moras.',
        'Pastelería', 10, 40, 'Intermedio',
        '320 g de Ariba Chocolate Blanco en discos
450 ml de crema vegetal Decor Up refrigerada (4°C)
120 ml de leche entera o bebida OraSì Almendra
8 g de gelatina sin sabor hidratada
180 g de bizcocho joconde de almendra para la base
150 g de frambuesas y moras frescas para coronar',
        'Fundir los discos de Ariba Chocolate Blanco a baño maría suave (máximo 42°C) hasta lograr una textura lisa.
Calentar los 120 ml de leche, disolver la gelatina hidratada y verter en tres tandas sobre el chocolate blanco emulsionando desde el centro.
Semimontar la crema Decor Up fría a velocidad media hasta punto cinta firme.
Cuando la ganache baje a 30°C, incorporar Decor Up con movimientos envolventes.
Verter sobre el aro con base de bizcocho, alisar, refrigerar 4 horas y decorar con rosetas finas y frutos rojos frescos.',
        'ariba-choc,decor-up', 'receta_ricette_hero', NULL, 'Master Martini Oficial', NULL, TRUE, TRUE,
        '2026-12-01 18:00:00', '2026-12-01 18:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (101, 'Copa Gianduja & Mousse Caravella',
        'Postre en capas de crema de avellanas tostadas, biscuit húmedo de cacao y mousse aireada.',
        'Pastelería', 6, 38, 'Fácil',
        '220 g de Caravella Crema Avellana y Cacao
300 ml de Decor Up Crema UHT bien fría
100 g de Ariba Leche 36% para el aro y virutas
90 g de crumble crujiente de cacao y avellanas europeas',
        'Disponer una base de crumble de cacao en el fondo de cada copa de doble pared.
Aligerar la mitad de Caravella Avellana con un tercio de Decor Up batida para formar la capa de gianduja aireada.
Montar el resto de Decor Up e intercalar capas limpias con manga pastelera.
Coronar con avellanas tostadas enteras y aro fino de chocolate Ariba templado.',
        'caravella-cream,decor-up,ariba-choc', 'receta_pasteleria', NULL, 'Master Martini Oficial', NULL, TRUE, FALSE,
        '2026-12-01 17:00:00', '2026-12-01 17:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (102, 'Kuchen de Nuez Tradicional',
        'Es mucho más fácil de lo que parece, lleva ingredientes fáciles de conseguir y es perfecto para ese antojo dulce de invierno.',
        'Pastelería', 8, 50, 'Fácil',
        '250 g de nueces cortadas en trozos pequeños (sin que queden excesivamente molidas)
1 taza de leche entera (o leche evaporada)
60 g de mantequilla (o margarina Maxime)
120 g de azúcar granulada
1 cucharadita de extracto de vainilla
100 g de mantequilla blanda para la masa
80 g de azúcar flor para la masa
1 chorrito de leche para ligar la masa
1 huevo entero
250 g de harina sin polvos de hornear
Mantequilla y harina extra para enmantequillar el molde',
        'Cortar las nueces en trozos pequeños con cuchillo, cuidando que no queden excesivamente molidas para mantener la textura crujiente.
En una olla a fuego medio, colocar la leche con la mantequilla, el azúcar, la vainilla y las nueces picadas. Cocinar revolviendo constantemente hasta que el azúcar se disuelva y la mezcla espese en una crema acaramelada.
Para la masa, en un bol mezclar mantequilla con azúcar, un chorrito de leche y el huevo. Incorporar la harina poco a poco hasta formar una masa suave que no se pegue en las manos.
Enmantequillar y enharinar un molde de tarta. Extender la masa de forma pareja con las manos cubriendo el fondo y los bordes.
Verter sobre la masa la mezcla tibia de nueces caramelizadas de manera uniforme.
Llevar a hornear a 180°C durante 25 a 30 minutos hasta que la masa esté dorada y el relleno caramelizado.
Dejar enfriar completamente antes de cortar para que el relleno tome consistencia perfecta.',
        'decor-up,caravella-cream', 'receta_foodservice', 'video_don_saco_roto_1', 'Don Saco Roto', NULL, FALSE, FALSE,
        '2026-12-04 19:00:00', '2026-12-04 19:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (103, 'Huevos Marinados para Ramen',
        'Seguramente has visto el huevo que lleva el ramen. Esto es comer arroz con huevo pero al siguiente nivel, con una yema cremosa y una marinada llena de sabor.',
        'Salados', 6, 15, 'Fácil',
        '6 huevos frescos (a temperatura ambiente)
Agua hirviendo a borbotones para la cocción
Agua con abundante hielo para el choque térmico
1 taza de salsa de soya
1/2 taza de agua purificada
2 a 3 cucharadas de azúcar
1 cucharada de vinagre de manzana o de arroz
2 tallos de cebollín picados finamente
1 chalota (o cebolla morada) picada fina
2 a 3 dientes de ajo picados finos
2 cucharadas de semillas de sésamo tostadas
Arroz blanco caliente al vapor para servir',
        'Hervir abundante agua en una olla. Introducir con cuidado los huevos y cocinar durante exactamente 6 minutos para lograr una yema cremosa y perfecta (¡6 minutos es el punto exacto!).
Retirar de inmediato con espumadera y traspasar a un bol con agua muy fría y abundante hielo para detener la cocción por completo.
Dejar enfriar 5 minutos y pelar con cuidado bajo el chorro de agua fría.
En un recipiente hondo mezclar el cebollín, la chalota, el ajo picado, las semillas de sésamo, la salsa de soya, el vinagre, el agua y el azúcar, revolviendo hasta disolver.
Introducir con cuidado los huevos pelados en el recipiente, asegurando que queden completamente cubiertos por la marinada.
Tapar herméticamente y refrigerar durante 24 horas para que absorban todo el sabor, color y aroma.
Servir sobre un cuenco de arroz blanco caliente, partir el huevo al medio para apreciar la yema cremosa y bañar con un par de cucharadas de la marinada y sésamo.',
        NULL, 'receta_foodservice', 'video_don_saco_roto_2', 'Don Saco Roto', NULL, FALSE, FALSE,
        '2026-12-06 19:00:00', '2026-12-06 19:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (104, 'Torta Hojarasca Caravella & Merengue',
        'Capas finas y crocantes de hojarasca casera rellenas con abundantes capas de Caravella Avellana y merengue suizo.',
        'Pastelería', 12, 55, 'Intermedio',
        '12 discos de hojarasca tradicional chilena
350 g de Caravella Crema Avellana y Cacao
200 g de manjar artesanal
4 claras con 200 g de azúcar para merengue suizo',
        'Hornear los discos de hojarasca hasta que queden dorados y secos.
Intercalar capas generosas de Caravella Avellana y manjar artesanal.
Cubrir con merengue suizo flameado con soplete pastelero.',
        'caravella-cream', 'receta_pasteleria', NULL, 'Don Saco Roto', NULL, FALSE, FALSE,
        '2026-12-02 19:00:00', '2026-12-02 19:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (105, 'Praliné Espejo de Maracuyá & Ariba',
        'Bombones de corte geométrico con camisa fina y relleno fluido tropical.',
        'Chocolatería', 24, 53, 'Avanzado',
        '400 g de Ariba Blanco y Ariba Amargo 72% para encamisado
140 g de pulpa natural de maracuyá reducida
200 g de chocolate blanco Ariba para la ganache
35 g de manteca de cacao coloreada natural',
        'Pulir los moldes de policarbonato con algodón y aplicar un velo fino de manteca de cacao a 29°C.
Templar Ariba (curva 45°C → 27°C → 31°C), encamisar los moldes y escurrir el exceso para lograr casquillos delgados.
Emulsionar la reducción tibia de maracuyá con el chocolate blanco hasta obtener una ganache brillante y dosificar a 28°C.
Dejar cristalizar 2 horas, sellar la base con chocolate templado y desmoldar con golpe seco.',
        'ariba-choc', 'receta_cioccolato', NULL, 'Master Martini Oficial', NULL, TRUE, FALSE,
        '2026-12-01 16:00:00', '2026-12-01 16:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (106, 'Danish Roll con Margarina Maxime',
        'Espirales hojaldradas de fermentación lenta rellenas de crema pastelera y pasas al ron.',
        'Bollería', 12, 45, 'Intermedio',
        '500 g de harina panadera de fuerza
250 g de Margarina Maxime Hojaldre en placa
200 ml de leche fría, 60 g de azúcar y 12 g de levadura fresca
250 g de crema pastelera vainilla y 90 g de pasas rubias y negras',
        'Amasar el empaste base, enfriar a 4°C durante 40 minutos y encerrar la placa de Margarina Maxime a la misma plasticidad.
Realizar 3 pliegues simples respetando reposos en frío de 25 minutos entre cada vuelta.
Estirar a 3.5 mm, extender una capa fina de crema pastelera y distribuir las pasas hidratadas.
Enrollar, cortar discos de 2.5 cm, fermentar a 26°C y hornear a 190°C por 16-18 minutos hasta dorar.',
        'maxime-butter', 'receta_frozen', NULL, 'Master Martini Oficial', NULL, TRUE, FALSE,
        '2026-12-01 15:00:00', '2026-12-01 15:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (107, 'Croissant Bicolor Relleno de Caravella Avellana',
        'Laminado crujiente en 3 pliegues simples con corazón cremoso inyectado post-horneo.',
        'Bollería', 10, 55, 'Avanzado',
        '500 g de harina de fuerza + 25 g de cacao para la capa bicolor
250 g de Margarina Maxime Hojaldre
180 g de Caravella Avellana y Cacao para relleno',
        'Laminar la masa fría con Margarina Maxime en 3 vueltas simples y adherir la lámina fina de masa al cacao.
Cortar triángulos de 9x24 cm, enrollar, fermentar 2 h a 26°C y hornear a 190°C.
Entibiar e inyectar Caravella Avellana desde la base con boquilla fina.',
        'maxime-butter,caravella-cream', 'receta_frozen', NULL, 'Valentina Soto', NULL, FALSE, FALSE,
        '2026-12-02 18:00:00', '2026-12-02 18:00:00');

-- Rinde 1,5 litros: no es un número de porciones, queda sin porciones.
INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (108, 'Gelato Artesanal Pistacho & Mango OraSì',
        'Textura cremosa 100% vegetal equilibrada con bebida OraSì y fruta natural.',
        'Gelato', NULL, 35, 'Intermedio',
        '650 ml de OraSì Bebida Vegetal Almendra o Avena
180 g de pulpa de mango maduro / pasta pura de pistacho
140 g de sacarosa, 45 g de dextrosa y 5 g de neutro para gelato',
        'Mezclar en seco los azúcares con el estabilizante neutro para evitar grumos.
Integrar con OraSì en tibio (65°C), enfriar rápidamente a 4°C y madurar la mezcla por 4 horas.
Sumar la fruta o pasta pura con mixer de inmersión y mantecar hasta alcanzar el punto de espátula.
Abatir a -18°C durante 15 minutos antes de exhibir en vitrina.',
        'orasi-barista', 'receta_gelato', NULL, 'Master Martini Oficial', NULL, TRUE, FALSE,
        '2026-12-01 14:00:00', '2026-12-01 14:00:00');

INSERT INTO recetas (id, titulo, descripcion, categoria, porciones, tiempo_minutos, dificultad, ingredientes, pasos,
                     productos, imagen, video, autor_nombre, autor_id, oficial, receta_del_dia, fecha_creacion, fecha_actualizacion)
VALUES (109, 'Tartaleta Ganache Montada Caravella',
        'Masa sablée de cacao crujiente coronada con espiral de ganache aireada y avellanas.',
        'Pastelería', 8, 42, 'Fácil',
        '8 bases de masa sablée de cacao horneadas en blanco
240 g de Caravella Cacao & Avellana
260 ml de crema vegetal Decor Up fría
Discos Ariba 72% picados para textura interior',
        'Impermeabilizar el interior de las tartaletas frías con una pincelada fina de cobertura fundida.
Disponer un corazón crujiente de Ariba 72% picado en la base.
Batir Decor Up junto a Caravella hasta lograr picos sedosos y escudillar con boquilla rizada.
Terminar con avellanas caramelizadas y cacao amargo espolvoreado.',
        'caravella-cream,decor-up,ariba-choc', 'receta_foodservice', NULL, 'Master Martini Oficial', NULL, TRUE, FALSE,
        '2026-12-01 13:00:00', '2026-12-01 13:00:00');
