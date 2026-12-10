-- À exécuter une fois sur la VM BDD : sudo -u postgres psql -f init.sql
CREATE USER echoprint WITH PASSWORD 'changeme';
CREATE DATABASE echoprint OWNER echoprint;
\c echoprint

CREATE TABLE machine (
    id          SERIAL PRIMARY KEY,
    nom         TEXT    NOT NULL,
    type        TEXT    NOT NULL,
    site        TEXT    NOT NULL,
    puissance_w INTEGER NOT NULL,
    critique    BOOLEAN NOT NULL DEFAULT false
);

INSERT INTO machine (nom, type, site, puissance_w, critique) VALUES
  ('PC-DEV-01',     'Poste fixe', 'Créteil - 3e étage', 150, false),
  ('PC-DEV-02',     'Poste fixe', 'Créteil - 3e étage', 150, false),
  ('LAPTOP-RH-01',  'Portable',   'Créteil - 1er étage', 65, false),
  ('ECRAN-24-01',   'Écran',      'Créteil - 3e étage',  20, false),
  ('SRV-PROD-01',   'Serveur',    'Créteil - Salle serveur', 450, true),
  ('IMPR-01',       'Imprimante', 'Créteil - 2e étage',  30, false);

ALTER TABLE machine OWNER TO echoprint;
