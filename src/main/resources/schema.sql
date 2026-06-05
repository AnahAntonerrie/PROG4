-- ==========================================
-- SCHEMA - Bibliotheque Librairie
-- A executer dans librairie_db avant les INSERT
-- ==========================================

-- Table livre
CREATE TABLE IF NOT EXISTS livre (
    id                  BIGSERIAL PRIMARY KEY,
    titre               VARCHAR(255) NOT NULL,
    auteur              VARCHAR(255) NOT NULL,
    isbn                VARCHAR(50)  NOT NULL UNIQUE,
    genre               VARCHAR(100),
    date_publication    DATE,
    disponible          BOOLEAN NOT NULL DEFAULT TRUE,
    nombre_exemplaires  INTEGER DEFAULT 1
);

-- Table membre
CREATE TABLE IF NOT EXISTS membre (
    id                  BIGSERIAL PRIMARY KEY,
    nom                 VARCHAR(100) NOT NULL,
    prenom              VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL UNIQUE,
    telephone           VARCHAR(30),
    date_inscription    DATE NOT NULL DEFAULT CURRENT_DATE,
    actif               BOOLEAN NOT NULL DEFAULT TRUE
);

-- Table emprunt
CREATE TABLE IF NOT EXISTS emprunt (
    id                      BIGSERIAL PRIMARY KEY,
    livre_id                BIGINT NOT NULL REFERENCES livre(id),
    membre_id               BIGINT NOT NULL REFERENCES membre(id),
    date_emprunt            DATE NOT NULL DEFAULT CURRENT_DATE,
    date_retour_prevue      DATE NOT NULL,
    date_retour_effective   DATE,
    statut                  VARCHAR(20) NOT NULL DEFAULT 'EN_COURS'
                            CHECK (statut IN ('EN_COURS', 'RETOURNE', 'EN_RETARD'))
);

-- Index utiles
CREATE INDEX IF NOT EXISTS idx_emprunt_membre   ON emprunt(membre_id);
CREATE INDEX IF NOT EXISTS idx_emprunt_livre    ON emprunt(livre_id);
CREATE INDEX IF NOT EXISTS idx_emprunt_statut   ON emprunt(statut);
