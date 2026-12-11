-- ============================================================================
-- Procédure stockée : acheter_billet
--
-- Mise à jour pour le nouveau schéma (places sans id, clé idSalle+rangee+colonne ;
-- billets sans UUID en paramètre, numero auto-généré par DEFAULT uuidv7() ;
-- prix remplacé par une référence à la table tarifs).
--
-- Rôle : gère l'achat/la réservation d'un billet pour une séance :
--   1. vérifie qu'il reste des places disponibles sur la séance
--   2. vérifie que la place existe dans la bonne salle et n'est pas supprimée
--   3. vérifie que le tarif existe
--   4. vérifie que cette place n'est pas déjà vendue pour CETTE séance
--      (UNIQUE(IdSeance, rangee, colonne) sur billets le garantit aussi en garde-fou)
--   5. crée le billet (id et numero générés automatiquement par la base)
--   6. décrémente le nombre de places disponibles de la séance
--
-- ⚠️ Si un trigger côté base fait déjà cette décrémentation à l'insertion
-- d'un billet, retirer l'étape 6 ci-dessous pour ne pas compter deux fois.
-- À confirmer avec le chef (trigger non retrouvé dans le dépôt).
--
-- Concurrence : le "SELECT ... FOR UPDATE" sur la séance verrouille sa ligne,
-- donc deux achats simultanés sur la même séance s'enchaînent l'un après l'autre.
-- ============================================================================

CREATE OR REPLACE PROCEDURE acheter_billet(
    IN p_id_seance        INTEGER,
    IN p_id_salle         INTEGER,
    IN p_rangee           VARCHAR(1),
    IN p_colonne          INTEGER,
    IN p_id_tarif         INTEGER,
    IN p_nb_client_admis  INTEGER
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_places_dispo    INTEGER;
    v_id_salle_seance INTEGER;
    v_place_isdeleted BOOLEAN;
    v_deja_reservee   INTEGER;
BEGIN
    -- 1) Séance : on verrouille la ligne et on vérifie qu'il reste des places
    SELECT placesdispo, idsalle
      INTO v_places_dispo, v_id_salle_seance
      FROM seances
     WHERE id = p_id_seance
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'SEANCE_INTROUVABLE: seance id=% introuvable', p_id_seance;
    END IF;

    IF v_places_dispo <= 0 THEN
        RAISE EXCEPTION 'PLACES_INSUFFISANTES: plus aucune place disponible pour la seance id=%', p_id_seance;
    END IF;

    IF p_id_salle <> v_id_salle_seance THEN
        RAISE EXCEPTION 'PLACE_INTROUVABLE: la salle id=% ne correspond pas a la salle de la seance id=%',
            p_id_salle, p_id_seance;
    END IF;

    -- 2) La place existe dans cette salle et n'est pas supprimée
    SELECT COALESCE(isDeleted, FALSE)
      INTO v_place_isdeleted
      FROM places
     WHERE idsalle = p_id_salle AND rangee = p_rangee AND colonne = p_colonne;

    IF NOT FOUND OR v_place_isdeleted THEN
        RAISE EXCEPTION 'PLACE_INTROUVABLE: place introuvable (salle=%, rangee=%, colonne=%)',
            p_id_salle, p_rangee, p_colonne;
    END IF;

    -- 3) Le tarif existe
    IF NOT EXISTS (SELECT 1 FROM tarifs WHERE id = p_id_tarif) THEN
        RAISE EXCEPTION 'TARIF_INTROUVABLE: tarif id=% introuvable', p_id_tarif;
    END IF;

    -- 4) Cette place n'est pas déjà vendue pour cette séance précise
    SELECT count(*) INTO v_deja_reservee
      FROM billets
     WHERE idseance = p_id_seance
       AND rangee   = p_rangee
       AND colonne  = p_colonne;

    IF v_deja_reservee > 0 THEN
        RAISE EXCEPTION 'PLACE_DEJA_RESERVEE: la place (rangee=%, colonne=%) est deja reservee pour la seance id=%',
            p_rangee, p_colonne, p_id_seance;
    END IF;

    -- 5) Création du billet (id et numero generes automatiquement)
    INSERT INTO billets (idseance, idsalle, rangee, colonne, idtarif, nb_client_admis)
    VALUES (p_id_seance, p_id_salle, p_rangee, p_colonne, p_id_tarif, p_nb_client_admis);

    -- 6) Décrémente les places disponibles de la séance
    UPDATE seances
       SET placesdispo = placesdispo - 1
     WHERE id = p_id_seance;
END;
$$;
