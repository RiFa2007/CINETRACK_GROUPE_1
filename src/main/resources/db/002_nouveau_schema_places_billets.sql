-- ============================================================================
-- Mise a jour du schema : nouvelles tables places / billets / tarifs,
-- telles que partagees par le chef de projet sur Teams.
--
-- A lancer une fois sur chaque base locale, APRES avoir deja applique
-- l'ancien schema (comme acheter_billet.sql le faisait avant).
-- ============================================================================

-- places et billets changent de structure en profondeur (places n'a plus de
-- cle "id" : sa cle devient idSalle+rangee+colonne) : on les recree.
DROP TABLE IF EXISTS billets CASCADE;
DROP TABLE IF EXISTS places CASCADE;

-- salles : contraintes de capacité séparées (remplace l'ancienne contrainte unique)
ALTER TABLE salles DROP CONSTRAINT IF EXISTS salles_capacite_check;

ALTER TABLE salles
ADD CONSTRAINT chk_capacite_min
CHECK(capacite >= 20);

ALTER TABLE salles
ADD CONSTRAINT chk_capacite_max
CHECK(capacite <= 70);

-- seances : ajout de la suppression logique
ALTER TABLE seances ADD COLUMN IF NOT EXISTS idDeleted BOOLEAN;

-- nb de rangee = Capacite
CREATE TABLE places (
  idSalle INT NOT NULL REFERENCES salles(id) ON DELETE CASCADE,
  rangee  VARCHAR(1) NOT NULL,
  colonne INT NOT NULL,
  PRIMARY KEY (idSalle, rangee, colonne),
  idDeleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS tarifs(
    id SERIAL PRIMARY KEY,
    montant FLOAT,
    nom VARCHAR(50)
);

CREATE TABLE billets (
  id SERIAL PRIMARY KEY,
  numero UUID DEFAULT uuidv7(),
  IdSeance INT NOT NULL,
  IdSalle  INT NOT NULL,
  rangee   VARCHAR(1) NOT NULL,
  colonne  INT NOT NULL,
  IdTarif  INT NOT NULL REFERENCES tarifs(id) ON DELETE RESTRICT,

  -- la séance est dans cette salle
  FOREIGN KEY (IdSeance) REFERENCES seances(id) ON DELETE CASCADE,
  -- la place existe dans cette même salle
  FOREIGN KEY (IdSalle, rangee, colonne) REFERENCES places(idSalle, rangee, colonne) ON DELETE CASCADE,

  -- une place ne peut être vendue qu'une fois par séance
  UNIQUE (IdSeance, rangee, colonne)
);

-- NB : la table "utilisateur(s)" et son enum ne sont pas touches ici :
-- le nouveau schema billets ne reference plus idUtilisateur du tout, donc
-- pas d'urgence. A clarifier separement avec le chef (voir remarque sur le
-- nom singulier/pluriel et l'orthographe de l'enum).
