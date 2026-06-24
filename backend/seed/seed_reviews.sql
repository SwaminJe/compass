-- ============================================================
-- SEED REVIEWS
-- Reviews de base (school + internship)
-- Matrice école-entreprise :
-- EPITA, EPITECH, Télécom Paris → Capgemini, Thales, Orange
-- HEC, ESSEC, EDHEC → BNP Paribas, Société Générale, LVMH, L'Oréal
-- CentraleSupélec, Mines ParisTech, INSA Lyon → Airbus, Thales, Renault, Capgemini
-- ============================================================

INSERT INTO reviews (id, user_id, type, date_start, date_end, rating_global, content, title, anonymous, status, created_at, updated_at)
VALUES

-- EPITA
    ('d0000000-0000-0000-0000-000000000001', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'school', '2021-09-01', '2024-06-30', 4.5,
    'EPITA est une école vraiment sérieuse avec un excellent niveau en informatique. Les projets sont nombreux et très formateurs. La pédagogie par projets est parfois épuisante mais très efficace. Les enseignants sont globalement compétents et disponibles. Le réseau alumni est un vrai atout pour trouver des stages.',
    'Une école exigeante qui forge de vrais ingénieurs', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000002', 'uid_user_02', 'school', '2021-09-01', '2024-06-30', 3.5,
    'Bonne formation technique mais la charge de travail est très lourde. Les nuits blanches sont fréquentes lors des rendus de projets. L''ambiance entre étudiants est cependant très bonne et solidaire. Le campus est bien équipé. Le suivi administratif laisse parfois à désirer.',
    'Bonne école mais attention à la charge de travail', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000003', 'uid_user_03', 'school', '2020-09-01', '2023-06-30', 4.0,
    'Très bonne école pour se former en informatique. Les cours sont pointus et les intervenants professionnels apportent une vraie valeur ajoutée. Le système de notation est parfois opaque. La vie associative est riche et permet de développer des compétences transversales.',
    'Formation solide avec des intervenants de qualité', FALSE, 'published', NOW(), NOW()),

-- EPITECH
    ('d0000000-0000-0000-0000-000000000004', 'uid_user_06', 'school', '2021-09-01', '2024-06-30', 4.0,
    'EPITECH offre une pédagogie unique basée sur l''auto-apprentissage. C''est déstabilisant au début mais très formateur. On apprend à être autonome et à chercher par soi-même. Les projets de groupe développent vraiment l''esprit d''équipe. Le réseau est excellent dans le milieu tech.',
    'La pédagogie par projets qui rend vraiment autonome', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000005', 'uid_user_07', 'school', '2021-09-01', '2024-06-30', 3.0,
    'L''approche pédagogique est originale mais peut laisser certains étudiants sur le carreau sans encadrement suffisant. Le manque de cours magistraux est difficile à gérer au début. Les étudiants motivés s''en sortent très bien. L''ambiance est bonne mais l''école manque de ressources humaines pour accompagner les élèves en difficulté.',
    'Méthode innovante mais manque d''encadrement', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000006', 'uid_user_08', 'school', '2020-09-01', '2023-06-30', 4.5,
    'Excellente école pour les passionnés d''informatique. La méthode pédagogique pousse à se dépasser constamment. Les hackathons et événements sont très enrichissants. Le réseau international est un vrai plus. Je recommande vivement à ceux qui ont la discipline nécessaire.',
    'Idéal pour les passionnés avec de la discipline', FALSE, 'published', NOW(), NOW()),

-- HEC Paris
    ('d0000000-0000-0000-0000-000000000007', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'school', '2021-09-01', '2024-06-30', 4.5,
    'HEC est une expérience incomparable. Le réseau alumni est phénoménal et les portes s''ouvrent naturellement. Les cours sont d''excellente qualité avec des intervenants de renom. La vie sur le campus est intense entre études et activités extra-scolaires. Le prestige de la marque HEC est indéniable sur le marché du travail.',
    'HEC, un réseau et un prestige incomparables', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000008', 'uid_user_12', 'school', '2021-09-01', '2024-06-30', 4.0,
    'Très bonne formation en management et finance. L''environnement est très compétitif ce qui pousse à se dépasser. Les échanges internationaux sont une vraie richesse. Le coût des études reste un frein important. Les professeurs sont globalement excellents et accessibles.',
    'Formation d''excellence mais coût élevé', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000009', 'uid_user_13', 'school', '2020-09-01', '2023-06-30', 3.5,
    'HEC a un prestige indéniable mais la réalité est parfois décevante. Certains cours sont trop théoriques et déconnectés du terrain. L''ambiance peut être élitiste et peu inclusive. Le réseau reste cependant un atout majeur pour la carrière. Les associations étudiantes sont très actives.',
    'Prestige indéniable mais ambiance parfois élitiste', FALSE, 'published', NOW(), NOW()),

-- Sciences Po Paris
    ('d0000000-0000-0000-0000-000000000010', 'uid_user_16', 'school', '2021-09-01', '2024-06-30', 4.5,
    'Sciences Po est une école d''exception pour quiconque s''intéresse aux sciences politiques et aux relations internationales. La diversité des profils étudiants est une vraie richesse. Les cours sont stimulants intellectuellement. Paris est un cadre idéal pour les stages et opportunités professionnelles. Le réseau est très puissant dans les sphères publiques et privées.',
    'Une école d''exception pour les futurs décideurs', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000011', 'uid_user_17', 'school', '2021-09-01', '2024-06-30', 4.0,
    'Excellente formation pluridisciplinaire. Les échanges avec des étudiants du monde entier sont enrichissants. La charge de travail est importante mais gérable. Les débouchés sont variés et les stages de qualité. Je recommande vivement cette école pour sa rigueur intellectuelle.',
    'Formation pluridisciplinaire ouverte sur le monde', FALSE, 'published', NOW(), NOW()),

-- CentraleSupélec
    ('d0000000-0000-0000-0000-000000000012', 'uid_user_21', 'school', '2021-09-01', '2024-06-30', 4.5,
    'CentraleSupélec est une référence en ingénierie. La formation est très complète et polyvalente. Les enseignants sont des experts reconnus dans leurs domaines. Le campus de Gif-sur-Yvette est agréable et bien équipé. Les opportunités de carrière sont excellentes grâce au réseau Centrale et au prestige de l''école.',
    'La référence en ingénierie avec un réseau puissant', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000013', 'uid_user_22', 'school', '2021-09-01', '2024-06-30', 4.0,
    'Très bonne école d''ingénieurs avec une formation solide en mathématiques et physique. La fusion entre Centrale et Supélec a apporté une richesse supplémentaire. Certains cours sont très abstraits mais forment de bons ingénieurs. La vie associative est dynamique.',
    'Solide en maths et physique, vie associative active', FALSE, 'published', NOW(), NOW()),

-- ESSEC
    ('d0000000-0000-0000-0000-000000000014', 'uid_user_26', 'school', '2021-09-01', '2024-06-30', 4.0,
    'L''ESSEC offre une formation de qualité en commerce et management. Le campus de Cergy est moderne et bien équipé. Les partenariats avec les entreprises sont nombreux et facilitent les stages. La communauté ESSEC est très active et solidaire. Les échanges internationaux sont une vraie valeur ajoutée.',
    'Bonne école de commerce avec de vrais partenariats entreprises', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000015', 'uid_user_27', 'school', '2021-09-01', '2024-06-30', 3.5,
    'Bonne école mais certains aspects de la formation manquent de profondeur. Les cours en finance sont excellents. L''administration est parfois lente et peu réactive. Le réseau alumni est actif et utile pour trouver des opportunités. La vie étudiante est riche avec de nombreux clubs et associations.',
    'Points forts en finance, administration perfectible', FALSE, 'published', NOW(), NOW()),

-- Télécom Paris
    ('d0000000-0000-0000-0000-000000000016', 'uid_user_31', 'school', '2021-09-01', '2024-06-30', 4.5,
    'Télécom Paris est une excellente école pour se spécialiser dans les télécommunications et l''informatique. Les enseignants sont des chercheurs de haut niveau. Les projets sont ambitieux et formateurs. Le réseau dans le secteur tech est très dense. Les débouchés sont excellents avec un taux d''insertion quasi parfait.',
    'Incontournable pour les télécoms et l''informatique', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000017', 'uid_user_32', 'school', '2021-09-01', '2024-06-30', 4.0,
    'Très bonne formation technique avec une ouverture sur la recherche appréciable. Les cours sont exigeants mais de qualité. La collaboration avec l''Institut Polytechnique de Paris apporte des ressources supplémentaires. L''ambiance entre étudiants est studieuse et compétitive saine.',
    'Formation technique exigeante ouverte sur la recherche', FALSE, 'published', NOW(), NOW()),

-- INSA Lyon
    ('d0000000-0000-0000-0000-000000000018', 'uid_user_36', 'school', '2021-09-01', '2024-06-30', 4.0,
    'L''INSA Lyon est une excellente école d''ingénieurs publique avec une formation très solide. L''ambiance sur le campus est conviviale et multiculturelle. Les cursus sont variés et permettent une spécialisation progressive. Lyon est une ville dynamique idéale pour les stages. Le rapport qualité-prix est excellent comparé aux grandes écoles privées.',
    'Excellent rapport qualité-prix pour une école d''ingénieurs', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000019', 'uid_user_37', 'school', '2021-09-01', '2024-06-30', 3.5,
    'Bonne école d''ingénieurs avec une formation complète. Certains départements sont plus reconnus que d''autres. La vie associative est très développée. L''administration est parfois lourde. Les relations avec les entreprises sont bonnes notamment grâce au tissu industriel lyonnais.',
    'Bonne formation mais disparités entre départements', FALSE, 'published', NOW(), NOW()),

-- EDHEC
    ('d0000000-0000-0000-0000-000000000020', 'uid_user_41', 'school', '2021-09-01', '2024-06-30', 4.0,
    'L''EDHEC est reconnue pour son excellence en finance. La formation est très orientée marché et pratique. Les professeurs sont souvent des praticiens qui apportent une vraie expérience terrain. Le campus de Lille est agréable. Le réseau dans le secteur financier est très puissant.',
    'La référence en finance avec des praticiens au top', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000021', 'uid_user_42', 'school', '2021-09-01', '2024-06-30', 3.5,
    'Bonne école de commerce avec une spécialisation finance appréciable. Certains cours sont redondants. L''ambiance est compétitive ce qui peut être pesant. Les stages sont facilités par le réseau. La vie étudiante à Lille est agréable et moins chère qu''à Paris.',
    'Spécialisation finance solide, ambiance compétitive', FALSE, 'published', NOW(), NOW()),

-- Mines ParisTech
    ('d0000000-0000-0000-0000-000000000022', 'uid_user_46', 'school', '2021-09-01', '2024-06-30', 5.0,
    'Mines ParisTech est tout simplement l''une des meilleures écoles d''ingénieurs en France. La sélection est draconienne mais les étudiants qui y entrent sont d''un niveau exceptionnel. Les cours sont d''une rigueur mathématique impressionnante. Le réseau Corps des Mines est extrêmement puissant. Les débouchés sont parmi les meilleurs du marché.',
    'La crème des écoles d''ingénieurs françaises', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000023', 'uid_user_47', 'school', '2021-09-01', '2024-06-30', 4.5,
    'Formation d''exception avec des enseignants de renommée mondiale. L''environnement intellectuel est très stimulant. La charge de travail est intense mais justifiée par le niveau visé. Paris offre un cadre idéal pour les stages et rencontres professionnelles. Je ne regrette pas mon choix.',
    'Environnement intellectuel d''exception à Paris', FALSE, 'published', NOW(), NOW()),

-- EPITA → Capgemini
    ('d0000000-0000-0000-0000-000000000101', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage de fin d''études chez Capgemini dans l''équipe data engineering. Les missions étaient variées et techniques. L''encadrement était professionnel et bienveillant. L''ambiance dans l''équipe était excellente. Bonne introduction au monde du conseil IT. Je recommande Capgemini pour un premier stage en sortie d''école.',
    'Super introduction au conseil IT chez Capgemini', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000102', 'uid_user_02', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage correct chez Capgemini mais les missions manquaient parfois d''intérêt. La bureaucratie interne est importante. Les collègues sont sympas et disponibles. La rémunération est dans la moyenne. Bonne expérience pour comprendre le fonctionnement d''un grand groupe de conseil.',
    'Expérience correcte mais missions inégales', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000103', 'uid_user_03', 'internship', '2022-04-01', '2022-09-30', 4.5,
    'Excellent stage chez Capgemini sur un projet de transformation digitale pour un client du CAC40. Les responsabilités données sont importantes pour un stagiaire. L''équipe est dynamique et les technologies utilisées sont modernes. Très bonne expérience qui m''a permis d''avoir une offre d''emploi à la fin.',
    'Projet CAC40 avec de vraies responsabilités', FALSE, 'published', NOW(), NOW()),

-- EPITA → Thales
    ('d0000000-0000-0000-0000-000000000104', 'uid_user_04', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Thales dans le département cybersécurité. Les missions étaient passionnantes et en lien direct avec mon cursus EPITA. L''environnement de travail est très rigoureux ce qui est formateur. Les équipes sont expertes et disponibles pour répondre aux questions. Bonne expérience dans l''industrie de la défense.',
    'Cybersécurité et défense au cœur du stage', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000105', 'uid_user_05', 'internship', '2024-02-01', '2024-07-31', 3.5,
    'Stage chez Thales intéressant mais la bureaucratie est parfois étouffante. Les processus de validation sont très longs. Les missions techniques sont de qualité. L''accès aux informations est limité par les contraintes de sécurité. Bonne entreprise pour quelqu''un qui souhaite évoluer dans le secteur défense.',
    'Missions techniques de qualité malgré la bureaucratie', FALSE, 'published', NOW(), NOW()),

-- EPITA → Orange
    ('d0000000-0000-0000-0000-000000000106', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-06-01', '2022-08-31', 3.5,
    'Stage de 3 mois chez Orange dans l''équipe infrastructure réseau. Mission intéressante mais trop courte pour vraiment s''impliquer. L''équipe était accueillante. L''environnement grand groupe peut être pesant pour quelqu''un habitué au rythme école. Bonne découverte du secteur télécom.',
    'Découverte du télécom mais stage trop court', FALSE, 'published', NOW(), NOW()),

-- EPITECH → Capgemini
    ('d0000000-0000-0000-0000-000000000107', 'uid_user_06', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Alternance chez Capgemini en développement web. Très bonne expérience avec de vraies responsabilités dès le début. L''équipe est jeune et dynamique. Les technologies utilisées sont récentes. Capgemini investit vraiment dans la formation de ses alternants. Je recommande pour une première expérience professionnelle longue.',
    'Alternance enrichissante avec de vraies responsabilités', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000108', 'uid_user_07', 'internship', '2023-04-01', '2023-09-30', 3.0,
    'Stage chez Capgemini décevant par rapport aux attentes. Les missions étaient moins techniques que prévu. Beaucoup de réunions peu productives. L''encadrement était inégal selon les managers. La rémunération est correcte. Bonne expérience pour comprendre le fonctionnement d''une SSII.',
    'Décevant techniquement, beaucoup de réunions', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000109', 'uid_user_08', 'internship', '2022-04-01', '2022-09-30', 4.5,
    'Excellente alternance chez Capgemini sur un projet IoT innovant. Les missions étaient variées et challengeantes. L''équipe m''a vraiment intégré et fait confiance. Les outils et technologies sont à la pointe. Capgemini est une bonne entreprise pour démarrer sa carrière dans le conseil tech.',
    'Projet IoT innovant avec une vraie intégration', FALSE, 'published', NOW(), NOW()),

-- EPITECH → Thales
    ('d0000000-0000-0000-0000-000000000110', 'uid_user_09', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Thales sur le développement d''un système embarqué. Missions très techniques et enrichissantes. L''environnement de travail est sérieux et structuré. Les ingénieurs Thales sont des experts avec qui il est très formateur de travailler. Bonne expérience pour un profil informatique.',
    'Système embarqué et expertise technique au rendez-vous', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000111', 'uid_user_10', 'internship', '2024-02-01', '2024-07-31', 3.5,
    'Stage correct chez Thales. Les processus internes sont très rigides ce qui ralentit les initiatives. Les missions sont intéressantes d''un point de vue technique. L''équipe est compétente. La rémunération est dans la moyenne haute pour un stage. Bonne entreprise pour ceux qui aiment les environnements structurés.',
    'Environnement structuré, processus rigides', FALSE, 'published', NOW(), NOW()),

-- EPITECH → Orange
    ('d0000000-0000-0000-0000-000000000112', 'uid_user_06', 'internship', '2022-06-01', '2022-08-31', 4.0,
    'Stage chez Orange sur un projet de développement d''API. Missions bien cadrées et intéressantes. L''équipe est bienveillante avec les stagiaires. Les outils et méthodes agiles sont bien implémentés. Bonne découverte du secteur télécom et des enjeux liés aux infrastructures réseau.',
    'Développement API dans un cadre agile bienveillant', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000113', 'uid_user_07', 'internship', '2022-06-01', '2022-08-31', 3.5,
    'Stage chez Orange convenable mais sans grande surprise. Les processus grands groupes sont pesants. Les missions sont intéressantes mais les décisions prennent du temps. L''ambiance dans l''équipe est agréable. Bonne entreprise pour comprendre les enjeux des télécommunications.',
    'Stage convenable dans un grand groupe télécom', FALSE, 'published', NOW(), NOW()),

-- Télécom Paris → Capgemini
    ('d0000000-0000-0000-0000-000000000114', 'uid_user_31', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Capgemini dans l''équipe data science. Les missions étaient en parfaite adéquation avec ma formation Télécom Paris. L''encadrement était excellent et les responsabilités importantes. Capgemini valorise vraiment les profils Télécom. Très bonne expérience qui m''a ouvert des portes.',
    'Data science chez Capgemini, parfait pour Télécom Paris', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000115', 'uid_user_32', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Bon stage chez Capgemini sur un projet de transformation numérique. Les missions sont variées. L''équipe est professionnelle. La culture d''entreprise est orientée performance. Bonne expérience en environnement conseil pour quelqu''un sortant d''une école d''ingénieurs.',
    'Transformation numérique dans un environnement performant', FALSE, 'published', NOW(), NOW()),

-- Télécom Paris → Thales
    ('d0000000-0000-0000-0000-000000000116', 'uid_user_33', 'internship', '2023-02-01', '2023-07-31', 4.5,
    'Excellent stage chez Thales dans le domaine des systèmes de communication. Les missions correspondent parfaitement au cursus Télécom Paris. L''expertise des ingénieurs Thales est impressionnante. L''environnement de recherche et développement est très stimulant. Je recommande vivement pour les profils télécoms.',
    'Systèmes de communication, idéal pour un profil Télécom', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000117', 'uid_user_34', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Thales enrichissant d''un point de vue technique. Les projets sont d''envergure et les enjeux importants. L''environnement est très sécurisé ce qui implique des contraintes. L''équipe est compétente et l''encadrement de qualité. Bonne expérience dans l''industrie de la défense et des technologies critiques.',
    'Projets d''envergure dans un environnement sécurisé', FALSE, 'published', NOW(), NOW()),

-- Télécom Paris → Orange
    ('d0000000-0000-0000-0000-000000000118', 'uid_user_35', 'internship', '2023-06-01', '2023-08-31', 4.0,
    'Stage chez Orange Labs sur un projet de recherche en intelligence artificielle appliquée aux réseaux. Mission très en lien avec ma formation à Télécom Paris. L''environnement de recherche est stimulant. Les chercheurs sont passionnés et disponibles. Excellente introduction au monde de la R&D télécom.',
    'IA appliquée aux réseaux chez Orange Labs', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000119', 'uid_user_31', 'internship', '2022-06-01', '2022-08-31', 3.5,
    'Stage chez Orange dans l''équipe architecture réseau. Mission intéressante mais l''environnement grand groupe peut être lourd. Les processus de validation sont longs. L''équipe est néanmoins accueillante et professionnelle. Bonne expérience pour comprendre les enjeux des opérateurs télécom.',
    'Architecture réseau dans un grand groupe parfois lourd', FALSE, 'published', NOW(), NOW()),

-- HEC → BNP Paribas
    ('d0000000-0000-0000-0000-000000000120', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage de 6 mois chez BNP Paribas en corporate finance. Les missions sont très techniques et formatrices. L''environnement est exigeant mais c''est ce qu''on attend d''un stage en banque d''investissement. Les collègues sont brillants et le réseau constitué est précieux. Indispensable pour une carrière en finance.',
    'Corporate finance chez BNP, indispensable pour la finance', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000121', 'uid_user_12', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Bon stage chez BNP Paribas en structuration. Missions variées et exposure à des deals réels. La culture de travail est intense avec de longues journées. L''encadrement est professionnel. BNP est une très bonne porte d''entrée dans la finance pour les profils HEC.',
    'Structuration et deals réels, porte d''entrée idéale', FALSE, 'published', NOW(), NOW()),

-- HEC → Société Générale
    ('d0000000-0000-0000-0000-000000000122', 'uid_user_13', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Société Générale en marchés financiers. Expérience immersive dans un environnement très dynamique. Les missions sont en prise directe avec les marchés. L''ambiance trading floor est unique. La courbe d''apprentissage est très raide mais très enrichissante.',
    'Immersion totale sur les marchés financiers', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000123', 'uid_user_14', 'internship', '2023-02-01', '2023-07-31', 3.5,
    'Stage correct à la Société Générale mais les heures de travail sont très longues. Les missions sont intéressantes. L''ambiance est compétitive. La banque offre de bonnes opportunités de carrière pour les profils HEC. La rémunération est attractive pour un stage.',
    'Bonnes missions mais heures très longues', FALSE, 'published', NOW(), NOW()),

-- HEC → LVMH
    ('d0000000-0000-0000-0000-000000000124', 'uid_user_15', 'internship', '2024-01-01', '2024-06-30', 5.0,
    'Stage exceptionnel chez LVMH dans l''équipe développement international. L''univers du luxe est fascinant et les projets ambitieux. Les responsabilités confiées sont importantes pour un stagiaire. Le réseau LVMH est très prisé. Une expérience qui ouvre toutes les portes dans le secteur du luxe et au-delà.',
    'Développement international dans l''univers du luxe', FALSE, 'published', NOW(), NOW()),

-- HEC → L'Oréal
    ('d0000000-0000-0000-0000-000000000125', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-06-01', '2022-08-31', 4.5,
    'Stage chez L''Oréal en stratégie marketing. Missions très enrichissantes avec une vraie exposition internationale. L''entreprise est très bien organisée et les stagiaires sont bien intégrés. La culture d''entreprise est positive. Excellente expérience pour comprendre le marketing dans un groupe mondial.',
    'Stratégie marketing avec une exposition internationale', FALSE, 'published', NOW(), NOW()),

-- ESSEC → BNP Paribas
    ('d0000000-0000-0000-0000-000000000126', 'uid_user_26', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage à BNP Paribas en gestion d''actifs. Les missions sont sérieuses et formatrices. L''environnement est professionnel. BNP est une bonne entreprise pour un premier stage en finance pour un profil ESSEC. Le réseau interne est très développé et utile pour la suite de carrière.',
    'Gestion d''actifs sérieuse pour un profil ESSEC', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000127', 'uid_user_27', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage correct à BNP Paribas. Les processus internes sont complexes. Les missions sont intéressantes mais l''autonomie est limitée. L''équipe est professionnelle. Bonne expérience pour comprendre le fonctionnement d''une grande banque française. La rémunération est dans la moyenne.',
    'Processus complexes et autonomie limitée', FALSE, 'published', NOW(), NOW()),

-- ESSEC → Société Générale
    ('d0000000-0000-0000-0000-000000000128', 'uid_user_28', 'internship', '2023-02-01', '2023-07-31', 4.5,
    'Excellent stage à la Société Générale en private equity. Les deals analysés sont passionnants. L''équipe est très compétente et l''encadrement de qualité. La culture de la performance est présente mais saine. Très bonne expérience pour quelqu''un qui souhaite évoluer dans la finance d''entreprise.',
    'Private equity passionnant avec une équipe compétente', FALSE, 'published', NOW(), NOW()),

-- ESSEC → LVMH
    ('d0000000-0000-0000-0000-000000000129', 'uid_user_29', 'internship', '2024-01-01', '2024-06-30', 4.5,
    'Stage fantastique chez LVMH dans le pôle stratégie. L''univers du luxe est passionnant et l''entreprise est bien gérée. Les projets confiés ont un impact réel. L''ambiance est positive et professionnelle. Le réseau LVMH ouvre beaucoup de portes dans le secteur du luxe. Je recommande vivement.',
    'Stratégie luxe avec un impact réel sur les projets', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000130', 'uid_user_30', 'internship', '2024-01-01', '2024-06-30', 4.0,
    'Bon stage chez LVMH en développement commercial. L''environnement luxe est stimulant. Les responsabilités sont réelles. L''entreprise est très structurée. L''accès aux différentes maisons est une vraie richesse. Bonne expérience pour comprendre les spécificités du management dans le luxe.',
    'Développement commercial dans un groupe luxe structuré', FALSE, 'published', NOW(), NOW()),

-- ESSEC → L'Oréal
    ('d0000000-0000-0000-0000-000000000131', 'uid_user_26', 'internship', '2022-06-01', '2022-08-31', 4.0,
    'Stage chez L''Oréal en marketing produit. Missions intéressantes avec une vraie approche internationale. L''entreprise valorise les profils des grandes écoles de commerce. L''ambiance est dynamique et positive. Bonne introduction au marketing dans le secteur de la beauté.',
    'Marketing produit beauté avec une vraie dimension internationale', FALSE, 'published', NOW(), NOW()),

-- EDHEC → BNP Paribas
    ('d0000000-0000-0000-0000-000000000132', 'uid_user_41', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage à BNP Paribas en risk management. Très bonne expérience pour un profil EDHEC spécialisé en finance. Les missions sont techniques et en lien direct avec mes cours. L''équipe est expérimentée et l''encadrement solide. BNP Paribas offre une vraie culture de la rigueur financière.',
    'Risk management rigoureux pour un profil EDHEC finance', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000133', 'uid_user_42', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage BNP Paribas convenable. Les missions manquent parfois d''ambition pour un profil de grande école. L''environnement est très corporate. L''équipe est professionnelle. Bonne expérience pour découvrir la gestion des risques en banque. La rémunération est correcte.',
    'Missions peu ambitieuses pour un profil grande école', FALSE, 'published', NOW(), NOW()),

-- EDHEC → Société Générale
    ('d0000000-0000-0000-0000-000000000134', 'uid_user_43', 'internship', '2023-02-01', '2023-07-31', 4.5,
    'Excellent stage à la Société Générale en fixed income. Les marchés obligataires sont fascinants. L''équipe est très experte et l''apprentissage est intense. Les heures sont longues mais l''expérience en vaut la peine. Très bon tremplin pour une carrière en marchés financiers.',
    'Fixed income intense, tremplin idéal pour les marchés', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000135', 'uid_user_44', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Bon stage à la Société Générale en gestion de portefeuille. Missions techniques et enrichissantes. L''ambiance est compétitive mais stimulante. La Société Générale est une bonne banque pour un stage en finance quantitative pour un profil EDHEC. Je recommande pour les passionnés de finance.',
    'Gestion de portefeuille technique et stimulante', FALSE, 'published', NOW(), NOW()),

-- EDHEC → L'Oréal
    ('d0000000-0000-0000-0000-000000000136', 'uid_user_45', 'internship', '2023-06-01', '2023-08-31', 3.5,
    'Stage chez L''Oréal en contrôle de gestion. Mission intéressante mais moins stimulante que prévu. L''entreprise est bien organisée. Les équipes sont accueillantes. Bonne expérience pour découvrir le contrôle de gestion dans un grand groupe industriel. La culture d''entreprise est positive.',
    'Contrôle de gestion correct mais moins stimulant qu''espéré', FALSE, 'published', NOW(), NOW()),

-- CentraleSupélec → Airbus
    ('d0000000-0000-0000-0000-000000000137', 'uid_user_21', 'internship', '2023-03-01', '2023-08-31', 5.0,
    'Stage de rêve chez Airbus à Toulouse sur le programme A320neo. Les missions sont de haute technicité et les enjeux sont réels. L''environnement aéronautique est passionnant. Les ingénieurs Airbus sont des experts mondiaux. Travailler sur un programme aussi emblématique est une chance extraordinaire. Je recommande absolument.',
    'Programme A320neo, une chance extraordinaire', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000138', 'uid_user_22', 'internship', '2023-03-01', '2023-08-31', 4.5,
    'Excellent stage chez Airbus en ingénierie des systèmes. Les projets sont ambitieux et les responsabilités importantes. L''environnement est très international. Les équipes sont compétentes et l''encadrement de qualité. Airbus est une entreprise idéale pour un ingénieur CentraleSupélec.',
    'Ingénierie des systèmes dans un cadre international', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000139', 'uid_user_23', 'internship', '2022-03-01', '2022-08-31', 4.0,
    'Bon stage chez Airbus en simulation numérique. Les outils sont à la pointe de la technologie. L''environnement de travail est sérieux et rigoureux. Toulouse est une ville agréable pour un stage de 6 mois. Bonne expérience pour comprendre les enjeux de l''industrie aéronautique.',
    'Simulation numérique à la pointe chez Airbus Toulouse', FALSE, 'published', NOW(), NOW()),

-- CentraleSupélec → Thales
    ('d0000000-0000-0000-0000-000000000140', 'uid_user_24', 'internship', '2023-02-01', '2023-07-31', 4.5,
    'Stage chez Thales en ingénierie des systèmes de défense. Les projets sont classifiés et très techniques. L''environnement est exigeant. Les ingénieurs Thales sont parmi les meilleurs dans leur domaine. Très bonne expérience pour un profil CentraleSupélec souhaitant travailler dans la défense.',
    'Systèmes de défense classifiés et très techniques', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000141', 'uid_user_25', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Bon stage chez Thales sur un projet de radar. Les missions sont très techniques. L''environnement de travail est structuré. Les contraintes de sécurité limitent parfois la communication. L''expertise des équipes est remarquable. Bonne expérience pour un ingénieur souhaitant évoluer dans le secteur défense.',
    'Projet radar avec une expertise d''équipe remarquable', FALSE, 'published', NOW(), NOW()),

-- CentraleSupélec → Renault
    ('d0000000-0000-0000-0000-000000000142', 'uid_user_21', 'internship', '2022-03-01', '2022-08-31', 4.0,
    'Stage chez Renault sur le développement du véhicule électrique. Missions en lien avec les enjeux de la transition énergétique. L''équipe est passionnée par le futur de la mobilité. L''environnement automobile est en pleine transformation ce qui rend l''expérience très dynamique.',
    'Véhicule électrique et transition énergétique chez Renault', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000143', 'uid_user_22', 'internship', '2022-03-01', '2022-08-31', 3.5,
    'Stage chez Renault intéressant mais l''entreprise est en pleine restructuration ce qui crée de l''incertitude. Les missions sont correctes. L''équipe est compétente. Le secteur automobile est challengé par les nouvelles technologies. Bonne expérience pour comprendre les enjeux de l''industrie automobile française.',
    'Stage intéressant dans une entreprise en restructuration', FALSE, 'published', NOW(), NOW()),

-- CentraleSupélec → Capgemini
    ('d0000000-0000-0000-0000-000000000144', 'uid_user_23', 'internship', '2023-06-01', '2023-08-31', 4.0,
    'Stage chez Capgemini Engineering en simulation mécanique. Les missions sont techniques et variées. L''équipe est compétente. Capgemini Engineering est une bonne entreprise pour les profils ingénieurs. La culture du conseil apporte une vision différente de l''industrie. Bonne expérience globale.',
    'Simulation mécanique et vision conseil chez Capgemini', FALSE, 'published', NOW(), NOW()),

-- Mines ParisTech → Airbus
    ('d0000000-0000-0000-0000-000000000145', 'uid_user_46', 'internship', '2023-03-01', '2023-08-31', 5.0,
    'Stage exceptionnel chez Airbus sur le développement de nouveaux matériaux composites. Les missions sont à la frontière de la recherche et de l''industrie. L''environnement aéronautique est fascinant. Les ingénieurs Airbus sont passionnés et compétents. Une expérience qui confirme le prestige des Mines ParisTech.',
    'Matériaux composites à la frontière recherche-industrie', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000146', 'uid_user_47', 'internship', '2023-03-01', '2023-08-31', 4.5,
    'Excellent stage chez Airbus en optimisation des processus de fabrication. Les outils et méthodes sont innovants. L''équipe est internationale et très compétente. Les enjeux industriels sont importants. Toulouse est une belle ville pour un stage de 6 mois. Très bonne expérience.',
    'Optimisation de fabrication avec des méthodes innovantes', FALSE, 'published', NOW(), NOW()),

-- Mines ParisTech → Thales
    ('d0000000-0000-0000-0000-000000000147', 'uid_user_48', 'internship', '2023-02-01', '2023-07-31', 4.5,
    'Stage chez Thales Research & Technology sur des projets d''intelligence artificielle embarquée. L''environnement de recherche appliquée est idéal pour un profil Mines ParisTech. Les chercheurs sont des experts reconnus. Les projets ont un impact réel sur les systèmes de défense. Très enrichissant.',
    'IA embarquée pour la défense chez Thales R&T', FALSE, 'published', NOW(), NOW()),

-- Mines ParisTech → Renault
    ('d0000000-0000-0000-0000-000000000148', 'uid_user_49', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Renault en R&D sur les batteries pour véhicules électriques. Les enjeux de la transition énergétique sont au cœur des missions. L''équipe est jeune et motivée. L''accès aux laboratoires est une vraie richesse. Bonne expérience pour un ingénieur souhaitant contribuer à la mobilité du futur.',
    'R&D batteries électriques avec accès aux laboratoires', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000149', 'uid_user_50', 'internship', '2023-02-01', '2023-07-31', 3.5,
    'Stage chez Renault intéressant mais l''organisation interne est parfois chaotique. Les missions sont bonnes. L''équipe est compétente. Les enjeux de la transformation vers l''électrique sont passionnants. Renault est une entreprise en pleine mutation ce qui peut être déstabilisant mais formateur.',
    'Transformation électrique passionnante mais organisation chaotique', FALSE, 'published', NOW(), NOW()),

-- Mines ParisTech → Capgemini
    ('d0000000-0000-0000-0000-000000000150', 'uid_user_46', 'internship', '2022-06-01', '2022-08-31', 4.0,
    'Stage chez Capgemini Invent en stratégie et innovation. Les missions sont à l''interface entre conseil et ingénierie. L''équipe est brillante. Les projets sont variés et stimulants. Bonne expérience pour un profil Mines ParisTech souhaitant explorer le conseil stratégique avant de s''orienter vers l''industrie.',
    'Stratégie et innovation à l''interface conseil-ingénierie', FALSE, 'published', NOW(), NOW()),

-- INSA Lyon → Airbus
    ('d0000000-0000-0000-0000-000000000151', 'uid_user_36', 'internship', '2023-03-01', '2023-08-31', 4.5,
    'Stage chez Airbus à Toulouse en ingénierie de production. Les missions sont concrètes et en lien direct avec la chaîne de fabrication. L''environnement aéronautique est stimulant. Les équipes Airbus sont accueillantes avec les stagiaires INSA. Très bonne expérience industrielle.',
    'Ingénierie de production sur la chaîne aéronautique', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000152', 'uid_user_37', 'internship', '2023-03-01', '2023-08-31', 4.0,
    'Bon stage chez Airbus en qualité et amélioration continue. Les outils lean manufacturing sont bien implémentés. L''équipe est professionnelle. L''INSA Lyon est très bien perçue chez Airbus. Bonne expérience pour comprendre les processus industriels dans l''aéronautique.',
    'Lean manufacturing et amélioration continue chez Airbus', FALSE, 'published', NOW(), NOW()),

-- INSA Lyon → Thales
    ('d0000000-0000-0000-0000-000000000153', 'uid_user_38', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Stage chez Thales en électronique embarquée. Les missions sont techniques et formatrices. L''environnement est rigoureux. Les équipes sont expertes dans leur domaine. Bonne expérience pour un profil INSA souhaitant évoluer dans le secteur de la défense et des systèmes embarqués.',
    'Électronique embarquée dans un environnement rigoureux', FALSE, 'published', NOW(), NOW()),

-- INSA Lyon → Renault
    ('d0000000-0000-0000-0000-000000000154', 'uid_user_39', 'internship', '2023-02-01', '2023-07-31', 3.5,
    'Stage chez Renault en génie mécanique. Les missions sont intéressantes mais l''entreprise est en pleine restructuration. L''équipe est compétente. Les enjeux de l''électrification sont au cœur des discussions. Bonne expérience pour comprendre les défis de l''industrie automobile française.',
    'Génie mécanique dans une industrie automobile en mutation', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000000155', 'uid_user_40', 'internship', '2023-02-01', '2023-07-31', 4.0,
    'Bon stage chez Renault sur le développement de nouveaux procédés de fabrication. Les missions sont concrètes. L''équipe est dynamique et motivée par la transformation électrique. L''environnement industriel est stimulant. Bonne expérience pour un profil génie mécanique de l''INSA Lyon.',
    'Nouveaux procédés de fabrication pour l''électrique', FALSE, 'published', NOW(), NOW()),

-- INSA Lyon → Capgemini
    ('d0000000-0000-0000-0000-000000000156', 'uid_user_36', 'internship', '2022-06-01', '2022-08-31', 3.5,
    'Stage chez Capgemini Engineering en modélisation numérique. Les missions sont correctes mais moins techniques que prévu. L''équipe est sympathique. L''environnement conseil est différent de l''industrie. Bonne découverte du secteur du conseil en ingénierie pour un profil INSA.',
    'Modélisation numérique, découverte du conseil en ingénierie', FALSE, 'published', NOW(), NOW());