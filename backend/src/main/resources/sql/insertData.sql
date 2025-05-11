-- insert initial test data
SELECT 1;

DELETE FROM Trips
WHERE id < 0;
DELETE FROM users
WHERE id < 0;

INSERT INTO users(id, name, email, password)
VALUES (-1, 'test1', 'test1@test.test', 'secret');

INSERT INTO Trips(id, name, start_date, end_date, owner_id)
VALUES (-1, 'trip1', '2026-01-01', '2026-01-07', -1);
