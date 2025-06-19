-- insert initial test data
SELECT 1;

DELETE
FROM trip_participants
WHERE trip_id < 0
   OR user_id < 0;

UPDATE Trip SET note_id = NULL WHERE note_id < 0;
Update Location Set note_id = NULL where note_id < 0;

DELETE FROM Note WHERE id < 0;

DELETE
FROM Location
WHERE id < 0;
DELETE
FROM Trip
WHERE id < 0;
DELETE
FROM users
WHERE id < 0;

INSERT INTO users(id, name, email, PASSWORD_HASH)
VALUES (-1, 'test1', 'test1@test.test', 'secret'),
       (-2, 'test2', 'test2@test.test', 'secret'),
       (-3, 'test2', 'test3@test.test', 'secret');

INSERT INTO Trip(id, name, start_date, end_date, owner_id, token, token_expiration)
VALUES (-1, 'trip1', '2220-02-02', '2230-03-03', -1, '9f2edc38-0a58-4e67-86c1-21c29bd0804f', '2026-01-01 10:10:10');
INSERT INTO Trip(id, name, start_date, end_date, owner_id, token, token_expiration)
VALUES (-2, 'trip2', '2026-05-01', '2026-05-05', -1, '9f2edc38-0a58-4e67-86c1-21c29bd0804g', '2024-01-01 10:10:10');
INSERT INTO Trip(id, name, start_date, end_date, owner_id)
VALUES (-3, 'trip3', '2222-02-02', '2223-03-03', -1);
INSERT INTO Trip(id, name, start_date, end_date, owner_id)
VALUES (-4, 'trip4', '2110-02-02', '2400-03-03', -1);

INSERT INTO Note (id)
VALUES (-41L);
UPDATE Trip
SET note_id = -41L
WHERE id = -1;

INSERT INTO Note (id, content)
VALUES (-42L, 'This is a note for testing purposes');
UPDATE Trip
SET note_id = -42L
WHERE id = -2;


INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-1, 'test', 'test', 'test', 1, 1, '1', 'COUNTRY', null, -1, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-2, 'test', 'test', 'test', 1, 1, '1', 'CITY', -1, -1, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-3, 'test', 'test', 'test', 1, 1, '1', 'PLACE', -2, -1, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-4, null, null, 'orphan', 1, 1, '1', 'PLACE', null, -3, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-5, null, 'place_to_country', null, 1, 1, '1', 'COUNTRY', null, -2, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-6, null, 'place_to_country', 'place_to_country', 1, 1, '1', 'PLACE', -5, -2, '2222-02-02', '2223-03-03');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-7, 'merge', 'merge', 'merge1', 1, 1, '1', 'COUNTRY', null, -4, '2221-01-01', '2222-02-02');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-8, 'merge', 'merge', 'merge1', 1, 1, '1', 'CITY', -7, -4, '2221-01-01', '2222-02-02');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-9, 'merge', 'merge', 'merge1', 1, 1, '1', 'PLACE', -8, -4, '2221-01-01', '2222-02-02');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-10, 'merge', 'merge', 'merge2', 1, 1, '1', 'COUNTRY', null, -4, '2223-03-03', '2224-04-04');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-11, 'merge', 'merge', 'merge2', 1, 1, '1', 'CITY', -10, -4, '2223-03-03', '2224-04-04');
INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id, start_date,
                     end_date)
VALUES (-12, 'merge', 'merge', 'merge2', 1, 1, '1', 'PLACE', -11, -4, '2223-03-03', '2224-04-04');


INSERT INTO Note (id, content)
VALUES (-1L, 'This is a note for testing purposes');

UPDATE Location
SET note_id = -1L
WHERE id = -1;

INSERT INTO Note (id, content)
VALUES (-2L, 'This country note should be merged 1');
UPDATE Location
SET note_id = -2L
WHERE id = -7;

INSERT INTO Note (id, content)
VALUES (-3L, 'This country note should be merged 2');
UPDATE Location
SET note_id = -3L
WHERE id = -10;

INSERT INTO Note (id, content)
VALUES (-4L, 'This city note should be merged 1');
UPDATE Location
SET note_id = -4L
WHERE id = -8;

INSERT INTO Note (id, content)
VALUES (-5L, 'This city note should be merged 2');
UPDATE Location
SET note_id = -5L
WHERE id = -11;

INSERT INTO trip_participants(trip_id, user_id)
VALUES (-2, -2);

INSERT INTO transportation(id, trip_id, city_id, transportation_mode, encoded_polyline, distance_meters, duration_seconds, start_address, end_address, estimated_cost, fuel_price, gas_type, departure_time, arrival_time, avoid_tolls, avoid_highways, avoid_ferries)
VALUES (-1, -1, -2, 'DRIVE', 'testLine', 1234, 4321, 'Karlsplatz, Vienna', 'Wien Mitte, Vienna', 20002, 123, 'HYBRID', '2222-01-01', '2222-01-01', false, false, false);