-- Datos de demostración: solo los carga el docker compose. Personas, comercios y teléfonos ficticios.
-- Todas las cuentas usan la contraseña demo1234.
create extension if not exists pgcrypto;

insert into rubro (id, descripcion) values
    (1, 'Alumbrado público'),
    (2, 'Calles y veredas'),
    (3, 'Espacios verdes'),
    (4, 'Limpieza'),
    (5, 'Agua y desagües');

insert into desperfecto (id, descripcion, rubro_id) values
    (1, 'Farola apagada', 1),
    (2, 'Farola rota o caída', 1),
    (3, 'Bache en la calzada', 2),
    (4, 'Vereda rota', 2),
    (5, 'Árbol caído o peligroso', 3),
    (6, 'Juegos de la plaza rotos', 3),
    (7, 'Contenedor desbordado', 4),
    (8, 'Basura en la vía pública', 4),
    (9, 'Pérdida de agua', 5),
    (10, 'Alcantarilla tapada', 5);

insert into sitio (id, latitud, longitud, descripcion) values
    (1, 39.5714, 2.6505, 'Plaza Mayor'),
    (2, 39.5675, 2.6483, 'Catedral de Mallorca'),
    (3, 39.5664, 2.6490, 'Parque de la Mar'),
    (4, 39.5757, 2.6544, 'Plaza de España'),
    (5, 39.5701, 2.6463, 'Paseo del Borne'),
    (6, 39.5739, 2.6524, 'Mercado del Olivar'),
    (7, 39.5637, 2.6195, 'Castillo de Bellver'),
    (8, 39.5719, 2.6378, 'Mercado de Santa Catalina');

-- El padrón. Solo la primera persona tiene cuenta; el resto puede registrarse.
insert into vecino (documento, nombre, apellido, email, password_hash) values
    ('DNI30111222', 'Lucía', 'Ferrer', 'lucia.ferrer@example.com', crypt('demo1234', gen_salt('bf', 10)));

insert into vecino (documento, nombre, apellido) values
    ('DNI31222333', 'Mateo', 'Ruiz'),
    ('DNI32333444', 'Sofía', 'Molina'),
    ('DNI33444555', 'Tomás', 'Ibáñez'),
    ('DNI34555666', 'Valentina', 'Sosa'),
    ('DNI35666777', 'Joaquín', 'Peralta'),
    ('DNI36777888', 'Camila', 'Ortiz'),
    ('DNI37888999', 'Benjamín', 'Vidal'),
    ('DNI38999000', 'Martina', 'Campos'),
    ('DNI39000111', 'Santiago', 'Rivas'),
    ('DNI40111222', 'Julieta', 'Pons'),
    ('DNI41222333', 'Nicolás', 'Bauzá'),
    ('DNI42333444', 'Abril', 'Moll'),
    ('PASAAA123456', 'Emma', 'Rossi'),
    ('PASBBC654321', 'Oliver', 'Smith');

insert into empleado (legajo, nombre, apellido, documento, password_hash, rubro_id) values
    (1001, 'Marta', 'Colom', 'DNI25111222', crypt('demo1234', gen_salt('bf', 10)), 1),
    (1002, 'Pau', 'Serra', 'DNI26222333', crypt('demo1234', gen_salt('bf', 10)), 2);

insert into reclamo (id, descripcion, estado, documento, creado_por_vecino, sitio_id, desperfecto_id) values
    (1, 'La farola de la esquina no enciende', 'Resuelto', 'DNI30111222', true, 1, 1),
    (2, 'Bache profundo frente a la catedral', 'En curso', 'DNI31222333', true, 2, 3),
    (3, 'Contenedor desbordado hace tres días', 'Resuelto', 'DNI32333444', true, 6, 7),
    (4, 'Pérdida de agua en la fuente', 'En revisión', 'DNI30111222', true, 3, 9),
    (5, 'Rama grande a punto de caer', 'En curso', 'DNI33444555', true, 7, 5),
    (6, 'Vereda levantada por las raíces', 'Nuevo', 'DNI34555666', true, 5, 4),
    (7, 'Columna de luz inclinada', 'En revisión', 'DNI35666777', true, 4, 2),
    (8, 'Hamaca rota en la plaza', 'Nuevo', 'DNI30111222', true, 1, 6),
    (9, 'Bolsas de basura acumuladas', 'Resuelto', 'DNI36777888', true, 8, 8),
    (10, 'Alcantarilla tapada, se inunda la esquina', 'En curso', 'DNI37888999', true, 4, 10),
    (11, 'Tres farolas apagadas en el paseo', 'Nuevo', 'DNI38999000', true, 5, 1),
    (12, 'Bache junto a la parada de autobús', 'Nuevo', 'DNI30111222', true, 4, 3),
    (13, 'Árbol caído sobre el sendero', 'Resuelto', 'DNI39000111', true, 3, 5),
    (14, 'Baldosas sueltas en el mercado', 'En revisión', 'DNI40111222', true, 6, 4),
    (15, 'Luz que parpadea toda la noche', 'En curso', 'DNI41222333', true, 8, 1),
    (16, 'Contenedor de vidrio lleno', 'Nuevo', 'DNI42333444', true, 2, 7),
    (17, 'Caño roto, sale agua a la calle', 'Nuevo', 'DNI30111222', true, 8, 9),
    (18, 'Farola con el vidrio roto', 'Nuevo', 'DNI31222333', true, 2, 2),
    (19, 'Calzada hundida', 'En curso', 'DNI32333444', true, 5, 3),
    (20, 'Tobogán con un tornillo salido', 'Resuelto', 'DNI33444555', true, 3, 6),
    (21, 'Escombros abandonados', 'En revisión', 'DNI34555666', true, 7, 8),
    (22, 'Desagüe obstruido por hojas', 'Nuevo', 'DNI35666777', true, 1, 10),
    (23, 'Sin luz en el acceso al castillo', 'En revisión', 'DNI30111222', true, 7, 1),
    (24, 'Cordón de la vereda partido', 'Nuevo', 'DNI36777888', true, 6, 4),
    (25, 'Plaza sin iluminación', 'Nuevo', 'DNI37888999', true, 4, 1);
alter table reclamo alter column id restart with 26;

insert into movimiento_reclamo (reclamo_id, responsable, causa, fecha)
select id, 'Vecino', 'Reclamo creado', date_trunc('second', localtimestamp) - (40 - id) * interval '1 day'
from reclamo;

insert into movimiento_reclamo (reclamo_id, responsable, causa, fecha)
select id, 'Inspector', 'Asignado al sector', date_trunc('second', localtimestamp) - (39 - id) * interval '1 day'
from reclamo where estado <> 'Nuevo';

insert into movimiento_reclamo (reclamo_id, responsable, causa, fecha)
select id, 'Inspector', case estado when 'Resuelto' then 'Trabajo terminado' else 'Cuadrilla en el lugar' end,
       date_trunc('second', localtimestamp) - (38 - id) * interval '1 day'
from reclamo where estado in ('En curso', 'Resuelto');

insert into denuncia (id, documento, descripcion, estado, denunciado_nombre, denunciado_apellido, denunciado_direccion)
values
    (1, 'DNI30111222', 'Música muy fuerte hasta la madrugada', 'En revisión', 'Mateo', 'Ruiz', 'Calle San Miguel 12'),
    (2, 'DNI30111222', 'Ocupa la vereda con mercadería', 'Nuevo', 'Bazar El Faro', null, 'Calle Sindicato 40'),
    (3, 'DNI30111222', 'Saca la basura fuera de horario', 'Nuevo', 'Camila', 'Ortiz', 'Avenida Jaime III 8');
alter table denuncia alter column id restart with 4;

insert into movimiento_denuncia (denuncia_id, responsable, causa, fecha)
select id, 'Vecino', 'Denuncia creada', date_trunc('second', localtimestamp) - (10 - id) * interval '1 day'
from denuncia;

insert into comercio (id, documento, nombre, direccion, descripcion, telefono, apertura, cierre, latitud, longitud)
values
    (1, 'DNI30111222', 'Panadería La Espiga', 'Calle San Miguel 25', 'Pan de masa madre y ensaimadas', 971000001, '07:00', '14:00', 39.5729, 2.6509),
    (2, 'DNI30111222', 'Librería Punto y Aparte', 'Paseo del Borne 3', 'Libros nuevos y usados', 971000002, '10:00', '20:00', 39.5698, 2.6465),
    (3, 'DNI31222333', 'Ferretería El Tornillo', 'Calle Aragón 80', 'Herramientas y copias de llaves', 971000003, '09:00', '19:00', 39.5790, 2.6600),
    (4, 'DNI32333444', 'Café del Puerto', 'Paseo Marítimo 15', 'Desayunos y meriendas', 971000004, '08:00', '22:00', 39.5650, 2.6350),
    (5, 'DNI33444555', 'Verdulería Huerta Sana', 'Mercado del Olivar, puesto 14', 'Frutas y verduras de la isla', 971000005, '08:00', '14:30', 39.5739, 2.6524),
    (6, 'DNI34555666', 'Bicicletas Tramuntana', 'Calle Industria 22', 'Venta, alquiler y arreglo', 971000006, '09:30', '19:30', 39.5735, 2.6340),
    (7, 'DNI35666777', 'Heladería La Lonja', 'Plaza de la Lonja 2', 'Helados artesanales', 971000007, '11:00', '23:00', 39.5688, 2.6448),
    (8, 'DNI36777888', 'Floristería Azahar', 'Rambla 17', 'Ramos y plantas', 971000008, '09:00', '20:00', 39.5737, 2.6488),
    (9, 'DNI30111222', 'Taller Mecánico Son Armadams', 'Calle Joan Miró 45', 'Mecánica general', 971000009, '08:30', '18:00', 39.5660, 2.6260),
    (10, 'DNI37888999', 'Farmacia Santa Eulalia', 'Plaza de Santa Eulalia 5', 'Atención y turnos', 971000010, '09:00', '21:00', 39.5702, 2.6513),
    (11, 'DNI38999000', 'Zapatería Paso Firme', 'Calle Jaime III 19', 'Calzado y arreglos', 971000011, '10:00', '20:30', 39.5718, 2.6445),
    (12, 'DNI30111222', 'Vivero Es Jardí', 'Camino de Jesús 30', 'Plantas y asesoramiento', 971000012, '09:00', '18:30', 39.5850, 2.6440);
alter table comercio alter column id restart with 13;

insert into profesional (documento, nombre, rubro_id, descripcion, direccion, telefono, email, latitud, longitud, inicio_jornada, fin_jornada)
values
    ('DNI31222333', 'Mateo Ruiz', 1, 'Electricista matriculado', 'Calle Olmos 4', 971000101, 'mateo.ruiz@example.com', 39.5736, 2.6490, '08:00', '17:00'),
    ('DNI32333444', 'Sofía Molina', 5, 'Plomería y destapaciones', 'Calle Blanquerna 9', 971000102, 'sofia.molina@example.com', 39.5786, 2.6500, '09:00', '18:00'),
    ('DNI33444555', 'Tomás Ibáñez', 3, 'Poda y jardinería', 'Calle Manacor 60', 971000103, 'tomas.ibanez@example.com', 39.5700, 2.6600, '07:30', '15:30'),
    ('DNI34555666', 'Valentina Sosa', 4, 'Limpieza de obra', 'Calle Arxiduc 33', 971000104, 'valentina.sosa@example.com', 39.5800, 2.6540, '08:00', '16:00'),
    ('DNI35666777', 'Joaquín Peralta', 2, 'Albañilería y veredas', 'Calle General Riera 70', 971000105, 'joaquin.peralta@example.com', 39.5845, 2.6405, '08:00', '18:00'),
    ('DNI36777888', 'Camila Ortiz', 1, 'Instalaciones de iluminación', 'Calle Balmes 21', 971000106, 'camila.ortiz@example.com', 39.5780, 2.6470, '10:00', '19:00'),
    ('DNI37888999', 'Benjamín Vidal', 5, 'Calefones y cañerías', 'Calle Uetam 2', 971000107, 'benjamin.vidal@example.com', 39.5683, 2.6540, '09:00', '17:30'),
    ('DNI38999000', 'Martina Campos', 3, 'Diseño de jardines', 'Calle Andrea Doria 12', 971000108, 'martina.campos@example.com', 39.5665, 2.6280, '09:00', '14:00'),
    ('DNI39000111', 'Santiago Rivas', 2, 'Pintura y revoques', 'Calle Reyes Católicos 41', 971000109, 'santiago.rivas@example.com', 39.5690, 2.6680, '08:30', '17:00'),
    ('DNI40111222', 'Julieta Pons', 4, 'Limpieza de hogares', 'Calle Caro 7', 971000110, 'julieta.pons@example.com', 39.5715, 2.6370, '07:00', '15:00'),
    ('DNI41222333', 'Nicolás Bauzá', 1, 'Electricidad domiciliaria', 'Calle Velázquez 5', 971000111, 'nicolas.bauza@example.com', 39.5745, 2.6498, '08:00', '20:00'),
    ('DNI30111222', 'Lucía Ferrer', 3, 'Cuidado de plantas', 'Calle Sant Feliu 14', 971000112, 'lucia.ferrer@example.com', 39.5699, 2.6480, '10:00', '13:30');

insert into publicacion (comercio_id, titulo, descripcion, fecha)
select comercio_id, titulo, descripcion, date_trunc('second', localtimestamp) - (13 - orden) * interval '1 day'
from (values
    (1, 1, 'Ensaimadas recién hechas', 'Todos los días desde las siete'),
    (2, 2, 'Feria del libro usado', 'Este sábado, tres por dos'),
    (3, 3, 'Copias de llaves', 'En cinco minutos'),
    (4, 4, 'Merienda completa', 'Café con tarta a precio reducido'),
    (5, 5, 'Naranjas de Sóller', 'Llegaron esta semana'),
    (6, 6, 'Revisión de bicicletas', 'Turnos para antes del verano'),
    (7, 7, 'Sabor de temporada', 'Helado de almendra'),
    (8, 8, 'Ramos por encargo', 'Entregas en el centro'),
    (9, 9, 'Cambio de aceite', 'Con turno previo'),
    (10, 10, 'Horario de guardia', 'Este domingo abrimos'),
    (11, 11, 'Liquidación de invierno', 'Hasta agotar existencias'),
    (12, 12, 'Plantines de estación', 'Ya disponibles en el vivero')
) as datos (orden, comercio_id, titulo, descripcion);

alter table rubro alter column id restart with 6;
alter table desperfecto alter column id restart with 11;
alter table sitio alter column id restart with 9;
