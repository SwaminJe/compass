-- ============================================================
-- SEED USERS
-- 50 utilisateurs fictifs, 5 par école
-- firebase_uid hardcodés à créer manuellement dans Firebase
-- ============================================================

INSERT INTO users (id, firebase_uid, username, email, role, created_at, updated_at)
VALUES

-- EPITA (école 1)
('c0000000-0000-0000-0000-000000000001', 'uid_user_01', 'alex_dupont', 'alex.dupont@epita.fr', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000002', 'uid_user_02', 'marie_leroy', 'marie.leroy@epita.fr', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000003', 'uid_user_03', 'thomas_martin', 'thomas.martin@epita.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000004', 'uid_user_04', 'camille_bernard', 'camille.bernard@epita.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000005', 'uid_user_05', 'lucas_petit', 'lucas.petit@epita.fr', 'user', NOW(), NOW()),

-- EPITECH (école 2)
('c0000000-0000-0000-0000-000000000006', 'uid_user_06', 'hugo_moreau', 'hugo.moreau@epitech.eu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000007', 'uid_user_07', 'lea_simon', 'lea.simon@epitech.eu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000008', 'uid_user_08', 'antoine_michel', 'antoine.michel@epitech.eu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000009', 'uid_user_09', 'julie_lefebvre', 'julie.lefebvre@epitech.eu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000010', 'uid_user_10', 'maxime_garcia', 'maxime.garcia@epitech.eu', 'user', NOW(),
 NOW()),

-- HEC Paris (école 3)
('c0000000-0000-0000-0000-000000000011', 'uid_user_11', 'sophie_david', 'sophie.david@hec.edu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000012', 'uid_user_12', 'pierre_bertrand', 'pierre.bertrand@hec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000013', 'uid_user_13', 'clara_roux', 'clara.roux@hec.edu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000014', 'uid_user_14', 'nicolas_vincent', 'nicolas.vincent@hec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000015', 'uid_user_15', 'emma_fournier', 'emma.fournier@hec.edu', 'user', NOW(), NOW()),

-- Sciences Po Paris (école 4)
('c0000000-0000-0000-0000-000000000016', 'uid_user_16', 'raphael_morel', 'raphael.morel@sciencespo.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000017', 'uid_user_17', 'alice_girard', 'alice.girard@sciencespo.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000018', 'uid_user_18', 'baptiste_andre', 'baptiste.andre@sciencespo.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000019', 'uid_user_19', 'manon_lambert', 'manon.lambert@sciencespo.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000020', 'uid_user_20', 'kevin_bonnet', 'kevin.bonnet@sciencespo.fr', 'user', NOW(),
 NOW()),

-- CentraleSupélec (école 5)
('c0000000-0000-0000-0000-000000000021', 'uid_user_21', 'pauline_henry', 'pauline.henry@centralesupelec.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000022', 'uid_user_22', 'quentin_rousseau', 'quentin.rousseau@centralesupelec.fr',
 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000023', 'uid_user_23', 'marine_blanc', 'marine.blanc@centralesupelec.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000024', 'uid_user_24', 'florian_guerin', 'florian.guerin@centralesupelec.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000025', 'uid_user_25', 'laura_muller', 'laura.muller@centralesupelec.fr', 'user',
 NOW(), NOW()),

-- ESSEC (école 6)
('c0000000-0000-0000-0000-000000000026', 'uid_user_26', 'victor_perrin', 'victor.perrin@essec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000027', 'uid_user_27', 'chloe_dupuis', 'chloe.dupuis@essec.edu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000028', 'uid_user_28', 'adrien_faure', 'adrien.faure@essec.edu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000029', 'uid_user_29', 'lucie_marchand', 'lucie.marchand@essec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000030', 'uid_user_30', 'romain_chevalier', 'romain.chevalier@essec.edu', 'user', NOW(),
 NOW()),

-- Télécom Paris (école 7)
('c0000000-0000-0000-0000-000000000031', 'uid_user_31', 'ines_gauthier', 'ines.gauthier@telecom-paris.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000032', 'uid_user_32', 'clement_robin', 'clement.robin@telecom-paris.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000033', 'uid_user_33', 'elise_clement', 'elise.clement@telecom-paris.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000034', 'uid_user_34', 'mathieu_nicolas', 'mathieu.nicolas@telecom-paris.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000035', 'uid_user_35', 'anais_meyer', 'anais.meyer@telecom-paris.fr', 'user', NOW(),
 NOW()),

-- INSA Lyon (école 8)
('c0000000-0000-0000-0000-000000000036', 'uid_user_36', 'theo_colin', 'theo.colin@insa-lyon.fr', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000037', 'uid_user_37', 'audrey_morin', 'audrey.morin@insa-lyon.fr', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000038', 'uid_user_38', 'jeremy_fontaine', 'jeremy.fontaine@insa-lyon.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000039', 'uid_user_39', 'amandine_thomas', 'amandine.thomas@insa-lyon.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000040', 'uid_user_40', 'dylane_richard', 'dylane.richard@insa-lyon.fr', 'user', NOW(),
 NOW()),

-- EDHEC (école 9)
('c0000000-0000-0000-0000-000000000041', 'uid_user_41', 'constance_durand', 'constance.durand@edhec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000042', 'uid_user_42', 'gabriel_legrand', 'gabriel.legrand@edhec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000043', 'uid_user_43', 'elisa_perez', 'elisa.perez@edhec.edu', 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000044', 'uid_user_44', 'charles_renard', 'charles.renard@edhec.edu', 'user', NOW(),
 NOW()),
('c0000000-0000-0000-0000-000000000045', 'uid_user_45', 'zoe_schmitt', 'zoe.schmitt@edhec.edu', 'user', NOW(), NOW()),

-- Mines ParisTech (école 10)
('c0000000-0000-0000-0000-000000000046', 'uid_user_46', 'edouard_martinez', 'edouard.martinez@mines-paristech.fr',
 'user', NOW(), NOW()),
('c0000000-0000-0000-0000-000000000047', 'uid_user_47', 'margot_lopez', 'margot.lopez@mines-paristech.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000048', 'uid_user_48', 'arthur_gonzalez', 'arthur.gonzalez@mines-paristech.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000049', 'uid_user_49', 'juliette_wilson', 'juliette.wilson@mines-paristech.fr', 'user',
 NOW(), NOW()),
('c0000000-0000-0000-0000-000000000050', 'uid_user_50', 'thibault_anderson', 'thibault.anderson@mines-paristech.fr',
 'user', NOW(), NOW());