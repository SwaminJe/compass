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

-- Reviews for additional schools
    ('d0000000-0000-0000-0000-000000000024', 'uid_user_01', 'school', '2020-09-01', '2024-06-30', 4.5, 'L''École polytechnique, surnommée l''X, est la plus prestigieuse des écoles d''ingénieurs en France. Elle offre une formation scientifique de très haut niveau, pluridisciplinaire et ouverte sur l''international. Les élèves bénéficient d''un encadrement exceptionnel et d''un accès privilégié aux plus grands laboratoires de recherche mondiaux. C''est l''excellence académique par excellence.', 'L''excellence scientifique', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000025', 'uid_user_02', 'school', '2020-09-01', '2024-06-30', 4.8, 'L''ENS Lyon est un établissement d''élite dédié à l''enseignement supérieur et à la recherche. Elle forme des futurs chercheurs, professeurs et hauts fonctionnaires dans un environnement intellectuel stimulant. La proximité avec les laboratoires de recherche permet aux étudiants de s''initier très tôt à la démarche scientifique. Un véritable paradis pour ceux qui se destinent à une carrière académique de haut vol.', 'Recherche de haut niveau', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000026', 'uid_user_03', 'school', '2020-09-01', '2024-06-30', 4.6, 'L''ISAE-SUPAERO est la référence mondiale pour l''enseignement supérieur dans le domaine de l''aéronautique et de l''espace. Basée à Toulouse, l''école offre des programmes de pointe couvrant tous les aspects de la conception des aéronefs et des systèmes spatiaux. Les liens avec l''industrie (Airbus, Thales, CNES) sont exceptionnels, offrant des opportunités de stages et d''emplois uniques aux passionnés d''espace.', 'La tête dans les étoiles', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000027', 'uid_user_04', 'school', '2020-09-01', '2024-06-30', 4.4, 'L''ENSTA Paris forme des ingénieurs de haut niveau capables de concevoir, réaliser et diriger des systèmes industriels complexes. La formation est particulièrement reconnue dans les domaines de l''énergie, des transports et de l''ingénierie mathématique. Située sur le campus de l''Institut Polytechnique de Paris, elle offre un cadre d''études privilégié et une vie associative riche et dynamique.', 'Ingénieur polyvalent', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000028', 'uid_user_05', 'school', '2020-09-01', '2024-06-30', 4.7, 'L''École des Ponts ParisTech est historiquement la première école d''ingénieurs créée en France. Elle forme des cadres de haut niveau dans les domaines du génie civil, de l''urbanisme, de l''environnement et de la finance. La formation allie rigueur scientifique et vision stratégique pour répondre aux défis des transitions écologiques et numériques. Une école de référence pour bâtir le monde de demain.', 'Bâtisseur de demain', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000029', 'uid_user_06', 'school', '2020-09-01', '2024-06-30', 4.2, 'Audencia Business School est reconnue pour son approche humaine et innovante du management. Basée à Nantes, l''école se distingue par ses doubles diplômes ingénieur-manager et son engagement fort en faveur de la responsabilité sociétale des entreprises. La formation est ouverte sur le monde et favorise l''épanouissement personnel et professionnel des étudiants dans un cadre bienveillant.', 'Management responsable', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000030', 'uid_user_07', 'school', '2020-09-01', '2024-06-30', 4.3, 'Grenoble École de Management (GEM) est un leader reconnu dans le management de la technologie et de l''innovation. Située au cœur de l''écosystème grenoblois, l''école bénéficie de liens étroits avec les entreprises innovantes et les centres de recherche. La formation met l''accent sur l''entrepreneuriat et les nouvelles technologies, préparant les étudiants aux métiers de demain.', 'Innovation à Grenoble', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000031', 'uid_user_08', 'school', '2020-09-01', '2024-06-30', 4.1, 'SKEMA Business School propose une vision globale du business avec ses campus répartis sur plusieurs continents (France, USA, Chine, Brésil). L''école forme des managers agiles capables d''évoluer dans un environnement international complexe. La diversité culturelle et les opportunités de mobilité internationale sont les points forts de cette formation résolument tournée vers l''économie mondiale.', 'Business world', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000032', 'uid_user_09', 'school', '2020-09-01', '2024-06-30', 4.0, 'NEOMA Business School dispose d''un excellent réseau d''anciens et de partenaires entreprises, particulièrement dans les secteurs de l''audit et du conseil. Avec ses campus de Reims, Rouen et Paris, l''école offre une grande variété de spécialisations et favorise l''insertion professionnelle rapide de ses diplômés grâce à un accompagnement carrière personnalisé et de qualité.', 'Audit et Conseil', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000033', 'uid_user_10', 'school', '2020-09-01', '2024-06-30', 3.9, 'KEDGE Business School se distingue par son fort impact dans le Sud de la France et son expertise en management méditerranéen et maritime. L''école met l''accent sur le développement des "soft skills" et l''engagement associatif à travers ses programmes Pro-Act. C''est une école dynamique qui offre de nombreuses opportunités dans les domaines du marketing, de la logistique et du vin.', 'Management Méditerranéen', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000034', 'uid_user_21', 'school', '2020-09-01', '2024-06-30', 4.5, 'L''Université de Technologie de Compiègne (UTC) offre un modèle pédagogique unique en France, inspiré des universités américaines, où l''étudiant construit lui-même son parcours. La formation d''ingénieur est solide, très proche de l''industrie et favorise l''autonomie et l''esprit critique. C''est une école où la liberté d''apprendre se conjugue avec l''excellence technologique.', 'Ingénieur libre', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000035', 'uid_user_22', 'school', '2020-09-01', '2024-06-30', 4.4, 'IMT Atlantique est une grande école d''ingénieurs généraliste issue de la fusion entre Mines Nantes et Télécom Bretagne. Elle se positionne à la pointe de l''excellence numérique et des transitions énergétiques. Les campus de Brest, Nantes et Rennes offrent un cadre de vie exceptionnel et des plateformes de recherche de premier plan pour former les ingénieurs du futur.', 'Numérique et Energie', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000036', 'uid_user_23', 'school', '2020-09-01', '2024-06-30', 4.6, 'L''École nationale supérieure d''arts et métiers (Arts et Métiers) cultive une forte tradition de fraternité entre ses élèves, les Gadzarts. La formation est centrée sur le génie mécanique, industriel et énergétique, avec une approche très concrète de l''ingénierie. Le réseau des anciens est l''un des plus soudés et puissants de France, offrant une solidarité intergénérationnelle unique.', 'Gadzarts un jour', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000037', 'uid_user_24', 'school', '2020-09-01', '2024-06-30', 4.2, 'Toulouse Business School (TBS) est particulièrement reconnue pour son expertise en management aéronautique et spatial, bénéficiant de l''écosystème unique de la région toulousaine. L''école offre également des programmes d''excellence en audit, conseil et finance. Sa dimension internationale et sa recherche académique de haut niveau en font un choix privilégié pour les futurs managers.', 'Toulouse Business', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000038', 'uid_user_25', 'school', '2020-09-01', '2024-06-30', 4.1, 'Rennes School of Business se distingue par son caractère très international, avec une grande majorité de professeurs étrangers et des cours dispensés en anglais. L''école forme des managers "global-minded" capables de travailler partout dans le monde. Le campus est moderne et dynamique, favorisant les échanges interculturels et l''ouverture d''esprit des étudiants rennais.', 'Global Rennes', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000039', 'uid_user_26', 'school', '2020-09-01', '2024-06-30', 4.0, 'ICN Business School est membre de l''Alliance Artem, un partenariat original qui réunit art, ingénierie et management. Cette approche pluridisciplinaire favorise la créativité et l''innovation dans la formation des managers. Basée à Nancy et Paris, l''école prépare les étudiants à penser autrement et à relever les défis complexes du monde de l''entreprise avec agilité.', 'Créativité business', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000040', 'uid_user_27', 'school', '2020-09-01', '2024-06-30', 3.8, 'L''ECE Paris est une école d''ingénieurs spécialisée dans le numérique et les technologies digitales. La formation est très orientée vers la pratique et les projets, permettant une insertion professionnelle rapide dans les secteurs porteurs de la tech. L''école encourage l''esprit entrepreneurial et l''innovation logicielle à travers de nombreux partenariats avec des start-ups.', 'Digital Power', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000041', 'uid_user_28', 'school', '2020-09-01', '2024-06-30', 3.9, 'L''EFREI Paris est une école d''ingénieurs de référence pour les métiers du numérique et de l''informatique. La formation couvre tous les domaines de la tech, de la cybersécurité au big data en passant par le développement logiciel. L''école dispose d''un très bon réseau d''entreprises partenaires et favorise l''apprentissage et l''alternance pour une expérience terrain solide.', 'Expertise Tech', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000042', 'uid_user_29', 'school', '2020-09-01', '2024-06-30', 4.7, 'L''EM Lyon Business School cultive l''esprit d''entreprendre à travers son concept d''early makers. L''école forme des individus capables d''anticiper les changements et de transformer les idées en actions concrètes. Son campus dynamique et son rayonnement international en font une institution majeure pour former les leaders innovants et les entrepreneurs de demain.', 'L''esprit d''entreprendre', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000043', 'uid_user_30', 'school', '2020-09-01', '2024-06-30', 4.4, 'L''IESEG School of Management est reconnue pour son excellence académique et sa dimension internationale. Membre de l''Université Catholique de Lille, l''école prône des valeurs humaines fortes et un management éthique. La formation est exigeante et rigoureuse, avec une forte composante recherche, préparant les étudiants à devenir des acteurs du changement positif dans le monde.', 'Changer le monde', FALSE, 'published', NOW(), NOW()),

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

-- EPITA → New Companies (Restoring connections)
    ('d0000000-0000-0000-0000-000000000201', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-09-01', '2024-03-01', 5.0, 'Stage incroyable chez Mistral AI en plein boom de l''IA générative. J''ai pu travailler sur des modèles de pointe avec une équipe de chercheurs et d''ingénieurs exceptionnels. L''ambiance est celle d''une scale-up ultra-dynamique où tout va très vite. C''est l''endroit idéal pour être au cœur de la révolution technologique actuelle.', 'IA générative au sommet', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000202', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-01-01', '2023-07-01', 4.5, 'Alan a une culture d''entreprise unique basée sur la transparence radicale et l''absence de managers. C''est très responsabilisant et sain. Les missions en ingénierie logicielle sont stimulantes et on sent un vrai impact sur le produit au quotidien. Une expérience humaine et professionnelle marquante.', 'Assurance santé et bien-être', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000203', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-09-01', '2023-03-01', 4.0, 'Doctolib est une véritable machine de guerre technologique. Les processus sont très huilés et l''on apprend énormément sur la scalabilité d''une plateforme e-santé. L''équipe technique est de très haut niveau. C''est formateur, exigeant et gratifiant de travailler sur un service utilisé par des millions de personnes.', 'Scale-up e-santé', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000204', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-01-01', '2022-07-01', 4.5, 'Google Paris est le rêve pour tout ingénieur informatique. Les bureaux sont incroyables, les collègues sont parmi les plus brillants du monde et les ressources techniques sont illimitées. Le stage de Software Engineer permet de travailler sur des problématiques complexes à très grande échelle.', 'Software Engineer at Google', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000205', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2021-09-01', '2022-03-01', 4.0, 'Microsoft offre un environnement de travail très professionnel et extrêmement bienveillant. Le Cloud Engineering sur Azure est passionnant. On est très bien encadré et les perspectives d''apprentissage sont vastes. C''est une excellente école pour acquérir des méthodes de travail solides dans le cloud.', 'Cloud Engineering', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000206', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2021-01-01', '2021-07-01', 3.5, 'Amazon AWS est un environnement intense, très orienté données et résultats, mais extrêmement formateur. On apprend la rigueur opérationnelle et l''excellence technique. Le rôle de DevOps permet de toucher à de nombreux services et de comprendre l''infrastructure à l''échelle mondiale.', 'DevOps at AWS', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000207', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2020-09-01', '2021-03-01', 4.0, 'Airbus propose une immersion totale dans le monde passionnant de l''aéronautique. Travailler sur les systèmes embarqués des avions est un défi technique constant. On découvre la complexité des certifications et la rigueur nécessaire dans l''industrie. Une expérience solide pour un futur ingénieur.', 'Systèmes embarqués', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000208', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2020-01-01', '2020-07-01', 4.5, 'La BNP Paribas met la technologie au service de la finance mondiale. Le stage en Fintech interne permet de travailler sur des problématiques de rapidité et de sécurité critiques. L''environnement est stimulant et l''on apprend beaucoup sur le fonctionnement des marchés financiers modernes.', 'Fintech interne', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000209', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2019-09-01', '2020-03-01', 4.0, 'L''Oréal mène une transformation digitale impressionnante dans le secteur de la beauté. En tant que Data Scientist stagiaire, j''ai pu travailler sur des algorithmes de recommandation personnalisée. L''ambiance est créative, internationale et très dynamique. C''est un secteur inattendu mais passionnant pour la tech.', 'Data Scientist', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000210', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2019-01-01', '2019-07-01', 3.5, 'Vinci est au croisement des infrastructures physiques et du numérique. Le rôle de BIM Manager permet de voir comment la data transforme le secteur de la construction. C''est un milieu très concret où l''on voit le résultat de son travail sur le terrain. L''encadrement était de qualité.', 'BIM Manager', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000211', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2018-09-01', '2019-03-01', 4.0, 'Stellantis prépare activement l''avenir de l''automobile électrique et connectée. Le stage en Embedded Software m''a permis de travailler sur les nouveaux systèmes d''info-divertissement. C''est un secteur en pleine mutation technologique très intéressant pour un profil informatique ou électronique.', 'Embedded Software', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000212', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2018-01-01', '2018-07-01', 4.5, 'Decathlon est une entreprise où sport et innovation technologique font bon ménage. Le développement Fullstack se fait dans une ambiance détendue mais très pro. On est encouragé à prendre des initiatives et à tester de nouvelles idées. Une culture d''entreprise très positive et inspirante.', 'Fullstack Developer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000213', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2017-09-01', '2018-03-01', 4.0, 'BlaBlaCar est l''exemple type de la réussite de l''économie collaborative à la française. En tant que Backend Engineer, j''ai travaillé sur l''optimisation des trajets. L''esprit d''équipe est formidable et les valeurs de l''entreprise sont vécues au quotidien. Une très belle expérience en scale-up.', 'Backend Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000214', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2017-01-01', '2017-07-01', 3.5, 'OVHcloud est le leader du cloud souverain en Europe. Le stage en Infrastructure Engineer m''a fait découvrir les coulisses des datacenters. C''est très technique et on apprend énormément sur le réseau et la virtualisation. Une entreprise avec une forte culture technique et des défis de scalabilité réels.', 'Infrastructure Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000215', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2016-09-01', '2017-03-01', 4.5, 'Dassault Systèmes est la référence mondiale de la simulation 3D. Le stage de R&D Engineer permet d''allier mathématiques poussées et développement logiciel. On travaille sur des outils utilisés par les plus grands industriels. L''excellence scientifique est au cœur de l''entreprise.', 'R&D Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000216', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2016-01-01', '2016-07-01', 4.0, 'Dataiku démocratise la data science pour toutes les entreprises. Le rôle d''AI Specialist stagiaire consistait à aider les clients à construire leurs premiers modèles. L''outil est fantastique et l''équipe très pédagogue. C''est une scale-up en pleine expansion internationale très stimulante.', 'AI Specialist', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000217', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2015-09-01', '2016-03-01', 4.5, 'Qonto est la néobanque de référence pour les professionnels. En tant que Fintech Developer, j''ai participé à l''ajout de nouvelles fonctionnalités de paiement. La qualité de code et les processus de revue sont très rigoureux. C''est un excellent environnement pour apprendre les bonnes pratiques du métier.', 'Fintech Developer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000218', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2015-01-01', '2015-07-01', 4.0, 'ManoMano est le leader européen du e-commerce de bricolage. Le stage en Data Analyst m''a permis d''exploiter de gros volumes de données pour optimiser le catalogue. L''ambiance est très sympa et les bureaux sont magnifiques. Une entreprise qui a su garder son esprit start-up malgré sa croissance.', 'Data Analyst', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000219', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2014-09-01', '2015-03-01', 3.5, 'Mirakl propose des solutions de marketplace pour les plus grands retailers mondiaux. En tant que Software Engineer, j''ai travaillé sur les API de connexion des vendeurs. C''est techniquement riche et on comprend bien les enjeux de l''e-commerce moderne. L''équipe est jeune et dynamique.', 'Software Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000220', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2014-01-01', '2014-07-01', 4.0, 'Back Market est le champion de l''économie circulaire et du reconditionné. Le développement Web se fait dans une optique de durabilité et d''impact. On sent une vraie mission derrière le travail quotidien. L''équipe est passionnée et l''ambiance très internationale. Une super expérience tech et engagée.', 'Web Developer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000221', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0, 'Stage passionnant chez Société Générale au sein de l''équipe de recherche quantitative. J''ai pu appliquer mes connaissances théoriques sur des problématiques de valorisation de produits dérivés complexes. L''environnement est très exigeant techniquement et demande une grande rigueur mathématique et informatique.', 'Quantitative Developer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000222', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5, 'Immersion totale dans l''univers du luxe chez LVMH. En tant qu''E-commerce Manager stagiaire, j''ai contribué au lancement d''une nouvelle plateforme de vente en ligne. L''exigence de qualité et le souci du détail sont omniprésents. C''est une expérience formatrice unique au carrefour du digital et du prestige.', 'E-commerce Manager', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000223', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0, 'Renault se transforme radicalement pour devenir une "tech company" automobile. Mon stage sur le Software Defined Vehicle m''a permis de travailler sur l''intégration de nouvelles couches logicielles dans les futurs modèles. C''est un défi passionnant de voir l''automobile évoluer vers un objet connecté complexe.', 'Automotive Software', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000224', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5, 'Stage d''expertise en cybersécurité chez Thales. J''ai participé à des audits de sécurité sur des systèmes critiques et à la mise en place de protocoles de défense avancés. L''expertise des équipes est impressionnante et l''environnement de travail est très stimulant pour un passionné de sécurité informatique.', 'Cybersecurity Expert', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000225', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0, 'Le conseil stratégique chez Capgemini permet d''avoir une vision transverse des enjeux numériques des grandes entreprises. Mon stage consistait à accompagner un client dans sa migration vers le cloud. On apprend énormément sur la gestion de projet et la communication client en plus des aspects techniques.', 'IT Consultant', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000226', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 3.5, 'Stage orienté réseau 5G chez Orange. J''ai pu travailler sur le déploiement de nouvelles infrastructures et l''optimisation des performances du réseau mobile. C''est très concret et on comprend bien les enjeux technologiques et sociétaux liés à la connectivité haute performance actuelle. Équipe accueillante.', 'Network Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000227', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0, 'Airbus investit massivement dans l''aviation durable et les technologies vertes. En tant que Green Tech Engineer stagiaire, j''ai travaillé sur l''optimisation de la consommation énergétique des systèmes de bord. C''est gratifiant de mettre ses compétences au service de la transition écologique de l''aéronautique.', 'Green Tech Engineer', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000228', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5, 'Stage en finance de marché chez BNP Paribas. En tant qu''analyste financier, j''ai réalisé des modélisations complexes pour aider les traders dans leurs prises de décision. L''environnement est très rythmé et demande une grande réactivité ainsi qu''une parfaite maîtrise des outils d''analyse financière moderne.', 'Analyste financier', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000229', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0, 'L''Oréal mise sur le marketing digital pour renforcer son leadership mondial. Mon stage de Digital Analyst m''a permis d''exploiter les données de trafic pour optimiser les campagnes publicitaires en ligne. On travaille avec des outils de pointe et l''on voit immédiatement l''impact de ses recommandations.', 'Digital Analyst', FALSE, 'published', NOW(), NOW()),
    ('d0000000-0000-0000-0000-000000000230', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5, 'La Retail Tech chez Decathlon est en plein essor. Mon stage de Software Engineer m''a permis de développer de nouvelles fonctionnalités pour l''application mobile utilisée par les sportifs du monde entier. L''ambiance est formidable et l''on est encouragé à pratiquer le sport tout en innovant techniquement.', 'Software Engineer', FALSE, 'published', NOW(), NOW()),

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
    'Modélisation numérique, découverte du conseil en ingénierie', FALSE, 'published', NOW(), NOW()),

-- ============================================================
-- EPITA / Polytechnique / Audencia → Nouvelles entreprises
-- (reviews correspondant aux internship_reviews f101-115, f201-216
--  qui référençaient des review_id inexistants)
-- ============================================================

    ('d0000000-0000-0000-0000-000000001101', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 5.0,
    'Stage chez Google en tant que Software Engineer, une expérience exceptionnelle. Les projets sont à très fort impact et les équipes exigeantes mais bienveillantes. Le niveau technique est impressionnant et très formateur. Le réseau EPITA a clairement facilité l''accès à ce type d''opportunité.',
    'Une expérience exceptionnelle chez Google', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001102', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Microsoft sur des sujets Cloud Azure passionnants. L''équipe est experte et pédagogue. Les outils et la stack technique sont impressionnants. Bonne autonomie donnée rapidement sur des projets clients concrets.',
    'Cloud Azure et montée en compétence rapide', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001103', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez Amazon en tant que Business Analyst. Le rythme est soutenu et les objectifs ambitieux. L''équipe est internationale et très professionnelle. Bonne expérience pour découvrir la culture data-driven du e-commerce.',
    'Immersion dans la culture data-driven d''Amazon', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001104', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-09-01', '2023-08-31', 4.5,
    'Alternance chez Airbus en tant que Data Engineer sur des pipelines de données industrielles. Les missions sont concrètes et bien encadrées. L''équipe est disponible et pédagogue. Très bonne expérience pour allier informatique et aéronautique.',
    'Data Engineering au service de l''industrie aéronautique', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001105', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez BNP Paribas en tant que DevOps Intern. Les missions sur l''industrialisation des déploiements sont stimulantes. L''équipe est compétente et accueillante. Bonne découverte du monde bancaire côté infrastructure technique.',
    'DevOps bancaire, une infrastructure exigeante', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001106', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez L''Oréal en tant que 3D Developer pour des projets de visualisation produit. Les missions sont créatives et techniques à la fois. L''équipe est bienveillante. Bonne expérience à l''intersection de la tech et du marketing.',
    '3D et visualisation produit chez L''Oréal', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001107', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Vinci en tant que Backend Engineer sur des outils internes de gestion de chantier. Les missions sont concrètes et bien cadrées. L''équipe technique est solide. Bonne expérience pour découvrir la tech dans le secteur du BTP.',
    'Backend engineering au service du BTP', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001108', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Stellantis en tant que Game Developer Intern sur des outils de simulation. Les missions sont originales et techniques. L''équipe est motivée et ouverte aux idées des stagiaires. Très bonne expérience.',
    'Simulation et développement au service de l''automobile', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001109', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-09-01', '2023-08-31', 4.0,
    'Alternance chez Decathlon en tant que Full Stack Developer sur des outils e-commerce internes. Les missions sont variées et formatrices. L''équipe est conviviale. Bonne expérience pour progresser en développement web.',
    'Développement full stack au service du sport pour tous', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001110', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage chez Mistral AI en tant que Data Scientist. Le rythme est très soutenu et les attentes élevées pour une jeune pousse en forte croissance. L''équipe est brillante mais peu disponible pour l''encadrement. Expérience formatrice malgré tout.',
    'Rythme intense chez une licorne de l''IA', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001111', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez Alan en tant qu''ingénieur bio-informatique sur des sujets liés à la santé numérique. Les missions sont intéressantes et porteuses de sens. L''équipe est bienveillante. Bonne culture d''entreprise axée sur le bien-être.',
    'Santé numérique et bien-être au travail chez Alan', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001112', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2022-09-01', '2023-08-31', 4.5,
    'Alternance chez Doctolib en tant qu''IoT Developer sur des dispositifs connectés pour les cabinets médicaux. Les missions sont concrètes et à fort impact social. L''équipe est experte et à l''écoute. Excellente expérience.',
    'IoT au service de la e-santé chez Doctolib', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001113', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez Dataiku en tant que consultant cybersécurité sur la plateforme de data science. Les missions sont pointues et bien encadrées. L''équipe est experte. Bonne expérience pour un profil EPITA orienté sécurité.',
    'Cybersécurité appliquée à une plateforme data science', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001114', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 5.0,
    'Stage chez Mirakl en tant que Full Stack Developer sur la marketplace. Les missions sont stimulantes et l''autonomie donnée est très importante. L''équipe est brillante et bienveillante. Expérience excellente dans une scale-up en forte croissance.',
    'Excellente expérience full stack dans une scale-up', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001115', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 5.0,
    'Stage chez Back Market en tant que LLM Research Intern sur des projets liés à l''IA générative appliquée au reconditionné. Les missions sont passionnantes et à la pointe de la recherche. L''équipe est exceptionnelle. Expérience inoubliable.',
    'Recherche en IA générative au service de l''économie circulaire', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001201', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 5.0,
    'Stage chez Google en tant que Quant Research Intern. Les missions sont exigeantes et intellectuellement très stimulantes. L''équipe est composée de chercheurs brillants. Le prestige de Polytechnique a clairement facilité l''accès à ce stage.',
    'Recherche quantitative de haut niveau chez Google', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001202', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 5.0,
    'Stage chez Back Market en tant qu''AI Researcher sur des sujets de machine learning appliqué. Les missions sont ambitieuses et bien encadrées par des chercheurs expérimentés. Excellente expérience pour un profil Polytechnique.',
    'Machine learning appliqué à l''économie circulaire', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001203', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez OVHcloud en tant qu''assistant chef de produit. Les missions sont variées entre stratégie produit et suivi opérationnel. L''équipe est dynamique. Bonne expérience pour un profil Audencia orienté produit tech.',
    'Gestion produit dans le cloud souverain', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001204', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez LVMH en marketing sur des maisons de luxe prestigieuses. Les missions sont créatives et exigeantes. L''équipe est professionnelle et le prestige de la marque est un vrai atout pour l''employabilité. Bonne expérience pour un profil Audencia.',
    'Marketing dans l''univers du luxe chez LVMH', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001205', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez BNP Paribas en tant qu''IT Analyst. Les missions sont bien cadrées et l''équipe compétente. Bonne découverte des systèmes d''information bancaires pour un profil EPITA.',
    'Systèmes d''information bancaires, une bonne découverte', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001206', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Airbus en tant que Cloud Engineer Intern sur la migration d''applications industrielles vers le cloud. Les missions sont concrètes et formatrices. L''équipe est experte et disponible. Très bonne expérience.',
    'Migration cloud dans l''industrie aéronautique', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001207', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez L''Oréal en tant que Cybersecurity Intern. Les missions couvrent l''audit et la sécurisation des systèmes d''information. L''équipe est rigoureuse et pédagogue. Bonne expérience pour un profil EPITA en cybersécurité.',
    'Sécurisation des systèmes d''information chez L''Oréal', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001208', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage chez Société Générale en tant que Junior Developer. Les missions sont correctes mais l''encadrement est parfois insuffisant faute de disponibilité de l''équipe. Bonne découverte du développement en environnement bancaire malgré tout.',
    'Développement bancaire, encadrement perfectible', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001209', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez Decathlon en tant que Data Analyst. Les missions sont concrètes et orientées business. L''équipe est conviviale et disponible. Bonne expérience pour un profil EPITA souhaitant allier data et retail.',
    'Data analyse au service du sport pour tous', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001210', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Renault en tant que Frontend Developer sur des outils internes de configuration véhicule. Les missions sont stimulantes et l''équipe très compétente. Très bonne expérience dans le secteur automobile.',
    'Développement frontend au service de la configuration véhicule', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001211', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez LVMH en tant qu''Assistant Product Manager sur des outils digitaux internes. Les missions sont variées et l''équipe professionnelle. Bonne expérience pour un profil EPITA curieux du secteur du luxe.',
    'Gestion produit digitale dans l''univers du luxe', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001212', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 3.5,
    'Stage chez BlaBlaCar en tant que Junior Consultant interne. Les missions sont intéressantes mais manquent parfois de clarté. L''équipe reste sympathique et accessible. Expérience correcte dans une entreprise à mission.',
    'Consulting interne chez un acteur du covoiturage', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001213', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez OVHcloud en tant que Marketing Data Analyst. Les missions allient data et marketing digital. L''équipe est dynamique et bienveillante. Bonne expérience pour un profil EPITA orienté data.',
    'Data au service du marketing chez un acteur du cloud', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001214', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.5,
    'Stage chez Dassault Systèmes en tant qu''Operations Intern sur des outils PLM. Les missions sont concrètes et bien encadrées. L''équipe est experte et disponible. Très bonne expérience dans le secteur du logiciel industriel.',
    'Opérations au service du PLM chez Dassault Systèmes', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001215', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez Qonto en tant que Full Stack Developer sur la plateforme bancaire pour PME. Les missions sont stimulantes et l''autonomie rapide. L''équipe est compétente et bienveillante. Bonne expérience dans une fintech en croissance.',
    'Développement full stack dans une fintech en croissance', FALSE, 'published', NOW(), NOW()),

    ('d0000000-0000-0000-0000-000000001216', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'internship', '2023-04-01', '2023-09-30', 4.0,
    'Stage chez ManoMano en tant que Backend Intern sur la marketplace bricolage. Les missions sont concrètes et bien cadrées. L''équipe est accueillante et data-driven. Bonne expérience dans une entreprise e-commerce en croissance.',
    'Backend au service d''une marketplace du bricolage', FALSE, 'published', NOW(), NOW());

-- ============================================================
-- SEED — Avis de démo pour le backoffice (pending / rejected)
-- ============================================================

INSERT INTO reviews (id, user_id, type, date_start, date_end, rating_global, content, title, anonymous, status,
                     rejection_reason, ai_decision, ai_decision_at, created_at, updated_at)
VALUES

-- Pending — personne désignée par sa fonction, sans nom (EPITA)
('d0000000-0000-0000-0000-000000000501', 'uid_user_02', 'school', '2022-09-01', '2023-06-30', 3.0,
 'Le responsable des stages n''était pas toujours très réactif, mais le reste de la formation était bien organisé.',
 'Bilan mitigé sur le suivi', FALSE, 'pending',
 'Désignation par fonction sans prénom ni nom, ambigu entre critique ciblée et générique.',
 'incertain', NOW(), NOW(), NOW()),

-- Pending — mélange contenu pertinent / hors-sujet (EPITECH)
('d0000000-0000-0000-0000-000000000502', 'tr10oRInMrWTIGIl4dtHG7yQZgp1', 'school', '2022-09-01', '2023-06-30', 3.5,
 'La formation en elle-même est solide. Sinon je viens de déménager dans un nouvel appartement, c''est sympa.',
 'Retour sur mon cursus', FALSE, 'pending',
 'Mélange de contenu pertinent et de contenu hors-sujet, dérive partielle.',
 'incertain', NOW(), NOW(), NOW()),

-- Rejected — critique d'une personne nommée (EPITA)
('d0000000-0000-0000-0000-000000000503', 'uid_user_50', 'school', '2022-09-01', '2023-06-30', 2.0,
 'M. Lefevre est un très mauvais enseignant, il n''explique jamais correctement ses cours.',
 'Un enseignant à éviter', FALSE, 'rejected',
 'Critique d''une personne nommée.',
 'rejete', NOW(), NOW(), NOW()),

-- Rejected — coordonnées personnelles (EPITECH)
('d0000000-0000-0000-0000-000000000504', 'uid_user_07', 'school', '2022-09-01', '2023-06-30', 4.0,
 'Pour plus d''infos sur cette formation, contactez-moi directement au 0612345678.',
 'Des questions ? Contactez-moi', FALSE, 'rejected',
 'Coordonnées personnelles présentes dans le texte.',
 'rejete', NOW(), NOW(), NOW());

UPDATE reviews
SET ai_decision = 'ok',
    ai_decision_at = created_at + (random() * interval '5 seconds')
WHERE ai_decision IS NULL;