-- ============================================================
-- SEED FORUM
-- Threads et messages pour 2 écoles (EPITA, HEC)
-- et 2 entreprises (Capgemini, Airbus)
-- ============================================================

INSERT INTO forum_threads (id, user_id, school_id, company_id, title, status, created_at, updated_at)
VALUES

-- EPITA threads
('a1000000-0000-0000-0000-000000000001', 'uid_user_01', 'a0000000-0000-0000-0000-000000000001', NULL,
 'Comment se passe la sélection pour intégrer la majeure IA ?', 'visible', '2024-01-10 10:00:00',
 '2024-01-12 15:00:00'),
('a1000000-0000-0000-0000-000000000002', 'uid_user_03', 'a0000000-0000-0000-0000-000000000001', NULL,
 'Conseils pour trouver un stage en cybersécurité depuis EPITA ?', 'visible', '2024-02-05 09:00:00',
 '2024-02-07 11:00:00'),
('a1000000-0000-0000-0000-000000000003', 'uid_user_04', 'a0000000-0000-0000-0000-000000000001', NULL,
 'Vie associative à EPITA — quels clubs rejoindre en première année ?', 'visible', '2024-03-01 14:00:00',
 '2024-03-03 16:00:00'),

-- HEC threads
('a1000000-0000-0000-0000-000000000004', 'uid_user_11', 'a0000000-0000-0000-0000-000000000003', NULL,
 'Comment préparer les entretiens de stage en banque d''investissement depuis HEC ?', 'visible', '2024-01-15 08:00:00',
 '2024-01-18 10:00:00'),
('a1000000-0000-0000-0000-000000000005', 'uid_user_12', 'a0000000-0000-0000-0000-000000000003', NULL,
 'Retour sur le programme Grande École — quelle spécialisation choisir ?', 'visible', '2024-02-10 11:00:00',
 '2024-02-12 14:00:00'),
('a1000000-0000-0000-0000-000000000006', 'uid_user_14', 'a0000000-0000-0000-0000-000000000003', NULL,
 'Échanges internationaux à HEC — retours d''expérience ?', 'visible', '2024-03-05 09:00:00', '2024-03-06 17:00:00'),

-- Capgemini threads
('a1000000-0000-0000-0000-000000000007', 'uid_user_01', NULL, 'b0000000-0000-0000-0000-000000000001',
 'Comment se passe le processus de recrutement pour un stage chez Capgemini ?', 'visible', '2024-01-20 10:00:00',
 '2024-01-22 12:00:00'),
('a1000000-0000-0000-0000-000000000008', 'uid_user_06', NULL, 'b0000000-0000-0000-0000-000000000001',
 'Différence entre stage et alternance chez Capgemini — lequel choisir ?', 'visible', '2024-02-15 14:00:00',
 '2024-02-17 16:00:00'),
('a1000000-0000-0000-0000-000000000009', 'uid_user_31', NULL, 'b0000000-0000-0000-0000-000000000001',
 'Quelles équipes sont les plus intéressantes pour un profil data chez Capgemini ?', 'visible', '2024-03-10 09:00:00',
 '2024-03-11 18:00:00'),

-- Airbus threads
('a1000000-0000-0000-0000-000000000010', 'uid_user_21', NULL, 'b0000000-0000-0000-0000-000000000003',
 'Stage chez Airbus à Toulouse — comment trouver un logement abordable ?', 'visible', '2024-01-25 11:00:00',
 '2024-01-27 15:00:00'),
('a1000000-0000-0000-0000-000000000011', 'uid_user_46', NULL, 'b0000000-0000-0000-0000-000000000003',
 'Quels départements Airbus recrutent le plus de stagiaires ingénieurs ?', 'visible', '2024-02-20 10:00:00',
 '2024-02-22 13:00:00'),
('a1000000-0000-0000-0000-000000000012', 'uid_user_36', NULL, 'b0000000-0000-0000-0000-000000000003',
 'Retour sur le processus de recrutement Airbus — entretiens et tests techniques', 'visible', '2024-03-15 08:00:00',
 '2024-03-17 11:00:00');

-- ============================================================
-- FORUM MESSAGES
-- ============================================================

INSERT INTO forum_messages (id, thread_id, user_id, content, is_first, report_count, ai_confidence, status, created_at)
VALUES

-- ============================================================
-- Thread 1 : EPITA — sélection majeure IA
-- ============================================================
('a2000000-0000-0000-0000-000000000001', 'a1000000-0000-0000-0000-000000000001', 'uid_user_01',
 'Bonjour à tous, je suis en deuxième année à EPITA et je me pose des questions sur la sélection pour la majeure Intelligence Artificielle. Est-ce qu''il y a un concours interne, ou c''est uniquement basé sur les notes ? Merci d''avance pour vos retours !',
 TRUE, 0, 95.0, 'visible', '2024-01-10 10:00:00'),
('a2000000-0000-0000-0000-000000000002', 'a1000000-0000-0000-0000-000000000001', 'uid_user_02',
 'Salut ! La sélection se fait principalement sur les notes du tronc commun, surtout en maths et en programmation. Il y a aussi un entretien de motivation. Je te conseille de soigner particulièrement tes projets en machine learning si tu en as déjà fait.',
 FALSE, 0, 97.0, 'visible', '2024-01-10 14:00:00'),
('a2000000-0000-0000-0000-000000000003', 'a1000000-0000-0000-0000-000000000001', 'uid_user_03',
 'En complément de ce que dit user_02, la majeure IA est très demandée donc le niveau des candidats est élevé. Je recommande de participer à des compétitions Kaggle pour montrer ta motivation et tes compétences pratiques. Ça fait vraiment la différence lors de l''entretien.',
 FALSE, 0, 96.0, 'visible', '2024-01-11 09:00:00'),
('a2000000-0000-0000-0000-000000000004', 'a1000000-0000-0000-0000-000000000001', 'uid_user_04',
 'J''ai eu la majeure IA l''année dernière. Le plus important c''est vraiment la moyenne générale, les activités extra-scolaires en lien avec l''IA et la lettre de motivation. Montre que tu sais pourquoi tu veux faire cette spécialité et pas juste parce que c''est tendance.',
 FALSE, 0, 98.0, 'visible', '2024-01-12 15:00:00'),

-- ============================================================
-- Thread 2 : EPITA — stage cybersécurité
-- ============================================================
('a2000000-0000-0000-0000-000000000005', 'a1000000-0000-0000-0000-000000000002', 'uid_user_03',
 'Bonjour, je cherche des conseils pour trouver un stage en cybersécurité depuis EPITA. Quelles entreprises recrutent le plus ? Est-ce que les certifications comme CEH ou OSCP aident vraiment ? Merci !',
 TRUE, 0, 94.0, 'visible', '2024-02-05 09:00:00'),
('a2000000-0000-0000-0000-000000000006', 'a1000000-0000-0000-0000-000000000002', 'uid_user_04',
 'Les entreprises qui recrutent le plus de profils cyber depuis EPITA sont Thales, Airbus CyberSecurity, Orange Cyberdefense et les cabinets de conseil comme Wavestone. Les certifications aident mais les projets personnels et les CTF sont souvent plus valorisés.',
 FALSE, 0, 96.0, 'visible', '2024-02-06 10:00:00'),
('a2000000-0000-0000-0000-000000000007', 'a1000000-0000-0000-0000-000000000002', 'uid_user_05',
 'J''ai eu mon stage chez Thales en cybersécurité. Pour décrocher le poste, j''avais un profil GitHub bien fourni avec des projets de sécurité, et j''avais participé à plusieurs CTF dont les résultats étaient visibles. L''OSCP est un vrai plus pour les postes pen test.',
 FALSE, 0, 97.0, 'visible', '2024-02-07 11:00:00'),

-- ============================================================
-- Thread 3 : EPITA — vie associative
-- ============================================================
('a2000000-0000-0000-0000-000000000008', 'a1000000-0000-0000-0000-000000000003', 'uid_user_04',
 'Salut les nouveaux ! Je voulais partager mon retour sur la vie associative à EPITA. En première année, je vous conseille de rejoindre au moins une asso technique et une asso événementielle pour équilibrer. Les assos comme le GINFO ou l''IA Club sont excellentes pour le réseau.',
 TRUE, 0, 95.0, 'visible', '2024-03-01 14:00:00'),
('a2000000-0000-0000-0000-000000000009', 'a1000000-0000-0000-0000-000000000003', 'uid_user_01',
 'Je confirme pour le GINFO, c''est vraiment une excellente asso pour apprendre des choses en dehors des cours. On organise des workshops, des hackathons et des talks avec des professionnels. C''est aussi un bon moyen de rencontrer des étudiants des autres promotions.',
 FALSE, 0, 96.0, 'visible', '2024-03-02 11:00:00'),
('a2000000-0000-0000-0000-000000000010', 'a1000000-0000-0000-0000-000000000003', 'uid_user_02',
 'N''oubliez pas les assos sportives aussi ! Ça permet de décompresser pendant les périodes de rush. Et le BDE organise des événements tout au long de l''année qui sont vraiment sympas pour créer du lien entre promos.',
 FALSE, 0, 97.0, 'visible', '2024-03-03 16:00:00'),

-- ============================================================
-- Thread 4 : HEC — entretiens banque
-- ============================================================
('a2000000-0000-0000-0000-000000000011', 'a1000000-0000-0000-0000-000000000004', 'uid_user_11',
 'Bonjour à tous, je cherche des conseils pour préparer mes entretiens de stage en banque d''investissement. J''ai des entretiens chez BNP Paribas et Société Générale dans 3 semaines. Par où commencer ? Merci !',
 TRUE, 0, 95.0, 'visible', '2024-01-15 08:00:00'),
('a2000000-0000-0000-0000-000000000012', 'a1000000-0000-0000-0000-000000000004', 'uid_user_12',
 'Les technicals en banque d''investissement tournent beaucoup autour des DCF, des LBO et de la comptabilité financière. Je te recommande le guide de Wall Street Prep et de pratiquer les brain teasers mathématiques. Pour les comportementaux, prépare tes expériences avec la méthode STAR.',
 FALSE, 0, 97.0, 'visible', '2024-01-16 09:00:00'),
('a2000000-0000-0000-0000-000000000013', 'a1000000-0000-0000-0000-000000000004', 'uid_user_13',
 'J''ai fait mon stage à la Société Générale en marchés financiers. Les entretiens étaient très techniques sur les produits dérivés et les stratégies de trading. Si c''est pour les marchés, il faut aussi connaître l''actualité économique et être capable d''expliquer ton opinion sur des trades récents.',
 FALSE, 0, 96.0, 'visible', '2024-01-17 14:00:00'),
('a2000000-0000-0000-0000-000000000014', 'a1000000-0000-0000-0000-000000000004', 'uid_user_14',
 'N''oublie pas le networking ! Contacte des alumni HEC qui travaillent dans ces banques sur LinkedIn. Un référent interne peut faire une vraie différence dans le processus de sélection. Et prépare des questions intelligentes à poser à la fin de chaque entretien.',
 FALSE, 0, 98.0, 'visible', '2024-01-18 10:00:00'),

-- ============================================================
-- Thread 5 : HEC — spécialisation
-- ============================================================
('a2000000-0000-0000-0000-000000000015', 'a1000000-0000-0000-0000-000000000005', 'uid_user_12',
 'Bonjour, je suis en train de choisir ma spécialisation en deuxième année à HEC. J''hésite entre Finance, Entrepreneuriat et Marketing Luxe. Quelqu''un a des retours sur ces trois parcours ? Merci !',
 TRUE, 0, 94.0, 'visible', '2024-02-10 11:00:00'),
('a2000000-0000-0000-0000-000000000016', 'a1000000-0000-0000-0000-000000000005', 'uid_user_11',
 'La spécialisation Finance ouvre le plus de portes en termes de débouchés immédiats — banque, conseil, private equity. Elle est très exigeante mais le retour sur investissement est excellent. Si tu te vois en banque dans les 5 prochaines années, c''est clairement la voie à prendre.',
 FALSE, 0, 96.0, 'visible', '2024-02-11 09:00:00'),
('a2000000-0000-0000-0000-000000000017', 'a1000000-0000-0000-0000-000000000005', 'uid_user_15',
 'J''ai choisi Marketing Luxe et je ne regrette pas. Les cours sont passionnants et le réseau dans le secteur luxe est exceptionnel. Si tu te vois chez LVMH, Kering ou Hermès, c''est la meilleure porte d''entrée. Les intervenants sont des professionnels du secteur ce qui apporte une vraie valeur ajoutée.',
 FALSE, 0, 97.0, 'visible', '2024-02-12 14:00:00'),

-- ============================================================
-- Thread 6 : HEC — échanges internationaux
-- ============================================================
('a2000000-0000-0000-0000-000000000018', 'a1000000-0000-0000-0000-000000000006', 'uid_user_14',
 'Bonjour, je voulais lancer une discussion sur les échanges internationaux à HEC. J''ai fait un semestre à la London Business School et c''était une expérience incroyable. Quelqu''un a des retours sur d''autres universités partenaires ?',
 TRUE, 0, 95.0, 'visible', '2024-03-05 09:00:00'),
('a2000000-0000-0000-0000-000000000019', 'a1000000-0000-0000-0000-000000000006', 'uid_user_13',
 'J''ai fait mon échange à Wharton aux États-Unis. Le niveau est impressionnant et le networking est incroyable. Si tu vises une carrière en finance internationale, je recommande absolument les universités américaines. Le choc culturel est réel mais très formateur.',
 FALSE, 0, 96.0, 'visible', '2024-03-06 11:00:00'),
('a2000000-0000-0000-0000-000000000020', 'a1000000-0000-0000-0000-000000000006', 'uid_user_15',
 'J''ai fait Singapore Management University en Asie. L''Asie du Sud-Est est un marché en plein essor et l''expérience m''a vraiment ouvert les yeux sur les opportunités dans cette région. Je recommande pour ceux qui veulent se différencier avec une expérience moins classique.',
 FALSE, 0, 97.0, 'visible', '2024-03-06 17:00:00'),

-- ============================================================
-- Thread 7 : Capgemini — processus de recrutement
-- ============================================================
('a2000000-0000-0000-0000-000000000021', 'a1000000-0000-0000-0000-000000000007', 'uid_user_01',
 'Bonjour, je postule pour un stage chez Capgemini et je voudrais savoir comment se déroule le processus de recrutement. Est-ce qu''il y a des tests techniques ? Des études de cas ? Merci pour vos retours !',
 TRUE, 0, 94.0, 'visible', '2024-01-20 10:00:00'),
('a2000000-0000-0000-0000-000000000022', 'a1000000-0000-0000-0000-000000000007', 'uid_user_02',
 'Le processus chez Capgemini pour un stage tech comprend généralement un test en ligne de logique et de coding, puis un ou deux entretiens. Le premier est souvent avec un RH sur la motivation, le deuxième est technique avec un manager. Les questions techniques sont classiques — algos, structures de données.',
 FALSE, 0, 96.0, 'visible', '2024-01-21 09:00:00'),
('a2000000-0000-0000-0000-000000000023', 'a1000000-0000-0000-0000-000000000007', 'uid_user_31',
 'Pour les profils data comme moi, il y avait aussi un cas pratique à résoudre à la maison sur un dataset. Rien d''insurmontable si tu maîtrises Python et les bases du machine learning. Ils regardent surtout ta capacité à expliquer ta démarche et tes choix.',
 FALSE, 0, 97.0, 'visible', '2024-01-22 12:00:00'),

-- ============================================================
-- Thread 8 : Capgemini — stage vs alternance
-- ============================================================
('a2000000-0000-0000-0000-000000000024', 'a1000000-0000-0000-0000-000000000008', 'uid_user_06',
 'Bonjour, je me demande s''il vaut mieux faire un stage ou une alternance chez Capgemini. Quelqu''un a de l''expérience des deux formules ? Quelles sont les différences en termes de missions et d''intégration ?',
 TRUE, 0, 95.0, 'visible', '2024-02-15 14:00:00'),
('a2000000-0000-0000-0000-000000000025', 'a1000000-0000-0000-0000-000000000008', 'uid_user_07',
 'J''ai fait un stage de 6 mois chez Capgemini. Les missions sont intéressantes mais la durée est parfois courte pour vraiment s''intégrer dans un projet long terme. L''alternance te permet de vraiment faire partie de l''équipe sur la durée et souvent d''avoir plus de responsabilités.',
 FALSE, 0, 96.0, 'visible', '2024-02-16 10:00:00'),
('a2000000-0000-0000-0000-000000000026', 'a1000000-0000-0000-0000-000000000008', 'uid_user_08',
 'J''ai fait une alternance chez Capgemini et c''était nettement mieux pour s''intégrer. Tu deviens vraiment membre de l''équipe et les responsabilités sont plus importantes. La rémunération est aussi meilleure. Et les chances d''obtenir une offre d''embauche à la fin sont bien plus élevées.',
 FALSE, 0, 97.0, 'visible', '2024-02-17 16:00:00'),

-- ============================================================
-- Thread 9 : Capgemini — équipes data
-- ============================================================
('a2000000-0000-0000-0000-000000000027', 'a1000000-0000-0000-0000-000000000009', 'uid_user_31',
 'Bonjour, je suis un profil data science et j''ai un entretien chez Capgemini la semaine prochaine. Quelqu''un sait quelles entités ou équipes sont les plus intéressantes pour un profil data ? Insights & Data, Capgemini Engineering ? Merci !',
 TRUE, 0, 94.0, 'visible', '2024-03-10 09:00:00'),
('a2000000-0000-0000-0000-000000000028', 'a1000000-0000-0000-0000-000000000009', 'uid_user_32',
 'Insights & Data est clairement la meilleure entité pour un profil data science. Les projets sont variés et les clients sont souvent des grands groupes du CAC40. L''équipe est composée de data scientists expérimentés dont on apprend beaucoup. Je te recommande de demander à être placé là.',
 FALSE, 0, 96.0, 'visible', '2024-03-11 11:00:00'),
('a2000000-0000-0000-0000-000000000029', 'a1000000-0000-0000-0000-000000000009', 'uid_user_03',
 'Capgemini Engineering peut aussi être intéressant si tu veux faire du MLOps ou de l''IA embarquée. Les projets sont plus techniques et moins orientés conseil pur. Ça dépend vraiment de ce que tu recherches — conseil data ou ingénierie IA.',
 FALSE, 0, 95.0, 'visible', '2024-03-11 18:00:00'),

-- ============================================================
-- Thread 10 : Airbus — logement Toulouse
-- ============================================================
('a2000000-0000-0000-0000-000000000030', 'a1000000-0000-0000-0000-000000000010', 'uid_user_21',
 'Bonjour à tous, j''ai décroché un stage chez Airbus à Toulouse et je cherche des conseils pour trouver un logement. C''est ma première fois à Toulouse et je ne connais pas bien la ville. Quels quartiers sont bien situés par rapport au site de Toulouse Blagnac ? Merci !',
 TRUE, 0, 95.0, 'visible', '2024-01-25 11:00:00'),
('a2000000-0000-0000-0000-000000000031', 'a1000000-0000-0000-0000-000000000010', 'uid_user_22',
 'Pour le site de Blagnac, les quartiers les plus pratiques sont Blagnac même, Colomiers ou le centre de Toulouse si tu prends le tramway. Je recommande Colomiers pour le rapport qualité-prix, c''est bien desservi et moins cher que le centre-ville. Évite de prendre une voiture si tu peux.',
 FALSE, 0, 96.0, 'visible', '2024-01-26 09:00:00'),
('a2000000-0000-0000-0000-000000000032', 'a1000000-0000-0000-0000-000000000010', 'uid_user_46',
 'Je confirme pour Colomiers. Sinon la résidence universitaire du CROUS peut être une option moins chère. Airbus a aussi des partenariats avec des résidences privées pour les stagiaires — renseigne-toi directement avec ton futur manager ou les RH à ton arrivée.',
 FALSE, 0, 97.0, 'visible', '2024-01-27 15:00:00'),

-- ============================================================
-- Thread 11 : Airbus — départements recruteurs
-- ============================================================
('a2000000-0000-0000-0000-000000000033', 'a1000000-0000-0000-0000-000000000011', 'uid_user_46',
 'Bonjour, je voulais savoir quels départements chez Airbus recrutent le plus de stagiaires ingénieurs chaque année ? Je suis en dernière année à Mines ParisTech et je vise Airbus pour mon stage de fin d''études.',
 TRUE, 0, 94.0, 'visible', '2024-02-20 10:00:00'),
('a2000000-0000-0000-0000-000000000034', 'a1000000-0000-0000-0000-000000000011', 'uid_user_21',
 'Les départements qui recrutent le plus sont Engineering (structures, systèmes, aérodynamique), Manufacturing (ingénierie de production, qualité) et Digital (data science, cybersécurité). En tant que profil Mines ParisTech, tu seras très bien positionné pour les postes R&T et Engineering.',
 FALSE, 0, 96.0, 'visible', '2024-02-21 11:00:00'),
('a2000000-0000-0000-0000-000000000035', 'a1000000-0000-0000-0000-000000000011', 'uid_user_36',
 'Je confirme. Le département Manufacturing à Toulouse est très accueillant avec les stagiaires INSA et Mines. Les missions sont concrètes et tu travailles directement sur la chaîne de production. C''est une expérience unique de voir des avions sortir de l''usine.',
 FALSE, 0, 97.0, 'visible', '2024-02-22 13:00:00'),

-- ============================================================
-- Thread 12 : Airbus — processus de recrutement
-- ============================================================
('a2000000-0000-0000-0000-000000000036', 'a1000000-0000-0000-0000-000000000012', 'uid_user_36',
 'Bonjour, je voulais partager mon retour sur le processus de recrutement Airbus et avoir vos retours. Pour moi ça s''est passé en 3 étapes : candidature en ligne, entretien RH par visio, puis entretien technique avec le manager. Le tout en environ 3 semaines. C''est similaire pour vous ?',
 TRUE, 0, 95.0, 'visible', '2024-03-15 08:00:00'),
('a2000000-0000-0000-0000-000000000037', 'a1000000-0000-0000-0000-000000000012', 'uid_user_37',
 'Mon expérience est similaire. L''entretien technique était vraiment poussé — on m''a posé des questions sur mes projets en détail et sur des concepts d''ingénierie de base. Ils vérifient que tu maîtrises vraiment ce que tu mets sur ton CV. Je te conseille de très bien préparer la présentation de tes projets académiques.',
 FALSE, 0, 96.0, 'visible', '2024-03-16 10:00:00'),
('a2000000-0000-0000-0000-000000000038', 'a1000000-0000-0000-0000-000000000012', 'uid_user_47',
 'Pour le processus Mines ParisTech c''était un peu plus rapide — j''ai eu une réponse en moins de 2 semaines. L''entretien technique était sur mes connaissances en matériaux et en simulation numérique. Airbus valorise beaucoup les profils grandes écoles d''ingénieurs donc si tu es bien préparé tu as de bonnes chances.',
 FALSE, 0, 97.0, 'visible', '2024-03-17 11:00:00');