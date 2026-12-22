CREATE TABLE permissions
(
    id   SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- role is your existing enum type
CREATE TABLE role_permissions
(
    role          user_role NOT NULL,
    permission_id INT       NOT NULL REFERENCES permissions (id) ON DELETE CASCADE,
    PRIMARY KEY (role, permission_id)
);

INSERT INTO permissions (name)
VALUES ('CONSULTER_FILM'),
       ('AJOUTER_FILM'),
       ('MODIFIER_FILM'),
       ('SUPPRIMER_FILM'),
       ('CONSULTER_SALLE'),
       ('AJOUTER_SALLE'),
       ('MODIFIER_SALLE'),
       ('SUPPRIMER_SALLE'),
       ('CONSULTER_SEANCE'),
       ('AJOUTER_SEANCE'),
       ('MODIFIER_SEANCE'),
       ('SUPPRIMER_SEANCE'),
       ('CONSULTER_PLACE'),
       ('AJOUTER_PLACE'),
       ('MODIFIER_PLACE'),
       ('SUPPRIMER_PLACE'),
       ('CONSULTER_BILLET'),
       ('AJOUTER_BILLET'),
       ('CONSULTER_TARIF'),
       ('AJOUTER_TARIF'),
       ('MODIFIER_TARIF'),
       ('SUPPRIMER_TARIF'),
       ('CONSULTER_UTILISATEUR'),
       ('AJOUTER_UTILISATEUR'),
       ('MODIFIER_UTILISATEUR'),
       ('SUPPRIMER_UTILISATEUR');

-- admin gets everything
INSERT INTO role_permissions (role, permission_id)
SELECT 'ADMIN', id
FROM permissions;

-- responsable: manage films, salles, seances, places, categories and tarifs, and see users
INSERT INTO role_permissions (role, permission_id)
SELECT 'RESPONSABLE', id
FROM permissions
WHERE name IN ('CONSULTER_FILM', 'CONSULTER_SALLE', 'CONSULTER_SEANCE',
               'CONSULTER_PLACE', 'CONSULTER_TARIF',
               'CONSULTER_BILLET', 'CONSULTER_UTILISATEUR');

-- caissier: sells tickets, and only looks at the rest
INSERT INTO role_permissions (role, permission_id)
SELECT 'CAISSIER', id
FROM permissions
WHERE name IN ('CONSULTER_FILM', 'CONSULTER_SALLE', 'CONSULTER_SEANCE',
               'CONSULTER_PLACE', 'CONSULTER_TARIF',
               'CONSULTER_BILLET', 'AJOUTER_BILLET', 'AJOUTER_SEANCE', );


