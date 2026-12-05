-- ============================================================================
-- Trigger : remplir automatiquement les places d'une salle à sa création.
-- Idée du chef, corrigée ici : deux bugs dans sa version d'origine.
--
--   1. "nb_rangee" utilisé dans la boucle alors que la variable déclarée
--      s'appelle "nb_rangees" -> plantait à chaque création de salle.
--   2. "nb_colonnes := capacite / nb_rangees" fait une division entière qui
--      tronque : une salle de capacité 35 ne recevait que 33 places.
--
-- Choix simple pour corriger le 2e point : 10 places par rangée complète,
-- et une dernière rangée partielle pour le reste. On obtient toujours
-- exactement "capacite" places, jamais plus, jamais moins.
-- ============================================================================

CREATE OR REPLACE FUNCTION remplir_salle()
RETURNS TRIGGER
LANGUAGE PLPGSQL
AS $$
DECLARE
    nb_rangees_completes INT;
    reste                INT;
    lettre               VARCHAR(1);
BEGIN
    nb_rangees_completes := FLOOR(NEW.capacite / 10);
    reste := NEW.capacite % 10;

    -- Rangées complètes de 10 places
    FOR i IN 0 .. (nb_rangees_completes - 1) LOOP
        lettre := CHR(ASCII('A') + i);
        FOR j IN 1 .. 10 LOOP
            INSERT INTO places(idSalle, rangee, colonne)
            VALUES (NEW.id, lettre, j);
        END LOOP;
    END LOOP;

    -- Dernière rangée, incomplète, pour le reste de la capacité
    IF reste > 0 THEN
        lettre := CHR(ASCII('A') + nb_rangees_completes);
        FOR j IN 1 .. reste LOOP
            INSERT INTO places(idSalle, rangee, colonne)
            VALUES (NEW.id, lettre, j);
        END LOOP;
    END IF;

    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_places_remplie
AFTER INSERT ON salles
FOR EACH ROW
EXECUTE FUNCTION remplir_salle();
