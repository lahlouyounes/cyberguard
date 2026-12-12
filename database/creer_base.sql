-- Exécuter en tant qu'administrateur MySQL, une seule fois
CREATE DATABASE IF NOT EXISTS cyberguard CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'cyberguard'@'localhost' IDENTIFIED BY 'cyberguard';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, REFERENCES ON cyberguard.* TO 'cyberguard'@'localhost';
