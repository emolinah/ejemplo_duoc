-- ========================================================
-- RifasDUOC - Datos de ejemplo para demo
-- Flyway migration V2
-- ========================================================

INSERT INTO rifas (nombre, descripcion, precio_ticket, total_tickets, tickets_vendidos, estado, tipo, imagen_url)
VALUES
  ('Gran Rifa DUOC 2024',
   '¡El premio más esperado del año! Un MacBook Pro M3 para el ganador.',
   2500, 200, 47, 'ACTIVA', 'PREMIUM',
   'https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400'),

  ('Rifa Express PlayStation 5',
   'Sólo 20 tickets disponibles. ¡Sorteo inmediato al completarse!',
   5000, 20, 12, 'ACTIVA', 'EXPRESS',
   'https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=400'),

  ('Rifa Solidaria Viaje Cancún',
   'Gana un paquete de viaje para 2 personas a Cancún todo incluido.',
   3000, 100, 100, 'SORTEADA', 'PREMIUM',
   'https://images.unsplash.com/photo-1552074284-5e88ef1aef18?w=400');

-- Premios para Gran Rifa DUOC 2024
INSERT INTO premios (nombre, descripcion, valor, orden, rifa_id)
SELECT '1° Premio - MacBook Pro M3', 'MacBook Pro 14" chip M3, 16GB RAM, 512GB SSD', 2500000, 1, id
FROM rifas WHERE nombre = 'Gran Rifa DUOC 2024';

INSERT INTO premios (nombre, descripcion, valor, orden, rifa_id)
SELECT '2° Premio - iPad Air', 'iPad Air M1 con Apple Pencil incluido', 800000, 2, id
FROM rifas WHERE nombre = 'Gran Rifa DUOC 2024';

INSERT INTO premios (nombre, descripcion, valor, orden, rifa_id)
SELECT '3° Premio - AirPods Pro', 'AirPods Pro 2da generación', 250000, 3, id
FROM rifas WHERE nombre = 'Gran Rifa DUOC 2024';

-- Premio para Rifa Express PlayStation 5
INSERT INTO premios (nombre, descripcion, valor, orden, rifa_id)
SELECT '1° Premio - PlayStation 5', 'PlayStation 5 Slim con 2 controles y 3 juegos', 700000, 1, id
FROM rifas WHERE nombre = 'Rifa Express PlayStation 5';

-- Premio para Rifa Solidaria (ya sorteada)
INSERT INTO premios (nombre, descripcion, valor, orden, rifa_id)
SELECT '1° Premio - Viaje a Cancún', 'Paquete 7 noches para 2 personas, vuelo + hotel todo incluido', 3500000, 1, id
FROM rifas WHERE nombre = 'Rifa Solidaria Viaje Cancún';
