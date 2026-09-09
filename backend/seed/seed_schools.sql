-- ============================================================
-- SEED SCHOOLS
-- 10 écoles françaises réelles
-- ============================================================
INSERT INTO
    schools (
        id,
        name,
        image,
        city,
        domains,
        description,
        key_points,
        rating_avg,
        review_count,
        created_at
    )
VALUES (
        'a0000000-0000-0000-0000-000000000001',
        'EPITA',
        'public/entityavatar/epita.jpeg',
        'Paris',
        ARRAY[
            'Informatique',
            'Intelligence Artificielle',
            'Cybersécurité'
        ],
        'École d''ingénieurs spécialisée en informatique et technologies du numérique.',
        ARRAY[
            'Pédagogie par projets très intensive',
            'Fort réseau dans le secteur tech',
            'Spécialisations reconnues en IA et cybersécurité',
            'Vie associative très développée'
        ],
        4.0,
        33,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000002',
        'EPITECH',
        'public/entityavatar/epitech.png',
        'Paris',
        ARRAY[
            'Informatique',
            'Innovation',
            'Entrepreneuriat'
        ],
        'École européenne d''informatique, connue pour son approche par projets.',
        ARRAY[
            'Apprentissage par l''auto-formation',
            'Forte culture entrepreneuriale',
            'Réseau international dans la tech',
            'Projets innovants et hackathons fréquents'
        ],
        3.83,
        3,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000003',
        'HEC Paris',
        'public/entityavatar/hec.png',
        'Jouy-en-Josas',
        ARRAY[
            'Management',
            'Finance',
            'Entrepreneuriat'
        ],
        'Grande école de commerce française, classée parmi les meilleures d''Europe.',
        ARRAY[
            'Réseau alumni exceptionnel',
            'Classement international de premier plan',
            'Forte culture entrepreneuriale',
            'Excellents débouchés en finance et conseil'
        ],
        4.0,
        3,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000004',
        'Sciences Po Paris',
        'public/entityavatar/sciencespo.jpeg',
        'Paris',
        ARRAY[
            'Sciences Politiques',
            'Relations Internationales',
            'Communication'
        ],
        'Institut d''études politiques de référence, formant aux carrières publiques et privées.',
        ARRAY[
            'Formation pluridisciplinaire unique',
            'Ouverture internationale forte',
            'Réseau puissant dans les sphères publiques et privées',
            'Diversité des profils étudiants'
        ],
        4.25,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000005',
        'CentraleSupélec',
        'public/entityavatar/centrale.png',
        'Gif-sur-Yvette',
        ARRAY[
            'Ingénierie',
            'Mathématiques',
            'Physique'
        ],
        'Grande école d''ingénieurs issue de la fusion de l''École Centrale Paris et de Supélec.',
        ARRAY[
            'Formation généraliste de très haut niveau',
            'Réseau Centrale très valorisé',
            'Excellence en mathématiques et physique',
            'Débouchés variés dans l''industrie et le conseil'
        ],
        4.25,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000006',
        'ESSEC Business School',
        'public/entityavatar/essec.png',
        'Cergy',
        ARRAY[
            'Commerce',
            'Finance',
            'Marketing'
        ],
        'Grande école de commerce avec un fort ancrage international.',
        ARRAY[
            'Fort ancrage international',
            'Spécialisation finance reconnue',
            'Partenariats nombreux avec les entreprises',
            'Campus moderne bien équipé'
        ],
        3.75,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000007',
        'Télécom Paris',
        'public/entityavatar/telecom.png',
        'Paris',
        ARRAY[
            'Télécommunications',
            'Informatique',
            'Réseaux'
        ],
        'Grande école d''ingénieurs spécialisée dans les technologies de l''information.',
        ARRAY[
            'Excellence en télécommunications et numérique',
            'Lien fort avec la recherche académique',
            'Réseau dense dans le secteur tech',
            'Taux d''insertion quasi parfait'
        ],
        4.25,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000008',
        'INSA Lyon',
        'public/entityavatar/insa.png',
        'Lyon',
        ARRAY[
            'Ingénierie',
            'Génie Civil',
            'Informatique'
        ],
        'Institut National des Sciences Appliquées de Lyon, école d''ingénieurs publique.',
        ARRAY[
            'École publique avec excellent rapport qualité-prix',
            'Campus multiculturel et convivial',
            'Formation pluridisciplinaire solide',
            'Fort tissu industriel lyonnais'
        ],
        3.75,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000009',
        'EDHEC Business School',
        'public/entityavatar/edhec.jpeg',
        'Lille',
        ARRAY[
            'Finance',
            'Management',
            'Droit des affaires'
        ],
        'École de commerce reconnue pour son excellence en finance et son réseau international.',
        ARRAY[
            'Référence en finance de marché',
            'Professeurs praticiens de haut niveau',
            'Réseau puissant dans le secteur financier',
            'Vie étudiante dynamique à Lille'
        ],
        3.75,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000010',
        'Mines ParisTech',
        'public/entityavatar/mines.png',
        'Paris',
        ARRAY[
            'Ingénierie',
            'Mathématiques Appliquées',
            'Énergie'
        ],
        'Grande école d''ingénieurs parmi les plus sélectives de France.',
        ARRAY[
            'Parmi les écoles les plus sélectives de France',
            'Corps des Mines au réseau exceptionnel',
            'Rigueur mathématique de très haut niveau',
            'Débouchés parmi les meilleurs du marché'
        ],
        4.75,
        2,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000011',
        'Polytechnique',
        'public/entityavatar/polytechnique.png',
        'Palaiseau',
        ARRAY['Sciences', 'Ingénierie'],
        'L''X, l''excellence scientifique française.',
        ARRAY[
            'Elite académique',
            'Recherche de pointe',
            'Réseau influent'
        ],
        4.5,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000012',
        'ENS Lyon',
        'public/entityavatar/enslyon.png',
        'Lyon',
        ARRAY['Sciences', 'Recherche'],
        'Ecole Normale Supérieure de Lyon.',
        ARRAY[
            'Excellence académique',
            'Formation des enseignants',
            'Recherche'
        ],
        4.8,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000013',
        'ISAE-SUPAERO',
        'public/entityavatar/supaero.png',
        'Toulouse',
        ARRAY['Aérospatial', 'Ingénierie'],
        'Leader mondial de l''enseignement supérieur pour l''aérospatial.',
        ARRAY[
            'Expertise aérospatiale',
            'Toulouse tech hub',
            'Projets innovants'
        ],
        4.6,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000014',
        'ENSTA Paris',
        'public/entityavatar/ensta.png',
        'Palaiseau',
        ARRAY[
            'Ingénierie',
            'Transport',
            'Energie'
        ],
        'Ecole d''ingénieurs généraliste de premier plan.',
        ARRAY[
            'Expertise transport',
            'Energie durable',
            'IP Paris'
        ],
        4.4,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000015',
        'Ponts ParisTech',
        'public/entityavatar/ponts.png',
        'Champs-sur-Marne',
        ARRAY[
            'Génie Civil',
            'Finance',
            'Urbanisme'
        ],
        'Plus ancienne école d''ingénieurs du monde.',
        ARRAY[
            'Génie civil',
            'Finance quantitative',
            'Développement durable'
        ],
        4.7,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000016',
        'Audencia',
        'public/entityavatar/audencia.png',
        'Nantes',
        ARRAY['Management', 'Communication'],
        'Ecole de management innovante.',
        ARRAY[
            'RSE',
            'Nantes dynamisme',
            'International'
        ],
        4.2,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000017',
        'Grenoble EM',
        'public/entityavatar/gem.png',
        'Grenoble',
        ARRAY['Management', 'Technologie'],
        'School of Management for the future.',
        ARRAY[
            'Management de la technologie',
            'Innovation',
            'Ecosystème grenoblois'
        ],
        4.3,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000018',
        'SKEMA',
        'public/entityavatar/skema.png',
        'Sophia Antipolis',
        ARRAY[
            'Management',
            'Global Business'
        ],
        'Ecole internationale sur plusieurs continents.',
        ARRAY[
            'Présence mondiale',
            'Multi-campus',
            'Entrepreneuriat'
        ],
        4.1,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000019',
        'NEOMA',
        'public/entityavatar/neoma.png',
        'Reims',
        ARRAY['Commerce', 'Audit'],
        'Ecole de commerce reconnue.',
        ARRAY[
            'Audit et conseil',
            'Vie associative',
            'Réseau alumni'
        ],
        4.0,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000020',
        'KEDGE',
        'public/entityavatar/kedge.png',
        'Marseille',
        ARRAY['Management', 'Supply Chain'],
        'School of business with impact.',
        ARRAY[
            'Supply chain',
            'Bordeaux & Marseille',
            'Impact social'
        ],
        3.9,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000021',
        'UTC',
        'public/entityavatar/utc.png',
        'Compiègne',
        ARRAY['Ingénierie', 'Innovation'],
        'Université de Technologie de Compiègne.',
        ARRAY[
            'Choix des cours',
            'Technopôle',
            'Recherche appliquée'
        ],
        4.5,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000022',
        'IMT Atlantique',
        'public/entityavatar/imtatlantique.png',
        'Brest',
        ARRAY['Télécoms', 'Energie'],
        'Grande école Mines-Télécom.',
        ARRAY[
            'Nucléaire',
            'IA',
            'Brest & Nantes'
        ],
        4.4,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000023',
        'Arts et Métiers',
        'public/entityavatar/artsetmetiers.png',
        'Paris',
        ARRAY['Ingénierie', 'Industrie'],
        'Grande école de technologie.',
        ARRAY[
            'Gadzarts',
            'Réseau énorme',
            'Industrie 4.0'
        ],
        4.6,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000024',
        'Toulouse Business School',
        'public/entityavatar/tbs.png',
        'Toulouse',
        ARRAY['Management', 'Aéronautique'],
        'Business school in Toulouse.',
        ARRAY[
            'Management aérospatial',
            'Toulouse lifestyle',
            'International'
        ],
        4.2,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000025',
        'Rennes SB',
        'public/entityavatar/rennessb.png',
        'Rennes',
        ARRAY['Global Management'],
        'Most international business school in France.',
        ARRAY[
            'International faculty',
            'Rennes dynamism',
            'Global vision'
        ],
        4.1,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000026',
        'ICN Business School',
        'public/entityavatar/icn.png',
        'Nancy',
        ARRAY[
            'Management',
            'Art',
            'Technologie'
        ],
        'The creative business school.',
        ARRAY[
            'Artem project',
            'Nancy & Paris',
            'Management créatif'
        ],
        4.0,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000027',
        'ECE Paris',
        'public/entityavatar/ece.png',
        'Paris',
        ARRAY['Ingénierie Digitale'],
        'Ecole d''ingénieurs du numérique.',
        ARRAY[
            'Projets tech',
            'Paris centre',
            'Débouchés numériques'
        ],
        3.8,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000028',
        'EFREI Paris',
        'public/entityavatar/efrei.png',
        'Villejuif',
        ARRAY['Informatique', 'Digital'],
        'Grande école du numérique.',
        ARRAY[
            'Expertise informatique',
            'Campus moderne',
            'Insertion pro'
        ],
        3.9,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000029',
        'EM Lyon',
        'public/entityavatar/emlyon.png',
        'Ecully',
        ARRAY[
            'Entrepreneuriat',
            'Management'
        ],
        'School for Early Makers.',
        ARRAY[
            'Entrepreneuriat',
            'Lyon hub',
            'Alumni powerful'
        ],
        4.7,
        1,
        NOW()
    ),
    (
        'a0000000-0000-0000-0000-000000000030',
        'IESEG',
        'public/entityavatar/ieseg.png',
        'Lille',
        ARRAY['Management', 'Commerce'],
        'Empowering changemakers.',
        ARRAY[
            'Lille & La Défense',
            'Internationalisation',
            'Excellence académique'
        ],
        4.4,
        1,
        NOW()
    );