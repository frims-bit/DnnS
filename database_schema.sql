-- =============================================
-- RESTAURANT MANAGEMENT - DATABASE SCHEMA v3
-- Adanna's Place
-- Mise à jour : ajout du GestionnaireStockPanel
-- =============================================

CREATE DATABASE IF NOT EXISTS Monrestaurant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE Monrestaurant_db;

-- =============================================
-- TABLES
-- =============================================

-- Table: roles
CREATE TABLE IF NOT EXISTS roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Table: permissions
CREATE TABLE IF NOT EXISTS permissions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Table: roles_permissions
CREATE TABLE IF NOT EXISTS roles_permissions (
    role_id INT NOT NULL,
    permission_id INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

-- Table: utilisateurs
CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(100),
    role_id INT NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Table: categories
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL UNIQUE
);

-- Table: produits
CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    categorie_id INT NOT NULL,
    prix_vente DECIMAL(10,2) NOT NULL,
    stock_actuel INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 5,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (categorie_id) REFERENCES categories(id)
);

-- Table: mouvements_stock
-- Historique complet de toutes les entrées et sorties de stock
CREATE TABLE IF NOT EXISTS mouvements_stock (
    id INT AUTO_INCREMENT PRIMARY KEY,
    produit_id INT NOT NULL,
    type ENUM('ENTREE','SORTIE') NOT NULL,
    quantite INT NOT NULL,
    date_mouvement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motif VARCHAR(255),
    utilisateur_id INT,
    FOREIGN KEY (produit_id) REFERENCES produits(id),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);

-- Table: commandes
CREATE TABLE IF NOT EXISTS commandes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_commande DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    etat ENUM('EN_COURS','VALIDEE','ANNULEE') NOT NULL DEFAULT 'EN_COURS',
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    utilisateur_id INT,
    table_numero VARCHAR(20),
    FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs(id)
);

-- Table: lignes_commande
CREATE TABLE IF NOT EXISTS lignes_commande (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,
    montant_ligne DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (commande_id) REFERENCES commandes(id),
    FOREIGN KEY (produit_id) REFERENCES produits(id)
);

-- =============================================
-- VUES UTILES (nouvelles - v3)
-- =============================================

-- Vue : état du stock par produit avec catégorie
CREATE OR REPLACE VIEW vue_stock_produits AS
SELECT
    p.id,
    p.nom AS produit,
    c.libelle AS categorie,
    p.prix_vente,
    p.stock_actuel,
    p.seuil_alerte,
    (p.prix_vente * p.stock_actuel) AS valeur_stock,
    CASE
        WHEN p.stock_actuel = 0 THEN 'ÉPUISÉ'
        WHEN p.stock_actuel <= p.seuil_alerte THEN 'ALERTE'
        ELSE 'OK'
    END AS etat_stock,
    (p.seuil_alerte - p.stock_actuel) AS deficit
FROM produits p
JOIN categories c ON p.categorie_id = c.id
WHERE p.actif = TRUE
ORDER BY c.libelle, p.nom;

-- Vue : produits en alerte de stock
CREATE OR REPLACE VIEW vue_alertes_stock AS
SELECT
    p.id,
    p.nom AS produit,
    c.libelle AS categorie,
    p.stock_actuel,
    p.seuil_alerte,
    (p.seuil_alerte - p.stock_actuel) AS deficit,
    CASE
        WHEN p.stock_actuel = 0 THEN 'CRITIQUE'
        WHEN (p.seuil_alerte - p.stock_actuel) > 10 THEN 'ÉLEVÉE'
        ELSE 'MODÉRÉE'
    END AS urgence
FROM produits p
JOIN categories c ON p.categorie_id = c.id
WHERE p.actif = TRUE AND p.stock_actuel <= p.seuil_alerte
ORDER BY p.stock_actuel ASC;

-- Vue : historique des mouvements de stock enrichi
CREATE OR REPLACE VIEW vue_historique_stock AS
SELECT
    ms.id,
    p.nom AS produit,
    c.libelle AS categorie,
    ms.type,
    ms.quantite,
    ms.date_mouvement,
    ms.motif,
    u.nom_complet AS operateur
FROM mouvements_stock ms
JOIN produits p ON ms.produit_id = p.id
JOIN categories c ON p.categorie_id = c.id
LEFT JOIN utilisateurs u ON ms.utilisateur_id = u.id
ORDER BY ms.date_mouvement DESC;

-- Vue : valeur totale du stock par catégorie
CREATE OR REPLACE VIEW vue_valeur_stock_categorie AS
SELECT
    c.libelle AS categorie,
    COUNT(p.id) AS nb_produits,
    SUM(p.stock_actuel) AS total_unites,
    SUM(p.prix_vente * p.stock_actuel) AS valeur_totale_fcfa,
    SUM(CASE WHEN p.stock_actuel <= p.seuil_alerte THEN 1 ELSE 0 END) AS nb_alertes
FROM produits p
JOIN categories c ON p.categorie_id = c.id
WHERE p.actif = TRUE
GROUP BY c.id, c.libelle
ORDER BY valeur_totale_fcfa DESC;

-- =============================================
-- DONNÉES DE BASE
-- =============================================

-- Rôles
INSERT IGNORE INTO roles (id, nom, description) VALUES
    (1, 'ADMIN',      'Administrateur - accès complet et gestion des droits'),
    (2, 'PROPRIETAIRE','Propriétaire - consultation menu, produits, catégories et statistiques'),
    (3, 'CAISSIER',   'Caissier/Serveur - gestion des commandes uniquement (lecture)'),
    (4, 'CUISINIER',  'Cuisinier - voir commandes et gérer les produits/menu');

-- Permissions
INSERT IGNORE INTO permissions (code, description) VALUES
    -- Gestion utilisateurs
    ('USER_CREATE',        'Créer un utilisateur'),
    ('USER_READ',          'Voir les utilisateurs'),
    ('USER_UPDATE',        'Modifier un utilisateur'),
    ('USER_DELETE',        'Supprimer un utilisateur'),
    ('USER_MANAGE_ROLES',  'Attribuer des rôles'),
    -- Gestion catégories
    ('CATEGORY_CREATE',    'Créer une catégorie'),
    ('CATEGORY_READ',      'Voir les catégories'),
    ('CATEGORY_UPDATE',    'Modifier une catégorie'),
    ('CATEGORY_DELETE',    'Supprimer une catégorie'),
    -- Gestion produits
    ('PRODUCT_CREATE',     'Créer un produit'),
    ('PRODUCT_READ',       'Voir les produits'),
    ('PRODUCT_UPDATE',     'Modifier un produit'),
    ('PRODUCT_DELETE',     'Supprimer un produit'),
    -- Gestion stock
    ('STOCK_READ',         'Voir le stock'),
    ('STOCK_UPDATE',       'Modifier le stock'),
    -- Gestion commandes
    ('ORDER_CREATE',       'Créer une commande'),
    ('ORDER_READ',         'Voir les commandes'),
    ('ORDER_UPDATE',       'Modifier une commande'),
    ('ORDER_DELETE',       'Annuler une commande'),
    ('ORDER_VALIDATE',     'Valider une commande'),
    ('ORDER_PRINT',        'Imprimer un ticket'),
    -- Statistiques
    ('STATS_READ',         'Voir les statistiques'),
    ('STATS_PRINT',        'Imprimer les statistiques');

-- Permissions ADMIN (tout)
INSERT IGNORE INTO roles_permissions (role_id, permission_id)
SELECT 1, id FROM permissions;

-- Permissions PROPRIETAIRE
INSERT IGNORE INTO roles_permissions (role_id, permission_id)
SELECT 2, id FROM permissions WHERE code IN (
    'CATEGORY_READ', 'PRODUCT_READ', 'STOCK_READ',
    'ORDER_READ', 'STATS_READ', 'STATS_PRINT', 'USER_READ'
);

-- Permissions CAISSIER
INSERT IGNORE INTO roles_permissions (role_id, permission_id)
SELECT 3, id FROM permissions WHERE code IN (
    'ORDER_CREATE', 'ORDER_READ', 'ORDER_UPDATE', 'ORDER_DELETE',
    'ORDER_VALIDATE', 'ORDER_PRINT', 'PRODUCT_READ', 'CATEGORY_READ'
);

-- Permissions CUISINIER
INSERT IGNORE INTO roles_permissions (role_id, permission_id)
SELECT 4, id FROM permissions WHERE code IN (
    'ORDER_READ', 'PRODUCT_CREATE', 'PRODUCT_READ', 'PRODUCT_UPDATE',
    'CATEGORY_CREATE', 'CATEGORY_READ', 'STOCK_READ', 'STOCK_UPDATE'
);

-- =============================================
-- UTILISATEURS PAR DÉFAUT
-- =============================================
INSERT IGNORE INTO utilisateurs (login, mot_de_passe, nom_complet, role_id) VALUES
    ('admin',      'admin123',      'Administrateur',    1),
    ('proprio',    'proprio123',    'Propriétaire',      2),
    ('caissier',   'caissier123',   'Caissier Principal',3),
    ('cuisinier',  'cuisinier123',  'Chef Cuisinier',    4);

-- =============================================
-- CATÉGORIES
-- =============================================
INSERT IGNORE INTO categories (libelle) VALUES
    ('Boissons'),
    ('Plats'),
    ('Desserts'),
    ('Entrées'),
    ('Snacks');

-- =============================================
-- PRODUITS
-- =============================================
INSERT IGNORE INTO produits (nom, categorie_id, prix_vente, stock_actuel, seuil_alerte) VALUES
    ('Coca-Cola 33cl',       1,  1500, 50, 10),
    ('Eau minérale 1L',      1,   500, 80, 15),
    ('Jus d''ananas 25cl',   1,  1000, 30,  8),
    ('Bière Flag 65cl',      1,  2000, 40, 10),
    ('Riz au poulet',        2,  3500, 20,  5),
    ('Poulet braisé',        2,  4500, 15,  5),
    ('Thiéboudienne',        2,  3000, 25,  5),
    ('Attiéké poisson',      2,  2500, 20,  5),
    ('Glace vanille',        3,  1000, 10,  3),
    ('Salade de fruits',     3,  1500,  8,  3),
    ('Soupe légumes',        4,  1000, 15,  4),
    ('Salade César',         4,  2000, 12,  4),
    ('Sandwich jambon',      5,  2000, 25,  8),
    ('Pizza margherita',     5,  4000, 10,  4),
    ('Frites',               5,  1000, 30, 10);

-- =============================================
-- REQUÊTES UTILES (commentées - usage direct)
-- =============================================

-- Voir tout le stock avec état :
-- SELECT * FROM vue_stock_produits;

-- Voir les alertes actives :
-- SELECT * FROM vue_alertes_stock;

-- Voir l'historique des mouvements :
-- SELECT * FROM vue_historique_stock LIMIT 50;

-- Valeur du stock par catégorie :
-- SELECT * FROM vue_valeur_stock_categorie;

-- Valeur totale du stock :
-- SELECT SUM(valeur_totale_fcfa) AS valeur_totale FROM vue_valeur_stock_categorie;

ALTER TABLE utilisateurs
    ADD COLUMN IF NOT EXISTS role ENUM('ADMIN','PROPRIETAIRE','CAISSIER','CUISINIER')
    NOT NULL DEFAULT 'CAISSIER'
    AFTER mot_de_passe;

-- 2. Comptes par défaut (INSERT IGNORE = pas d'erreur si déjà existants)
INSERT IGNORE INTO utilisateurs (login, mot_de_passe, role) VALUES
    ('admin',     'admin123',     'ADMIN'),
    ('proprio',   'proprio123',   'PROPRIETAIRE'),
    ('caissier',  'caissier123',  'CAISSIER'),
    ('cuisinier', 'cuisinier123', 'CUISINIER');

