USE cyberguard;
CREATE TABLE IF NOT EXISTS utilisateur (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nom          VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    role         VARCHAR(30)  NOT NULL,
    CHECK (role IN ('ADMIN','TECHNICIEN','USER'))
);

CREATE TABLE IF NOT EXISTS incident (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    titre          VARCHAR(150) NOT NULL,
    description    TEXT         NOT NULL,
    priorite       VARCHAR(20)  NOT NULL,
    statut         VARCHAR(20)  NOT NULL DEFAULT 'Ouvert',
    date_creation  DATE         NOT NULL,
    utilisateur_id INT          NOT NULL,
    technicien_id  INT          NULL,
    solution       TEXT         NULL,
    CHECK (priorite IN ('Faible','Moyenne','Élevée')),
    CHECK (statut IN ('Ouvert','En cours','Résolu')),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id),
    FOREIGN KEY (technicien_id)  REFERENCES utilisateur(id)
);
