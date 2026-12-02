CREATE TABLE IF NOT EXISTS initialisation_buscampus (
    version INTEGER PRIMARY KEY
);

-- Préserver les lignes d'une installation déjà utilisée.
INSERT INTO initialisation_buscampus (version)
SELECT 1
WHERE EXISTS (SELECT 1 FROM ligne)
  AND NOT EXISTS (
      SELECT 1 FROM initialisation_buscampus WHERE version = 1
  );

-- Ajouter les deux lignes de démonstration sur une installation neuve.
INSERT INTO ligne (id, numero, trajet)
SELECT *
FROM (VALUES
    (1, 'Ligne 1', 'Cité universitaire → Campus'),
    (2, 'Ligne 2', 'Gare → Campus')
) AS exemples
WHERE NOT EXISTS (
    SELECT 1 FROM initialisation_buscampus WHERE version = 1
);

INSERT INTO arret (ligne_id, position, nom)
SELECT *
FROM (VALUES
    (1, 0, 'Cité universitaire'),
    (1, 1, 'Bibliothèque'),
    (1, 2, 'Campus'),
    (2, 0, 'Gare'),
    (2, 1, 'Centre-ville'),
    (2, 2, 'Campus')
) AS exemples
WHERE NOT EXISTS (
    SELECT 1 FROM initialisation_buscampus WHERE version = 1
);

INSERT INTO depart (ligne_id, position, heure)
SELECT *
FROM (VALUES
    (1, 0, '07:30'),
    (1, 1, '08:00'),
    (1, 2, '08:30'),
    (2, 0, '07:15'),
    (2, 1, '07:45'),
    (2, 2, '08:15')
) AS exemples
WHERE NOT EXISTS (
    SELECT 1 FROM initialisation_buscampus WHERE version = 1
);

MERGE INTO initialisation_buscampus (version)
KEY(version)
VALUES (1);