-- ============================================================================
-- Procédure stockée : acheter_billet
--
-- Rôle : gère l'achat/la réservation d'un billet pour une séance, en une
-- seule opération atomique côté base de données :
--   1. vérifie qu'il reste des places disponibles sur la séance
--   2. vérifie que la place existe et appartient bien à la salle de la séance
--   3. vérifie que cette place n'est pas déjà vendue pour CETTE séance
--      (une même place physique reste libre pour une autre séance)
--   4. crée le billet
--   5. décrémente le nombre de places disponibles de la séance
--
-- Concurrence : le "SELECT ... FOR UPDATE" sur la séance verrouille sa ligne.
-- Si deux clients achètent en même temps sur la même séance, le deuxième
-- attend que le premier ait terminé : impossible de vendre deux fois la
-- dernière place.
-- ============================================================================

CREATE OR REPLACE PROCEDURE acheter_billet(
    IN p_id_billet      UUID,
    IN p_id_seance      INTEGER,
    IN p_id_place       INTEGER,
    IN p_id_utilisateur INTEGER,
    IN p_prix           NUMERIC
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_places_dispo    INTEGER;
    v_id_salle_seance INTEGER;
    v_id_salle_place  INTEGER;
    v_isdeleted       BOOLEAN;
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

    -- 2) Place : elle doit exister, ne pas être supprimée, et appartenir à la salle de la séance
    SELECT idsalle, COALESCE(isdeleted, FALSE)
      INTO v_id_salle_place, v_isdeleted
      FROM places
     WHERE id = p_id_place;

    IF NOT FOUND OR v_isdeleted THEN
        RAISE EXCEPTION 'PLACE_INTROUVABLE: place id=% introuvable', p_id_place;
    END IF;

    IF v_id_salle_place <> v_id_salle_seance THEN
        RAISE EXCEPTION 'PLACE_INTROUVABLE: la place id=% n''appartient pas a la salle de la seance id=%',
            p_id_place, p_id_seance;
    END IF;

    -- 3) Cette place n'est pas déjà vendue pour cette séance précise
    SELECT count(*) INTO v_deja_reservee
      FROM billets
     WHERE idseance = p_id_seance
       AND idplace  = p_id_place;

    IF v_deja_reservee > 0 THEN
        RAISE EXCEPTION 'PLACE_DEJA_RESERVEE: la place id=% est deja reservee pour la seance id=%',
            p_id_place, p_id_seance;
    END IF;

    -- 4) Création du billet
    INSERT INTO billets (id, idseance, idplace, idutilisateur, prix)
    VALUES (p_id_billet, p_id_seance, p_id_place, p_id_utilisateur, p_prix);

    -- 5) Décrémente les places disponibles de la séance
    UPDATE seances
       SET placesdispo = placesdispo - 1
     WHERE id = p_id_seance;
END;
$$;

-- Garde-fou côté base de données : une place ne peut jamais être vendue deux
-- fois pour la même séance, même en cas de bug applicatif qui contournerait
-- la procédure.
ALTER TABLE billets
    ADD CONSTRAINT billets_seance_place_unique UNIQUE (idseance, idplace);
