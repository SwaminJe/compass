-- ============================================================
-- SEED COMPANIES
-- 10 entreprises françaises réelles
-- ============================================================
INSERT INTO
    companies (
        id,
        name,
        image,
        city,
        sector,
        siren,
        description,
        key_points,
        rating_avg,
        review_count,
        validated,
        created_at
    )
VALUES (
        'b0000000-0000-0000-0000-000000000001',
        'Capgemini',
        'public/entityavatar/capgemini.png',
        'Paris',
        'Conseil & IT',
        '330703844',
        'Groupe international de conseil, services technologiques et transformation numérique.',
        ARRAY[
            'Leader mondial du conseil et des services numériques',
            'Présence dans plus de 50 pays',
            'Fort investissement dans la formation',
            'Culture de l''innovation et de la transformation digitale'
        ],
        3.96,
        12,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000002',
        'BNP Paribas',
        'public/entityavatar/paribas.jpeg',
        'Paris',
        'Finance & Banque',
        '662042449',
        'Premier groupe bancaire français et l''une des plus grandes basques mondiales.',
        ARRAY[
            'Présence dans 65 pays',
            'Leader en banque d''investissement en Europe',
            'Engagement fort dans la finance durable',
            'Réseau alumni très actif'
        ],
        4.0,
        8,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000003',
        'Airbus',
        'public/entityavatar/airbus.png',
        'Toulouse',
        'Aéronautique',
        '383474814',
        'Leader européen de l''aéronautique, de l''espace et des services associés.',
        ARRAY[
            'Leader mondial de l''aéronautique civile',
            'Innovation constante sur les avions du futur',
            'Environnement international et multiculturel',
            'Projets à fort impact technologique'
        ],
        4.44,
        9,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000004',
        'L''Oréal',
        'public/entityavatar/loreal.png',
        'Clichy',
        'Cosmétiques',
        '632012100',
        'Premier groupe mondial de cosmétiques, présent dans 150 pays.',
        ARRAY[
            'Numéro 1 mondial de la beauté',
            'Fort accent sur la R&D et l''innovation',
            'Engagement pour la beauté durable',
            'Opportunités internationales nombreuses'
        ],
        4.0,
        5,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000005',
        'Société Générale',
        'public/entityavatar/generale.png',
        'Paris',
        'Finance & Banque',
        '552120222',
        'Banque française de référence with une forte présence internationale.',
        ARRAY[
            'Expertise reconnue en marchés financiers',
            'Présence dans 67 pays',
            'Engagement dans la transformation digitale',
            'Culture de performance et d''excellence'
        ],
        4.0,
        7,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000006',
        'Thales',
        'public/entityavatar/thales.png',
        'Paris',
        'Défense & Technologies',
        '552059024',
        'Groupe technologique mondial opérant dans l''aérospatial, la défense et la sécurité.',
        ARRAY[
            'Technologies critiques à fort impact',
            'Leader en cybersécurité et défense',
            'Environnement de travail hautement technique',
            'Projets confidentiels et stratégiques'
        ],
        4.09,
        11,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000007',
        'Decathlon',
        'public/entityavatar/decathlon.jpeg',
        'Villeneuve-d''Ascq',
        'Distribution Sportive',
        '306138900',
        'Leader mondial de la distribution d''articles de sport, présent dans 60 pays.',
        ARRAY[
            'Culture d''entreprise conviviale et sportive',
            'Forte politique de mobilité interne',
            'Marques propres innovantes',
            'Présence dans plus de 60 pays'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000008',
        'Renault',
        'public/entityavatar/renault.jpeg',
        'Boulogne-Billancourt',
        'Automobile',
        '440317323',
        'Constructeur automobile français with une forte présence sur les marchés internationaux.',
        ARRAY[
            'Pionnier du véhicule électrique en Europe',
            'Transformation vers la mobilité durable',
            'Forte culture d''innovation technique',
            'Présence mondiale avec des partenariats stratégiques'
        ],
        3.88,
        8,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000009',
        'Orange',
        'public/entityavatar/orange.png',
        'Paris',
        'Télécommunications',
        '380129866',
        'Opérateur télécom français leader, présent dans de nombreux pays.',
        ARRAY[
            'Leader des télécommunications en France',
            'Fort investissement dans la 5G et le très haut débit',
            'Engagement dans la transformation numérique',
            'Présence en Europe et en Afrique'
        ],
        3.67,
        6,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000010',
        'LVMH',
        'public/entityavatar/lvmh.png',
        'Paris',
        'Luxe',
        '775670417',
        'Premier groupe mondial de produits de luxe, regroupant plus de 70 maisons.',
        ARRAY[
            'Numéro 1 mondial du luxe',
            'Portefeuille de plus de 70 maisons prestigieuses',
            'Artisanat d''excellence et créativité',
            'Opportunités internationales dans un univers premium'
        ],
        4.33,
        6,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000011',
        'Google',
        'public/entityavatar/google.png',
        'Paris',
        'Tech',
        '123456789',
        'Géant du numérique.',
        ARRAY[
            'Innovation',
            'Data science',
            'Google Cloud'
        ],
        4.83,
        3,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000012',
        'Microsoft',
        'public/entityavatar/microsoft.png',
        'Issy-les-Moulineaux',
        'Tech',
        '987654321',
        'Leader mondial du logiciel.',
        ARRAY[
            'Cloud Azure',
            'IA',
            'Productivité'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000013',
        'Amazon',
        'public/entityavatar/amazon.png',
        'Clichy',
        'E-commerce/Tech',
        '456789123',
        'Leader mondial du e-commerce et cloud.',
        ARRAY[
            'AWS',
            'Logistique',
            'Innovation'
        ],
        3.75,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000014',
        'Airbus',
        'public/entityavatar/airbus.png',
        'Toulouse',
        'Aérospatial',
        '321654987',
        'Constructeur aéronautique.',
        ARRAY[
            'Avions',
            'Espace',
            'Toulouse'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000015',
        'BNP Paribas',
        'public/entityavatar/bnp.png',
        'Paris',
        'Banque',
        '789123456',
        'Grande banque européenne.',
        ARRAY[
            'Finance',
            'Europe',
            'Stabilité'
        ],
        4.5,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000016',
        'L''Oréal',
        'public/entityavatar/loreal.png',
        'Clichy',
        'Cosmétiques',
        '159753468',
        'Leader mondial des cosmétiques.',
        ARRAY[
            'Beauté',
            'Recherche',
            'Marketing'
        ],
        4.0,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000017',
        'Vinci',
        'public/entityavatar/vinci.png',
        'Rueil-Malmaison',
        'Construction',
        '357951468',
        'Leader mondial de la construction.',
        ARRAY[
            'Infrastructure',
            'Concession',
            'Mondial'
        ],
        4.0,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000018',
        'Stellantis',
        'public/entityavatar/stellantis.png',
        'Poissy',
        'Automobile',
        '951753468',
        'Groupe automobile mondial.',
        ARRAY[
            'Peugeot',
            'Fiat',
            'Electrification'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000019',
        'Decathlon',
        'public/entityavatar/decathlon.png',
        'Villeneuve-d''Ascq',
        'Retail',
        '852741963',
        'Leader du sport.',
        ARRAY[
            'Innovation',
            'Passion sport',
            'Lille'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000020',
        'Mistral AI',
        'public/entityavatar/mistral.png',
        'Paris',
        'Tech/IA',
        '741852963',
        'Licorne française de l''IA.',
        ARRAY[
            'IA générative',
            'Open source',
            'Elite tech'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000021',
        'Alan',
        'public/entityavatar/alan.png',
        'Paris',
        'Insurtech',
        '963852741',
        'Assurance santé numérique.',
        ARRAY[
            'Bien-être',
            'Design',
            'Transparence'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000022',
        'Doctolib',
        'public/entityavatar/doctolib.png',
        'Levallois-Perret',
        'Healthtech',
        '147258369',
        'Leader européen de la e-santé.',
        ARRAY[
            'Prise de rendez-vous',
            'Téléconsultation',
            'Croissance'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000023',
        'BlaBlaCar',
        'public/entityavatar/blablacar.png',
        'Paris',
        'Mobilité',
        '369258147',
        'Covoiturage leader.',
        ARRAY[
            'Economie collaborative',
            'Communauté',
            'Ecologie'
        ],
        3.75,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000024',
        'OVHcloud',
        'public/entityavatar/ovh.png',
        'Roubaix',
        'Cloud',
        '258369147',
        'Leader européen du cloud.',
        ARRAY[
            'Souveraineté',
            'Datacenters',
            'Open stack'
        ],
        3.83,
        3,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000025',
        'Dassault Systèmes',
        'public/entityavatar/dassault.png',
        'Vélizy',
        'Software',
        '123789456',
        '3DEXPERIENCE company.',
        ARRAY[
            'PLM',
            'Simulation',
            'Innovation'
        ],
        4.5,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000026',
        'Dataiku',
        'public/entityavatar/dataiku.png',
        'Paris',
        'Tech/Data',
        '456123789',
        'Plateforme de data science.',
        ARRAY[
            'Everyday AI',
            'Collaboration',
            'Big data'
        ],
        4.0,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000027',
        'Qonto',
        'public/entityavatar/qonto.png',
        'Paris',
        'Fintech',
        '789456123',
        'Banque pro pour PME.',
        ARRAY[
            'Simplicité',
            'Gestion finance',
            'Licorne'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000028',
        'ManoMano',
        'public/entityavatar/manomano.png',
        'Paris',
        'E-commerce',
        '159357258',
        'Bricolage et jardinage.',
        ARRAY[
            'Do it yourself',
            'Data driven',
            'Tech'
        ],
        4.0,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000029',
        'Mirakl',
        'public/entityavatar/mirakl.png',
        'Paris',
        'E-commerce',
        '753159258',
        'Marketplace solution.',
        ARRAY[
            'E-commerce',
            'Scale-up',
            'Tech'
        ],
        4.25,
        2,
        TRUE,
        NOW()
    ),
    (
        'b0000000-0000-0000-0000-000000000030',
        'Back Market',
        'public/entityavatar/backmarket.png',
        'Paris',
        'E-commerce/Ecologie',
        '357159258',
        'Reconditionné.',
        ARRAY[
            'Economie circulaire',
            'Tech',
            'Impact'
        ],
        4.67,
        3,
        TRUE,
        NOW()
    );