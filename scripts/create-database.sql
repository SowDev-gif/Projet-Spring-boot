-- À exécuter avec le compte d'administration PostgreSQL : psql -U postgres -f scripts/create-database.sql
-- Crée le rôle applicatif : ni superutilisateur, ni création de bases, ni création de rôles
CREATE ROLE tp_api LOGIN PASSWORD '<mot_de_passe_local_a_definir>' NOSUPERUSER NOCREATEDB NOCREATEROLE;
-- Crée la base du TP dont tp_api est propriétaire
CREATE DATABASE tp_rest OWNER tp_api;
-- Crée la base de test, séparée de la démonstration
CREATE DATABASE tp_rest_test OWNER tp_api;
-- Se connecte à la base du TP pour régler les droits sur le schéma
\c tp_rest
-- Donne à tp_api le droit d'utiliser et de créer des objets dans le schéma public
GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
-- Même réglage pour la base de test
\c tp_rest_test
-- Droits sur le schéma public de la base de test
GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
