-- Jeu de donnees de test : clients + reservations
-- A executer dans phpMyAdmin sur la base Autoloc

-- ===== CLIENTS =====
INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription) VALUES
('Dupont',   'Jean',    'jean.dupont@test.com',    '20111222', 'P-1001', '2025-01-15'),
('Martin',   'Sophie',  'sophie.martin@test.com',  '20222333', 'P-1002', '2025-03-10'),
('Benali',   'Ahmed',   'ahmed.benali@test.com',   '20333444', 'P-1003', '2025-05-20'),
('Dupont',   'Claire',  'claire.dupont@test.com',  '20444555', 'P-1004', '2025-07-01'),
('Trabelsi', 'Youssef', 'youssef.trabelsi@test.com','20555666', 'P-1005', '2025-09-12');

-- ===== RESERVATIONS =====
-- On suppose que les vehicules ids 1, 4, 5, 7 existent (cf. ta table vehicule).
-- Adapte vehicule_id_vehicule si besoin.

INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule) VALUES
('2026-01-05', '2026-01-10', 'CONFIRMEE', 1, 1),
('2026-02-01', '2026-02-07', 'EN_ATTENTE', 1, 4),
('2026-03-15', '2026-03-20', 'CONFIRMEE', 2, 5),
('2026-04-10', '2026-04-15', 'ANNULEE',   3, 7),
('2026-05-01', '2026-05-05', 'CONFIRMEE', 4, 4),
('2026-06-20', '2026-06-25', 'EN_ATTENTE', 5, 1);
