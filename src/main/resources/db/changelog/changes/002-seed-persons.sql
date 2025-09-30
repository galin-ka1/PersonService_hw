-- liquibase formatted sql

-- changeset galin:1759264290147-1
INSERT INTO person (id, name, birthDate, city, street, building)
VALUES (1004, 'John', '1990-01-01', 'Berlin', 'Kantstr', 10),
       (1005, 'Johny', '1992-01-01', 'Berlin', 'Kantstr', 12),
       (1006, 'John', '1995-01-01', 'Berlin', 'Kantstr', 10);
