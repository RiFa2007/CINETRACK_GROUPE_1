-- ============================================================================
-- Ajout demandé par le chef : nombre de clients admis sur le billet
-- (ex: un billet "famille" peut compter pour plusieurs personnes).
-- ============================================================================

ALTER TABLE billets ADD COLUMN IF NOT EXISTS nb_client_admis INT;
