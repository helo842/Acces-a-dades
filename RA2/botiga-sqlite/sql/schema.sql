-- Script de creació de la base de dades de la botiga online (SQLite).
-- La BD és el fitxer botiga.db: no cal CREATE DATABASE ni USE.
-- L'aplicació l'executa sola el primer cop (quan encara no existeix la taula Clients).
-- Es pot tornar a executar: esborra les taules i les crea de nou.
--
-- Diferències amb MySQL:
--   INT AUTO_INCREMENT PRIMARY KEY  ->  INTEGER PRIMARY KEY AUTOINCREMENT
--   ENUM('%','€')                   ->  TEXT amb CHECK (tipus IN ('%','€'))
--   ENGINE = InnoDB                 ->  no existeix

-- Esborrem en ordre invers per respectar les claus foranes.
DROP TABLE IF EXISTS Descomptes;
DROP TABLE IF EXISTS LiniesComanda;
DROP TABLE IF EXISTS Comandes;
DROP TABLE IF EXISTS Productes;
DROP TABLE IF EXISTS Clients;

-- Taula de clients
CREATE TABLE Clients (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom VARCHAR(100) NOT NULL,
    correu VARCHAR(100) UNIQUE NOT NULL
);

-- Taula de productes
CREATE TABLE Productes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom VARCHAR(100) NOT NULL,
    preu DECIMAL(10,2) NOT NULL,
    estoc INT NOT NULL CHECK (estoc >= 0)
);

-- Taula de comandes
CREATE TABLE Comandes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id INT NOT NULL,
    data TIMESTAMP DEFAULT (datetime('now', 'localtime')),
    total DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES Clients(id)
);

-- Taula de línies de comanda
CREATE TABLE LiniesComanda (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    comanda_id INT NOT NULL,
    producte_id INT NOT NULL,
    quantitat INT NOT NULL,
    preuUnitari DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES Comandes(id),
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Taula de descomptes (per producte)
CREATE TABLE Descomptes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    producte_id INT NOT NULL,
    tipus TEXT NOT NULL CHECK (tipus IN ('%', '€')),
    valor DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
);

-- Dades de prova
INSERT INTO Clients (nom, correu) VALUES
('Anna', 'anna@example.com'),
('Pere', 'pere@example.com');

INSERT INTO Productes (nom, preu, estoc) VALUES
('Ratolí', 19.99, 20),
('Teclat', 29.99, 15),
('Pantalla', 120.00, 10);

INSERT INTO Descomptes (producte_id, tipus, valor) VALUES
(1, '%', 10),   -- 10% de descompte en Ratolí
(3, '€', 20);   -- 20€ de descompte en Pantalla
