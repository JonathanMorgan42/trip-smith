-- insert initial test data
SELECT 1;

DELETE
FROM Trip
WHERE id < 0;
DELETE
FROM users
WHERE id < 0;
DELETE
FROM Location
WHERE id < 0;

INSERT INTO users(id, name, email, PASSWORD_HASH)
VALUES (-1, 'test1', 'test1@test.test', 'secret'),
       (-2, 'test2', 'test2@test.test', 'secret');

INSERT INTO Trip(id, name, start_date, end_date, owner_id)
VALUES (-1, 'trip1', '2026-01-01', '2026-01-07', -1);

INSERT INTO Location(id, city, country, address, latitude, longitude, postal_code, type, parent_id, trip_id)
VALUES (-1, 'place1', 'test', 'test', 1, 1, '1', 'PLACE', null, -1);
