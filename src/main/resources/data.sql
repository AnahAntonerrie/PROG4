-- ==========================================
-- DONNEES DE TEST - Bibliotheque Librairie
-- A executer APRES schema.sql
-- ==========================================

INSERT INTO livre (titre, auteur, isbn, genre, disponible, nombre_exemplaires) VALUES
('Les Miserables',   'Victor Hugo',             '978-2-07-040850-4', 'Roman', true, 3),
('Le Petit Prince',  'Antoine de Saint-Exupery','978-2-07-040850-5', 'Conte', true, 5),
('Madame Bovary',    'Gustave Flaubert',         '978-2-07-036025-3', 'Roman', true, 2),
('L Alchimiste',     'Paulo Coelho',             '978-2-07-041239-6', 'Roman', true, 4)
ON CONFLICT (isbn) DO NOTHING;

INSERT INTO membre (nom, prenom, email, telephone, actif) VALUES
('Rakoto', 'Jean',   'rakoto.jean@email.mg',  '+261 34 00 000 01', true),
('Rasoa',  'Marie',  'rasoa.marie@email.mg',  '+261 33 00 000 02', true),
('Rabe',   'Pierre', 'rabe.pierre@email.mg',  '+261 32 00 000 03', true)
ON CONFLICT (email) DO NOTHING;
