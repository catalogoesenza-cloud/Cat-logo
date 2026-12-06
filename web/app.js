(() => {
  const DRAKO_LOGO_SRC = './assets/drako-logo.jpg';
  const DRAKO_BANNER_SRC = './assets/drako-banner.jpg';
  const WIDAX_LOGO_SRC = './assets/widax-group-logo.jpg';
  const COMMUNITY_WHATSAPP_URL = 'https://chat.whatsapp.com/GJXtfCdPu64JNj3c9ggRyM';

  const STORAGE_KEYS = {
    CONFIG: 'esenza_web_config_v1',
    PRODUCTS: 'esenza_web_products_v1',
    WISHLIST: 'esenza_web_wishlist_v1',
    CART: 'esenza_web_cart_v1',
    ORDERS: 'esenza_web_orders_v1',
    EXPENSES: 'esenza_web_expenses_v1',
    USER: 'esenza_web_user_v1',
    ACCOUNT: 'esenza_web_account_v1',
    ECOSYSTEM_PROFILES: 'esenza_web_ecosystem_profiles_v1',
    ADMIN_ECOSYSTEM: 'esenza_web_admin_ecosystem_v1',
    ADMIN_TAB: 'esenza_web_admin_tab_v1',
    ADMIN_FCM_STATE: 'esenza_web_admin_fcm_v1',
  };

  const ECOSYSTEM_COMPANIES = [
    {
      id: 'ALL',
      shortLabel: 'Todas',
      displayName: 'WIDAX GROUP',
      division: 'Ecosistema Meta',
      tagline: 'INNOVACIÓN. RENDIMIENTO. ESTILO.',
      accentHex: '#C9A961',
      targetUniverse: null,
      defaultCategoryHint: 'EDICIÓN BOUTIQUE',
      revenueWeight: 1.0,
      baseOrdersCount: 46,
      contactEmail: 'meta@widaxgroup.com',
      spotlightLabel: 'Red multi-empresa oficial',
    },
    {
      id: 'DRAKO',
      shortLabel: 'DRAKO',
      displayName: 'DRAKO Suplementos',
      division: 'Nutrición Deportiva',
      tagline: 'Creatina Healthy Sports 50/100 serv y Mass Evolution 2, 4 y 10 lb.',
      accentHex: '#C95D5D',
      targetUniverse: 'SUPPLEMENT',
      defaultCategoryHint: '50 SERVICIOS · SUPLEMENTO',
      revenueWeight: 0.34,
      baseOrdersCount: 16,
      contactEmail: 'drako@widaxgroup.com',
      spotlightLabel: 'Más fuerte. Más lejos.',
    },
    {
      id: 'ESENZA',
      shortLabel: 'ESENZA',
      displayName: 'ESENZA Parfums',
      division: 'Alta Perfumería',
      tagline: 'Extractos de autor de 10 ml a 100 ml con fijación superior a 10 horas.',
      accentHex: '#C9A961',
      targetUniverse: 'FRAGRANCE',
      defaultCategoryHint: 'UNISEX · EXTRAIT DE PARFUM',
      revenueWeight: 0.48,
      baseOrdersCount: 22,
      contactEmail: 'contacto@esenza.com',
      spotlightLabel: 'Tu esencia, tu transformación',
    },
    {
      id: 'WIDAX_PERFORMANCE',
      shortLabel: 'WIDAX Perf.',
      displayName: 'WIDAX Performance',
      division: 'Coaching & Planes 1:1',
      tagline: 'Programas por objetivos, nutrición inteligente y seguimiento semanal.',
      accentHex: '#4CA67A',
      targetUniverse: 'TRAINING',
      defaultCategoryHint: 'PROGRAMA 1:1',
      revenueWeight: 0.18,
      baseOrdersCount: 8,
      contactEmail: 'performance@widaxgroup.com',
      spotlightLabel: 'Disciplina & resultados',
    },
  ];

  const DEFAULT_ECOSYSTEM_PROFILES = ECOSYSTEM_COMPANIES.reduce((acc, comp) => {
    acc[comp.id] = {
      publicName: comp.displayName,
      division: comp.division,
      slogan: comp.tagline,
      accentHex: comp.accentHex,
      contactPhone: '+57 321 655 5106',
      contactEmail: comp.contactEmail,
      spotlightLabel: comp.spotlightLabel,
    };
    return acc;
  }, {});

  const DEFAULT_CONFIG = {
    brandName: 'ESENZA',
    slogan: 'Tu esencia, tu transformación',
    accentHex: '#C9A961',
    phone: '+57 321 655 5106',
    email: 'contacto@esenza.com',
    city: 'Colombia',
    heroText: 'Entrenamiento personalizado, suplementos de alto rendimiento y fragancias exclusivas.',
    communityWhatsappUrl: COMMUNITY_WHATSAPP_URL,
    freeShippingThresholdCop: 150000,
    discountPercent: 20,
    offerDurationDays: 7,
    offerEndEpochMillis: Date.now() + 7 * 86400000,
    showOffer: true,
    adminPin: '2398',
  };

  const LUXURY_ACCENT_PRESETS = [
    { name: 'Oro Clásico', hex: '#C9A961' },
    { name: 'Champán', hex: '#D4AF37' },
    { name: 'Bronce', hex: '#D99B52' },
    { name: 'Rosa Oro', hex: '#D4958A' },
    { name: 'Esmeralda', hex: '#4CA67A' },
    { name: 'Titanio', hex: '#8FA7C4' },
  ];

  const TRAINING_GOALS = {
    MUSCLE: {
      key: 'MUSCLE',
      title: 'Ganar Masa',
      subtitle: 'Hipertrofia progresiva + superávit limpio',
      recommendedPlanId: 'trn_transformacion_12s',
      recommendedSupplementId: 'sup_whey_gold',
      recommendedFragranceId: 'frag_noir_absolu',
      weeklySplit: [
        'Lun: Pecho & Tríceps',
        'Mar: Espalda & Bíceps',
        'Mié: Pierna Fuerza',
        'Vie: Hombro & Core',
      ],
    },
    DEFINITION: {
      key: 'DEFINITION',
      title: 'Definición',
      subtitle: 'Pérdida de grasa preservando tono muscular',
      recommendedPlanId: 'trn_esencia_4s',
      recommendedSupplementId: 'sup_bcaa_elite',
      recommendedFragranceId: 'frag_rose_eternelle',
      weeklySplit: [
        'Lun: Full Body Metabólico',
        'Mié: Tren Superior + HIIT',
        'Vie: Tren Inferior + Core',
        'Sáb: Cardio Zona 2',
      ],
    },
    PERFORMANCE: {
      key: 'PERFORMANCE',
      title: 'Rendimiento',
      subtitle: 'Potencia explosiva, fuerza y recuperación',
      recommendedPlanId: 'trn_elite_stack',
      recommendedSupplementId: 'sup_creatina',
      recommendedFragranceId: 'frag_oud_royale',
      weeklySplit: [
        'Lun: Empuje Potencia',
        'Mar: Tracción & Agarre',
        'Jue: Pierna Explosiva',
        'Sáb: Acondicionamiento',
      ],
    },
  };

  const INITIAL_PRODUCTS = [
    {
      id: 'frag_noir_absolu',
      sku: 'ESZ-FRG-001',
      name: 'Noir Absolu',
      universe: 'FRAGRANCE',
      categoryLabel: 'HOMBRE · EXTRAIT DE PARFUM',
      gender: 'HOMBRE',
      inspiredBy: 'Inspirado en Sauvage',
      exactMeasures: 'Concentración 28% Extrait · 10 ml (0.34 fl oz · 140 sprays), 30 ml (1.0 fl oz · 420 sprays), 50 ml (1.7 fl oz · 700 sprays), 100 ml (3.4 fl oz · 1.400 sprays)',
      description: 'Extrait de Parfum al 28% de concentración oleosa. Estela magnética de bergamota calabresa, pimienta de Sichuan y ambroxan amaderado. Presentaciones exactas de 10 ml (~140 atomizaciones), 30 ml (~420), 50 ml (~700) y 100 ml (~1.400).',
      highlights: ['Fijación +10h', '28% Extrait', '10–100 ml exactos'],
      olfactoryTop: 'Bergamota de Calabria, Pimienta Rosa',
      olfactoryHeart: 'Lavanda Silvestre, Geranio, Vetiver',
      olfactoryBase: 'Ambroxan, Cedro Negro, Ládano',
      intensityLevel: 5,
      longevityText: '10 - 12 horas',
      rating: 5.0,
      reviewCount: 42,
      badgeTag: 'Destacado',
      isDiscounted: false,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 35000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 75000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 110000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 180000, imageUri: '' },
      ],
      basePriceCop: 35000,
      accentTintHex: '#C9A961',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'frag_oud_royale',
      sku: 'ESZ-FRG-002',
      name: 'Oud Royale',
      universe: 'FRAGRANCE',
      categoryLabel: 'UNISEX · OUD DE AUTOR',
      gender: 'UNISEX',
      inspiredBy: 'Inspirado en Oud Wood',
      exactMeasures: 'Concentración 30% Oud Extrait · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz) · Atomizador 0.07 ml/spray',
      description: 'Concentración pura del 30% en madera de agar ahumada, cardamomo especiado, sándalo cremoso y vainilla oscura. Formatos sellados de 10 ml (9.2 cm bolso), 30 ml, 50 ml y 100 ml.',
      highlights: ['30% Concentración', 'Oud Ahumado', '12+ horas en piel'],
      olfactoryTop: 'Cardamomo Negro, Palo de Rosa',
      olfactoryHeart: 'Madera de Oud, Sándalo Australiano',
      olfactoryBase: 'Haba Tonka, Ámbar Seco, Vetiver',
      intensityLevel: 5,
      longevityText: '12+ horas',
      rating: 5.0,
      reviewCount: 68,
      badgeTag: '-20%',
      isDiscounted: true,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 40000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 85000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 130000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 210000, imageUri: '' },
      ],
      basePriceCop: 40000,
      accentTintHex: '#D99B52',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'frag_rose_eternelle',
      sku: 'ESZ-FRG-003',
      name: 'Rose Éternelle',
      universe: 'FRAGRANCE',
      categoryLabel: 'MUJER · FLORAL CHYPRE',
      gender: 'MUJER',
      inspiredBy: 'Inspirado en Miss Dior',
      exactMeasures: 'Concentración 24% EDP Intense · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)',
      description: 'Bouquet aterciopelado al 24% de concentración con rosa de Grasse, peonía luminosa y almizcle blanco sedoso en frascos UV de 10 ml (140 sprays), 30 ml (420), 50 ml (700) y 100 ml (1.400).',
      highlights: ['24% EDP Intense', 'Vidrio UV sellado', 'Fijación 9h+'],
      olfactoryTop: 'Mandarina Sanguina, Pera Fresca',
      olfactoryHeart: 'Rosa Centifolia, Peonía, Lirio',
      olfactoryBase: 'Almizcle Blanco, Pachulí Suave',
      intensityLevel: 4,
      longevityText: '8 - 10 horas',
      rating: 5.0,
      reviewCount: 35,
      badgeTag: 'Destacado',
      isDiscounted: false,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 35000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 75000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 110000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 180000, imageUri: '' },
      ],
      basePriceCop: 35000,
      accentTintHex: '#D4958A',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'frag_vanille_noir',
      sku: 'ESZ-FRG-004',
      name: 'Vanille Noir',
      universe: 'FRAGRANCE',
      categoryLabel: 'MUJER · ORIENTAL GOURMAND',
      gender: 'MUJER',
      inspiredBy: 'Inspirado en Black Opium',
      exactMeasures: 'Concentración 27% Extrait Gourmand · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)',
      description: 'Fórmula de alta densidad (27% esencia pura): café espresso recién molido fundido con vainilla de Madagascar, flor de azahar y cedro en formatos exactos de 10 a 100 ml.',
      highlights: ['27% Extrait', 'Vainilla Bourbon', 'Proyección 1.5 m'],
      olfactoryTop: 'Pimienta Rosa, Flor de Naranjo',
      olfactoryHeart: 'Café Negro, Jazmín Sambac',
      olfactoryBase: 'Vainilla Negra, Pachulí, Cedro',
      intensityLevel: 5,
      longevityText: '10 - 12 horas',
      rating: 5.0,
      reviewCount: 73,
      badgeTag: '-20%',
      isDiscounted: true,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 40000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 80000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 120000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 200000, imageUri: '' },
      ],
      basePriceCop: 40000,
      accentTintHex: '#C77D63',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'frag_ambre_imperial',
      sku: 'ESZ-FRG-005',
      name: 'Ambre Impérial',
      universe: 'FRAGRANCE',
      categoryLabel: 'HOMBRE · AMADERADO AROMÁTICO',
      gender: 'HOMBRE',
      inspiredBy: 'Inspirado en Bleu de Chanel',
      exactMeasures: 'Concentración 25% Parfum · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)',
      description: 'Parfum equilibrado al 25% con frescura cítrica cristalina sobre incienso noble, jengibre y sándalo de Nueva Caledonia. Presentaciones de 10 ml (viaje), 30 ml, 50 ml y 100 ml.',
      highlights: ['25% Parfum', 'Maceración 30 días', 'Estela limpia 10h'],
      olfactoryTop: 'Pomelo, Limón Siciliano, Menta',
      olfactoryHeart: 'Jengibre, Nuez Moscada, Jazmín',
      olfactoryBase: 'Incienso, Sándalo, Cedro',
      intensityLevel: 4,
      longevityText: '9 - 11 horas',
      rating: 4.9,
      reviewCount: 51,
      badgeTag: 'Nuevo',
      isDiscounted: false,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 38000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 82000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 125000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 195000, imageUri: '' },
      ],
      basePriceCop: 38000,
      accentTintHex: '#8FA7C4',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'frag_bois_cedre',
      sku: 'ESZ-FRG-006',
      name: 'Bois de Cèdre',
      universe: 'FRAGRANCE',
      categoryLabel: 'UNISEX · CUERO & SÁNDALO',
      gender: 'UNISEX',
      inspiredBy: 'Inspirado en Santal 33',
      exactMeasures: 'Concentración 28% Niche Extrait · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)',
      description: 'Acorde icónico al 28% de sándalo cremoso, cuero suave, iris empolvado y papiro especiado. Calibrado en formatos de 10 ml (140 aplicaciones), 30 ml, 50 ml y 100 ml.',
      highlights: ['28% Niche Extrait', 'Pureza botánica', '4 tamaños reales'],
      olfactoryTop: 'Cardamomo, Violeta, Iris',
      olfactoryHeart: 'Sándalo, Cedro de Virginia',
      olfactoryBase: 'Cuero Blanco, Papiro, Ámbar',
      intensityLevel: 4,
      longevityText: '10 horas',
      rating: 4.9,
      reviewCount: 29,
      badgeTag: 'Exclusivo',
      isDiscounted: false,
      sizes: [
        { value: 10, label: '10 ml', priceCop: 42000, imageUri: '' },
        { value: 30, label: '30 ml', priceCop: 88000, imageUri: '' },
        { value: 50, label: '50 ml', priceCop: 135000, imageUri: '' },
        { value: 100, label: '100 ml', priceCop: 215000, imageUri: '' },
      ],
      basePriceCop: 42000,
      accentTintHex: '#A5B58C',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'sup_whey_gold',
      sku: 'DRK-SUP-001',
      name: 'Mass Evolution',
      universe: 'SUPPLEMENT',
      categoryLabel: '2, 4 Y 10 LB · GANADOR DE PESO',
      gender: 'UNISEX',
      inspiredBy: 'Smart Nutrition · Vainilla',
      exactMeasures: 'Servicio 150 g (3 scoops · 600 kcal · 40 g proteína) · Formatos: 2 lb (908 g · 6 serv), 4 lb (1.816 g · 12 serv), 10 lb (4.540 g · 30 serv)',
      description: 'Proteína hipercalórica Smart Nutrition de 150 g por servicio (3 scoops = 600 kcal y 40 g de proteína). Pesos netos exactos: 2 lb (908 g / 6 serv), 4 lb (1.816 g / 12 serv) y 10 lb (4.540 g / 30 serv).',
      highlights: ['150 g (3 scoops)', '908 g / 1.816 g / 4.540 g', '40 g proteína/serv'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 5,
      longevityText: '',
      rating: 5.0,
      reviewCount: 84,
      badgeTag: 'Top Ventas',
      isDiscounted: false,
      sizes: [
        { value: 2, label: '2 lb (908 g)', priceCop: 89000 },
        { value: 4, label: '4 lb (1.81 kg)', priceCop: 159000 },
        { value: 10, label: '10 lb (4.54 kg)', priceCop: 329000 },
      ],
      basePriceCop: 89000,
      accentTintHex: '#D94A38',
      imageUri: './assets/mass-evolution.jpg',
      isAvailable: true,
    },
    {
      id: 'sup_creatina',
      sku: 'DRK-SUP-002',
      name: 'Creatina Healthy Sports',
      universe: 'SUPPLEMENT',
      categoryLabel: '50 Y 100 SERVICIOS · MICRONIZADA',
      gender: 'UNISEX',
      inspiredBy: 'Creatine Monohydrate 3000',
      exactMeasures: 'Dosis 3.000 mg (3 g · 1 scoop raso) · 50 servicios (150 g netos) y 100 servicios (300 g netos) · Pureza 99.9% malla 200',
      description: 'Creatina Monohidratada micronizada malla 200 de 3.000 mg (3 g exactos por scoop). Disponible en tarro de 50 servicios (150 g peso neto) y 100 servicios (300 g peso neto) con cuchara dosificadora interna.',
      highlights: ['3.000 mg (3 g) scoop', '150 g (50) / 300 g (100)', 'Micronizada 99.9%'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 5,
      longevityText: '',
      rating: 5.0,
      reviewCount: 112,
      badgeTag: 'Más Vendida',
      isDiscounted: false,
      sizes: [
        { value: 50, label: '50 serv (150 g)', priceCop: 85000 },
        { value: 100, label: '100 serv (300 g)', priceCop: 145000 },
      ],
      basePriceCop: 85000,
      accentTintHex: '#E68A2E',
      imageUri: './assets/creatina-healthy-sports.jpg',
      isAvailable: true,
    },
    {
      id: 'sup_ignite',
      sku: 'DRK-SUP-003',
      name: 'Pre-Entreno Ignite',
      universe: 'SUPPLEMENT',
      categoryLabel: '360 G NETOS · 30 SERVICIOS',
      gender: 'UNISEX',
      inspiredBy: 'DRAKO Nitro Formula',
      exactMeasures: 'Peso neto 360 g · 30 servicios de 12 g (1 scoop) · 6.000 mg L-Citrulina, 3.200 mg Beta-Alanina, 200 mg Cafeína',
      description: 'Envase de 360 g netos con 30 servicios exactos de 12 g (1 scoop raso). Cada dosis aporta 6.000 mg de L-Citrulina Malato, 3.200 mg de Beta-Alanina y 200 mg de cafeína anhidra para congestión muscular sin bajón.',
      highlights: ['360 g · 30 serv', '6.000 mg Citrulina', '12 g por scoop'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 5,
      longevityText: '',
      rating: 5.0,
      reviewCount: 64,
      badgeTag: 'Energía',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 120000,
      accentTintHex: '#E07A5F',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'sup_shaker',
      sku: 'DRK-SUP-004',
      name: 'Shaker Premium',
      universe: 'SUPPLEMENT',
      categoryLabel: '700 ML · 22.5 × 9.5 CM',
      gender: 'UNISEX',
      inspiredBy: 'DRAKO Gear',
      exactMeasures: 'Capacidad 700 ml (24 oz) + compartimento polvo 120 ml · Altura 22.5 cm × Diámetro 9.5 cm · Peso 210 g',
      description: 'Vaso mezclador hermético libre de BPA de 700 ml (24 oz) con medidas de 22.5 cm de alto × 9.5 cm de diámetro, rejilla de 65 mm y compartimento inferior enroscable de 120 ml (~60 g de polvo).',
      highlights: ['700 ml (24 oz)', '22.5 × 9.5 cm', 'Extra 120 ml base'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 4,
      longevityText: '',
      rating: 5.0,
      reviewCount: 42,
      badgeTag: '',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 45000,
      accentTintHex: '#B8C0CC',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'sup_bcaa_elite',
      sku: 'DRK-SUP-005',
      name: 'BCAA Recovery Elite',
      universe: 'SUPPLEMENT',
      categoryLabel: '390 G NETOS · 30 SERVICIOS',
      gender: 'UNISEX',
      inspiredBy: 'DRAKO Amino 2:1:1',
      exactMeasures: 'Peso neto 390 g · 30 servicios de 13 g · 7.000 mg BCAA (3.5 g Leucina, 1.75 g Isoleucina, 1.75 g Valina) + 1.000 mg Electrolitos',
      description: 'Tarro de 390 g netos con 30 porciones de 13 g. Entrega 7.000 mg de aminoácidos ramificados ratio exacto 2:1:1 (3.500 mg L-Leucina) más 1.000 mg de electrolitos (Sodio 300 mg, Potasio 400 mg, Magnesio 300 mg).',
      highlights: ['390 g · 30 serv', '7.000 mg BCAA 2:1:1', '1.000 mg Electro'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 4,
      longevityText: '',
      rating: 4.9,
      reviewCount: 38,
      badgeTag: 'Recuperación',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 95000,
      accentTintHex: '#4CA67A',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'sup_omega3',
      sku: 'DRK-SUP-006',
      name: 'Omega-3 Ultra Pure',
      universe: 'SUPPLEMENT',
      categoryLabel: '90 CÁPSULAS · 1.200 MG C/U',
      gender: 'UNISEX',
      inspiredBy: 'DRAKO Essentials',
      exactMeasures: 'Frasco 90 cápsulas blandas (108 g netos) · 1.200 mg aceite/cápsula · 600 mg EPA + 400 mg DHA por servicio (2 cáps.)',
      description: 'Frasco sellado con 90 cápsulas blandas de 1.200 mg c/u (108 g netos · 45–90 días). Destilado molecularmente con aporte certificado de 1.000 mg EPA/DHA totales cada 2 cápsulas (600 mg EPA + 400 mg DHA).',
      highlights: ['90 cáps × 1.200 mg', '600 EPA / 400 DHA', 'Sin retrogusto'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 4,
      longevityText: '',
      rating: 4.8,
      reviewCount: 31,
      badgeTag: '',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 72000,
      accentTintHex: '#7CA9C9',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'trn_esencia_4s',
      sku: 'WDX-TRN-001',
      name: 'Plan Esencia 4 Semanas',
      universe: 'TRAINING',
      categoryLabel: '28 DÍAS · 4–5 SESIONES/SEM',
      gender: 'UNISEX',
      inspiredBy: 'WIDAX Coaching 1:1',
      exactMeasures: 'Duración 4 semanas (28 días) · 4 a 5 sesiones/sem (45–60 min) · 4 check-ins semanales + cálculo exacto kcal/macros',
      description: 'Protocolo de 28 días exactos con 4–5 entrenamientos semanales (45–60 min por sesión), distribución exacta de calorías y macronutrientes (g/kg de peso corporal) y 4 evaluaciones semanales 1:1 por WhatsApp.',
      highlights: ['28 días · 4 check-ins', '45–60 min/sesión', 'Macros g/kg'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 4,
      longevityText: '',
      rating: 5.0,
      reviewCount: 44,
      badgeTag: 'Inicio Ideal',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 140000,
      accentTintHex: '#C9A961',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'trn_transformacion_12s',
      sku: 'WDX-TRN-002',
      name: 'Transformación 12 Semanas',
      universe: 'TRAINING',
      categoryLabel: '84 DÍAS · 6 AJUSTES QUINCENALES',
      gender: 'UNISEX',
      inspiredBy: 'WIDAX Recomposición Pro',
      exactMeasures: 'Duración 12 semanas (84 días) · 3 bloques de 4 semanas · 6 ajustes quincenales de cargas/macros + revisión técnica 48h',
      description: 'Programa integral de 84 días dividido en 3 mesociclos de 4 semanas. Incluye 6 reajustes quincenales de volumen, intensidad (RIR/RPE) y macros, más análisis de videos técnicos con respuesta menor a 48 horas.',
      highlights: ['84 días (3 bloques)', '6 ajustes quincenales', 'Control RIR/RPE'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 5,
      longevityText: '',
      rating: 5.0,
      reviewCount: 81,
      badgeTag: 'Más Elegido',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 360000,
      accentTintHex: '#E6CF95',
      imageUri: '',
      isAvailable: true,
    },
    {
      id: 'trn_elite_stack',
      sku: 'WDX-TRN-003',
      name: 'Coaching Élite + Stack',
      universe: 'TRAINING',
      categoryLabel: '30 DÍAS VIP + CREATINA 300 G',
      gender: 'UNISEX',
      inspiredBy: 'WIDAX × DRAKO Bundle',
      exactMeasures: '30 días coaching prioritario + Creatina 300 g (100 servicios de 3.000 mg) · Respuesta < 12h + protocolo timing',
      description: 'Membresía mensual VIP de 30 días junto a 1 tarro físico de Creatina Monohidratada de 300 g (100 servicios exactos de 3.000 mg), guía de timing peri-entreno y soporte prioritario diario.',
      highlights: ['Incluye 300 g Creatina', '30 días soporte VIP', 'Timing exacto'],
      olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
      intensityLevel: 5,
      longevityText: '',
      rating: 5.0,
      reviewCount: 53,
      badgeTag: 'VIP',
      isDiscounted: false,
      sizes: [],
      basePriceCop: 240000,
      accentTintHex: '#4CA67A',
      imageUri: '',
      isAvailable: true,
    },
  ];

  const INITIAL_EXPENSES = [
    { id: 1, concept: 'Compra de inventario', category: 'Inventario', amountCop: 1850000, createdAtMillis: Date.now() - 3 * 86400000 },
    { id: 2, concept: 'Publicidad Instagram', category: 'Publicidad', amountCop: 420000, createdAtMillis: Date.now() - 2 * 86400000 },
    { id: 3, concept: 'Envíos y domicilios', category: 'Envíos', amountCop: 310000, createdAtMillis: Date.now() - 86400000 },
    { id: 4, concept: 'Arriendo local', category: 'Arriendo', amountCop: 900000, createdAtMillis: Date.now() - 5 * 86400000 },
  ];

  function loadJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveJson(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
      return true;
    } catch {
      return false;
    }
  }

  function defaultSkuFor(productId, universe) {
    const prefix =
      universe === 'SUPPLEMENT'
        ? 'DRK-SUP'
        : universe === 'TRAINING'
          ? 'WDX-TRN'
          : 'ESZ-FRG';
    const tail = String(productId || '')
      .replace(/[^a-zA-Z0-9]/g, '')
      .slice(-4)
      .toUpperCase()
      .padStart(4, '0');
    return `${prefix}-${tail}`;
  }

  function syncCoreCatalogFields(savedProducts) {
    const defaultsMap = new Map(INITIAL_PRODUCTS.map((p) => [p.id, p]));
    return savedProducts.map((item) => {
      const target = defaultsMap.get(item.id);
      if (!target) {
        return item.sku ? item : { ...item, sku: defaultSkuFor(item.id, item.universe) };
      }
      const needsSupplementRepair =
        (item.id === 'sup_whey_gold' || item.id === 'sup_creatina') &&
        (!item.sizes || !item.sizes.length || !item.imageUri);
      if (needsSupplementRepair) {
        return { ...target, isAvailable: item.isAvailable !== false };
      }
      const next = { ...item };
      if (!next.sku) {
        next.sku = target.sku || defaultSkuFor(next.id, next.universe);
      }
      if (!next.exactMeasures && target.exactMeasures) {
        next.exactMeasures = target.exactMeasures;
        next.description = target.description;
      }
      if (Array.isArray(next.sizes) && next.sizes.length > 0) {
        next.sizes = next.sizes.map((s) => ({ ...s, imageUri: s.imageUri || '' }));
      }
      return next;
    });
  }

  const state = {
    route: 'home',
    config: { ...DEFAULT_CONFIG, ...loadJson(STORAGE_KEYS.CONFIG, {}) },
    products: syncCoreCatalogFields(loadJson(STORAGE_KEYS.PRODUCTS, INITIAL_PRODUCTS)),
    wishlist: loadJson(STORAGE_KEYS.WISHLIST, []), // [{ productId, productName, basePriceCop, createdAtMillis }]
    cart: loadJson(STORAGE_KEYS.CART, []), // [{ uid, productId, productName, variantLabel, unitPriceCop, quantity, universe }]
    orders: loadJson(STORAGE_KEYS.ORDERS, []),
    expenses: loadJson(STORAGE_KEYS.EXPENSES, INITIAL_EXPENSES),
    user: loadJson(STORAGE_KEYS.USER, null), // { name, email } | null
    accountDetails: {
      fullName: '',
      phone: '',
      city: 'Medellín',
      address: '',
      preferredPaymentMethod: 'Pago contra entrega',
      ...loadJson(STORAGE_KEYS.ACCOUNT, {}),
    },
    searchQuery: '',
    selectedUniverse: null,
    favoritesOnly: false,
    availableOnly: false,
    sortOption: 'FEATURED',
    selectedGender: 'ALL',
    selectedTrainingGoal: 'MUSCLE',
    selectedSizeByProduct: {},
    detailProductId: null,
    detailQty: 1,
    promoCode: '',
    promoDiscountPercent: 0,
    promoFeedback: '',
    pendingCheckoutAfterAuth: false,
    lastPlacedOrder: null,
    checkoutDraft: {
      name: '',
      phone: '',
      city: '',
      address: '',
    },
    checkoutGateway: {
      method: 'Tarjeta crédito/débito',
      cardHolder: '',
      cardNumber: '',
      cardExpiry: '',
      cardCvc: '',
      transferRef: '',
      processing: false,
      error: '',
    },
    isAdminUnlocked: false,
    adminTab: (() => {
      const saved = localStorage.getItem(STORAGE_KEYS.ADMIN_TAB);
      return ['STORE', 'CATALOG', 'FINANCE'].includes(saved) ? saved : 'CATALOG';
    })(),
    adminEcosystem: (() => {
      const saved = localStorage.getItem(STORAGE_KEYS.ADMIN_ECOSYSTEM);
      return ECOSYSTEM_COMPANIES.some((c) => c.id === saved) ? saved : 'ALL';
    })(),
    adminSidebarOpen: false,
    adminTransitionDir: null,
    ecosystemProfiles: (() => {
      const saved = loadJson(STORAGE_KEYS.ECOSYSTEM_PROFILES, {});
      const merged = {};
      ECOSYSTEM_COMPANIES.forEach((c) => {
        merged[c.id] = { ...DEFAULT_ECOSYSTEM_PROFILES[c.id], ...(saved?.[c.id] || {}) };
      });
      return merged;
    })(),
    adminSearchQuery: '',
    adminSkuMetric: 'REVENUE',
    adminSkuRange: 6,
    adminSkuFocus: null,
    newProductDraftImage: '',
    editingProductId: null,
    editProductDraftImage: '',
    editProductSizesDraft: [],
    compareIds: [],
    isCompareOpen: false,
    adminFcm: (() => {
      const saved = loadJson(STORAGE_KEYS.ADMIN_FCM_STATE, {});
      return {
        salesEnabled: true,
        inventoryEnabled: true,
        token: '',
        apiKey: '',
        appId: '',
        vapidKey: '',
        permission: typeof Notification !== 'undefined' ? Notification.permission : 'default',
        alerts: [],
        ...saved,
      };
    })(),
  };

  let toastTimer = null;
  let cardRevealObserver = null;
  let fcmMessagingInstance = null;
  const fcmAlertChannel = typeof BroadcastChannel !== 'undefined' ? new BroadcastChannel('widax_admin_alerts') : null;

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function formatCop(amount) {
    return '$' + Math.round(Number(amount || 0)).toLocaleString('es-CO');
  }

  function hexToRgbTuple(hex) {
    const clean = String(hex || '#C9A961').replace('#', '');
    if (clean.length !== 6) return '201, 169, 97';
    const num = parseInt(clean, 16);
    if (Number.isNaN(num)) return '201, 169, 97';
    return `${(num >> 16) & 255}, ${(num >> 8) & 255}, ${num & 255}`;
  }

  function persistAdminNavState() {
    try {
      localStorage.setItem(STORAGE_KEYS.ADMIN_ECOSYSTEM, state.adminEcosystem);
      localStorage.setItem(STORAGE_KEYS.ADMIN_TAB, state.adminTab);
    } catch {
      // Ignore storage quota issues
    }
  }

  function saveAdminFcmState() {
    saveJson(STORAGE_KEYS.ADMIN_FCM_STATE, {
      salesEnabled: state.adminFcm.salesEnabled,
      inventoryEnabled: state.adminFcm.inventoryEnabled,
      token: state.adminFcm.token,
      apiKey: state.adminFcm.apiKey,
      appId: state.adminFcm.appId,
      vapidKey: state.adminFcm.vapidKey,
      alerts: state.adminFcm.alerts.slice(0, 25),
    });
  }

  function unreadAdminAlertsCount() {
    return (state.adminFcm.alerts || []).filter((a) => !a.isRead).length;
  }

  function showBrowserPushNotification(record) {
    if (typeof Notification === 'undefined' || Notification.permission !== 'granted') return;
    const options = {
      body: record.body,
      icon: WIDAX_LOGO_SRC,
      badge: WIDAX_LOGO_SRC,
      tag: `widax-${record.category}-${record.id}`,
      data: { route: 'admin', category: record.category, sku: record.sku || '' },
    };
    if (navigator.serviceWorker && navigator.serviceWorker.getRegistration) {
      navigator.serviceWorker
        .getRegistration('./firebase-messaging-sw.js')
        .then((reg) => {
          if (reg && reg.showNotification) {
            reg.showNotification(record.title, options);
          } else {
            new Notification(record.title, options);
          }
        })
        .catch(() => {
          try {
            new Notification(record.title, options);
          } catch {
            // Ignore notification errors in restricted contexts
          }
        });
    } else {
      try {
        new Notification(record.title, options);
      } catch {
        // Ignore notification errors in restricted contexts
      }
    }
  }

  function dispatchAdminAlert(category, { title, body, companyLabel = 'WIDAX GROUP', sku = '', source = '' } = {}) {
    const enabled = category === 'SALE' ? state.adminFcm.salesEnabled : state.adminFcm.inventoryEnabled;
    if (!enabled) return;
    const topic = category === 'SALE' ? 'admin_sales' : 'admin_inventory';
    const record = {
      id: Date.now() + Math.floor(Math.random() * 1000),
      category,
      title,
      body,
      companyLabel,
      sku,
      timestampMillis: Date.now(),
      isRead: false,
      source: source || `FCM · ${topic}`,
    };
    state.adminFcm.alerts = [record, ...(state.adminFcm.alerts || [])].slice(0, 25);
    saveAdminFcmState();
    showBrowserPushNotification(record);
    try {
      fcmAlertChannel?.postMessage({ type: 'NEW_ALERT', record });
    } catch {
      // Ignore broadcast errors
    }
  }

  async function initWebFcm(forceFetchToken = false) {
    if (typeof Notification !== 'undefined') {
      state.adminFcm.permission = Notification.permission;
    }
    if (!('serviceWorker' in navigator)) return;

    const apiKey = (state.adminFcm.apiKey || '').trim();
    const appId = (state.adminFcm.appId || '').trim();
    const vapidKey = (state.adminFcm.vapidKey || '').trim();
    const swParams = new URLSearchParams();
    if (apiKey) swParams.set('apiKey', apiKey);
    if (appId) swParams.set('appId', appId);
    const swUrl = swParams.toString() ? `./firebase-messaging-sw.js?${swParams.toString()}` : './firebase-messaging-sw.js';

    try {
      const registration = await navigator.serviceWorker.register(swUrl);
      if (!window.firebase || !window.firebase.messaging || !apiKey || !appId) {
        return;
      }
      if (!window.firebase.apps.length) {
        window.firebase.initializeApp({
          apiKey,
          authDomain: 'gen-lang-client-0228797117.firebaseapp.com',
          projectId: 'gen-lang-client-0228797117',
          messagingSenderId: '795899178884',
          appId,
        });
      }
      if (!fcmMessagingInstance) {
        fcmMessagingInstance = window.firebase.messaging();
        fcmMessagingInstance.onMessage((payload) => {
          const data = payload?.data || {};
          const notif = payload?.notification || {};
          const rawCat = String(data.category || data.type || '').toUpperCase();
          const category = rawCat.includes('SALE') || rawCat.includes('VENTA') || rawCat.includes('ORDER') ? 'SALE' : 'INVENTORY';
          dispatchAdminAlert(category, {
            title: notif.title || data.title || 'Alerta Push FCM',
            body: notif.body || data.body || 'Actualización recibida desde Firebase Cloud Messaging.',
            companyLabel: data.company || 'WIDAX GROUP',
            sku: data.sku || '',
            source: 'FCM · REMOTE',
          });
          if (state.route === 'admin' && state.isAdminUnlocked) render();
        });
      }
      if (Notification.permission === 'granted' && (vapidKey || forceFetchToken)) {
        const token = await fcmMessagingInstance.getToken({
          vapidKey: vapidKey || undefined,
          serviceWorkerRegistration: registration,
        });
        if (token) {
          state.adminFcm.token = token;
          saveAdminFcmState();
          if (state.route === 'admin' && state.isAdminUnlocked) render();
        }
      }
    } catch {
      // Missing Web App VAPID/App ID or SW blocked in preview; local admin alert center continues seamlessly
    }
  }

  async function requestWebPushPermission() {
    if (typeof Notification === 'undefined') {
      showToast('Este navegador no soporta Web Push Notifications');
      return;
    }
    try {
      const result = await Notification.requestPermission();
      state.adminFcm.permission = result;
      saveAdminFcmState();
      if (result === 'granted') {
        await initWebFcm(true);
        showToast('✓ Notificaciones push activadas para administración');
      } else {
        showToast('Permiso de notificaciones denegado en el navegador');
      }
      render();
    } catch {
      showToast('No se pudo solicitar el permiso de notificaciones');
    }
  }

  function switchAdminCompany(nextEco, targetTab = null) {
    const prevIdx = ECOSYSTEM_COMPANIES.findIndex((c) => c.id === state.adminEcosystem);
    const nextIdx = ECOSYSTEM_COMPANIES.findIndex((c) => c.id === nextEco);
    state.adminTransitionDir = nextIdx >= prevIdx ? 'next' : 'prev';
    state.adminEcosystem = nextEco;
    if (targetTab && ['STORE', 'CATALOG', 'FINANCE'].includes(targetTab)) {
      state.adminTab = targetTab;
    }
    state.adminSidebarOpen = false;
    persistAdminNavState();
    render();
  }

  function applyTheme() {
    const activeMeta = getEcosystemMeta(state.adminEcosystem);
    const activeProfile = getEcosystemProfile(state.adminEcosystem);
    const effectiveAccent =
      state.adminEcosystem !== 'ALL'
        ? activeProfile.accentHex || activeMeta.accentHex
        : state.config.accentHex || '#C9A961';
    const rgb = hexToRgbTuple(effectiveAccent);

    const root = document.documentElement;
    root.style.setProperty('--accent', effectiveAccent);
    root.style.setProperty('--accent-rgb', rgb);
    root.style.setProperty('--border-subtle', `rgba(${rgb}, 0.25)`);

    const logoText = document.getElementById('brandTitleText') || document.getElementById('brandLogo');
    const brandDisplayName =
      state.adminEcosystem === 'DRAKO'
        ? 'DRAKO'
        : state.adminEcosystem === 'ESENZA'
          ? 'ESENZA'
          : state.adminEcosystem === 'WIDAX_PERFORMANCE'
            ? 'WIDAX'
            : state.config.brandName || 'ESENZA';

    if (logoText) {
      if (brandDisplayName.length >= 2) {
        const idx = brandDisplayName.length - 2;
        logoText.innerHTML = `${escapeHtml(brandDisplayName.slice(0, idx))}<span class="accent-letter">${escapeHtml(brandDisplayName[idx])}</span>${escapeHtml(brandDisplayName.slice(idx + 1))}`;
      } else {
        logoText.textContent = brandDisplayName;
      }
    }

    const isDrakoContext =
      (state.route === 'admin' && state.adminEcosystem === 'DRAKO') ||
      (state.route === 'catalog' && state.selectedUniverse === 'SUPPLEMENT');

    const emblemImg = document.getElementById('brandEmblemImg');
    if (emblemImg) {
      emblemImg.src = isDrakoContext ? DRAKO_LOGO_SRC : WIDAX_LOGO_SRC;
      emblemImg.alt = activeProfile.publicName || brandDisplayName;
    }

    const topBackdrop = document.getElementById('topPageBackdrop');
    const topBackdropImg = document.getElementById('topPageBackdropImg');
    if (topBackdrop && topBackdropImg) {
      topBackdropImg.src = isDrakoContext ? DRAKO_LOGO_SRC : WIDAX_LOGO_SRC;
      topBackdrop.classList.toggle('is-drako', isDrakoContext);
    }

    const subText = document.getElementById('brandSubtitleText');
    if (subText) {
      subText.textContent =
        state.adminEcosystem !== 'ALL'
          ? activeProfile.division.toUpperCase()
          : state.route === 'admin'
            ? 'PANEL MULTI-EMPRESA'
            : 'ALTA PERFUMERÍA & RENDIMIENTO';
    }

    const headerPill = document.getElementById('headerCompanyPill');
    const headerDot = document.getElementById('headerCompanyDot');
    const headerLabel = document.getElementById('headerCompanyLabel');
    if (headerPill && headerDot && headerLabel) {
      const showPill = state.adminEcosystem !== 'ALL' || state.route === 'admin';
      headerPill.hidden = !showPill;
      if (showPill) {
        headerDot.style.background = effectiveAccent;
        headerLabel.textContent =
          state.adminEcosystem !== 'ALL'
            ? `${activeMeta.shortLabel} · ${activeProfile.division}`
            : 'WIDAX GROUP · Global';
      }
    }
  }

  function getEcosystemMeta(compId = state.adminEcosystem) {
    return ECOSYSTEM_COMPANIES.find((c) => c.id === compId) || ECOSYSTEM_COMPANIES[0];
  }

  function getEcosystemProfile(compId = state.adminEcosystem) {
    const meta = getEcosystemMeta(compId);
    return state.ecosystemProfiles[meta.id] || DEFAULT_ECOSYSTEM_PROFILES[meta.id];
  }

  function getEcosystemScopedProducts(compId = state.adminEcosystem) {
    const meta = getEcosystemMeta(compId);
    if (!meta.targetUniverse) return state.products;
    return state.products.filter((p) => p.universe === meta.targetUniverse);
  }

  function expenseBelongsToCompany(expense, compId) {
    if (!compId || compId === 'ALL') return true;
    const cat = String(expense?.category || '').toLowerCase();
    const concept = String(expense?.concept || '').toLowerCase();

    if (cat.includes('· drako')) return compId === 'DRAKO';
    if (cat.includes('· esenza')) return compId === 'ESENZA';
    if (cat.includes('· widax perf')) return compId === 'WIDAX_PERFORMANCE';

    const isDrako =
      cat.includes('inventario') ||
      concept.includes('creatina') ||
      concept.includes('suplement') ||
      concept.includes('prote') ||
      concept.includes('mass');
    if (isDrako) return compId === 'DRAKO';

    const isWidaxPerf =
      cat.includes('publicidad') ||
      cat.includes('operación') ||
      cat.includes('coaching') ||
      concept.includes('instagram') ||
      concept.includes('coach') ||
      concept.includes('entren');
    if (isWidaxPerf) return compId === 'WIDAX_PERFORMANCE';

    return compId === 'ESENZA';
  }

  function computeEcosystemFinance(compId = state.adminEcosystem) {
    const meta = getEcosystemMeta(compId);
    const scopedProducts = getEcosystemScopedProducts(compId);
    const scopedNames = scopedProducts.map((p) => p.name.toLowerCase());

    let liveOrdersRevenue = 0;
    let matchingOrdersCount = 0;
    state.orders.forEach((o) => {
      if (compId === 'ALL') {
        liveOrdersRevenue += Number(o.totalCop || 0);
        matchingOrdersCount += 1;
      } else {
        const summaryLower = String(o.itemsSummary || '').toLowerCase();
        if (scopedNames.some((n) => summaryLower.includes(n))) {
          liveOrdersRevenue += Number(o.totalCop || 0);
          matchingOrdersCount += 1;
        }
      }
    });

    const baseIncome = Math.round(6200000 * meta.revenueWeight);
    const totalIncome = baseIncome + liveOrdersRevenue;
    const scopedExpenses = compId === 'ALL'
      ? state.expenses
      : state.expenses.filter((ex) => expenseBelongsToCompany(ex, compId));
    const totalExpense = scopedExpenses.reduce((s, e) => s + Number(e.amountCop || 0), 0);
    const netProfit = totalIncome - totalExpense;
    const marginPct = totalIncome > 0 ? Math.round((netProfit / totalIncome) * 100) : 0;
    const totalOrdersCount = meta.baseOrdersCount + matchingOrdersCount;
    const avgTicket = totalOrdersCount > 0 ? Math.round(totalIncome / totalOrdersCount) : 0;

    const days = ['Lun', 'Mar', 'Mié', 'Jue', 'Vie', 'Sáb', 'Dom'];
    const chartData = days.map((lbl, i) => ({
      lbl,
      inc: Math.round((totalIncome / 7) * (0.78 + 0.32 * Math.sin(i + 1))),
      exp: Math.round((totalExpense / 7) * (0.7 + 0.35 * Math.cos(i + 0.5))),
    }));
    const maxChart = Math.max(1, ...chartData.flatMap((d) => [d.inc, d.exp]));

    return {
      totalIncome,
      totalExpense,
      netProfit,
      marginPct,
      totalOrdersCount,
      avgTicket,
      scopedExpenses,
      chartData,
      maxChart,
    };
  }

  function normalizeSkuRangeMonths(raw) {
    const num = Number(raw);
    if (num === 3 || num === 6 || num === 12) return num;
    return 6;
  }

  function computeSalesBySkuMonthly(
    compId = state.adminEcosystem,
    rangeMonths = state.adminSkuRange
  ) {
    const count = normalizeSkuRangeMonths(rangeMonths);
    const now = new Date();
    const monthNames = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];
    const months = [];
    for (let offset = count - 1; offset >= 0; offset--) {
      const dt = new Date(now.getFullYear(), now.getMonth() - offset, 1);
      months.push({
        index: count - 1 - offset,
        key: `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}`,
        label: monthNames[dt.getMonth()],
        year: dt.getFullYear(),
        month: dt.getMonth(),
      });
    }

    const palette = ['#C9A961', '#4CA67A', '#E07A5F', '#8FA7C4', '#D4958A'];
    const scoped = getEcosystemScopedProducts(compId);
    const liveBySkuMonth = new Map();

    state.orders.forEach((order) => {
      const dt = new Date(Number(order.createdAtMillis || Date.now()));
      const mKey = `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, '0')}`;
      if (Array.isArray(order.rawItems) && order.rawItems.length > 0) {
        order.rawItems.forEach((ri) => {
          const prod = state.products.find((p) => p.id === ri.productId);
          if (!prod) return;
          const sku = prod.sku || defaultSkuFor(prod.id, prod.universe);
          const mapKey = `${sku}::${mKey}`;
          const prev = liveBySkuMonth.get(mapKey) || { units: 0, revenue: 0 };
          const qty = Math.max(1, Number(ri.quantity || 1));
          const rev = Number(ri.unitPriceCop || prod.basePriceCop || 0) * qty;
          liveBySkuMonth.set(mapKey, { units: prev.units + qty, revenue: prev.revenue + rev });
        });
      } else {
        const summary = String(order.itemsSummary || '').toLowerCase();
        scoped.forEach((prod) => {
          const sku = prod.sku || defaultSkuFor(prod.id, prod.universe);
          if (summary.includes(prod.name.toLowerCase()) || summary.includes(sku.toLowerCase())) {
            const mapKey = `${sku}::${mKey}`;
            const prev = liveBySkuMonth.get(mapKey) || { units: 0, revenue: 0 };
            liveBySkuMonth.set(mapKey, {
              units: prev.units + 1,
              revenue: prev.revenue + Number(prod.basePriceCop || 0),
            });
          }
        });
      }
    });

    const allSeries = scoped.map((prod) => {
      const sku = prod.sku || defaultSkuFor(prod.id, prod.universe);
      let hash = 0;
      for (let i = 0; i < sku.length; i++) {
        hash = (hash * 31 + sku.charCodeAt(i)) % 997;
      }
      const reviewAnchor = Math.max(8, Math.round((Number(prod.reviewCount || 20) + 12) * 0.38));
      const badgeBoost = prod.badgeTag ? 1.15 : 1.0;
      const unitAvgPrice =
        prod.sizes && prod.sizes.length
          ? Math.round(prod.sizes.reduce((s, o) => s + Number(o.priceCop || 0), 0) / prod.sizes.length)
          : Number(prod.basePriceCop || 50000);

      const points = months.map((m, idx) => {
        const progress = count <= 1 ? 1 : idx / (count - 1);
        const curveFactor = 0.64 + 0.42 * progress;
        const wave = 0.88 + 0.24 * Math.sin(idx * 1.15 + (hash % 17));
        const baseUnits = Math.max(2, Math.round(reviewAnchor * badgeBoost * curveFactor * wave * 0.55));
        const live = liveBySkuMonth.get(`${sku}::${m.key}`) || { units: 0, revenue: 0 };
        const units = baseUnits + live.units;
        const revenue = baseUnits * unitAvgPrice + live.revenue;
        return {
          month: m.label,
          monthKey: m.key,
          monthIndex: idx,
          units,
          revenue,
        };
      });

      const totalRevenue = points.reduce((s, pt) => s + pt.revenue, 0);
      const totalUnits = points.reduce((s, pt) => s + pt.units, 0);
      const firstVal = points[0]?.revenue || 1;
      const lastVal = points[points.length - 1]?.revenue || firstVal;
      const growthPct = Math.round(((lastVal - firstVal) / Math.max(1, firstVal)) * 100);

      return {
        id: prod.id,
        sku,
        name: prod.name,
        universe: prod.universe,
        points,
        totalRevenue,
        totalUnits,
        growthPct,
      };
    });

    const sortKey = state.adminSkuMetric === 'UNITS' ? 'totalUnits' : 'totalRevenue';
    const topSeries = [...allSeries]
      .sort((a, b) => b[sortKey] - a[sortKey])
      .slice(0, 5)
      .map((item, idx) => ({
        ...item,
        color: palette[idx % palette.length],
      }));

    const grandTotalRevenue = topSeries.reduce((s, item) => s + item.totalRevenue, 0);
    const grandTotalUnits = topSeries.reduce((s, item) => s + item.totalUnits, 0);
    return {
      months,
      rangeMonths: count,
      topSeries,
      grandTotalRevenue,
      grandTotalUnits,
    };
  }

  function renderSkuLegendHtml(topSeries, isUnits) {
    return topSeries
      .map((item) => {
        const isFocused = state.adminSkuFocus === item.sku;
        const isDimmed = Boolean(state.adminSkuFocus && !isFocused);
        const totalLabel = isUnits ? `${item.totalUnits} u` : formatCop(item.totalRevenue);
        const growthSign = item.growthPct >= 0 ? `+${item.growthPct}%` : `${item.growthPct}%`;
        return `
          <button
            type="button"
            class="sku-legend-pill ${isFocused ? 'active' : ''} ${isDimmed ? 'dimmed' : ''}"
            style="--sku-color:${escapeHtml(item.color)};"
            data-action="sku-chart-focus"
            data-sku="${escapeHtml(item.sku)}"
            title="Toca para resaltar ${escapeHtml(item.sku)}"
          >
            <span class="sku-legend-dot" style="background:${escapeHtml(item.color)};"></span>
            <strong>${escapeHtml(item.sku)}</strong>
            <span>${escapeHtml(item.name)}</span>
            <span style="color:${item.growthPct >= 0 ? 'var(--emerald)' : 'var(--coral)'};font-weight:700;">${growthSign}</span>
            <span style="color:var(--muted);">· ${totalLabel}</span>
          </button>`;
      })
      .join('');
  }

  function renderSkuRankingHtml(topSeries, isUnits) {
    const maxSeriesTotal = Math.max(
      1,
      ...topSeries.map((s) => (isUnits ? s.totalUnits : s.totalRevenue))
    );
    return topSeries
      .map((item, rank) => {
        const totalVal = isUnits ? item.totalUnits : item.totalRevenue;
        const pct = Math.max(8, Math.round((totalVal / maxSeriesTotal) * 100));
        const lastPt = item.points[item.points.length - 1];
        const lastVal = isUnits ? `${lastPt?.units || 0} u este mes` : `${formatCop(lastPt?.revenue || 0)} este mes`;
        return `
          <div class="sku-ranking-row" data-sku="${escapeHtml(item.sku)}">
            <span class="sku-code-badge" data-role="rank-badge">#${rank + 1} · ${escapeHtml(item.sku)}</span>
            <div style="min-width:0;">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                <strong style="font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${escapeHtml(item.name)}</strong>
                <small data-role="last-month" style="font-size:10px;color:var(--muted);white-space:nowrap;">${lastVal}</small>
              </div>
              <div class="sku-bar-track">
                <div class="sku-bar-fill" style="width:${pct}%;background:${escapeHtml(item.color)};"></div>
              </div>
            </div>
            <strong data-role="total-val" style="font-size:12px;color:${escapeHtml(item.color)};white-space:nowrap;">${isUnits ? `${item.totalUnits} u` : formatCop(item.totalRevenue)}</strong>
          </div>`;
      })
      .join('');
  }

  function renderSalesBySkuCardHtml(activeProfile) {
    const skuAnalytics = computeSalesBySkuMonthly();
    const { topSeries, rangeMonths } = skuAnalytics;
    const isUnits = state.adminSkuMetric === 'UNITS';

    if (!topSeries.length) {
      return `
        <section class="sku-trend-card" id="salesBySkuCard">
          <span class="eyebrow-mini">D3 ANALYTICS · SALES BY SKU</span>
          <h3 style="margin:4px 0;">Sales by SKU · Tendencia Mensual</h3>
          <p style="font-size:12px;color:var(--muted);">No hay SKUs disponibles en esta división para graficar.</p>
        </section>`;
    }

    return `
      <section class="sku-trend-card" id="salesBySkuCard">
        <div class="sku-trend-header">
          <div>
            <span class="eyebrow-mini">D3 ANALYTICS · TOP SELLING ITEMS</span>
            <h3 style="margin:2px 0 4px;">Sales by SKU · Tendencia Mensual</h3>
            <p id="salesBySkuSubtitle" style="font-size:12px;color:var(--muted);">Rendimiento de los ${topSeries.length} SKUs con mayor rotación en ${escapeHtml(activeProfile.publicName)} (últimos ${rangeMonths} meses).</p>
          </div>
          <div class="sku-trend-controls">
            <div class="sku-range-pills" role="group" aria-label="Rango de meses">
              ${[3, 6, 12]
                .map(
                  (rm) => `
                <button
                  type="button"
                  class="filter-pill ${rangeMonths === rm ? 'active' : ''}"
                  data-action="sku-chart-range"
                  data-range="${rm}"
                >${rm}M</button>`
                )
                .join('')}
            </div>
            <div class="sku-metric-pills" role="group" aria-label="Métrica del gráfico">
              <button
                type="button"
                class="filter-pill ${!isUnits ? 'active' : ''}"
                data-action="sku-chart-metric"
                data-metric="REVENUE"
              >Ingresos (COP)</button>
              <button
                type="button"
                class="filter-pill ${isUnits ? 'active' : ''}"
                data-action="sku-chart-metric"
                data-metric="UNITS"
              >Unidades</button>
            </div>
          </div>
        </div>

        <div class="sku-legend-row" id="salesBySkuLegend" role="list" aria-label="Leyenda de SKUs líderes">
          ${renderSkuLegendHtml(topSeries, isUnits)}
        </div>

        <div class="d3-sku-stage">
          <div id="d3SalesBySkuChart" class="d3-sku-chart-wrap" aria-label="Gráfica mensual de ventas por SKU con D3"></div>
          <div id="d3SkuTooltip" class="d3-sku-tooltip" hidden></div>
        </div>

        <div class="sku-ranking-list" id="salesBySkuRanking">
          ${renderSkuRankingHtml(topSeries, isUnits)}
        </div>
      </section>
    `;
  }

  function updateSalesBySkuInPlace() {
    const card = document.getElementById('salesBySkuCard');
    if (!card) {
      render();
      return;
    }

    const activeProfile = getEcosystemProfile();
    const { topSeries, rangeMonths } = computeSalesBySkuMonthly();
    const isUnits = state.adminSkuMetric === 'UNITS';

    card.querySelectorAll('[data-action="sku-chart-range"]').forEach((btn) => {
      btn.classList.toggle('active', Number(btn.dataset.range) === rangeMonths);
    });
    card.querySelectorAll('[data-action="sku-chart-metric"]').forEach((btn) => {
      const m = btn.dataset.metric === 'UNITS' ? 'UNITS' : 'REVENUE';
      btn.classList.toggle('active', m === state.adminSkuMetric);
    });

    const subtitleEl = document.getElementById('salesBySkuSubtitle');
    if (subtitleEl) {
      subtitleEl.textContent = `Rendimiento de los ${topSeries.length} SKUs con mayor rotación en ${activeProfile.publicName} (últimos ${rangeMonths} meses).`;
    }

    const legendEl = document.getElementById('salesBySkuLegend');
    if (legendEl) {
      legendEl.innerHTML = renderSkuLegendHtml(topSeries, isUnits);
    }

    const rankingEl = document.getElementById('salesBySkuRanking');
    if (rankingEl) {
      const existingRows = Array.from(rankingEl.querySelectorAll('.sku-ranking-row'));
      const existingSkus = existingRows.map((el) => el.dataset.sku);
      const nextSkus = topSeries.map((s) => s.sku);
      const sameOrder =
        existingSkus.length === nextSkus.length &&
        existingSkus.every((s, idx) => s === nextSkus[idx]);

      if (sameOrder) {
        const maxSeriesTotal = Math.max(
          1,
          ...topSeries.map((s) => (isUnits ? s.totalUnits : s.totalRevenue))
        );
        topSeries.forEach((item, rank) => {
          const row = existingRows[rank];
          const totalVal = isUnits ? item.totalUnits : item.totalRevenue;
          const pct = Math.max(8, Math.round((totalVal / maxSeriesTotal) * 100));
          const lastPt = item.points[item.points.length - 1];
          const lastVal = isUnits ? `${lastPt?.units || 0} u este mes` : `${formatCop(lastPt?.revenue || 0)} este mes`;

          const badge = row.querySelector('[data-role="rank-badge"]');
          if (badge) badge.textContent = `#${rank + 1} · ${item.sku}`;
          const lastEl = row.querySelector('[data-role="last-month"]');
          if (lastEl) lastEl.textContent = lastVal;
          const totalEl = row.querySelector('[data-role="total-val"]');
          if (totalEl) {
            totalEl.textContent = isUnits ? `${item.totalUnits} u` : formatCop(item.totalRevenue);
            totalEl.style.color = item.color;
          }
          const barFill = row.querySelector('.sku-bar-fill');
          if (barFill) {
            barFill.style.width = `${pct}%`;
            barFill.style.background = item.color;
          }
        });
      } else {
        rankingEl.innerHTML = renderSkuRankingHtml(topSeries, isUnits);
      }
    }

    renderAdminSkuD3Chart(false);
  }

  function renderAdminSkuD3Chart(forceRebuild = false) {
    if (state.route !== 'admin' || !state.isAdminUnlocked || state.adminTab !== 'FINANCE') return;
    const containerEl = document.getElementById('d3SalesBySkuChart');
    const tooltipEl = document.getElementById('d3SkuTooltip');
    if (!containerEl) return;

    if (typeof window.d3 === 'undefined') {
      containerEl.innerHTML = `<p style="font-size:12px;color:var(--muted);padding:24px;text-align:center;">Cargando librería D3.js para visualizar Sales by SKU...</p>`;
      return;
    }

    const d3 = window.d3;
    const TRANSITION_MS = 500;
    const { months, topSeries } = computeSalesBySkuMonthly();
    if (!topSeries.length) return;

    const isUnits = state.adminSkuMetric === 'UNITS';
    const valOf = (pt) => (isUnits ? pt.units : pt.revenue);

    const fullWidth = Math.max(320, Math.min(820, containerEl.clientWidth || 620));
    const fullHeight = fullWidth < 460 ? 235 : 272;
    const margin = { top: 18, right: 18, bottom: 28, left: 54 };
    const width = fullWidth - margin.left - margin.right;
    const height = fullHeight - margin.top - margin.bottom;

    let ctx = containerEl.__skuChartCtx;
    const needsCreate =
      forceRebuild ||
      !ctx ||
      !containerEl.contains(ctx.svg.node()) ||
      Math.abs(ctx.fullWidth - fullWidth) > 8 ||
      ctx.marginLeft !== margin.left;

    if (needsCreate) {
      const containerSel = d3.select(containerEl);
      containerSel.selectAll('*').remove();

      const svg = containerSel
        .append('svg')
        .attr('viewBox', `0 0 ${fullWidth} ${fullHeight}`)
        .attr('preserveAspectRatio', 'xMidYMid meet');

      const defs = svg.append('defs');
      const g = svg.append('g').attr('transform', `translate(${margin.left},${margin.top})`);

      const gridG = g.append('g').attr('class', 'grid-lines');
      const barsG = g.append('g').attr('class', 'bars-layer');
      const areaG = g.append('g').attr('class', 'area-layer');
      const xAxisG = g.append('g').attr('class', 'axis axis-x').attr('transform', `translate(0,${height})`);
      const yAxisG = g.append('g').attr('class', 'axis axis-y');
      const linesG = g.append('g').attr('class', 'lines-layer');
      const dotsG = g.append('g').attr('class', 'dots-layer');
      const crosshair = g
        .append('line')
        .attr('y1', 0)
        .attr('y2', height)
        .attr('stroke', 'rgba(201,169,97,0.6)')
        .attr('stroke-width', 1.2)
        .attr('stroke-dasharray', '3,3')
        .style('opacity', 0);

      const overlay = g
        .append('rect')
        .attr('width', width)
        .attr('height', height)
        .attr('fill', 'transparent')
        .style('cursor', 'crosshair');

      ctx = {
        svg,
        defs,
        g,
        gridG,
        barsG,
        areaG,
        xAxisG,
        yAxisG,
        linesG,
        dotsG,
        crosshair,
        overlay,
        fullWidth,
        fullHeight,
        width,
        height,
        marginLeft: margin.left,
        latest: null,
      };
      containerEl.__skuChartCtx = ctx;

      const showMonthTooltip = (mIdx, clientOffsetX) => {
        const latest = ctx.latest;
        if (!latest) return;
        const m = latest.months[mIdx];
        if (!m || !tooltipEl) return;
        const mx = latest.monthXs[mIdx];
        ctx.crosshair.attr('x1', mx).attr('x2', mx).style('opacity', 1);

        ctx.barsG.selectAll('rect.sku-d3-bar').attr('fill-opacity', (d) => {
          const focusMatch = !state.adminSkuFocus || state.adminSkuFocus === d.sku;
          if (d.monthIndex === mIdx) return focusMatch ? 0.92 : 0.34;
          return focusMatch ? 0.38 : 0.1;
        });

        ctx.dotsG.selectAll('circle.sku-pt').attr('r', (d) => (d.monthIndex === mIdx ? 5.4 : 3.0));

        const rankedRows = [...latest.topSeries]
          .map((s) => ({
            sku: s.sku,
            name: s.name,
            color: s.color,
            pt: s.points[mIdx],
          }))
          .filter((r) => Boolean(r.pt))
          .sort((a, b) => latest.valOf(b.pt) - latest.valOf(a.pt));

        tooltipEl.innerHTML = `
          <span class="d3-sku-tooltip-title">${escapeHtml(m.label)} ${m.year}</span>
          ${rankedRows
            .map(
              (r) => `
            <div class="d3-sku-tooltip-row">
              <span style="display:flex;align-items:center;gap:5px;min-width:0;">
                <span class="sku-legend-dot" style="background:${escapeHtml(r.color)};width:7px;height:7px;"></span>
                <strong style="font-size:10px;">${escapeHtml(r.sku)}</strong>
              </span>
              <strong style="color:${escapeHtml(r.color)};">${latest.isUnits ? `${r.pt.units} u` : formatCop(r.pt.revenue)}</strong>
            </div>`
            )
            .join('')}
        `;
        tooltipEl.hidden = false;
        const stageWidth = containerEl.parentElement?.clientWidth || latest.fullWidth;
        const leftPx = Math.min(Math.max(12, clientOffsetX + 14), Math.max(12, stageWidth - 210));
        tooltipEl.style.left = `${leftPx}px`;
        tooltipEl.style.top = '12px';
      };

      overlay
        .on('mousemove touchstart', (event) => {
          const latest = ctx.latest;
          if (!latest || !latest.monthXs.length) return;
          const [px] = d3.pointer(event);
          let nearestIdx = 0;
          let minDist = Infinity;
          latest.monthXs.forEach((mx, idx) => {
            const dist = Math.abs(px - mx);
            if (dist < minDist) {
              minDist = dist;
              nearestIdx = idx;
            }
          });
          showMonthTooltip(nearestIdx, latest.marginLeft + latest.monthXs[nearestIdx]);
        })
        .on('mouseleave', () => {
          ctx.crosshair.style('opacity', 0);
          ctx.barsG.selectAll('rect.sku-d3-bar').attr('fill-opacity', (d) =>
            !state.adminSkuFocus || state.adminSkuFocus === d.sku ? 0.58 : 0.14
          );
          ctx.dotsG.selectAll('circle.sku-pt').attr('r', (d) =>
            state.adminSkuFocus === d.sku ? 4.0 : 3.0
          );
          if (tooltipEl) tooltipEl.hidden = true;
        });
    }

    const { svg, defs, gridG, barsG, areaG, xAxisG, yAxisG, linesG, dotsG } = ctx;
    const t = d3.transition().duration(TRANSITION_MS).ease(d3.easeCubicOut);

    const xBand = d3
      .scaleBand()
      .domain(months.map((m) => m.key))
      .range([0, width])
      .paddingInner(months.length >= 12 ? 0.18 : 0.24)
      .paddingOuter(0.08);

    const xSub = d3
      .scaleBand()
      .domain(topSeries.map((s) => s.sku))
      .range([0, xBand.bandwidth()])
      .padding(0.14);

    const xCenter = (mKey) => (xBand(mKey) || 0) + xBand.bandwidth() / 2;
    const monthLabelByKey = new Map(months.map((m) => [m.key, m.label]));

    const maxVal = d3.max(topSeries, (s) => d3.max(s.points, valOf)) || 10;
    const y = d3
      .scaleLinear()
      .domain([0, maxVal * 1.16])
      .nice()
      .range([height, 0]);

    const formatYTick = (v) => {
      if (isUnits) return `${Math.round(v)}u`;
      if (v >= 1000000) return `$${(v / 1000000).toFixed(1)}M`;
      if (v >= 1000) return `$${Math.round(v / 1000)}k`;
      return `$${Math.round(v)}`;
    };

    // Grid lines with 500ms transition
    gridG
      .selectAll('line.grid-line')
      .data(y.ticks(5), (d) => String(d))
      .join(
        (enter) =>
          enter
            .append('line')
            .attr('class', 'grid-line')
            .attr('x1', 0)
            .attr('x2', width)
            .attr('y1', (d) => y(d))
            .attr('y2', (d) => y(d))
            .attr('stroke', 'rgba(255,255,255,0.08)')
            .attr('stroke-dasharray', '3,4')
            .attr('opacity', 0)
            .call((s) => s.transition(t).attr('opacity', 1)),
        (update) =>
          update.call((s) =>
            s
              .transition(t)
              .attr('x2', width)
              .attr('y1', (d) => y(d))
              .attr('y2', (d) => y(d))
              .attr('opacity', 1)
          ),
        (exit) => exit.call((s) => s.transition(t).attr('opacity', 0).remove())
      );

    // Axes with 500ms transition
    xAxisG
      .transition(t)
      .call(
        d3
          .axisBottom(xBand)
          .tickFormat((k) => monthLabelByKey.get(k) || k)
          .tickSizeOuter(0)
      );

    yAxisG
      .transition(t)
      .call(d3.axisLeft(y).ticks(5).tickFormat(formatYTick).tickSizeOuter(0));

    // Clustered D3 sales trend bars with 500ms enter / update / exit transitions
    const barData = [];
    months.forEach((m) => {
      topSeries.forEach((series) => {
        const pt = series.points[m.index];
        barData.push({
          id: `${series.sku}__${m.key}`,
          sku: series.sku,
          name: series.name,
          color: series.color,
          monthKey: m.key,
          monthLabel: m.label,
          monthIndex: m.index,
          value: pt ? valOf(pt) : 0,
        });
      });
    });

    const barWidth = Math.max(2, xSub.bandwidth());
    const barRadius = Math.min(4, Math.max(1.5, barWidth / 3));

    barsG
      .selectAll('rect.sku-d3-bar')
      .data(barData, (d) => d.id)
      .join(
        (enter) =>
          enter
            .append('rect')
            .attr('class', 'sku-d3-bar')
            .attr('data-sku', (d) => d.sku)
            .attr('data-month-key', (d) => d.monthKey)
            .attr('x', (d) => (xBand(d.monthKey) || 0) + (xSub(d.sku) || 0))
            .attr('width', barWidth)
            .attr('y', height)
            .attr('height', 0)
            .attr('rx', barRadius)
            .attr('fill', (d) => d.color)
            .attr('fill-opacity', 0)
            .call((enterSel) =>
              enterSel
                .transition(t)
                .attr('x', (d) => (xBand(d.monthKey) || 0) + (xSub(d.sku) || 0))
                .attr('width', barWidth)
                .attr('y', (d) => y(d.value))
                .attr('height', (d) => Math.max(0, height - y(d.value)))
                .attr('rx', barRadius)
                .attr('fill-opacity', (d) => (!state.adminSkuFocus || state.adminSkuFocus === d.sku ? 0.58 : 0.14))
            ),
        (update) =>
          update
            .attr('data-sku', (d) => d.sku)
            .attr('data-month-key', (d) => d.monthKey)
            .call((updateSel) =>
              updateSel
                .transition(t)
                .attr('x', (d) => (xBand(d.monthKey) || 0) + (xSub(d.sku) || 0))
                .attr('width', barWidth)
                .attr('y', (d) => y(d.value))
                .attr('height', (d) => Math.max(0, height - y(d.value)))
                .attr('rx', barRadius)
                .attr('fill', (d) => d.color)
                .attr('fill-opacity', (d) => (!state.adminSkuFocus || state.adminSkuFocus === d.sku ? 0.58 : 0.14))
            ),
        (exit) =>
          exit.call((exitSel) =>
            exit
              .transition(t)
              .attr('y', height)
              .attr('height', 0)
              .attr('fill-opacity', 0)
              .remove()
          )
      );

    // Gradient area + smooth trend lines
    const lineGen = d3
      .line()
      .x((d) => xCenter(d.monthKey))
      .y((d) => y(valOf(d)))
      .curve(d3.curveMonotoneX);

    const areaGen = d3
      .area()
      .x((d) => xCenter(d.monthKey))
      .y0(height)
      .y1((d) => y(valOf(d)))
      .curve(d3.curveMonotoneX);

    const areaTarget = topSeries.find((s) => s.sku === state.adminSkuFocus) || topSeries[0];
    if (areaTarget) {
      const gradId = `skuAreaGrad_${areaTarget.sku.replace(/[^a-zA-Z0-9]/g, '')}`;
      let grad = defs.select(`#${gradId}`);
      if (grad.empty()) {
        grad = defs
          .append('linearGradient')
          .attr('id', gradId)
          .attr('x1', '0%')
          .attr('y1', '0%')
          .attr('x2', '0%')
          .attr('y2', '100%');
        grad.append('stop').attr('offset', '0%').attr('stop-color', areaTarget.color).attr('stop-opacity', 0.2);
        grad.append('stop').attr('offset', '100%').attr('stop-color', areaTarget.color).attr('stop-opacity', 0.0);
      }

      areaG
        .selectAll('path.sku-area')
        .data([areaTarget.points])
        .join('path')
        .attr('class', 'sku-area')
        .attr('fill', `url(#${gradId})`)
        .transition(t)
        .attr('d', areaGen);
    }

    linesG
      .selectAll('path.sku-trend-line')
      .data(topSeries, (s) => s.sku)
      .join(
        (enter) =>
          enter
            .append('path')
            .attr('class', 'sku-trend-line')
            .attr('fill', 'none')
            .attr('stroke', (s) => s.color)
            .attr('stroke-linecap', 'round')
            .attr('stroke-opacity', 0)
            .attr('stroke-width', (s, idx) =>
              state.adminSkuFocus === s.sku ? 3.0 : idx === 0 ? 2.6 : 1.9
            )
            .attr('d', (s) => lineGen(s.points))
            .call((s) =>
              s
                .transition(t)
                .attr('stroke-opacity', (series) =>
                  !state.adminSkuFocus || state.adminSkuFocus === series.sku ? 0.94 : 0.2
                )
            ),
        (update) =>
          update.call((s) =>
            s
              .transition(t)
              .attr('stroke', (series) => series.color)
              .attr('stroke-width', (series, idx) =>
                state.adminSkuFocus === series.sku ? 3.0 : idx === 0 ? 2.6 : 1.9
              )
              .attr('stroke-opacity', (series) =>
                !state.adminSkuFocus || state.adminSkuFocus === series.sku ? 0.94 : 0.2
              )
              .attr('d', (series) => lineGen(series.points))
          ),
        (exit) => exit.call((s) => s.transition(t).attr('stroke-opacity', 0).remove())
      );

    dotsG
      .selectAll('circle.sku-pt')
      .data(barData, (d) => d.id)
      .join(
        (enter) =>
          enter
            .append('circle')
            .attr('class', 'sku-pt')
            .attr('cx', (d) => xCenter(d.monthKey))
            .attr('cy', height)
            .attr('r', (d) => (state.adminSkuFocus === d.sku ? 4.0 : 3.0))
            .attr('fill', '#0A0A0A')
            .attr('stroke', (d) => d.color)
            .attr('stroke-width', 1.8)
            .attr('opacity', 0)
            .call((s) =>
              s
                .transition(t)
                .attr('cx', (d) => xCenter(d.monthKey))
                .attr('cy', (d) => y(d.value))
                .attr('opacity', (d) => (!state.adminSkuFocus || state.adminSkuFocus === d.sku ? 1 : 0.22))
            ),
        (update) =>
          update.call((s) =>
            s
              .transition(t)
              .attr('cx', (d) => xCenter(d.monthKey))
              .attr('cy', (d) => y(d.value))
              .attr('r', (d) => (state.adminSkuFocus === d.sku ? 4.0 : 3.0))
              .attr('stroke', (d) => d.color)
              .attr('opacity', (d) => (!state.adminSkuFocus || state.adminSkuFocus === d.sku ? 1 : 0.22))
          ),
        (exit) => exit.call((s) => s.transition(t).attr('cy', height).attr('opacity', 0).remove())
      );

    const monthXs = months.map((m) => xCenter(m.key));
    ctx.latest = {
      months,
      topSeries,
      monthXs,
      isUnits,
      valOf,
      fullWidth,
      marginLeft: margin.left,
    };
  }

  function getProductCompany(product) {
    if (product?.companyName && product.companyName.trim()) {
      return product.companyName.trim();
    }
    if (product?.universe === 'FRAGRANCE') return getEcosystemProfile('ESENZA').publicName;
    if (product?.universe === 'SUPPLEMENT') return getEcosystemProfile('DRAKO').publicName;
    if (product?.universe === 'TRAINING') return getEcosystemProfile('WIDAX_PERFORMANCE').publicName;
    return 'WIDAX GROUP';
  }

  function showToast(message) {
    const banner = document.getElementById('toastBanner');
    if (!banner) return;
    banner.textContent = message;
    banner.classList.add('visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
      banner.classList.remove('visible');
    }, 2300);
  }

  function isInWishlist(productId) {
    return state.wishlist.some((w) => w.productId === productId);
  }

  function toggleWishlist(productId) {
    const exists = isInWishlist(productId);
    if (exists) {
      state.wishlist = state.wishlist.filter((w) => w.productId !== productId);
      showToast('Eliminado de tu wishlist');
    } else {
      const p = state.products.find((item) => item.id === productId);
      state.wishlist = [
        {
          productId,
          productName: p ? p.name : '',
          categoryLabel: p ? p.categoryLabel : '',
          basePriceCop: p ? p.basePriceCop : 0,
          universe: p ? p.universe : '',
          createdAtMillis: Date.now(),
        },
        ...state.wishlist,
      ];
      showToast('♥ Guardado en tu wishlist');
    }
    saveJson(STORAGE_KEYS.WISHLIST, state.wishlist);
    render();
  }

  function getSelectedOption(product) {
    if (!product.sizes || product.sizes.length === 0) return null;
    const idx = state.selectedSizeByProduct[product.id] ?? 0;
    return product.sizes[idx] || product.sizes[0];
  }

  function getDefaultVariant(product) {
    const opt = getSelectedOption(product);
    if (opt) return { label: opt.label, priceCop: opt.priceCop };
    if (product.universe === 'SUPPLEMENT') {
      return { label: product.categoryLabel.split(' ·')[0] || 'Unidad', priceCop: product.basePriceCop };
    }
    if (product.universe === 'TRAINING') {
      return { label: 'Programa', priceCop: product.basePriceCop };
    }
    return { label: 'Estándar', priceCop: product.basePriceCop };
  }

  function addToCart(product, variantLabel, unitPriceCop, quantity = 1) {
    if (!product.isAvailable) {
      showToast('Producto temporalmente agotado');
      return;
    }
    const existing = state.cart.find(
      (c) => c.productId === product.id && c.variantLabel === variantLabel
    );
    if (existing) {
      existing.quantity += quantity;
    } else {
      state.cart.push({
        uid: `${product.id}__${variantLabel}__${Date.now()}`,
        productId: product.id,
        productName: product.name,
        variantLabel,
        unitPriceCop,
        quantity,
        universe: product.universe,
      });
    }
    saveJson(STORAGE_KEYS.CART, state.cart);
    updateCartIndicators();
    showToast(`✓ ${product.name} (${variantLabel}) añadido al carrito`);
  }

  function cartStats() {
    const count = state.cart.reduce((sum, i) => sum + i.quantity, 0);
    const subtotal = state.cart.reduce((sum, i) => sum + i.unitPriceCop * i.quantity, 0);
    const discount = state.promoDiscountPercent > 0 ? Math.floor((subtotal * state.promoDiscountPercent) / 100) : 0;
    const afterDiscount = Math.max(0, subtotal - discount);
    const threshold = Number(state.config.freeShippingThresholdCop || 150000);
    const freeShipping = count > 0 && subtotal >= threshold;
    const shipping = count === 0 || freeShipping ? 0 : 14000;
    const total = afterDiscount + shipping;
    const progress = threshold <= 0 ? 100 : Math.min(100, Math.round((subtotal / threshold) * 100));
    const missing = Math.max(0, threshold - subtotal);
    return { count, subtotal, discount, freeShipping, shipping, total, progress, missing };
  }

  function getCompareProducts() {
    return state.compareIds
      .map((id) => state.products.find((p) => p.id === id))
      .filter(Boolean)
      .slice(0, 2);
  }

  function toggleCompare(productId) {
    const idx = state.compareIds.indexOf(productId);
    if (idx !== -1) {
      state.compareIds = state.compareIds.filter((id) => id !== productId);
      if (state.compareIds.length < 2) state.isCompareOpen = false;
      showToast('Eliminado de la comparativa');
    } else if (state.compareIds.length === 0) {
      state.compareIds = [productId];
      showToast('✓ 1/2 en comparativa · Elige otro producto');
    } else if (state.compareIds.length === 1) {
      state.compareIds = [...state.compareIds, productId];
      state.isCompareOpen = true;
    } else {
      state.compareIds = [state.compareIds[1], productId];
      state.isCompareOpen = true;
      showToast('✓ Comparando los últimos 2 productos');
    }
    render();
  }

  function updateCartIndicators() {
    const stats = cartStats();
    const badge = document.getElementById('cartCountBadge');
    const floatingBar = document.getElementById('floatingCartBar');
    const floatingCount = document.getElementById('floatingCartCount');
    const floatingLabel = document.getElementById('floatingCartLabel');
    const floatingTotal = document.getElementById('floatingCartTotal');

    if (badge) {
      badge.textContent = String(stats.count);
      badge.hidden = stats.count === 0;
    }
    if (floatingBar) {
      const showFloating = stats.count > 0 && state.route !== 'admin' && state.route !== 'profile';
      floatingBar.hidden = !showFloating;
      if (floatingCount) floatingCount.textContent = String(stats.count);
      if (floatingLabel) {
        floatingLabel.textContent = state.user ? 'Ver carrito y confirmar' : 'Ver carrito · Inicia sesión al pagar';
      }
      if (floatingTotal) floatingTotal.textContent = formatCop(stats.total);
    }

    const compareBar = document.getElementById('floatingCompareBar');
    const compareLabel = document.getElementById('floatingCompareLabel');
    const compareNames = document.getElementById('floatingCompareNames');
    const openCompareBtn = document.getElementById('openCompareBtn');
    const selected = getCompareProducts();
    if (compareBar) {
      const showCompareBar =
        selected.length > 0 &&
        !state.isCompareOpen &&
        state.route !== 'admin' &&
        state.route !== 'profile';
      compareBar.hidden = !showCompareBar;
      if (compareLabel) {
        compareLabel.textContent =
          selected.length >= 2
            ? `Comparar (${selected.length}/2)`
            : `Comparando (${selected.length}/2) · Elige 1 más`;
      }
      if (compareNames) {
        compareNames.textContent = selected.map((p) => p.name).join(' vs ');
      }
      if (openCompareBtn) {
        openCompareBtn.hidden = selected.length < 2;
      }
    }
  }

  function filteredProducts() {
    const q = state.searchQuery.trim().toLowerCase();
    const list = state.products.filter((p) => {
      if (state.selectedUniverse && p.universe !== state.selectedUniverse) return false;
      if (state.favoritesOnly && !isInWishlist(p.id)) return false;
      if (state.availableOnly && !p.isAvailable) return false;
      if (state.selectedUniverse === 'FRAGRANCE' && state.selectedGender !== 'ALL' && p.gender !== state.selectedGender) {
        return false;
      }
      if (q) {
        const hay = `${p.name} ${p.sku || ''} ${p.inspiredBy} ${p.exactMeasures || ''} ${p.categoryLabel} ${p.description} ${getProductCompany(p)}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });

    const minPrice = (p) => (p.sizes && p.sizes.length ? Math.min(...p.sizes.map((s) => s.priceCop)) : p.basePriceCop);
    if (state.sortOption === 'PRICE_LOW') return [...list].sort((a, b) => minPrice(a) - minPrice(b));
    if (state.sortOption === 'PRICE_HIGH') return [...list].sort((a, b) => minPrice(b) - minPrice(a));
    if (state.sortOption === 'TOP_RATED') {
      return [...list].sort((a, b) => b.rating - a.rating || b.reviewCount - a.reviewCount);
    }
    return list;
  }

  function navigate(route) {
    state.route = route;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    render();
  }

  function renderCountdownHtml() {
    if (!state.config.showOffer) return '';
    const rem = Math.max(0, Number(state.config.offerEndEpochMillis || Date.now()) - Date.now());
    const d = Math.floor(rem / 86400000);
    const h = Math.floor((rem % 86400000) / 3600000);
    const m = Math.floor((rem % 3600000) / 60000);
    const s = Math.floor((rem % 60000) / 1000);
    const pad = (n) => String(n).padStart(2, '0');
    return `
      <div class="offer-banner" id="offerBanner">
        <div>
          <h3><em>Oferta especial</em> — ${escapeHtml(state.config.discountPercent)}% OFF</h3>
          <p>En toda la línea de fragancias exclusivas · Código <strong>ESENZA20</strong></p>
        </div>
        <div class="countdown-grid" id="countdownGrid">
          <div class="countdown-cell"><b data-cd="d">${pad(d)}</b><span>Días</span></div>
          <div class="countdown-cell"><b data-cd="h">${pad(h)}</b><span>Horas</span></div>
          <div class="countdown-cell"><b data-cd="m">${pad(m)}</b><span>Mins</span></div>
          <div class="countdown-cell"><b data-cd="s">${pad(s)}</b><span>Segs</span></div>
        </div>
      </div>
    `;
  }

  function renderProductArtworkHtml(product, large = false, overrideImageUri = '') {
    const initials = product.name
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((w) => w[0].toUpperCase())
      .join('');
    const resolvedImg = overrideImageUri || product.imageUri;
    if (resolvedImg) {
      return `
        <div class="card-artwork">
          <img src="${escapeHtml(resolvedImg)}" alt="${escapeHtml(product.name)}" loading="lazy" />
          <div class="card-vignette"></div>
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="card-drako-seal" />
        </div>
      `;
    }
    const tint = product.accentTintHex || '#C9A961';
    const fontSize = large ? '62px' : '38px';
    return `
      <div class="card-artwork" style="background: radial-gradient(circle at 30% 25%, ${escapeHtml(tint)}38, #141414 75%);">
        <img src="${WIDAX_LOGO_SRC}" alt="" aria-hidden="true" class="card-drako-watermark" />
        <span class="card-monogram" style="color:${escapeHtml(tint)};font-size:${fontSize};position:relative;z-index:1;">${escapeHtml(initials)}</span>
        <div class="card-vignette"></div>
        <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="card-drako-seal" />
      </div>
    `;
  }

  function renderProductCardHtml(product, index = 0) {
    const activeOpt = getSelectedOption(product);
    const displayPrice = activeOpt ? activeOpt.priceCop : product.basePriceCop;
    const selectedIdx = state.selectedSizeByProduct[product.id] ?? 0;
    const prefix = product.sizes && product.sizes.length && selectedIdx === 0 ? 'Desde ' : '';
    const fav = isInWishlist(product.id);
    const compared = state.compareIds.includes(product.id);
    const badgeLabel = !product.isAvailable
      ? 'AGOTADO'
      : product.isDiscounted
        ? `-${state.config.discountPercent}%`
        : product.badgeTag;

    return `
      <article class="product-card reveal-pending ${compared ? 'is-compared' : ''}" data-product-id="${escapeHtml(product.id)}" data-stagger="${index % 4}">
        <div class="card-media" data-action="open-detail" data-id="${escapeHtml(product.id)}">
          ${renderProductArtworkHtml(product, false, activeOpt?.imageUri || '')}
          ${badgeLabel ? `<span class="card-badge ${product.isAvailable ? '' : 'out'}">${escapeHtml(badgeLabel)}</span>` : ''}
          <span class="card-rating-pill">★ ${product.rating.toFixed(1)} <small style="color:var(--muted)">(${product.reviewCount})</small></span>
          <button
            class="heart-btn ${fav ? 'active' : ''}"
            data-action="toggle-fav"
            data-id="${escapeHtml(product.id)}"
            aria-label="${fav ? 'Quitar de wishlist' : 'Guardar en wishlist'}"
            title="${fav ? 'Quitar de wishlist' : 'Guardar en wishlist'}"
          >${fav ? '♥' : '♡'}</button>
        </div>
        <div class="card-body">
          <div class="card-cat">${escapeHtml(product.categoryLabel)}</div>
          <h3 class="card-title" data-action="open-detail" data-id="${escapeHtml(product.id)}">${escapeHtml(product.name)}</h3>
          <p class="card-sub">${escapeHtml(product.inspiredBy || product.description)}</p>
          ${product.exactMeasures ? `<div class="exact-measures-chip">📏 ${escapeHtml(product.exactMeasures)}</div>` : ''}
          <div class="card-price-row">
            <span class="serif-price">${prefix}${formatCop(displayPrice)}</span>
            ${product.isDiscounted && product.isAvailable ? '<span class="offer-chip">OFERTA</span>' : ''}
          </div>
          ${product.sizes && product.sizes.length
            ? `<div class="variant-scroll">
                ${product.sizes
                  .map(
                    (s, i) => `
                  <button
                    class="variant-chip ${i === selectedIdx ? 'active' : ''}"
                    data-action="select-size"
                    data-id="${escapeHtml(product.id)}"
                    data-idx="${i}"
                  >${escapeHtml(s.label)}</button>`
                  )
                  .join('')}
              </div>`
            : ''}
          <button
            class="compare-toggle-btn ${compared ? 'active' : ''}"
            data-action="toggle-compare"
            data-id="${escapeHtml(product.id)}"
            aria-pressed="${compared ? 'true' : 'false'}"
          >${compared ? '✓ Comparando' : '⇄ Comparar'}</button>
          <button
            class="gold-btn compact"
            data-action="add-cart"
            data-id="${escapeHtml(product.id)}"
            ${product.isAvailable ? '' : 'disabled'}
          >${product.isAvailable ? 'Añadir' : 'Agotado'}</button>
        </div>
      </article>
    `;
  }

  function renderHomeView() {
    const coreSupplements = state.products.filter((p) => p.universe === 'SUPPLEMENT').slice(0, 4);
    const featuredFragrances = state.products.filter((p) => p.universe === 'FRAGRANCE').slice(0, 4);
    return `
      <section class="hero">
        <div class="hero-crest-wrap">
          <div class="hero-crest-frame">
            <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP — Innovación, Rendimiento, Estilo" class="hero-crest-img" />
          </div>
        </div>
        <span class="pill-outline">WIDAX GROUP · BOUTIQUE EXCLUSIVA</span>
        <h1>Esencia, fuerza<br>y <em>rendimiento</em>.</h1>
        <p>${escapeHtml(state.config.heroText)} Descubre fragancias de autor, suplementación deportiva de alto nivel y planes de entrenamiento en un solo lugar.</p>
        <div class="hero-actions">
          <button class="gold-btn" data-action="go-catalog-all">Explorar catálogo</button>
          <button class="outline-btn" data-action="go-universe" data-universe="SUPPLEMENT">Suplementación</button>
          <button class="outline-btn" data-action="go-catalog-fragrances">Perfumería</button>
        </div>
        <div class="hero-pills">
          <span class="micro-pill">Creatina 50/100 serv &amp; Proteína 2/4/10 lb</span>
          <span class="micro-pill">Extractos de autor</span>
          <span class="micro-pill">Pago contra entrega</span>
        </div>
      </section>

      <section class="trust-strip">
        <div class="trust-tile"><span class="trust-icon">🚚</span><div><strong>Envío a Colombia</strong><span>Despacho en 24 horas</span></div></div>
        <div class="trust-tile"><span class="trust-icon">🛡</span><div><strong>Compra segura</strong><span>Pago contra entrega</span></div></div>
        <div class="trust-tile"><span class="trust-icon">✦</span><div><strong>Calidad garantizada</strong><span>Selección certificada</span></div></div>
        <a href="${escapeHtml(state.config.communityWhatsappUrl || COMMUNITY_WHATSAPP_URL)}" target="_blank" rel="noopener noreferrer" class="trust-tile trust-tile-link"><span class="trust-icon">💬</span><div><strong>Comunidad WIDAX</strong><span>Unirme en WhatsApp</span></div></a>
      </section>

      <section class="drako-promo-banner" data-action="go-universe" data-universe="SUPPLEMENT" role="button" tabindex="0">
        <img src="${DRAKO_BANNER_SRC}" alt="Suplementos DRAKO — Creatina Healthy Sports 50 y 100 servicios y Mass Evolution 2, 4 y 10 libras" loading="lazy" />
        <div class="drako-promo-caption">
          <div>
            <span class="eyebrow">SUPLEMENTA TU POTENCIAL · LÍNEA DRAKO</span>
            <strong style="display:block;font-size:15px;">Creatina 50 &amp; 100 servicios · Mass Evolution 2, 4 &amp; 10 lb</strong>
          </div>
          <span class="gold-btn compact">Ver suplementos →</span>
        </div>
      </section>

      ${renderCountdownHtml()}

      <div class="section-head">
        <h2>Suplementos <em>DRAKO</em></h2>
        <div class="section-divider"></div>
        <p class="section-sub">Elige tu presentación ideal de Creatina Healthy Sports (50 y 100 servicios) o Mass Evolution (2, 4 y 10 lb).</p>
      </div>

      <section class="product-grid">
        ${coreSupplements.map((p, idx) => renderProductCardHtml(p, idx)).join('')}
      </section>

      <div class="section-head">
        <h2>Explora las <em>categorías</em></h2>
        <div class="section-divider"></div>
        <p class="section-sub">Suplementación deportiva, perfumería de autor y entrenamiento personalizado bajo un mismo estándar premium.</p>
      </div>

      <section class="universe-grid">
        <button class="universe-card" data-action="go-universe" data-universe="SUPPLEMENT">
          <span class="u-icon">◈</span>
          <h3>DRAKO Suplementos</h3>
          <p>Creatina Healthy Sports 50/100 servicios y Mass Evolution 2, 4 y 10 lb.</p>
        </button>
        <button class="universe-card" data-action="go-universe" data-universe="FRAGRANCE">
          <span class="u-icon">✦</span>
          <h3>ESENZA Parfums</h3>
          <p>Extractos de larga duración en presentaciones de 10 ml a 100 ml.</p>
        </button>
        <button class="universe-card" data-action="go-universe" data-universe="TRAINING">
          <span class="u-icon">⚡</span>
          <h3>WIDAX Performance</h3>
          <p>Programas personalizados y seguimiento 1:1 adaptado a tus metas.</p>
        </button>
      </section>

      <div class="section-head">
        <h2>Perfumes &amp; <em>colonias</em></h2>
        <div class="section-divider"></div>
      </div>

      <section class="product-grid">
        ${featuredFragrances.map((p, idx) => renderProductCardHtml(p, idx)).join('')}
      </section>

      ${renderWidaxCommunityHtml(false)}
    `;
  }

  function renderAdminMultiCompanyOverviewHtml(activeEcoId) {
    const companies = ECOSYSTEM_COMPANIES.filter((c) => c.id !== 'ALL');
    return `
      <div class="meta-hub-grid" style="margin-top:10px;">
        ${companies
          .map((comp) => {
            const prof = getEcosystemProfile(comp.id);
            const fin = computeEcosystemFinance(comp.id);
            const prods = getEcosystemScopedProducts(comp.id);
            const stockCount = prods.filter((p) => p.isAvailable).length;
            const isSel = comp.id === activeEcoId;
            return `
              <button
                type="button"
                class="meta-company-card"
                style="border-color:${isSel ? escapeHtml(prof.accentHex) : 'var(--border-subtle)'};"
                data-action="select-admin-eco"
                data-eco="${escapeHtml(comp.id)}"
              >
                <div class="meta-company-top">
                  <span class="meta-company-badge" style="color:${escapeHtml(prof.accentHex)};">${escapeHtml(prof.division)} · ${prods.length} items</span>
                  <span class="eco-dot" style="background:${escapeHtml(prof.accentHex)};"></span>
                </div>
                <h3>${escapeHtml(prof.publicName)}</h3>
                <p>${stockCount}/${prods.length} en stock · Utilidad ${formatCop(fin.netProfit)}</p>
                <span class="meta-company-cta" style="color:${escapeHtml(prof.accentHex)};">${isSel ? 'Seleccionada ✓' : 'Gestionar empresa →'}</span>
              </button>`;
          })
          .join('')}
      </div>
    `;
  }

  function renderWidaxCommunityHtml(compact = false) {
    const communityUrl = escapeHtml(state.config.communityWhatsappUrl || COMMUNITY_WHATSAPP_URL);
    return `
      <section class="widax-community-card ${compact ? 'compact' : ''}">
        <div class="widax-logo-frame">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP — Innovación, Rendimiento, Estilo" loading="lazy" />
        </div>
        <div class="widax-community-body">
          <span class="eyebrow">COMUNIDAD OFICIAL · WIDAX GROUP</span>
          <h3>Únete a la comunidad en WhatsApp</h3>
          <p class="widax-community-tagline">INNOVACIÓN. RENDIMIENTO. ESTILO. · Construyendo marcas que transforman estilos de vida.</p>
          <p class="widax-community-desc">
            Recibe lanzamientos de DRAKO Suplementos &amp; ESENZA, promociones exclusivas para miembros, rutinas y asesoría directa con la comunidad.
          </p>
          <div class="widax-community-actions">
            <a href="${communityUrl}" target="_blank" rel="noopener noreferrer" class="gold-btn ${compact ? 'compact' : ''}">
              💬 Unirme al grupo WhatsApp
            </a>
            <span class="micro-pill">DRAKO × ESENZA × WIDAX</span>
          </div>
        </div>
      </section>
    `;
  }

  function renderCatalogView() {
    const items = filteredProducts();
    const wishCount = state.wishlist.length;
    let eyebrow = 'BOUTIQUE ESENZA';
    let title = 'Catálogo Exclusivo';
    if (state.favoritesOnly) {
      eyebrow = 'SELECCIÓN PERSONAL';
      title = 'Tu Wishlist';
    } else if (state.selectedUniverse === 'FRAGRANCE') {
      eyebrow = 'COLECCIÓN PRIVADA';
      title = 'Catálogo de Fragancias';
    } else if (state.selectedUniverse === 'SUPPLEMENT') {
      eyebrow = 'ALTA NUTRICIÓN';
      title = 'Suplementos Premium';
    } else if (state.selectedUniverse === 'TRAINING') {
      eyebrow = 'PROGRAMAS 1:1';
      title = 'Entrenamiento Élite';
    }

    const sortOptions = [
      { id: 'FEATURED', label: 'Destacados' },
      { id: 'PRICE_LOW', label: 'Menor precio' },
      { id: 'PRICE_HIGH', label: 'Mayor precio' },
      { id: 'TOP_RATED', label: 'Mejor valorados' },
    ];

    const hasActiveFilters =
      state.searchQuery.trim() !== '' ||
      state.selectedUniverse !== null ||
      state.favoritesOnly ||
      state.availableOnly ||
      state.selectedGender !== 'ALL';

    return `
      <div class="catalog-header-row">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div>
            <span class="eyebrow">${eyebrow}</span>
            <h1>${title}</h1>
          </div>
        </div>
        <div class="catalog-meta-pills">
          <span class="count-pill">✓ ${items.length} productos</span>
        </div>
      </div>

      <div class="search-box">
        <span class="search-icon">🔍</span>
        <input
          type="search"
          class="search-input"
          id="catalogSearchInput"
          placeholder="Buscar fragancias, suplementos o planes..."
          value="${escapeHtml(state.searchQuery)}"
        />
      </div>

      <div class="filter-scroll">
        <button class="filter-pill ${!state.selectedUniverse && !state.favoritesOnly ? 'active' : ''}" data-action="filter-universe" data-universe="">Todo</button>
        <button class="filter-pill ${state.selectedUniverse === 'FRAGRANCE' && !state.favoritesOnly ? 'active' : ''}" data-action="filter-universe" data-universe="FRAGRANCE">ESENZA · Fragancias</button>
        <button class="filter-pill ${state.selectedUniverse === 'SUPPLEMENT' && !state.favoritesOnly ? 'active' : ''}" data-action="filter-universe" data-universe="SUPPLEMENT">DRAKO · Suplementos</button>
        <button class="filter-pill ${state.selectedUniverse === 'TRAINING' && !state.favoritesOnly ? 'active' : ''}" data-action="filter-universe" data-universe="TRAINING">WIDAX · Entreno</button>
        <button class="filter-pill ${state.favoritesOnly ? 'active' : ''}" data-action="filter-wishlist">♥ ${wishCount > 0 ? `Wishlist (${wishCount})` : 'Wishlist'}</button>
        <button class="filter-pill ${state.availableOnly ? 'active' : ''}" data-action="filter-available">✓ En stock</button>
      </div>

      ${state.selectedUniverse === 'FRAGRANCE'
        ? `<div class="filter-scroll">
            ${['ALL', 'HOMBRE', 'MUJER', 'UNISEX']
              .map(
                (g) =>
                  `<button class="filter-pill ${state.selectedGender === g ? 'active' : ''}" data-action="filter-gender" data-gender="${g}">${
                    g === 'ALL' ? 'Todas' : g[0] + g.slice(1).toLowerCase()
                  }</button>`
              )
              .join('')}
          </div>`
        : ''}

      <div class="filter-scroll">
        ${sortOptions
          .map(
            (s) =>
              `<button class="filter-pill ${state.sortOption === s.id ? 'active' : ''}" data-action="filter-sort" data-sort="${s.id}">${s.label}</button>`
          )
          .join('')}
        ${hasActiveFilters ? '<button class="filter-pill" data-action="clear-filters">↺ Limpiar</button>' : ''}
      </div>

      ${items.length === 0
        ? `<div class="surface-card" style="text-align:center;padding:42px 20px;margin-top:16px;">
            <div style="font-size:38px;color:var(--accent);margin-bottom:8px;">${state.favoritesOnly ? '♥' : '🔍'}</div>
            <h3>${state.favoritesOnly ? 'Tu wishlist está vacía' : 'Sin resultados'}</h3>
            <p style="color:var(--muted);font-size:13px;margin:8px auto 16px;max-width:360px;">
              ${state.favoritesOnly
                ? 'Toca el corazón en cualquier producto del catálogo para guardarlo en tu wishlist.'
                : 'Prueba con otro término o restablece los filtros activos.'}
            </p>
            <button class="gold-btn compact" data-action="clear-filters">Ver todo el catálogo</button>
          </div>`
        : `<section class="product-grid">${items.map((p, idx) => renderProductCardHtml(p, idx)).join('')}</section>`}
    `;
  }

  function renderTrainingView() {
    const goal = TRAINING_GOALS[state.selectedTrainingGoal] || TRAINING_GOALS.MUSCLE;
    const plan = state.products.find((p) => p.id === goal.recommendedPlanId);
    const sup = state.products.find((p) => p.id === goal.recommendedSupplementId);
    const frag = state.products.find((p) => p.id === goal.recommendedFragranceId);
    const fragOpt = frag && frag.sizes && frag.sizes.length ? frag.sizes[1] || frag.sizes[0] : null;
    const stackTotal =
      (plan ? plan.basePriceCop : 0) +
      (sup ? sup.basePriceCop : 0) +
      (fragOpt ? fragOpt.priceCop : frag ? frag.basePriceCop : 0);
    const trainingPlans = state.products.filter((p) => p.universe === 'TRAINING');

    return `
      <div class="section-head" style="margin-top:6px;">
        <h2>Entrenamiento <em>personalizado</em></h2>
        <div class="section-divider"></div>
        <p class="section-sub">El tercer universo ESENZA: disciplina física, nutrición inteligente y presencia.</p>
      </div>

      <section class="surface-card" style="margin-bottom:22px;">
        <div class="modal-crest-row" style="margin-bottom:10px;">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div>
            <span class="eyebrow">ASISTENTE DE TRANSFORMACIÓN WIDAX</span>
            <h3 style="margin-top:2px;">¿Cuál es tu objetivo principal?</h3>
          </div>
        </div>
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-bottom:14px;">
          ${Object.values(TRAINING_GOALS)
            .map(
              (opt) => `
            <button
              class="filter-pill ${opt.key === goal.key ? 'active' : ''}"
              style="justify-content:center;border-radius:10px;padding:10px;"
              data-action="select-goal"
              data-goal="${opt.key}"
            >${escapeHtml(opt.title)}</button>`
            )
            .join('')}
        </div>
        <p style="font-size:13px;color:var(--soft-white);margin-bottom:12px;">${escapeHtml(goal.subtitle)}</p>
        <span class="eyebrow-mini" style="color:var(--muted);margin-bottom:6px;">ESTRUCTURA SEMANAL SUGERIDA</span>
        <div class="form-stack" style="gap:6px;margin-bottom:16px;">
          ${goal.weeklySplit.map((line) => `<div style="font-size:13px;">✓ ${escapeHtml(line)}</div>`).join('')}
        </div>
        <span class="eyebrow-mini" style="margin-bottom:8px;">TU STACK DE LOS TRES UNIVERSOS</span>
        <div class="form-stack" style="gap:8px;margin-bottom:14px;">
          ${plan ? `<div class="cart-item"><div><small style="color:var(--muted)">PROGRAMA</small><strong>${escapeHtml(plan.name)}</strong></div><span class="serif-price" style="font-size:15px;">${formatCop(plan.basePriceCop)}</span></div>` : ''}
          ${sup ? `<div class="cart-item"><div><small style="color:var(--muted)">SUPLEMENTO</small><strong>${escapeHtml(sup.name)}</strong></div><span class="serif-price" style="font-size:15px;">${formatCop(sup.basePriceCop)}</span></div>` : ''}
          ${frag ? `<div class="cart-item"><div><small style="color:var(--muted)">FRAGANCIA</small><strong>${escapeHtml(frag.name)} (${escapeHtml(fragOpt ? fragOpt.label : '30 ml')})</strong></div><span class="serif-price" style="font-size:15px;">${formatCop(fragOpt ? fragOpt.priceCop : frag.basePriceCop)}</span></div>` : ''}
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;padding:12px;border-radius:12px;background:var(--surface-elev);margin-bottom:14px;">
          <div><small style="color:var(--muted);display:block;">Total del stack</small><small style="color:var(--emerald);">Incluye envío gratis</small></div>
          <span class="serif-price" style="font-size:20px;">${formatCop(stackTotal)}</span>
        </div>
        <button class="gold-btn" style="width:100%;" data-action="add-recommended-stack">Añadir stack completo</button>
      </section>

      <span class="eyebrow" style="margin-bottom:10px;">PROGRAMAS DISPONIBLES</span>
      <section class="product-grid">
        ${trainingPlans.map((p, idx) => renderProductCardHtml(p, idx)).join('')}
      </section>

      ${renderWidaxCommunityHtml(true)}
    `;
  }

  function renderOrderCardHtml(order) {
    const dt = new Date(order.createdAtMillis).toLocaleString('es-CO', {
      dateStyle: 'medium',
      timeStyle: 'short',
    });
    return `
      <article class="surface-card" style="margin-bottom:12px;">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;gap:8px;flex-wrap:wrap;">
          <strong>Pedido #${order.id}</strong>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            ${order.paymentStatus ? `<span class="micro-pill">${escapeHtml(order.paymentStatus)}</span>` : ''}
            <span class="micro-pill" style="color:var(--emerald);border-color:rgba(76,166,122,0.4);">${escapeHtml(order.status)}</span>
          </div>
        </div>
        <div style="font-size:12px;color:var(--muted);margin-bottom:6px;">${escapeHtml(dt)} · ${escapeHtml(order.city)}</div>
        <div style="font-size:13px;color:var(--soft-white);margin-bottom:10px;">${escapeHtml(order.itemsSummary)}</div>
        <div style="display:flex;justify-content:space-between;align-items:center;padding-top:10px;border-top:1px solid rgba(255,255,255,0.08);">
          <div>
            <small style="display:block;color:var(--muted);">${escapeHtml(order.paymentMethod)}${order.cardLast4 ? ` · •••• ${escapeHtml(order.cardLast4)}` : ''}</small>
            ${order.paymentTxId ? `<small style="display:block;color:var(--accent);font-size:10px;">Ref: ${escapeHtml(order.paymentTxId)}</small>` : ''}
            <span class="serif-price">${formatCop(order.totalCop)}</span>
          </div>
          <button class="outline-btn" style="min-height:38px;padding:7px 14px;" data-action="reorder" data-order-id="${order.id}">↻ Repetir</button>
        </div>
      </article>
    `;
  }

  function renderOrdersView() {
    const totalSpent = state.orders.reduce((s, o) => s + o.totalCop, 0);
    const waClean = String(state.config.phone || '').replace(/\D/g, '');
    const waUrl = `https://wa.me/${waClean}?text=${encodeURIComponent(`Hola ${state.config.brandName}, necesito asesoría personalizada.`)}`;
    return `
      <div class="section-head" style="margin-top:6px;">
        <div class="modal-crest-row" style="justify-content:center;margin-bottom:6px;">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
        </div>
        <h2>Tus <em>pedidos</em></h2>
        <div class="section-divider"></div>
        <p class="section-sub">Historial guardado en tu navegador y soporte directo por WhatsApp.</p>
      </div>

      ${!state.user
        ? `<div class="surface-card" style="margin-bottom:16px;">
            <h3>Acceso requerido al pedir</h3>
            <p style="font-size:13px;color:var(--muted);margin:6px 0 12px;">Explora libremente e inicia sesión cuando quieras confirmar tu orden.</p>
            <button class="gold-btn compact" data-action="open-auth">Iniciar sesión</button>
          </div>`
        : `<button class="surface-card" style="width:100%;text-align:left;display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;" data-route="profile">
            <div>
              <strong>${escapeHtml(state.accountDetails.fullName || state.user.name || 'Mi perfil ESENZA')}</strong>
              <small style="display:block;color:var(--muted);">Gestionar mis datos de cuenta, dirección e historial</small>
            </div>
            <span style="color:var(--accent);font-weight:700;font-size:13px;">Ver perfil →</span>
          </button>`}

      ${state.orders.length > 0
        ? `<div class="kpi-grid">
            <div class="kpi-card"><span>PEDIDOS</span><div class="kpi-value" style="color:var(--off-white);">${state.orders.length}</div></div>
            <div class="kpi-card"><span>TOTAL INVERTIDO</span><div class="kpi-value">${formatCop(totalSpent)}</div></div>
          </div>`
        : ''}

      <div class="surface-card" style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:16px;">
        <div>
          <strong>Asesoría VIP WhatsApp</strong>
          <small style="display:block;color:var(--muted);">${escapeHtml(state.config.phone)} · ${escapeHtml(state.config.city)}</small>
        </div>
        <a href="${waUrl}" target="_blank" rel="noopener" class="gold-btn compact">Escribir</a>
      </div>

      ${renderWidaxCommunityHtml(true)}

      ${state.orders.length === 0
        ? `<div class="surface-card" style="text-align:center;padding:38px 20px;">
            <h3>Aún no tienes pedidos</h3>
            <p style="color:var(--muted);font-size:13px;margin:8px auto 16px;">Cuando confirmes tu compra desde el carrito, aparecerá aquí con su estado y resumen.</p>
            <button class="gold-btn compact" data-action="go-catalog-all">Explorar catálogo</button>
          </div>`
        : state.orders.map(renderOrderCardHtml).join('')}
    `;
  }

  function renderProfileView() {
    if (!state.user) {
      return `
        <div class="catalog-header-row">
          <div>
            <span class="eyebrow">PERFIL DE CLIENTE</span>
            <h1>Tu cuenta <em>ESENZA</em></h1>
          </div>
          <button class="outline-btn" style="min-height:40px;padding:6px 14px;" data-route="home">← Volver</button>
        </div>
        <div class="surface-card" style="text-align:center;padding:36px 22px;max-width:560px;margin:16px auto;">
          <div class="center-crest-hero"><img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" /></div>
          <h2>Inicia sesión para ver tu perfil</h2>
          <p style="font-size:13px;color:var(--soft-white);margin:10px auto 18px;max-width:440px;">
            Accede con tu cuenta para gestionar tus datos de envío, método de pago preferido e historial completo de pedidos.
          </p>
          <div style="display:flex;flex-direction:column;gap:10px;max-width:340px;margin:0 auto;">
            <button class="gold-btn" data-action="open-auth">Iniciar sesión</button>
            <button class="outline-btn" data-action="go-catalog-all">Seguir explorando el catálogo</button>
          </div>
        </div>
        ${renderWidaxCommunityHtml(true)}
      `;
    }

    const resolvedName = state.accountDetails.fullName || state.user.name || 'Cliente ESENZA';
    const initials = resolvedName
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((w) => w[0].toUpperCase())
      .join('') || 'ES';
    const totalSpent = state.orders.reduce((s, o) => s + o.totalCop, 0);
    const payments = ['Pago contra entrega', 'Nequi / Bancolombia', 'Tarjeta crédito/débito'];

    return `
      <div class="catalog-header-row">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div>
            <span class="eyebrow">PERFIL DE CLIENTE</span>
            <h1>Tu cuenta <em>ESENZA</em></h1>
          </div>
        </div>
        <button class="outline-btn" style="min-height:40px;padding:6px 14px;" data-route="home">← Volver</button>
      </div>

      <section class="surface-card" style="margin-bottom:14px;">
        <div style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:14px;">
          <div style="display:flex;align-items:center;gap:14px;">
            <div style="width:60px;height:60px;border-radius:50%;background:linear-gradient(135deg,var(--accent),var(--accent-light));color:#080808;display:flex;align-items:center;justify-content:center;font-family:'Playfair Display',serif;font-weight:700;font-size:22px;">
              ${escapeHtml(initials)}
            </div>
            <div>
              <span class="micro-pill" style="color:var(--emerald);border-color:rgba(76,166,122,0.4);">✓ MIEMBRO WIDAX VIP</span>
              <h2 style="margin-top:4px;font-size:22px;">${escapeHtml(resolvedName)}</h2>
              <small style="color:var(--muted);">${escapeHtml(state.user.email)}</small>
            </div>
          </div>
          <button class="outline-btn danger-btn" style="min-height:40px;padding:8px 16px;" data-action="sign-out">Cerrar sesión</button>
        </div>
      </section>

      <div class="kpi-grid">
        <div class="kpi-card"><span>PEDIDOS</span><div class="kpi-value" style="color:var(--off-white);">${state.orders.length}</div></div>
        <div class="kpi-card"><span>INVERTIDO</span><div class="kpi-value">${formatCop(totalSpent)}</div></div>
        <div class="kpi-card"><span>WISHLIST</span><div class="kpi-value" style="color:var(--off-white);">${state.wishlist.length}</div></div>
      </div>

      <div class="two-col-grid">
        <section class="surface-card">
          <span class="eyebrow">GESTIÓN DE CUENTA</span>
          <h3 style="margin:4px 0 14px;">Datos personales y envío</h3>
          <form class="form-stack" id="profileForm">
            <div>
              <label class="form-label" for="profName">Nombre completo</label>
              <input class="field-input" id="profName" type="text" required value="${escapeHtml(resolvedName)}" />
            </div>
            <div>
              <label class="form-label" for="profPhone">WhatsApp / Teléfono</label>
              <input class="field-input" id="profPhone" type="tel" value="${escapeHtml(state.accountDetails.phone)}" />
            </div>
            <div style="display:grid;grid-template-columns:1fr 1.3fr;gap:10px;">
              <div>
                <label class="form-label" for="profCity">Ciudad</label>
                <input class="field-input" id="profCity" type="text" value="${escapeHtml(state.accountDetails.city || 'Medellín')}" />
              </div>
              <div>
                <label class="form-label" for="profAddress">Dirección de entrega</label>
                <input class="field-input" id="profAddress" type="text" value="${escapeHtml(state.accountDetails.address)}" />
              </div>
            </div>
            <div>
              <span class="form-label">Método de pago preferido</span>
              <div class="filter-scroll">
                ${payments
                  .map(
                    (pm) => `
                  <button
                    type="button"
                    class="filter-pill ${state.accountDetails.preferredPaymentMethod === pm ? 'active' : ''}"
                    data-action="profile-payment"
                    data-method="${escapeHtml(pm)}"
                  >${escapeHtml(pm)}</button>`
                  )
                  .join('')}
              </div>
            </div>
            <button type="submit" class="gold-btn" style="width:100%;">Guardar cambios</button>
          </form>
        </section>

        <section>
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
            <div>
              <span class="eyebrow">HISTORIAL DE PEDIDOS</span>
              <h3>Tus compras recientes</h3>
            </div>
            <span class="micro-pill">${state.orders.length} pedidos</span>
          </div>
          ${state.orders.length === 0
            ? `<div class="surface-card" style="text-align:center;padding:28px 18px;">
                <p style="color:var(--muted);font-size:13px;margin-bottom:12px;">Aún no has realizado pedidos.</p>
                <button class="gold-btn compact" data-action="go-catalog-all">Explorar catálogo</button>
              </div>`
            : state.orders.map(renderOrderCardHtml).join('')}
        </section>
      </div>
      ${renderWidaxCommunityHtml(true)}
    `;
  }

  function renderAdminFcmCenterHtml() {
    const fcm = state.adminFcm || {};
    const perm = typeof Notification !== 'undefined' ? Notification.permission : fcm.permission || 'default';
    const isGranted = perm === 'granted';
    const alerts = fcm.alerts || [];
    const unread = alerts.filter((a) => !a.isRead).length;
    const tokenDisplay = fcm.token
      ? (fcm.token.length > 36 ? `${fcm.token.slice(0, 18)}…${fcm.token.slice(-10)}` : fcm.token)
      : 'Pendiente de configurar Web App ID / VAPID';

    return `
      <section class="fcm-center-card" id="adminFcmCenterCard">
        <div class="fcm-head-row">
          <div>
            <span class="eyebrow-mini" style="margin-bottom:4px;">FIREBASE CLOUD MESSAGING · ADMIN PUSH</span>
            <h3 style="font-size:18px;">Notificaciones de Ventas e Inventario</h3>
            <small style="color:var(--muted);font-size:11px;">Proyecto Firebase: gen-lang-client-0228797117 · Tópicos admin_sales &amp; admin_inventory</small>
          </div>
          <span class="fcm-status-pill ${isGranted ? 'granted' : 'pending'}">
            ${isGranted ? 'Push Activo' : perm === 'denied' ? 'Bloqueado' : 'Sin Permiso'}
          </span>
        </div>

        ${!isGranted
          ? `<button type="button" class="gold-btn compact" data-action="fcm-request-permission">🔔 Activar notificaciones push en navegador</button>`
          : ''}

        <div class="fcm-token-box">
          <div style="min-width:0;">
            <span class="form-label" style="margin-bottom:2px;display:block;">Token FCM Web</span>
            <code>${escapeHtml(tokenDisplay)}</code>
          </div>
          <div style="display:flex;gap:6px;flex-shrink:0;">
            ${fcm.token ? `<button type="button" class="outline-btn" style="min-height:36px;padding:4px 10px;font-size:11px;" data-action="fcm-copy-token">Copiar</button>` : ''}
            <button type="button" class="outline-btn" style="min-height:36px;padding:4px 10px;font-size:11px;" data-action="fcm-refresh-token">↻ Token</button>
          </div>
        </div>

        <label class="fcm-switch-row">
          <div>
            <strong>Alertas de nuevas ventas</strong>
            <small>Notifica pedidos confirmados en tópico <code>admin_sales</code></small>
          </div>
          <input type="checkbox" id="fcmSwitchSales" ${fcm.salesEnabled !== false ? 'checked' : ''} />
        </label>

        <label class="fcm-switch-row">
          <div>
            <strong>Alertas de inventario y SKU</strong>
            <small>Notifica cambios de stock, precios o eliminaciones (<code>admin_inventory</code>)</small>
          </div>
          <input type="checkbox" id="fcmSwitchInventory" ${fcm.inventoryEnabled !== false ? 'checked' : ''} />
        </label>

        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
          <button type="button" class="outline-btn" style="min-height:42px;font-size:12px;" data-action="fcm-test-sale">Probar push venta</button>
          <button type="button" class="outline-btn" style="min-height:42px;font-size:12px;" data-action="fcm-test-inventory">Probar push stock</button>
        </div>

        <details class="fcm-config-details">
          <summary>Configuración Web Push FCM (Firebase Console · Proyecto 795899178884)</summary>
          <form class="form-stack" id="adminFcmConfigForm" style="margin-top:8px;">
            <div><label class="form-label" for="fcmWebApiKey">Firebase Web API Key</label><input class="field-input" id="fcmWebApiKey" placeholder="AIzaSy..." value="${escapeHtml(fcm.apiKey || '')}" /></div>
            <div><label class="form-label" for="fcmWebAppId">Firebase Web App ID</label><input class="field-input" id="fcmWebAppId" placeholder="1:795899178884:web:..." value="${escapeHtml(fcm.appId || '')}" /></div>
            <div><label class="form-label" for="fcmWebVapidKey">Web Push VAPID Key (Cloud Messaging)</label><input class="field-input" id="fcmWebVapidKey" placeholder="Clave pública VAPID..." value="${escapeHtml(fcm.vapidKey || '')}" /></div>
            <button type="submit" class="outline-btn" style="width:100%;">Conectar FCM Web Service Worker</button>
          </form>
        </details>

        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-top:4px;">
          <span class="eyebrow-mini">Eventos recientes (${alerts.length})</span>
          ${alerts.length
            ? `<div style="display:flex;gap:8px;">
                ${unread > 0 ? `<button type="button" class="filter-pill" style="padding:4px 10px;font-size:11px;" data-action="fcm-mark-read">Marcar leídas</button>` : ''}
                <button type="button" class="filter-pill danger-btn" style="padding:4px 10px;font-size:11px;" data-action="fcm-clear-alerts">Limpiar</button>
              </div>`
            : ''}
        </div>

        <div class="fcm-alerts-feed">
          ${alerts.length === 0
            ? `<p style="font-size:12px;color:var(--muted);">Aún no hay alertas registradas. Se generan automáticamente al confirmar ventas o editar inventario.</p>`
            : alerts
                .slice(0, 6)
                .map((alert) => {
                  const isSale = alert.category === 'SALE';
                  const color = isSale ? '#4CA67A' : 'var(--accent)';
                  const timeStr = new Date(alert.timestampMillis || Date.now()).toLocaleTimeString('es-CO', {
                    hour: '2-digit',
                    minute: '2-digit',
                  });
                  return `
                    <div class="fcm-alert-item ${alert.isRead ? '' : 'unread'}">
                      <span class="fcm-alert-dot" style="background:${alert.isRead ? 'rgba(255,255,255,0.2)' : color};"></span>
                      <div style="flex:1;min-width:0;">
                        <div class="fcm-alert-meta" style="color:${color};">
                          <span>${isSale ? 'Nueva Venta' : 'Inventario'} · ${escapeHtml(alert.companyLabel || 'WIDAX GROUP')}${alert.sku ? ` · ${escapeHtml(alert.sku)}` : ''}</span>
                          <span style="color:var(--muted);">${escapeHtml(timeStr)}</span>
                        </div>
                        <strong style="display:block;font-size:13px;color:var(--off-white);">${escapeHtml(alert.title)}</strong>
                        <p style="font-size:11px;color:var(--muted);margin-top:2px;">${escapeHtml(alert.body)}</p>
                      </div>
                    </div>`;
                })
                .join('')}
        </div>
      </section>
    `;
  }

  function renderAdminView() {
    if (!state.isAdminUnlocked) {
      return `
        <div class="surface-card" style="max-width:440px;margin:28px auto;text-align:center;">
          <div class="center-crest-hero"><img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" /></div>
          <h2>Acceso Privado</h2>
          <p style="font-size:12px;color:var(--muted);margin:8px 0 16px;">Acceso exclusivo de administración. Ingresa tu clave para gestionar empresas, catálogo, precios y finanzas.</p>
          <form class="form-stack" id="adminPinForm">
            <input class="field-input" id="adminPinInput" type="password" inputmode="numeric" autocomplete="off" placeholder="••••" style="text-align:center;font-size:20px;letter-spacing:0.4em;" />
            <button type="submit" class="gold-btn" style="width:100%;">Desbloquear panel</button>
            <button type="button" class="outline-btn" style="width:100%;" data-action="go-catalog-fragrances">Ir al catálogo</button>
          </form>
        </div>
      `;
    }

    const activeEco = getEcosystemMeta();
    const activeProfile = getEcosystemProfile();
    const scopedProducts = getEcosystemScopedProducts();
    const availableCount = scopedProducts.filter((p) => p.isAvailable).length;
    const fin = computeEcosystemFinance();
    const {
      totalIncome,
      totalExpense,
      netProfit,
      marginPct,
      totalOrdersCount,
      avgTicket,
      scopedExpenses,
      chartData,
      maxChart,
    } = fin;

    const adminFilteredProducts = scopedProducts.filter((p) => {
      const q = state.adminSearchQuery.trim().toLowerCase();
      return (
        !q ||
        p.name.toLowerCase().includes(q) ||
        (p.sku || '').toLowerCase().includes(q) ||
        p.categoryLabel.toLowerCase().includes(q) ||
        (p.exactMeasures || '').toLowerCase().includes(q)
      );
    });

    const defaultNewUniverse = activeEco.targetUniverse || 'FRAGRANCE';
    const defaultCompanyInput = activeEco.id === 'ALL' ? '' : activeProfile.publicName;
    const transitionClass =
      state.adminTransitionDir === 'next'
        ? 'eco-transition-next'
        : state.adminTransitionDir === 'prev'
          ? 'eco-transition-prev'
          : '';
    state.adminTransitionDir = null;

    const activeEmblemSrc = activeEco.id === 'DRAKO' ? DRAKO_LOGO_SRC : WIDAX_LOGO_SRC;
    const brandOrder = ['DRAKO', 'ESENZA', 'WIDAX_PERFORMANCE', 'ALL'];
    const orderedCompanies = brandOrder
      .map((id) => ECOSYSTEM_COMPANIES.find((c) => c.id === id))
      .filter(Boolean);

    return `
      <div class="admin-mobile-backdrop ${state.adminSidebarOpen ? 'open' : ''}" data-action="close-admin-sidebar"></div>
      <div class="admin-shell">
        <aside class="admin-sidebar ${state.adminSidebarOpen ? 'open' : ''}" id="adminSidebar" style="border-color:${escapeHtml(activeProfile.accentHex)}55;" aria-label="Navegación administrativa">
          <div class="admin-sidebar-head">
            <div class="modal-crest-row">
              <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" style="width:46px;height:32px;" />
              <div>
                <span class="eyebrow" style="font-size:9px;letter-spacing:0.16em;">MODO ADMIN</span>
                <strong style="display:block;font-size:13px;color:var(--off-white);">WIDAX Control</strong>
              </div>
            </div>
            <button type="button" class="icon-btn small admin-sidebar-close" data-action="close-admin-sidebar" aria-label="Cerrar menú lateral">✕</button>
          </div>

          <div class="admin-sidebar-group">
            <span class="admin-sidebar-label">Catálogos por marca</span>
            ${orderedCompanies
              .map((comp) => {
                const prof = getEcosystemProfile(comp.id);
                const selected = comp.id === activeEco.id;
                const count = getEcosystemScopedProducts(comp.id).length;
                const thumb = comp.id === 'DRAKO' ? DRAKO_LOGO_SRC : WIDAX_LOGO_SRC;
                const navTitle = comp.id === 'ALL' ? 'Todas las marcas' : comp.id === 'WIDAX_PERFORMANCE' ? 'WIDAX' : comp.shortLabel;
                return `
                  <button
                    type="button"
                    class="admin-nav-item ${selected ? 'active' : ''}"
                    style="--eco-accent:${escapeHtml(prof.accentHex)};"
                    data-action="select-admin-eco-catalog"
                    data-eco="${escapeHtml(comp.id)}"
                    aria-pressed="${selected ? 'true' : 'false'}"
                  >
                    <span class="admin-nav-item-left">
                      <img src="${thumb}" alt="${escapeHtml(navTitle)}" class="admin-brand-thumb" style="border-color:${escapeHtml(prof.accentHex)}66;" />
                      <span class="admin-nav-item-text">
                        <strong>${escapeHtml(navTitle)}</strong>
                        <small>${escapeHtml(prof.division)}</small>
                      </span>
                    </span>
                    <span class="eco-count" style="color:${selected ? escapeHtml(prof.accentHex) : 'var(--muted)'};">${count}</span>
                  </button>`;
              })
              .join('')}
          </div>

          <div class="admin-sidebar-group">
            <span class="admin-sidebar-label">Módulos de gestión</span>
            <button type="button" class="admin-nav-item ${state.adminTab === 'CATALOG' ? 'active' : ''}" data-action="admin-tab" data-tab="CATALOG">
              <span class="admin-nav-item-left">
                <span aria-hidden="true">📦</span>
                <span class="admin-nav-item-text">
                  <strong>Catálogo</strong>
                  <small>${scopedProducts.length} productos activos</small>
                </span>
              </span>
            </button>
            <button type="button" class="admin-nav-item ${state.adminTab === 'STORE' ? 'active' : ''}" data-action="admin-tab" data-tab="STORE">
              <span class="admin-nav-item-left">
                <span aria-hidden="true">🎨</span>
                <span class="admin-nav-item-text">
                  <strong>Marca y Tienda</strong>
                  <small>Identidad y colores</small>
                </span>
              </span>
            </button>
            <button type="button" class="admin-nav-item ${state.adminTab === 'FINANCE' ? 'active' : ''}" data-action="admin-tab" data-tab="FINANCE">
              <span class="admin-nav-item-left">
                <span aria-hidden="true">📊</span>
                <span class="admin-nav-item-text">
                  <strong>Finanzas</strong>
                  <small>Margen ${marginPct}% · ${totalOrdersCount} ped.</small>
                </span>
              </span>
            </button>
          </div>

          <div class="admin-sidebar-group" style="margin-top:auto;padding-top:8px;border-top:1px solid rgba(255,255,255,0.08);">
            <button type="button" class="outline-btn" style="min-height:40px;font-size:11px;width:100%;" data-action="eco-open-public">Vista pública (${escapeHtml(activeEco.shortLabel)}) →</button>
          </div>
        </aside>

        <div class="admin-main">
          <header class="admin-persisting-header" id="adminPersistingHeader" style="border-color:${escapeHtml(activeProfile.accentHex)}66;">
            <div class="admin-persisting-brand">
              <button type="button" class="admin-sidebar-toggle-btn" id="toggleAdminSidebarBtn" data-action="toggle-admin-sidebar" aria-label="Abrir barra lateral de marcas">☰ Marcas</button>
              <img src="${activeEmblemSrc}" alt="${escapeHtml(activeProfile.publicName)}" class="modal-crest-img" style="width:52px;height:36px;border-color:${escapeHtml(activeProfile.accentHex)}88;" />
              <div id="ecoSummaryText" class="${transitionClass}" style="min-width:0;">
                <span class="eyebrow-mini" style="color:${escapeHtml(activeProfile.accentHex)};">${escapeHtml(activeProfile.division)} · ESTADO PERSISTENTE</span>
                <h1 style="font-size:22px;line-height:1.15;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${escapeHtml(activeProfile.publicName)}</h1>
                <small style="color:var(--muted);font-size:11px;">${availableCount}/${scopedProducts.length} en stock · Utilidad ${formatCop(netProfit)}</small>
              </div>
            </div>
            <div class="admin-persisting-actions">
              ${unreadAdminAlertsCount() > 0
                ? `<button type="button" class="admin-unread-pill" data-action="open-fcm-center" title="Ver alertas FCM sin leer">
                    <span>🔔</span>
                    <span>${unreadAdminAlertsCount()} alertas</span>
                  </button>`
                : ''}
              <span class="admin-accent-chip" style="border-color:${escapeHtml(activeProfile.accentHex)}77;color:${escapeHtml(activeProfile.accentHex)};">
                <span class="eco-dot" style="background:${escapeHtml(activeProfile.accentHex)};"></span>
                ${escapeHtml(activeEco.id === 'WIDAX_PERFORMANCE' ? 'WIDAX' : activeEco.shortLabel)}
              </span>
              <button type="button" class="outline-btn" style="min-height:38px;padding:6px 12px;font-size:11px;" data-action="eco-open-public">Catálogo público →</button>
              <button type="button" class="outline-btn danger-btn" style="min-height:38px;padding:6px 12px;font-size:11px;" data-action="admin-lock">🔒 Bloquear</button>
            </div>
          </header>

          <div class="eco-chip-row" style="margin-bottom:12px;">
            ${orderedCompanies
              .map((comp) => {
                const prof = getEcosystemProfile(comp.id);
                const selected = comp.id === activeEco.id;
                const count = getEcosystemScopedProducts(comp.id).length;
                const chipLabel = comp.id === 'WIDAX_PERFORMANCE' ? 'WIDAX' : comp.shortLabel;
                return `
                  <button
                    type="button"
                    class="eco-chip ${selected ? 'active' : ''}"
                    style="--eco-accent:${escapeHtml(prof.accentHex)};"
                    data-action="select-admin-eco-catalog"
                    data-eco="${escapeHtml(comp.id)}"
                    aria-pressed="${selected ? 'true' : 'false'}"
                  >
                    <span class="eco-dot"></span>
                    <span>${escapeHtml(chipLabel)}</span>
                    <span class="eco-count">${count}</span>
                  </button>`;
              })
              .join('')}
          </div>

          ${activeEco.id === 'ALL' ? renderAdminMultiCompanyOverviewHtml(activeEco.id) : ''}

          <div class="filter-scroll" style="margin:12px 0 14px;">
            <button class="filter-pill ${state.adminTab === 'CATALOG' ? 'active' : ''}" data-action="admin-tab" data-tab="CATALOG">Catálogo</button>
            <button class="filter-pill ${state.adminTab === 'STORE' ? 'active' : ''}" data-action="admin-tab" data-tab="STORE">Tienda</button>
            <button class="filter-pill ${state.adminTab === 'FINANCE' ? 'active' : ''}" data-action="admin-tab" data-tab="FINANCE">Finanzas</button>
          </div>

          <div id="adminScopedBody" class="${transitionClass}">
      ${state.adminTab === 'STORE'
        ? activeEco.id === 'ALL'
          ? `<div class="surface-card">
              <span class="eyebrow-mini" style="margin-bottom:6px;">CONFIGURACIÓN GLOBAL WIDAX META</span>
              <h3 style="margin-bottom:12px;">Identidad y Promociones</h3>
              <form class="form-stack" id="adminStoreForm">
                <div><label class="form-label">Nombre de marca</label><input class="field-input" id="cfgBrand" value="${escapeHtml(state.config.brandName)}" /></div>
                <div><label class="form-label">Eslogan</label><input class="field-input" id="cfgSlogan" value="${escapeHtml(state.config.slogan)}" /></div>
                <div><label class="form-label">Texto Hero</label><input class="field-input" id="cfgHero" value="${escapeHtml(state.config.heroText)}" /></div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                  <div><label class="form-label">Teléfono WhatsApp</label><input class="field-input" id="cfgPhone" value="${escapeHtml(state.config.phone)}" /></div>
                  <div><label class="form-label">Envío gratis desde (COP)</label><input class="field-input" id="cfgShip" type="number" value="${state.config.freeShippingThresholdCop}" /></div>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                  <div><label class="form-label">% Descuento oferta</label><input class="field-input" id="cfgDisc" type="number" value="${state.config.discountPercent}" /></div>
                  <div><label class="form-label">Color acento</label><input class="field-input" id="cfgAccent" type="color" style="height:44px;padding:4px;" value="${escapeHtml(state.config.accentHex)}" /></div>
                </div>
                <div class="filter-scroll">
                  ${LUXURY_ACCENT_PRESETS.map(
                    (preset) => `
                    <button type="button" class="filter-pill ${state.config.accentHex.toUpperCase() === preset.hex ? 'active' : ''}" data-action="preset-color" data-hex="${preset.hex}">
                      <span style="width:10px;height:10px;border-radius:50%;background:${preset.hex};display:inline-block;"></span>
                      ${escapeHtml(preset.name)}
                    </button>`
                  ).join('')}
                </div>
                <div><label class="form-label">Enlace comunidad WhatsApp WIDAX</label><input class="field-input" id="cfgCommunityUrl" type="url" value="${escapeHtml(state.config.communityWhatsappUrl || COMMUNITY_WHATSAPP_URL)}" /></div>
                <div><label class="form-label">Cambiar clave del panel (opcional)</label><input class="field-input" id="cfgNewPin" type="password" inputmode="numeric" autocomplete="new-password" placeholder="•••• (dejar vacío para mantener)" /></div>
                <label style="display:flex;align-items:center;gap:8px;font-size:13px;">
                  <input type="checkbox" id="cfgShowOffer" ${state.config.showOffer ? 'checked' : ''} /> Mostrar banner de oferta especial
                </label>
                <button type="submit" class="gold-btn" style="width:100%;">Guardar configuración de tienda</button>
              </form>
            </div>`
            + renderAdminFcmCenterHtml()
          : `<div class="surface-card">
              <span class="eyebrow-mini" style="color:${escapeHtml(activeProfile.accentHex)};margin-bottom:6px;">PERFIL DE EMPRESA · ${escapeHtml(activeEco.shortLabel)}</span>
              <h3 style="margin-bottom:6px;">${escapeHtml(activeProfile.publicName)}</h3>
              <p style="font-size:12px;color:var(--muted);margin-bottom:14px;">Edita los datos públicos de esta división. Se reflejan en tiempo real en el hub WIDAX Meta y fichas de producto.</p>
              <form class="form-stack" id="adminCompanyForm">
                <div><label class="form-label">Nombre público de la empresa</label><input class="field-input" id="compPublicName" required value="${escapeHtml(activeProfile.publicName)}" /></div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                  <div><label class="form-label">División</label><input class="field-input" id="compDivision" value="${escapeHtml(activeProfile.division)}" /></div>
                  <div><label class="form-label">Distintivo</label><input class="field-input" id="compSpotlight" value="${escapeHtml(activeProfile.spotlightLabel)}" /></div>
                </div>
                <div><label class="form-label">Propuesta de valor / Eslogan</label><input class="field-input" id="compSlogan" value="${escapeHtml(activeProfile.slogan)}" /></div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                  <div><label class="form-label">WhatsApp división</label><input class="field-input" id="compPhone" value="${escapeHtml(activeProfile.contactPhone)}" /></div>
                  <div><label class="form-label">Correo división</label><input class="field-input" id="compEmail" value="${escapeHtml(activeProfile.contactEmail)}" /></div>
                </div>
                <div><label class="form-label">Color de división</label><input class="field-input" id="compAccent" type="color" style="height:44px;padding:4px;" value="${escapeHtml(activeProfile.accentHex)}" /></div>
                <div class="filter-scroll">
                  ${LUXURY_ACCENT_PRESETS.map(
                    (preset) => `
                    <button type="button" class="filter-pill ${activeProfile.accentHex.toUpperCase() === preset.hex ? 'active' : ''}" data-action="eco-preset-color" data-hex="${preset.hex}">
                      <span style="width:10px;height:10px;border-radius:50%;background:${preset.hex};display:inline-block;"></span>
                      ${escapeHtml(preset.name)}
                    </button>`
                  ).join('')}
                </div>
                <button type="submit" class="gold-btn" style="width:100%;">Guardar perfil de empresa</button>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                  <button type="button" class="outline-btn" data-action="eco-apply-theme">Aplicar estilo en tienda</button>
                  <button type="button" class="outline-btn" data-action="select-admin-eco" data-eco="ALL">Configuración global</button>
                </div>
              </form>
            </div>`
            + renderAdminFcmCenterHtml()
        : state.adminTab === 'CATALOG'
          ? (() => {
              const esenzaFragrances = state.products.filter((p) => p.universe === 'FRAGRANCE' && p.sizes && p.sizes.length);
              const showPresentationStudio = activeEco.id === 'ALL' || activeEco.id === 'ESENZA';
              return `<div>
              <p style="font-size:12px;color:var(--emerald);margin-bottom:12px;">✓ ${escapeHtml(activeProfile.publicName)} · ${scopedProducts.length} productos en división · Edita, borra o sube fotos desde multimedia</p>
              <div class="two-col-grid">
                <div class="surface-card">
                  <h3 style="margin-bottom:12px;">Añadir producto</h3>
                  <form class="form-stack" id="adminAddProductForm">
                    <div style="display:grid;grid-template-columns:1.4fr 1fr;gap:10px;">
                      <div><label class="form-label" for="newProdName">Nombre</label><input class="field-input" id="newProdName" required placeholder="Ej: Elixir Dorado" /></div>
                      <div><label class="form-label" for="newProdSku">SKU (opcional)</label><input class="field-input" id="newProdSku" placeholder="ESZ-FRG-007" style="text-transform:uppercase;" /></div>
                    </div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                      <div>
                        <label class="form-label" for="newProdUniverse">Universo</label>
                        <select class="field-input" id="newProdUniverse">
                          <option value="FRAGRANCE" ${defaultNewUniverse === 'FRAGRANCE' ? 'selected' : ''}>Fragancias</option>
                          <option value="SUPPLEMENT" ${defaultNewUniverse === 'SUPPLEMENT' ? 'selected' : ''}>Suplementos</option>
                          <option value="TRAINING" ${defaultNewUniverse === 'TRAINING' ? 'selected' : ''}>Entrenamiento</option>
                        </select>
                      </div>
                      <div><label class="form-label" for="newProdCompany">Empresa / Marca</label><input class="field-input" id="newProdCompany" value="${escapeHtml(defaultCompanyInput)}" placeholder="Ej: DRAKO / ESENZA" /></div>
                    </div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                      <div><label class="form-label" for="newProdCat">Categoría</label><input class="field-input" id="newProdCat" placeholder="${escapeHtml(activeEco.defaultCategoryHint)}" /></div>
                      <div><label class="form-label" for="newProdPrice">Precio (COP)</label><input class="field-input" id="newProdPrice" type="number" required value="95000" /></div>
                    </div>
                    <div><label class="form-label" for="newProdInspired">Inspirado / Línea</label><input class="field-input" id="newProdInspired" placeholder="Ej: Inspirado en Baccarat Rouge" /></div>
                    <div><label class="form-label" for="newProdMeasures">Medidas exactas (ml, g, lb, servicios, duración)</label><input class="field-input" id="newProdMeasures" placeholder="Ej: 100 ml (3.4 fl oz · 28% Extrait) o 300 g (100 serv de 3 g)" /></div>
                    <div><label class="form-label" for="newProdDesc">Descripción</label><input class="field-input" id="newProdDesc" placeholder="Descripción detallada del producto..." /></div>
                    <div>
                      <span class="form-label">Foto desde multimedia / galería</span>
                      <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
                        <label class="outline-btn upload-trigger-label" style="min-height:42px;padding:8px 14px;font-size:11px;">
                          📷 Seleccionar foto de galería
                          <input class="sr-only-file-input" id="newProdFile" type="file" accept="image/*" />
                        </label>
                        ${state.newProductDraftImage ? `<button type="button" class="filter-pill danger-btn" data-action="clear-new-draft-photo">Quitar foto</button>` : ''}
                      </div>
                      ${state.newProductDraftImage ? `<img src="${escapeHtml(state.newProductDraftImage)}" alt="Vista previa" style="margin-top:8px;height:76px;width:76px;border-radius:10px;object-fit:cover;border:1px solid var(--border-subtle);" />` : ''}
                    </div>
                    <button type="submit" class="gold-btn" style="width:100%;">Agregar al catálogo</button>
                  </form>
                </div>
                <div>
                  <div class="search-box">
                    <span class="search-icon">🔍</span>
                    <input type="search" class="search-input" id="adminSearchInput" placeholder="Filtrar por nombre, SKU o medidas..." value="${escapeHtml(state.adminSearchQuery)}" />
                  </div>
                  <div class="form-stack">
                    ${adminFilteredProducts
                      .map(
                        (p) => `
                      <div class="surface-card" style="padding:12px;display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;">
                        <div style="display:flex;align-items:center;gap:10px;min-width:0;flex:1;">
                          <div style="width:48px;height:48px;border-radius:10px;overflow:hidden;flex-shrink:0;background:var(--surface-elev);display:flex;align-items:center;justify-content:center;">
                            ${p.imageUri ? `<img src="${escapeHtml(p.imageUri)}" alt="" style="width:100%;height:100%;object-fit:cover;" />` : `<strong style="color:var(--accent);">${escapeHtml(p.name.slice(0, 2).toUpperCase())}</strong>`}
                          </div>
                          <div style="min-width:0;">
                            <strong style="display:block;font-size:13px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${escapeHtml(p.name)}</strong>
                            <small style="color:var(--muted);display:block;"><strong style="color:var(--accent);">${escapeHtml(p.sku || defaultSkuFor(p.id, p.universe))}</strong> · ${escapeHtml(getProductCompany(p))} · ${formatCop(p.basePriceCop)} · ${p.isAvailable ? 'Disponible' : 'Agotado'}</small>
                            ${p.exactMeasures ? `<small style="color:var(--accent-light);display:block;font-size:10px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">📏 ${escapeHtml(p.exactMeasures)}</small>` : ''}
                          </div>
                        </div>
                        <div style="display:flex;gap:6px;align-items:center;flex-wrap:wrap;">
                          <label class="filter-pill upload-trigger-label" style="padding:6px 10px;font-size:11px;" title="Subir foto desde multimedia">
                            📷 Foto
                            <input type="file" accept="image/*" class="sr-only-file-input" data-upload-id="${escapeHtml(p.id)}" />
                          </label>
                          <button type="button" class="filter-pill" style="padding:6px 10px;font-size:11px;" data-action="edit-product" data-id="${escapeHtml(p.id)}" title="Editar producto y medidas">✎ Editar</button>
                          <button type="button" class="filter-pill ${p.isAvailable ? 'active' : ''}" style="padding:6px 10px;font-size:11px;" data-action="toggle-avail" data-id="${escapeHtml(p.id)}">
                            ${p.isAvailable ? 'Stock' : 'Off'}
                          </button>
                          <button type="button" class="filter-pill danger-btn" style="padding:6px 10px;font-size:11px;" data-action="delete-product" data-id="${escapeHtml(p.id)}" title="Eliminar producto">✕</button>
                        </div>
                      </div>`
                      )
                      .join('')}
                  </div>
                </div>
              </div>

              ${showPresentationStudio && esenzaFragrances.length
                ? `<section class="esenza-pres-studio" id="esenzaPresentationStudio">
                    <span class="eyebrow-mini">ESENZA PARFUMS · ESTUDIO DE PRESENTACIONES</span>
                    <h3 style="margin:2px 0 4px;">Imágenes por presentación (10 ml, 30 ml, 50 ml, 100 ml)</h3>
                    <p style="font-size:12px;color:var(--muted);">Monta una foto propia para cada tamaño de frasco ESENZA. Cuando el cliente seleccione esa medida en el catálogo, la tarjeta mostrará automáticamente su imagen.</p>
                    ${esenzaFragrances
                      .map(
                        (frag) => `
                      <div class="esenza-pres-item">
                        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
                          <strong style="font-size:13px;">${escapeHtml(frag.name)}</strong>
                          <small style="color:var(--accent);font-size:11px;">${escapeHtml(frag.inspiredBy || frag.categoryLabel)}</small>
                        </div>
                        <div class="esenza-pres-grid">
                          ${frag.sizes
                            .map((opt, idx) => {
                              const thumbSrc = opt.imageUri || frag.imageUri || '';
                              return `
                                <div class="esenza-pres-slot ${opt.imageUri ? 'has-photo' : ''}">
                                  <div class="esenza-pres-thumb">
                                    ${thumbSrc ? `<img src="${escapeHtml(thumbSrc)}" alt="${escapeHtml(frag.name)} ${escapeHtml(opt.label)}" />` : `<span>${escapeHtml(opt.label)}</span>`}
                                  </div>
                                  <div style="display:flex;justify-content:space-between;align-items:center;">
                                    <strong style="font-size:11px;">${escapeHtml(opt.label)}</strong>
                                    <small style="font-size:10px;color:var(--accent);">${formatCop(opt.priceCop)}</small>
                                  </div>
                                  <div class="esenza-pres-actions">
                                    <label class="filter-pill upload-trigger-label" style="flex:1;padding:5px 7px;font-size:10px;">
                                      📷 ${opt.imageUri ? 'Cambiar' : 'Montar'}
                                      <input type="file" accept="image/*" class="sr-only-file-input" data-upload-size-product="${escapeHtml(frag.id)}" data-upload-size-idx="${idx}" />
                                    </label>
                                    ${opt.imageUri ? `<button type="button" class="filter-pill danger-btn" style="padding:5px 8px;font-size:10px;" data-action="clear-size-photo" data-id="${escapeHtml(frag.id)}" data-idx="${idx}" title="Quitar imagen">✕</button>` : ''}
                                  </div>
                                </div>`;
                            })
                            .join('')}
                        </div>
                      </div>`
                      )
                      .join('')}
                  </section>`
                : ''}
            </div>`;
            })()
          : `<div>
              <p style="font-size:12px;color:var(--muted);margin-bottom:10px;">${escapeHtml(activeProfile.publicName)} · Resumen últimos 7 días</p>
              <div class="kpi-grid">
                <div class="kpi-card"><span>INGRESOS</span><div class="kpi-value">${formatCop(totalIncome)}</div></div>
                <div class="kpi-card"><span>EGRESOS</span><div class="kpi-value" style="color:var(--coral);">${formatCop(totalExpense)}</div></div>
                <div class="kpi-card"><span>UTILIDAD NETA</span><div class="kpi-value" style="color:${netProfit >= 0 ? 'var(--emerald)' : 'var(--coral)'};">${formatCop(netProfit)}</div></div>
                <div class="kpi-card"><span>MARGEN</span><div class="kpi-value">${marginPct}%</div></div>
                <div class="kpi-card"><span>PEDIDOS</span><div class="kpi-value" style="color:var(--off-white);">${totalOrdersCount}</div></div>
                <div class="kpi-card"><span>TICKET PROMEDIO</span><div class="kpi-value">${formatCop(avgTicket)}</div></div>
              </div>
              <div class="two-col-grid">
                <div class="surface-card">
                  <h3>Ingresos vs Egresos (7 días)</h3>
                  <div class="finance-chart">
                    ${chartData
                      .map(
                        (d) => `
                      <div class="chart-day">
                        <div class="chart-bars">
                          <div class="bar-income" style="height:${Math.max(8, Math.round((d.inc / maxChart) * 100))}%;"></div>
                          <div class="bar-expense" style="height:${Math.max(8, Math.round((d.exp / maxChart) * 100))}%;"></div>
                        </div>
                        <span>${d.lbl}</span>
                      </div>`
                      )
                      .join('')}
                  </div>
                </div>
                <div class="surface-card">
                  <h3 style="margin-bottom:10px;">Registrar egreso (${escapeHtml(activeEco.shortLabel)})</h3>
                  <form class="form-stack" id="adminExpenseForm" style="margin-bottom:14px;">
                    <input class="field-input" id="expConcept" required placeholder="Concepto (ej: Empaques de lujo)" />
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
                      <select class="field-input" id="expCat">
                        <option>Inventario</option>
                        <option>Publicidad</option>
                        <option>Envíos</option>
                        <option>Operación</option>
                      </select>
                      <input class="field-input" id="expAmount" type="number" required placeholder="Monto COP" />
                    </div>
                    <button type="submit" class="gold-btn compact">Agregar egreso (${escapeHtml(activeEco.shortLabel)})</button>
                  </form>
                  <div>
                    ${scopedExpenses.length === 0
                      ? `<p style="font-size:12px;color:var(--muted);padding:10px 0;">Aún no hay egresos registrados para ${escapeHtml(activeProfile.publicName)}.</p>`
                      : scopedExpenses
                          .map(
                            (e) => `
                          <div class="cart-item">
                            <div><strong>${escapeHtml(e.concept)}</strong><small style="display:block;color:var(--muted);">${escapeHtml(e.category)}</small></div>
                            <div style="display:flex;align-items:center;gap:8px;">
                              <strong style="color:var(--coral);">${formatCop(e.amountCop)}</strong>
                              <button data-action="delete-expense" data-id="${e.id}" style="color:var(--coral);">✕</button>
                            </div>
                          </div>`
                          )
                          .join('')}
                  </div>
                </div>
              </div>
              ${renderSalesBySkuCardHtml(activeProfile)}
            </div>`}
          </div>
        </div>
      </div>
    `;
  }

  function renderDetailModal() {
    const backdrop = document.getElementById('detailBackdrop');
    const modal = document.getElementById('productDetailModal');
    const body = document.getElementById('productDetailBody');
    const product = state.products.find((p) => p.id === state.detailProductId);
    if (!product) {
      backdrop.hidden = true;
      modal.hidden = true;
      return;
    }
    backdrop.hidden = false;
    modal.hidden = false;

    const opt = getSelectedOption(product);
    const unitPrice = opt ? opt.priceCop : product.basePriceCop;
    const total = unitPrice * state.detailQty;
    const fav = isInWishlist(product.id);
    const hasOlfactory = Boolean(product.olfactoryTop || product.olfactoryHeart || product.olfactoryBase);

    const waClean = String(state.config.phone || '').replace(/\D/g, '');
    const waInquiryUrl = `https://wa.me/${waClean}?text=${encodeURIComponent(`Hola ${state.config.brandName}, me interesa ${product.name} (${opt ? opt.label : 'estándar'}) de ${formatCop(unitPrice)}.`)}`;

    body.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
        <div class="modal-crest-row" style="flex-wrap:wrap;">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
            <span class="eyebrow">${escapeHtml(product.categoryLabel)}</span>
          </div>
        </div>
        <div style="display:flex;gap:8px;">
          <button class="icon-btn small ${fav ? 'active' : ''}" data-action="toggle-fav" data-id="${escapeHtml(product.id)}" aria-label="Wishlist">${fav ? '♥' : '♡'}</button>
          <button class="icon-btn small" id="closeDetailBtn" aria-label="Cerrar detalle">✕</button>
        </div>
      </div>
      <div class="detail-grid">
        <div class="detail-artwork">${renderProductArtworkHtml(product, true, opt?.imageUri || '')}</div>
        <div>
          <h2 id="detailTitle" style="font-size:28px;margin-bottom:4px;">${escapeHtml(product.name)}</h2>
          ${product.inspiredBy ? `<p style="color:var(--accent);font-style:italic;font-size:13px;margin-bottom:8px;">${escapeHtml(product.inspiredBy)}</p>` : ''}
          <div style="font-size:12px;color:var(--soft-white);margin-bottom:10px;">★ ${product.rating.toFixed(1)} · ${product.reviewCount} reseñas verificadas</div>
          <div class="serif-price" style="font-size:26px;margin-bottom:10px;">${formatCop(unitPrice)}</div>
          <p style="font-size:13px;color:var(--soft-white);margin-bottom:12px;">${escapeHtml(product.description)}</p>
          ${product.exactMeasures ? `<div class="exact-measures-box"><strong>📏 Medidas exactas y especificaciones</strong><p>${escapeHtml(product.exactMeasures)}</p></div>` : ''}
          <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:12px;">
            ${(product.highlights || []).map((h) => `<span class="micro-pill">✓ ${escapeHtml(h)}</span>`).join('')}
          </div>
          ${product.sizes && product.sizes.length
            ? `<div style="margin-bottom:12px;">
                <span class="form-label">Presentación</span>
                <div class="variant-scroll">
                  ${product.sizes
                    .map(
                      (s, idx) =>
                        `<button class="variant-chip ${(state.selectedSizeByProduct[product.id] ?? 0) === idx ? 'active' : ''}" data-action="select-size" data-id="${escapeHtml(product.id)}" data-idx="${idx}">${escapeHtml(s.label)} · ${formatCop(s.priceCop)}</button>`
                    )
                    .join('')}
                </div>
              </div>`
            : ''}
          <div style="display:flex;justify-content:space-between;align-items:center;margin:14px 0;">
            <div class="qty-stepper">
              <button class="qty-btn" data-action="detail-qty" data-delta="-1">−</button>
              <strong>${state.detailQty}</strong>
              <button class="qty-btn" data-action="detail-qty" data-delta="1">+</button>
            </div>
            <strong class="serif-price" style="font-size:18px;">Total: ${formatCop(total)}</strong>
          </div>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:10px;">
            <button class="outline-btn" data-action="detail-add" ${product.isAvailable ? '' : 'disabled'}>Añadir al carrito</button>
            <button class="gold-btn" data-action="detail-buy" ${product.isAvailable ? '' : 'disabled'}>Pedir ahora</button>
          </div>
          <a href="${waInquiryUrl}" target="_blank" rel="noopener noreferrer" class="outline-btn" style="width:100%;min-height:42px;">
            💬 Consultar por WhatsApp
          </a>
          ${hasOlfactory
            ? `<div class="detail-section">
                <span class="eyebrow-mini" style="margin-bottom:8px;">PIRÁMIDE OLFATIVA</span>
                <div style="font-size:12px;display:grid;gap:4px;">
                  <div><strong>Salida:</strong> ${escapeHtml(product.olfactoryTop)}</div>
                  <div><strong>Corazón:</strong> ${escapeHtml(product.olfactoryHeart)}</div>
                  <div><strong>Fondo:</strong> ${escapeHtml(product.olfactoryBase)}</div>
                  ${product.longevityText ? `<div style="color:var(--accent);margin-top:4px;">Duración: ${escapeHtml(product.longevityText)}</div>` : ''}
                </div>
              </div>`
            : ''}
        </div>
      </div>
    `;
  }

  function renderCompareModal() {
    const backdrop = document.getElementById('compareBackdrop');
    const modal = document.getElementById('compareModal');
    const body = document.getElementById('compareModalBody');
    if (!backdrop || !modal || !body) return;

    const selected = getCompareProducts();
    if (!state.isCompareOpen || selected.length < 2) {
      backdrop.hidden = true;
      modal.hidden = true;
      return;
    }

    backdrop.hidden = false;
    modal.hidden = false;

    const [left, right] = selected;
    const minPrice = (p) =>
      p.sizes && p.sizes.length ? Math.min(...p.sizes.map((s) => s.priceCop)) : p.basePriceCop;
    const leftMin = minPrice(left);
    const rightMin = minPrice(right);
    const leftBestPrice = leftMin < rightMin;
    const rightBestPrice = rightMin < leftMin;
    const leftBestRating =
      left.rating > right.rating || (left.rating === right.rating && left.reviewCount > right.reviewCount);
    const rightBestRating =
      right.rating > left.rating || (right.rating === left.rating && right.reviewCount > left.reviewCount);
    const showOlfactory = Boolean(
      left.olfactoryTop ||
      left.olfactoryHeart ||
      left.olfactoryBase ||
      right.olfactoryTop ||
      right.olfactoryHeart ||
      right.olfactoryBase
    );

    const universeLabel = (u) => {
      if (u === 'FRAGRANCE') return 'Fragancias';
      if (u === 'SUPPLEMENT') return 'Suplementos';
      if (u === 'TRAINING') return 'Entrenamiento';
      return u;
    };

    const renderHeaderCol = (p, isBest) => {
      const presImg = (p.sizes || []).find((s) => s.imageUri)?.imageUri || '';
      return `
      <div class="compare-col-card ${isBest ? 'best-highlight' : ''}">
        <div class="compare-col-media" data-action="compare-detail" data-id="${escapeHtml(p.id)}">
          ${renderProductArtworkHtml(p, false, presImg)}
          <button
            class="compare-remove-btn"
            data-action="toggle-compare"
            data-id="${escapeHtml(p.id)}"
            aria-label="Quitar ${escapeHtml(p.name)}"
          >✕</button>
        </div>
        <div class="compare-col-meta">
          <span class="eyebrow" style="font-size:9px;">${escapeHtml(universeLabel(p.universe))}</span>
          <h3>${escapeHtml(p.name)}</h3>
          ${p.inspiredBy ? `<small style="color:var(--muted);font-style:italic;display:block;">${escapeHtml(p.inspiredBy)}</small>` : ''}
        </div>
      </div>
    `;
    };

    const renderPriceCell = (p, minVal, isBest) => `
      <div class="compare-cell">
        <div style="display:flex;flex-wrap:wrap;align-items:center;gap:6px;">
          <span class="serif-price" style="font-size:19px;">${p.sizes?.length ? 'Desde ' : ''}${formatCop(minVal)}</span>
          ${isBest ? '<span class="best-badge">Menor precio</span>' : ''}
        </div>
        ${p.sizes && p.sizes.length
          ? p.sizes
              .map(
                (opt) => `
                <div class="compare-size-line">
                  <span>${escapeHtml(opt.label)}</span>
                  <strong>${formatCop(opt.priceCop)}</strong>
                </div>`
              )
              .join('')
          : '<small style="color:var(--muted);">Presentación única</small>'}
      </div>
    `;

    const renderSpecsCell = (p, isTopRated) => {
      const level = Math.max(1, Math.min(5, Number(p.intensityLevel || 4)));
      return `
        <div class="compare-cell">
          <div class="compare-kv">
            <small>Línea</small>
            <strong style="color:var(--accent);">${escapeHtml(universeLabel(p.universe))}</strong>
          </div>
          <div class="compare-kv">
            <small>Estado</small>
            <strong style="color:${p.isAvailable ? 'var(--emerald)' : 'var(--coral)'};">${p.isAvailable ? 'En stock' : 'Agotado'}</strong>
          </div>
          <div class="compare-kv">
            <small>Categoría</small>
            <span>${escapeHtml(p.categoryLabel)}</span>
          </div>
          ${p.exactMeasures
            ? `<div class="compare-kv"><small>Medidas exactas</small><span>${escapeHtml(p.exactMeasures)}</span></div>`
            : ''}
          <div class="compare-kv">
            <small>Calificación</small>
            <strong style="color:${isTopRated ? 'var(--emerald)' : 'var(--accent)'};">★ ${p.rating.toFixed(1)} (${p.reviewCount} reseñas)</strong>
          </div>
          <div class="compare-kv">
            <small>Presentaciones</small>
            <span>${p.sizes?.length ? `${p.sizes.length} opciones` : 'Estándar'}</span>
          </div>
          <div class="compare-kv">
            <small>Intensidad / Potencia (${level}/5)</small>
            <div class="intensity-meter">
              ${[0, 1, 2, 3, 4].map((i) => `<span class="intensity-seg ${i < level ? 'filled' : ''}"></span>`).join('')}
            </div>
          </div>
          ${p.longevityText
            ? `<div class="compare-kv"><small>Duración / Rendimiento</small><span>${escapeHtml(p.longevityText)}</span></div>`
            : ''}
          ${p.universe === 'FRAGRANCE'
            ? `<div class="compare-kv"><small>Género</small><span>${escapeHtml(p.gender)}</span></div>`
            : ''}
        </div>
      `;
    };

    const renderOlfactoryCell = (p) => {
      if (!p.olfactoryTop && !p.olfactoryHeart && !p.olfactoryBase) {
        return `<div class="compare-cell"><small style="color:var(--muted);">Fórmula nutricional o programa sin pirámide olfativa.</small></div>`;
      }
      return `
        <div class="compare-cell">
          ${p.olfactoryTop ? `<div class="compare-kv"><small>Salida</small><span>${escapeHtml(p.olfactoryTop)}</span></div>` : ''}
          ${p.olfactoryHeart ? `<div class="compare-kv"><small>Corazón</small><span>${escapeHtml(p.olfactoryHeart)}</span></div>` : ''}
          ${p.olfactoryBase ? `<div class="compare-kv"><small>Fondo</small><span>${escapeHtml(p.olfactoryBase)}</span></div>` : ''}
        </div>
      `;
    };

    const renderBenefitsCell = (p) => `
      <div class="compare-cell">
        <div style="display:flex;flex-wrap:wrap;gap:5px;">
          ${(p.highlights || []).map((h) => `<span class="micro-pill">✓ ${escapeHtml(h)}</span>`).join('')}
        </div>
        <p style="font-size:12px;color:var(--soft-white);">${escapeHtml(p.description)}</p>
      </div>
    `;

    const renderActionCol = (p) => {
      const v = getDefaultVariant(p);
      return `
        <div style="display:grid;gap:8px;">
          <button
            class="gold-btn compact"
            style="width:100%;"
            data-action="compare-add"
            data-id="${escapeHtml(p.id)}"
            ${p.isAvailable ? '' : 'disabled'}
          >${p.isAvailable ? `Añadir (${escapeHtml(v.label)})` : 'Agotado'}</button>
          <button
            class="outline-btn"
            style="min-height:42px;padding:8px 12px;width:100%;"
            data-action="compare-detail"
            data-id="${escapeHtml(p.id)}"
          >Ver ficha completa</button>
        </div>
      `;
    };

    body.innerHTML = `
      <div class="compare-head-bar">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div>
            <span class="eyebrow">COMPARATIVA TÉCNICA</span>
            <h2 id="compareTitle" style="font-size:22px;">Especificaciones lado a lado</h2>
          </div>
        </div>
        <div style="display:flex;gap:8px;align-items:center;">
          <button class="outline-btn" style="min-height:38px;padding:6px 12px;font-size:11px;" data-action="swap-compare">⇄ Intercambiar</button>
          <button class="icon-btn small" id="closeCompareBtn" aria-label="Cerrar comparativa">✕</button>
        </div>
      </div>

      <div class="compare-cols-grid">
        ${renderHeaderCol(left, leftBestPrice)}
        ${renderHeaderCol(right, rightBestPrice)}
      </div>

      <div class="compare-spec-box">
        <div class="compare-spec-title">Precio y presentaciones</div>
        <div class="compare-split">
          ${renderPriceCell(left, leftMin, leftBestPrice)}
          ${renderPriceCell(right, rightMin, rightBestPrice)}
        </div>
      </div>

      <div class="compare-spec-box">
        <div class="compare-spec-title">Ficha técnica y rendimiento</div>
        <div class="compare-split">
          ${renderSpecsCell(left, leftBestRating)}
          ${renderSpecsCell(right, rightBestRating)}
        </div>
      </div>

      ${showOlfactory
        ? `<div class="compare-spec-box">
            <div class="compare-spec-title">Pirámide olfativa y estela</div>
            <div class="compare-split">
              ${renderOlfactoryCell(left)}
              ${renderOlfactoryCell(right)}
            </div>
          </div>`
        : ''}

      <div class="compare-spec-box">
        <div class="compare-spec-title">Beneficios y descripción</div>
        <div class="compare-split">
          ${renderBenefitsCell(left)}
          ${renderBenefitsCell(right)}
        </div>
      </div>

      <div class="compare-cols-grid" style="margin-top:14px;">
        ${renderActionCol(left)}
        ${renderActionCol(right)}
      </div>

      <div style="text-align:center;margin-top:14px;">
        <button class="outline-btn" style="min-height:40px;padding:8px 18px;" data-action="clear-compare">Limpiar comparativa</button>
      </div>
    `;
  }

  function renderCartDrawer(open = null) {
    const backdrop = document.getElementById('cartBackdrop');
    const drawer = document.getElementById('cartDrawer');
    if (open !== null) {
      backdrop.hidden = !open;
      drawer.hidden = !open;
    }
    if (drawer.hidden) return;

    const body = document.getElementById('cartDrawerBody');
    const footer = document.getElementById('cartDrawerFooter');
    const stats = cartStats();

    if (state.cart.length === 0) {
      body.innerHTML = `
        <div style="text-align:center;padding:48px 14px;">
          <div style="font-size:42px;color:var(--muted);margin-bottom:10px;">🛍</div>
          <h3>Tu carrito está vacío</h3>
          <p style="font-size:13px;color:var(--muted);margin:8px 0 18px;">Agrega fragancias, suplementos o planes para comenzar.</p>
          <button class="gold-btn compact" id="emptyCartExploreBtn">Explorar catálogo</button>
        </div>
      `;
      footer.innerHTML = '';
      return;
    }

    body.innerHTML = `
      <div style="margin-bottom:12px;">
        <div style="font-size:12px;color:var(--soft-white);">
          ${stats.freeShipping ? '✓ ¡Tienes envío gratis incluido!' : `Te faltan <strong>${formatCop(stats.missing)}</strong> para envío gratis`}
        </div>
        <div class="ship-track"><div class="ship-fill" style="width:${stats.progress}%;"></div></div>
      </div>
      ${state.cart
        .map(
          (item) => `
        <div class="cart-item">
          <div style="min-width:0;flex:1;">
            <strong style="display:block;">${escapeHtml(item.productName)}</strong>
            <small style="color:var(--muted);">${escapeHtml(item.variantLabel)} · ${formatCop(item.unitPriceCop)}</small>
          </div>
          <div style="display:flex;align-items:center;gap:6px;">
            <button class="qty-btn" data-action="cart-qty" data-uid="${escapeHtml(item.uid)}" data-delta="-1">−</button>
            <strong>${item.quantity}</strong>
            <button class="qty-btn" data-action="cart-qty" data-uid="${escapeHtml(item.uid)}" data-delta="1">+</button>
          </div>
        </div>`
        )
        .join('')}
      <form id="promoForm" style="display:flex;gap:8px;margin-top:14px;">
        <input class="field-input" id="promoInput" placeholder="Código promo (ESENZA20)" value="${escapeHtml(state.promoCode)}" />
        <button type="submit" class="outline-btn compact" style="min-height:42px;padding:8px 14px;">Aplicar</button>
      </form>
      ${state.promoFeedback ? `<small style="display:block;color:var(--accent);margin-top:6px;">${escapeHtml(state.promoFeedback)}</small>` : ''}
    `;

    footer.innerHTML = `
      <div style="display:grid;gap:5px;font-size:13px;margin-bottom:12px;">
        <div style="display:flex;justify-content:space-between;"><span>Subtotal</span><span>${formatCop(stats.subtotal)}</span></div>
        ${stats.discount > 0 ? `<div style="display:flex;justify-content:space-between;color:var(--emerald);"><span>Descuento (${state.promoDiscountPercent}%)</span><span>-${formatCop(stats.discount)}</span></div>` : ''}
        <div style="display:flex;justify-content:space-between;"><span>Envío</span><span>${stats.freeShipping ? 'GRATIS' : formatCop(stats.shipping)}</span></div>
        <div style="display:flex;justify-content:space-between;font-size:17px;padding-top:6px;border-top:1px solid rgba(255,255,255,0.08);">
          <strong>Total</strong>
          <strong class="serif-price">${formatCop(stats.total)}</strong>
        </div>
      </div>
      <button class="gold-btn" style="width:100%;" id="drawerCheckoutBtn">
        ${state.user ? 'Finalizar compra' : 'Iniciar sesión para pedir'}
      </button>
    `;
  }

  function openAuthModal(reasonText = 'Inicia sesión para confirmar tu pedido y guardar tu historial.') {
    document.getElementById('authBackdrop').hidden = false;
    const modal = document.getElementById('authModal');
    modal.hidden = false;
    document.getElementById('authModalBody').innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <span class="eyebrow">CUENTA WIDAX GROUP</span>
        </div>
        <button class="icon-btn small" id="closeAuthBtn">✕</button>
      </div>
      <h2 id="authModalTitle" style="margin-bottom:6px;">Tu acceso <em>VIP</em></h2>
      <p style="font-size:13px;color:var(--soft-white);margin-bottom:16px;">${escapeHtml(reasonText)}</p>
      <form class="form-stack" id="authSignInForm">
        <div>
          <label class="form-label" for="authNameInput">Nombre completo</label>
          <input class="field-input" id="authNameInput" required placeholder="Ej: Camila Restrepo" value="${escapeHtml(state.accountDetails.fullName)}" />
        </div>
        <div>
          <label class="form-label" for="authEmailInput">Correo electrónico</label>
          <input class="field-input" id="authEmailInput" type="email" required placeholder="tu@correo.com" />
        </div>
        <button type="submit" class="gold-btn" style="width:100%;">Continuar con mi cuenta</button>
      </form>
    `;
  }

  function closeAuthModal() {
    document.getElementById('authBackdrop').hidden = true;
    document.getElementById('authModal').hidden = true;
  }

  function detectCardBrand(raw) {
    const d = String(raw || '').replace(/\D/g, '');
    if (/^4/.test(d)) return 'VISA';
    if (/^(5[1-5]|2[2-7])/.test(d)) return 'MASTERCARD';
    if (/^3[47]/.test(d)) return 'AMEX';
    return 'TARJETA';
  }

  function formatCardNumberInput(raw) {
    const d = String(raw || '').replace(/\D/g, '').slice(0, 16);
    return d.replace(/(\d{4})(?=\d)/g, '$1 ').trim();
  }

  function formatExpiryInput(raw) {
    const d = String(raw || '').replace(/\D/g, '').slice(0, 4);
    if (d.length <= 2) return d;
    return `${d.slice(0, 2)}/${d.slice(2)}`;
  }

  function validateCheckoutGateway() {
    const gw = state.checkoutGateway;
    if (gw.method === 'Tarjeta crédito/débito') {
      const holder = String(gw.cardHolder || '').trim();
      const digits = String(gw.cardNumber || '').replace(/\D/g, '');
      const exp = String(gw.cardExpiry || '').trim();
      const cvc = String(gw.cardCvc || '').replace(/\D/g, '');
      if (holder.length < 3) return 'Ingresa el nombre del titular de la tarjeta.';
      if (digits.length < 13 || digits.length > 16) return 'Ingresa un número de tarjeta válido (13 a 16 dígitos).';
      const expMatch = /^(\d{2})\/(\d{2})$/.exec(exp);
      if (!expMatch) return 'Ingresa una fecha de vencimiento válida (MM/AA).';
      const month = Number(expMatch[1]);
      const year = 2000 + Number(expMatch[2]);
      const now = new Date();
      if (month < 1 || month > 12) return 'Mes de vencimiento inválido.';
      if (year < now.getFullYear() || (year === now.getFullYear() && month < now.getMonth() + 1)) {
        return 'La tarjeta ingresada se encuentra vencida.';
      }
      if (cvc.length < 3 || cvc.length > 4) return 'Ingresa un código CVC válido (3 o 4 dígitos).';
    } else if (gw.method === 'Nequi / Bancolombia') {
      const ref = String(gw.transferRef || '').replace(/\s+/g, '');
      if (ref.length < 7) return 'Ingresa tu número Nequi o comprobante para validar la transferencia.';
    }
    return '';
  }

  function captureCheckoutFormDraft() {
    const n = document.getElementById('chkName');
    const p = document.getElementById('chkPhone');
    const c = document.getElementById('chkCity');
    const a = document.getElementById('chkAddress');
    if (n) state.checkoutDraft.name = n.value;
    if (p) state.checkoutDraft.phone = p.value;
    if (c) state.checkoutDraft.city = c.value;
    if (a) state.checkoutDraft.address = a.value;
  }

  function openCheckoutModal() {
    if (!state.user) {
      state.pendingCheckoutAfterAuth = true;
      openAuthModal('Inicia sesión para confirmar tu pedido y guardar tus datos de envío.');
      return;
    }
    const stats = cartStats();
    document.getElementById('checkoutBackdrop').hidden = false;
    const modal = document.getElementById('checkoutModal');
    modal.hidden = false;
    const body = document.getElementById('checkoutModalBody');

    if (state.lastPlacedOrder) {
      const ord = state.lastPlacedOrder;
      const waClean = String(state.config.phone || '').replace(/\D/g, '');
      const txLine = ord.paymentTxId ? `\nTransacción: ${ord.paymentTxId}` : '';
      const msg = `Hola ${state.config.brandName}, acabo de confirmar mi pedido #${ord.id}:\nCliente: ${ord.customerName}\nCiudad: ${ord.city} - ${ord.address}\nPago: ${ord.paymentMethod} (${ord.paymentStatus || 'Confirmado'})${txLine}\nArtículos: ${ord.itemsSummary}\nTotal: ${formatCop(ord.totalCop)}`;
      body.innerHTML = `
        <div style="text-align:center;padding:12px 4px;">
          <div class="center-crest-hero"><img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" /></div>
          <div style="font-size:26px;color:var(--emerald);margin-bottom:4px;">✓</div>
          <h2 id="checkoutModalTitle">¡Pedido #${ord.id} confirmado!</h2>
          <p style="font-size:13px;color:var(--soft-white);margin:8px 0 14px;">Gracias, ${escapeHtml(ord.customerName)}. Hemos registrado tu orden correctamente.</p>
          <div class="tx-receipt-box">
            <div class="tx-receipt-row"><span>Total</span><strong class="serif-price">${formatCop(ord.totalCop)}</strong></div>
            <div class="tx-receipt-row"><span>Método</span><strong>${escapeHtml(ord.paymentMethod)}${ord.cardLast4 ? ` · •••• ${escapeHtml(ord.cardLast4)}` : ''}</strong></div>
            <div class="tx-receipt-row"><span>Estado pago</span><strong style="color:var(--emerald);">${escapeHtml(ord.paymentStatus || 'Confirmado')}</strong></div>
            ${ord.paymentTxId ? `<div class="tx-receipt-row"><span>ID Pasarela</span><strong>${escapeHtml(ord.paymentTxId)}</strong></div>` : ''}
          </div>
          <div class="surface-card" style="font-size:12px;color:var(--muted);margin-bottom:16px;">${escapeHtml(ord.itemsSummary)}</div>
          <a href="https://wa.me/${waClean}?text=${encodeURIComponent(msg)}" target="_blank" rel="noopener" class="gold-btn" style="width:100%;margin-bottom:10px;">Enviar comprobante por WhatsApp</a>
          <button class="outline-btn" style="width:100%;" id="closeCheckoutDoneBtn">Volver a la tienda</button>
        </div>
      `;
      return;
    }

    if (state.checkoutGateway.processing) {
      body.innerHTML = `
        <div class="pay-processing-box">
          <div class="pay-spinner" aria-hidden="true"></div>
          <span class="sandbox-pill">Pasarela Segura · Stripe Sandbox</span>
          <h2 style="font-size:22px;">Autorizando pago...</h2>
          <p style="font-size:13px;color:var(--muted);max-width:340px;">
            Validando transacción por <strong style="color:var(--accent);">${formatCop(stats.total)}</strong> mediante ${escapeHtml(state.checkoutGateway.method)}.
          </p>
        </div>
      `;
      return;
    }

    const gw = state.checkoutGateway;
    if (!gw.cardHolder) gw.cardHolder = state.accountDetails.fullName || state.user.name || '';
    const draftName = state.checkoutDraft.name || state.accountDetails.fullName || state.user.name || '';
    const draftPhone = state.checkoutDraft.phone || state.accountDetails.phone || '';
    const draftCity = state.checkoutDraft.city || state.accountDetails.city || 'Medellín';
    const draftAddr = state.checkoutDraft.address || state.accountDetails.address || '';
    const detectedBrand = detectCardBrand(gw.cardNumber);
    const payMethods = [
      { id: 'Tarjeta crédito/débito', icon: '💳', title: 'Tarjeta (Stripe)', sub: 'Crédito / Débito' },
      { id: 'Nequi / Bancolombia', icon: '📲', title: 'Nequi / PSE', sub: 'Transferencia' },
      { id: 'Pago contra entrega', icon: '🚚', title: 'Contra entrega', sub: 'Al recibir' },
    ];
    const ctaLabel =
      gw.method === 'Tarjeta crédito/débito'
        ? `🔒 Pagar ${formatCop(stats.total)} y confirmar`
        : gw.method === 'Nequi / Bancolombia'
          ? `📲 Confirmar transferencia (${formatCop(stats.total)})`
          : 'Confirmar pedido contra entrega';

    body.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <span class="eyebrow">FINALIZAR COMPRA</span>
        </div>
        <button class="icon-btn small" id="closeCheckoutBtn">✕</button>
      </div>
      <div class="surface-card" style="padding:10px 14px;display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
        <small style="color:var(--emerald);">${escapeHtml(state.user.email)}</small>
        <strong class="serif-price">${formatCop(stats.total)}</strong>
      </div>
      <form class="form-stack" id="checkoutForm">
        <div><label class="form-label" for="chkName">Nombre completo</label><input class="field-input" id="chkName" required value="${escapeHtml(draftName)}" /></div>
        <div><label class="form-label" for="chkPhone">WhatsApp / Teléfono</label><input class="field-input" id="chkPhone" type="tel" required value="${escapeHtml(draftPhone)}" /></div>
        <div style="display:grid;grid-template-columns:1fr 1.3fr;gap:10px;">
          <div><label class="form-label" for="chkCity">Ciudad</label><input class="field-input" id="chkCity" required value="${escapeHtml(draftCity)}" /></div>
          <div><label class="form-label" for="chkAddress">Dirección</label><input class="field-input" id="chkAddress" required value="${escapeHtml(draftAddr)}" /></div>
        </div>
        <div>
          <span class="form-label">Pasarela y método de pago</span>
          <div class="pay-method-grid">
            ${payMethods
              .map(
                (pm) => `
              <button
                type="button"
                class="pay-method-btn ${gw.method === pm.id ? 'active' : ''}"
                data-action="select-pay-method"
                data-method="${escapeHtml(pm.id)}"
              >
                <strong>${pm.icon} ${escapeHtml(pm.title)}</strong>
                <small>${escapeHtml(pm.sub)}</small>
              </button>`
              )
              .join('')}
          </div>
        </div>

        ${gw.method === 'Tarjeta crédito/débito'
          ? `<div class="stripe-gateway-card">
              <div class="stripe-gateway-head">
                <span class="stripe-badge">🔒 STRIPE CHECKOUT</span>
                <span class="sandbox-pill">Pasarela Simulada</span>
              </div>
              <div class="card-brand-row">
                <div style="display:flex;gap:5px;">
                  <span class="card-brand-chip ${detectedBrand === 'VISA' ? 'detected' : ''}" data-brand="VISA">VISA</span>
                  <span class="card-brand-chip ${detectedBrand === 'MASTERCARD' ? 'detected' : ''}" data-brand="MASTERCARD">MC</span>
                  <span class="card-brand-chip ${detectedBrand === 'AMEX' ? 'detected' : ''}" data-brand="AMEX">AMEX</span>
                </div>
                <button type="button" class="test-card-fill-btn" data-action="fill-test-card">Usar tarjeta prueba 4242</button>
              </div>
              <div>
                <label class="form-label" for="cardHolderInput">Titular de la tarjeta</label>
                <input class="field-input" id="cardHolderInput" autocomplete="cc-name" placeholder="Como aparece en la tarjeta" value="${escapeHtml(gw.cardHolder)}" />
              </div>
              <div>
                <label class="form-label" for="cardNumInput">Número de tarjeta</label>
                <input class="field-input" id="cardNumInput" inputmode="numeric" autocomplete="cc-number" maxlength="19" placeholder="4242 4242 4242 4242" value="${escapeHtml(gw.cardNumber)}" />
              </div>
              <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                <div>
                  <label class="form-label" for="cardExpInput">Vencimiento</label>
                  <input class="field-input" id="cardExpInput" inputmode="numeric" autocomplete="cc-exp" maxlength="5" placeholder="MM/AA" value="${escapeHtml(gw.cardExpiry)}" />
                </div>
                <div>
                  <label class="form-label" for="cardCvcInput">CVC</label>
                  <input class="field-input" id="cardCvcInput" type="password" inputmode="numeric" autocomplete="cc-csc" maxlength="4" placeholder="424" value="${escapeHtml(gw.cardCvc)}" />
                </div>
              </div>
              <small style="color:var(--muted);font-size:11px;">Modo prueba seguro: no realiza cobros reales en tu banco.</small>
            </div>`
          : gw.method === 'Nequi / Bancolombia'
            ? `<div class="surface-card" style="padding:12px;">
                <span class="eyebrow-mini" style="margin-bottom:4px;">TRANSFERENCIA INSTANTÁNEA</span>
                <p style="font-size:12px;color:var(--soft-white);margin-bottom:10px;">Envía <strong>${formatCop(stats.total)}</strong> vía Nequi al <strong>${escapeHtml(state.config.phone)}</strong> y registra tu número o comprobante abajo:</p>
                <label class="form-label" for="transferRefInput">Celular Nequi / Ref. transferencia</label>
                <input class="field-input" id="transferRefInput" placeholder="Ej: 3001234567 o #8921" value="${escapeHtml(gw.transferRef)}" />
              </div>`
            : `<div class="surface-card" style="padding:12px;">
                <span class="eyebrow-mini" style="margin-bottom:4px;">PAGO CONTRA ENTREGA</span>
                <p style="font-size:12px;color:var(--soft-white);">Pagas <strong>${formatCop(stats.total)}</strong> directamente al repartidor en efectivo o datáfono al recibir tu pedido en ${escapeHtml(draftCity)}.</p>
              </div>`}

        ${gw.error ? `<div class="pay-error-banner">${escapeHtml(gw.error)}</div>` : ''}
        <button type="submit" class="gold-btn" style="width:100%;">${ctaLabel}</button>
      </form>
    `;
  }

  function closeCheckoutModal() {
    state.lastPlacedOrder = null;
    state.checkoutGateway.processing = false;
    state.checkoutGateway.error = '';
    state.checkoutDraft = { name: '', phone: '', city: '', address: '' };
    document.getElementById('checkoutBackdrop').hidden = true;
    document.getElementById('checkoutModal').hidden = true;
  }

  function observeRevealCards() {
    if (cardRevealObserver) cardRevealObserver.disconnect();
    const cards = document.querySelectorAll('.product-card.reveal-pending');
    if (!cards.length) return;

    if (!('IntersectionObserver' in window)) {
      cards.forEach((c) => {
        c.classList.remove('reveal-pending');
        c.classList.add('reveal-visible');
      });
      return;
    }

    cardRevealObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            const el = entry.target;
            const stagger = Number(el.dataset.stagger || 0) * 50;
            setTimeout(() => {
              el.classList.remove('reveal-pending');
              el.classList.add('reveal-visible');
            }, stagger);
            cardRevealObserver.unobserve(el);
          }
        });
      },
      { threshold: 0.08, rootMargin: '0px 0px -20px 0px' }
    );
    cards.forEach((card) => cardRevealObserver.observe(card));
  }

  function syncNavChrome() {
    document.querySelectorAll('[data-route]').forEach((btn) => {
      if (btn.classList.contains('nav-pill') || btn.classList.contains('mobile-nav-item')) {
        btn.classList.toggle('active', btn.dataset.route === state.route);
      }
    });
    const adminNavBtn = document.getElementById('adminNavBtn');
    const profileNavBtn = document.getElementById('profileNavBtn');
    const dot = document.getElementById('authStatusDot');

    if (adminNavBtn) adminNavBtn.classList.toggle('active', state.route === 'admin');
    if (profileNavBtn) profileNavBtn.classList.toggle('active', state.route === 'profile');
    if (dot) dot.hidden = !state.user;
  }

  function openEditProductModal(productId) {
    const product = state.products.find((p) => p.id === productId);
    if (!product) return;
    state.editingProductId = product.id;
    state.editProductDraftImage = product.imageUri || '';
    state.editProductSizesDraft = (product.sizes || []).map((s) => ({ ...s }));
    renderEditProductModal();
  }

  function closeEditProductModal() {
    state.editingProductId = null;
    state.editProductDraftImage = '';
    state.editProductSizesDraft = [];
    const backdrop = document.getElementById('editBackdrop');
    const modal = document.getElementById('editProductModal');
    if (backdrop) backdrop.hidden = true;
    if (modal) modal.hidden = true;
  }

  function renderEditProductModal() {
    const backdrop = document.getElementById('editBackdrop');
    const modal = document.getElementById('editProductModal');
    const body = document.getElementById('editProductModalBody');
    if (!backdrop || !modal || !body) return;
    const product = state.products.find((p) => p.id === state.editingProductId);
    if (!product) {
      backdrop.hidden = true;
      modal.hidden = true;
      return;
    }
    backdrop.hidden = false;
    modal.hidden = false;

    body.innerHTML = `
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
        <div class="modal-crest-row">
          <img src="${WIDAX_LOGO_SRC}" alt="WIDAX GROUP" class="modal-crest-img" />
          <div>
            <span class="eyebrow-mini">ADMINISTRADOR · EDICIÓN COMPLETA</span>
            <h2 id="editModalTitle" style="font-size:20px;">Editar ${escapeHtml(product.name)}</h2>
          </div>
        </div>
        <button type="button" class="icon-btn small" id="closeEditModalBtn" aria-label="Cerrar editor">✕</button>
      </div>
      <form class="form-stack" id="adminEditProductForm">
        <div style="display:grid;grid-template-columns:1.35fr 1fr;gap:10px;">
          <div>
            <label class="form-label" for="editProdName">Nombre</label>
            <input class="field-input" id="editProdName" required value="${escapeHtml(product.name)}" />
          </div>
          <div>
            <label class="form-label" for="editProdSku">Código SKU</label>
            <input class="field-input" id="editProdSku" value="${escapeHtml(product.sku || defaultSkuFor(product.id, product.universe))}" placeholder="ESZ-FRG-001" style="text-transform:uppercase;" />
          </div>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div>
            <label class="form-label" for="editProdUniverse">Universo / Negocio</label>
            <select class="field-input" id="editProdUniverse">
              <option value="FRAGRANCE" ${product.universe === 'FRAGRANCE' ? 'selected' : ''}>ESENZA · Fragancias</option>
              <option value="SUPPLEMENT" ${product.universe === 'SUPPLEMENT' ? 'selected' : ''}>DRAKO · Suplementos</option>
              <option value="TRAINING" ${product.universe === 'TRAINING' ? 'selected' : ''}>WIDAX · Entrenamiento</option>
            </select>
          </div>
          <div>
            <label class="form-label" for="editProdCompany">Empresa / Marca</label>
            <input class="field-input" id="editProdCompany" value="${escapeHtml(product.companyName || getProductCompany(product))}" />
          </div>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div>
            <label class="form-label" for="editProdCat">Categoría / Etiqueta</label>
            <input class="field-input" id="editProdCat" value="${escapeHtml(product.categoryLabel)}" />
          </div>
          <div>
            <label class="form-label" for="editProdPrice">Precio base (COP)</label>
            <input class="field-input" id="editProdPrice" type="number" required value="${product.basePriceCop}" />
          </div>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div>
            <label class="form-label" for="editProdInspired">Inspirado / Línea</label>
            <input class="field-input" id="editProdInspired" value="${escapeHtml(product.inspiredBy || '')}" />
          </div>
          <div>
            <label class="form-label" for="editProdBadge">Distintivo (ej: Nuevo, -20%)</label>
            <input class="field-input" id="editProdBadge" value="${escapeHtml(product.badgeTag || '')}" />
          </div>
        </div>
        <div>
          <label class="form-label" for="editProdMeasures">Medidas exactas (ml, fl oz, g, lb, servicios, duración)</label>
          <textarea class="field-input" id="editProdMeasures" rows="2">${escapeHtml(product.exactMeasures || '')}</textarea>
        </div>
        <div>
          <label class="form-label" for="editProdDesc">Descripción detallada</label>
          <textarea class="field-input" id="editProdDesc" rows="3">${escapeHtml(product.description || '')}</textarea>
        </div>
        <div>
          <label class="form-label" for="editProdHighlights">Beneficios (separados por coma)</label>
          <input class="field-input" id="editProdHighlights" value="${escapeHtml((product.highlights || []).join(', '))}" />
        </div>
        <div>
          <span class="form-label">Imagen principal desde multimedia</span>
          <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
            <label class="outline-btn upload-trigger-label" style="min-height:40px;padding:7px 14px;font-size:11px;">
              📷 Cambiar foto de galería
              <input class="sr-only-file-input" id="editProdFile" type="file" accept="image/*" />
            </label>
            ${state.editProductDraftImage ? `<button type="button" class="filter-pill danger-btn" data-action="clear-edit-photo">Quitar imagen</button>` : ''}
          </div>
          ${state.editProductDraftImage ? `<img src="${escapeHtml(state.editProductDraftImage)}" alt="Vista previa" style="margin-top:8px;height:78px;width:78px;border-radius:10px;object-fit:cover;border:1px solid var(--border-subtle);" />` : ''}
        </div>
        ${state.editProductSizesDraft.length
          ? `<div class="form-stack" style="gap:8px;">
              <span class="form-label">Presentaciones y precios</span>
              ${state.editProductSizesDraft
                .map(
                  (opt, idx) => `
                <div class="edit-sizes-row">
                  <div>
                    <label class="form-label" style="font-size:9px;">Medida #${idx + 1}</label>
                    <input class="field-input" data-edit-size-label="${idx}" value="${escapeHtml(opt.label)}" />
                  </div>
                  <div>
                    <label class="form-label" style="font-size:9px;">Precio COP</label>
                    <input class="field-input" type="number" data-edit-size-price="${idx}" value="${opt.priceCop}" />
                  </div>
                </div>`
                )
                .join('')}
            </div>`
          : ''}
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:4px;">
          <button type="button" class="outline-btn" id="cancelEditModalBtn">Cancelar</button>
          <button type="submit" class="gold-btn">Guardar cambios</button>
        </div>
      </form>
    `;
  }

  function render() {
    applyTheme();
    syncNavChrome();
    updateCartIndicators();

    const main = document.getElementById('mainContent');
    if (state.route === 'home') main.innerHTML = renderHomeView();
    else if (state.route === 'catalog') main.innerHTML = renderCatalogView();
    else if (state.route === 'training') main.innerHTML = renderTrainingView();
    else if (state.route === 'orders') main.innerHTML = renderOrdersView();
    else if (state.route === 'profile') main.innerHTML = renderProfileView();
    else if (state.route === 'admin') main.innerHTML = renderAdminView();

    renderDetailModal();
    renderCompareModal();
    renderEditProductModal();
    renderCartDrawer();
    renderAdminSkuD3Chart();
    observeRevealCards();
  }

  function readImageFileAsDataUrl(file, callback) {
    if (!file) return;
    const isSvg = file.type === 'image/svg+xml';
    if (isSvg) {
      const reader = new FileReader();
      reader.onload = () => callback(String(reader.result || ''));
      reader.onerror = () => showToast('No se pudo leer el archivo seleccionado');
      reader.readAsDataURL(file);
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      const rawDataUrl = String(reader.result || '');
      if (!rawDataUrl) {
        showToast('No se pudo procesar la foto seleccionada');
        return;
      }
      const img = new Image();
      img.onload = () => {
        try {
          const maxDim = 880;
          let w = img.naturalWidth || img.width || maxDim;
          let h = img.naturalHeight || img.height || maxDim;
          if (w > maxDim || h > maxDim) {
            const scale = Math.min(maxDim / w, maxDim / h);
            w = Math.max(1, Math.round(w * scale));
            h = Math.max(1, Math.round(h * scale));
          }
          const canvas = document.createElement('canvas');
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext('2d');
          if (!ctx) {
            callback(rawDataUrl);
            return;
          }
          ctx.drawImage(img, 0, 0, w, h);
          const compressed = canvas.toDataURL('image/jpeg', 0.82);
          callback(compressed && compressed.length < rawDataUrl.length ? compressed : rawDataUrl);
        } catch {
          callback(rawDataUrl);
        }
      };
      img.onerror = () => callback(rawDataUrl);
      img.src = rawDataUrl;
    };
    reader.onerror = () => showToast('No se pudo leer la imagen desde multimedia');
    reader.readAsDataURL(file);
  }

  function bindGlobalEvents() {
    document.addEventListener('click', (e) => {
      const target = e.target.closest('button, a, [data-action], [data-route]');
      if (!target) return;

      if (target.id === 'adminNavBtn') {
        navigate(state.route === 'admin' ? 'catalog' : 'admin');
        return;
      }
      if (target.id === 'profileNavBtn') {
        navigate(state.route === 'profile' ? 'home' : 'profile');
        return;
      }
      if (target.id === 'cartNavBtn' || target.id === 'floatingCartBar') {
        renderCartDrawer(true);
        return;
      }
      if (target.id === 'closeCartBtn') {
        renderCartDrawer(false);
        return;
      }
      if (target.id === 'emptyCartExploreBtn') {
        renderCartDrawer(false);
        state.selectedUniverse = null;
        state.favoritesOnly = false;
        navigate('catalog');
        return;
      }
      if (target.id === 'drawerCheckoutBtn') {
        renderCartDrawer(false);
        openCheckoutModal();
        return;
      }
      if (target.id === 'closeDetailBtn') {
        state.detailProductId = null;
        renderDetailModal();
        return;
      }
      if (target.id === 'closeCompareBtn') {
        state.isCompareOpen = false;
        renderCompareModal();
        updateCartIndicators();
        return;
      }
      if (target.id === 'closeAuthBtn') {
        closeAuthModal();
        return;
      }
      if (target.id === 'closeCheckoutBtn' || target.id === 'closeCheckoutDoneBtn') {
        closeCheckoutModal();
        return;
      }
      if (target.id === 'closeEditModalBtn' || target.id === 'cancelEditModalBtn') {
        closeEditProductModal();
        return;
      }

      if (target.dataset.nav === 'home') {
        navigate('home');
        return;
      }

      if (target.dataset.route) {
        if (target.dataset.route === 'catalog') {
          state.selectedUniverse = null;
          state.favoritesOnly = false;
        }
        navigate(target.dataset.route);
        return;
      }

      const action = target.dataset.action;
      if (!action) return;

      if (action === 'go-catalog-fragrances') {
        state.selectedUniverse = 'FRAGRANCE';
        state.favoritesOnly = false;
        navigate('catalog');
      } else if (action === 'go-catalog-all') {
        state.selectedUniverse = null;
        state.favoritesOnly = false;
        navigate('catalog');
      } else if (action === 'go-universe') {
        state.selectedUniverse = target.dataset.universe;
        state.favoritesOnly = false;
        navigate('catalog');
      } else if (action === 'toggle-fav') {
        e.stopPropagation();
        toggleWishlist(target.dataset.id);
      } else if (action === 'toggle-compare') {
        e.stopPropagation();
        toggleCompare(target.dataset.id);
      } else if (action === 'open-compare') {
        if (getCompareProducts().length >= 2) {
          state.isCompareOpen = true;
          renderCompareModal();
          updateCartIndicators();
        } else {
          showToast('Selecciona 2 productos para comparar');
        }
      } else if (action === 'swap-compare') {
        if (state.compareIds.length === 2) {
          state.compareIds = [...state.compareIds].reverse();
          renderCompareModal();
          updateCartIndicators();
        }
      } else if (action === 'clear-compare') {
        state.compareIds = [];
        state.isCompareOpen = false;
        showToast('Comparativa limpia');
        render();
      } else if (action === 'compare-add') {
        const p = state.products.find((item) => item.id === target.dataset.id);
        if (p) {
          const v = getDefaultVariant(p);
          addToCart(p, v.label, v.priceCop, 1);
        }
      } else if (action === 'compare-detail') {
        state.isCompareOpen = false;
        state.detailProductId = target.dataset.id;
        state.detailQty = 1;
        renderCompareModal();
        renderDetailModal();
        updateCartIndicators();
      } else if (action === 'select-size') {
        state.selectedSizeByProduct[target.dataset.id] = Number(target.dataset.idx);
        render();
      } else if (action === 'add-cart') {
        const p = state.products.find((item) => item.id === target.dataset.id);
        if (p) {
          const v = getDefaultVariant(p);
          addToCart(p, v.label, v.priceCop, 1);
        }
      } else if (action === 'open-detail') {
        state.detailProductId = target.dataset.id;
        state.detailQty = 1;
        renderDetailModal();
      } else if (action === 'detail-qty') {
        state.detailQty = Math.max(1, state.detailQty + Number(target.dataset.delta));
        renderDetailModal();
      } else if (action === 'detail-add' || action === 'detail-buy') {
        const p = state.products.find((item) => item.id === state.detailProductId);
        if (p) {
          const v = getDefaultVariant(p);
          addToCart(p, v.label, v.priceCop, state.detailQty);
          state.detailProductId = null;
          renderDetailModal();
          if (action === 'detail-buy') openCheckoutModal();
        }
      } else if (action === 'filter-universe') {
        state.selectedUniverse = target.dataset.universe || null;
        state.favoritesOnly = false;
        render();
      } else if (action === 'filter-wishlist') {
        state.selectedUniverse = null;
        state.favoritesOnly = !state.favoritesOnly;
        render();
      } else if (action === 'filter-available') {
        state.availableOnly = !state.availableOnly;
        render();
      } else if (action === 'filter-gender') {
        state.selectedGender = target.dataset.gender;
        render();
      } else if (action === 'filter-sort') {
        state.sortOption = target.dataset.sort;
        render();
      } else if (action === 'clear-filters') {
        state.searchQuery = '';
        state.selectedUniverse = null;
        state.favoritesOnly = false;
        state.availableOnly = false;
        state.selectedGender = 'ALL';
        render();
      } else if (action === 'select-goal') {
        state.selectedTrainingGoal = target.dataset.goal;
        render();
      } else if (action === 'add-recommended-stack') {
        const goal = TRAINING_GOALS[state.selectedTrainingGoal];
        const plan = state.products.find((p) => p.id === goal.recommendedPlanId);
        const sup = state.products.find((p) => p.id === goal.recommendedSupplementId);
        const frag = state.products.find((p) => p.id === goal.recommendedFragranceId);
        if (plan) addToCart(plan, 'Programa', plan.basePriceCop, 1);
        if (sup) addToCart(sup, getDefaultVariant(sup).label, sup.basePriceCop, 1);
        if (frag) {
          const opt = (frag.sizes && (frag.sizes[1] || frag.sizes[0])) || null;
          addToCart(frag, opt ? opt.label : 'Estándar', opt ? opt.priceCop : frag.basePriceCop, 1);
        }
        showToast('✓ Stack de transformación añadido al carrito');
      } else if (action === 'cart-qty') {
        const item = state.cart.find((c) => c.uid === target.dataset.uid);
        if (item) {
          item.quantity += Number(target.dataset.delta);
          if (item.quantity <= 0) {
            state.cart = state.cart.filter((c) => c.uid !== item.uid);
          }
          saveJson(STORAGE_KEYS.CART, state.cart);
          renderCartDrawer();
          updateCartIndicators();
        }
      } else if (action === 'open-auth') {
        openAuthModal();
      } else if (action === 'sign-out') {
        state.user = null;
        localStorage.removeItem(STORAGE_KEYS.USER);
        showToast('Sesión cerrada');
        render();
      } else if (action === 'profile-payment') {
        state.accountDetails.preferredPaymentMethod = target.dataset.method;
        render();
      } else if (action === 'select-pay-method') {
        captureCheckoutFormDraft();
        state.checkoutGateway.method = target.dataset.method || 'Tarjeta crédito/débito';
        state.checkoutGateway.error = '';
        openCheckoutModal();
      } else if (action === 'fill-test-card') {
        captureCheckoutFormDraft();
        state.checkoutGateway.cardHolder =
          state.checkoutDraft.name || state.accountDetails.fullName || state.user?.name || 'Cliente WIDAX VIP';
        state.checkoutGateway.cardNumber = '4242 4242 4242 4242';
        state.checkoutGateway.cardExpiry = '12/28';
        state.checkoutGateway.cardCvc = '424';
        state.checkoutGateway.error = '';
        openCheckoutModal();
      } else if (action === 'reorder') {
        const order = state.orders.find((o) => String(o.id) === String(target.dataset.orderId));
        if (order && Array.isArray(order.rawItems)) {
          order.rawItems.forEach((ri) => {
            const p = state.products.find((prod) => prod.id === ri.productId);
            if (p && p.isAvailable) addToCart(p, ri.variantLabel, ri.unitPriceCop, ri.quantity);
          });
          renderCartDrawer(true);
        }
      } else if (action === 'admin-tab') {
        const tabOrder = ['CATALOG', 'STORE', 'FINANCE'];
        const nextTab = target.dataset.tab;
        const prevIdx = tabOrder.indexOf(state.adminTab);
        const nextIdx = tabOrder.indexOf(nextTab);
        state.adminTransitionDir = nextIdx >= prevIdx ? 'next' : 'prev';
        state.adminTab = nextTab;
        state.adminSidebarOpen = false;
        persistAdminNavState();
        render();
      } else if (action === 'toggle-admin-sidebar') {
        state.adminSidebarOpen = !state.adminSidebarOpen;
        render();
      } else if (action === 'close-admin-sidebar') {
        state.adminSidebarOpen = false;
        render();
      } else if (action === 'select-admin-eco-catalog') {
        switchAdminCompany(target.dataset.eco || 'ALL', 'CATALOG');
      } else if (action === 'select-admin-eco') {
        switchAdminCompany(target.dataset.eco || 'ALL');
      } else if (action === 'eco-open-public') {
        const eco = getEcosystemMeta();
        if (eco.id === 'WIDAX_PERFORMANCE') {
          navigate('training');
        } else {
          state.selectedUniverse = eco.targetUniverse || null;
          state.favoritesOnly = false;
          navigate('catalog');
        }
      } else if (action === 'eco-preset-color') {
        const eco = getEcosystemMeta();
        if (eco.id !== 'ALL') {
          state.ecosystemProfiles[eco.id] = {
            ...getEcosystemProfile(eco.id),
            accentHex: target.dataset.hex,
          };
          saveJson(STORAGE_KEYS.ECOSYSTEM_PROFILES, state.ecosystemProfiles);
          render();
        }
      } else if (action === 'eco-apply-theme') {
        const profile = getEcosystemProfile();
        state.config.accentHex = profile.accentHex;
        state.config.slogan = profile.slogan;
        saveJson(STORAGE_KEYS.CONFIG, state.config);
        showToast(`✓ Acento y estilo de ${profile.publicName} aplicados`);
        render();
      } else if (action === 'admin-lock') {
        state.isAdminUnlocked = false;
        state.adminSidebarOpen = false;
        showToast('Panel bloqueado');
        render();
      } else if (action === 'open-fcm-center') {
        state.adminTab = 'STORE';
        state.adminFcm.alerts = (state.adminFcm.alerts || []).map((a) => ({ ...a, isRead: true }));
        saveAdminFcmState();
        persistAdminNavState();
        render();
        document.getElementById('adminFcmCenterCard')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
      } else if (action === 'fcm-request-permission') {
        requestWebPushPermission();
      } else if (action === 'fcm-copy-token') {
        if (state.adminFcm.token && navigator.clipboard?.writeText) {
          navigator.clipboard.writeText(state.adminFcm.token);
          showToast('✓ Token FCM Web copiado');
        }
      } else if (action === 'fcm-refresh-token') {
        initWebFcm(true).then(() => {
          showToast(state.adminFcm.token ? '✓ Token FCM Web actualizado' : 'Completa Web API Key, App ID y VAPID Key de Firebase Console');
          render();
        });
      } else if (action === 'fcm-test-sale') {
        const prof = getEcosystemProfile();
        const sampleProd = getEcosystemScopedProducts()[0] || state.products[0];
        dispatchAdminAlert('SALE', {
          title: `Prueba FCM Venta · ${sampleProd?.sku || 'ESZ-FRG-001'}`,
          body: `Pedido simulado en ${prof.publicName} (${formatCop(sampleProd?.basePriceCop || 120000)})`,
          companyLabel: prof.publicName,
          sku: sampleProd?.sku || '',
          source: 'FCM · TEST',
        });
        showToast('✓ Notificación push de venta enviada');
        render();
      } else if (action === 'fcm-test-inventory') {
        const prof = getEcosystemProfile();
        const sampleProd = getEcosystemScopedProducts()[0] || state.products[0];
        dispatchAdminAlert('INVENTORY', {
          title: `Prueba FCM Inventario · ${sampleProd?.sku || 'DRK-SUP-001'}`,
          body: `${sampleProd?.name || 'Producto'} actualizado en catálogo.`,
          companyLabel: prof.publicName,
          sku: sampleProd?.sku || '',
          source: 'FCM · TEST',
        });
        showToast('✓ Notificación push de inventario enviada');
        render();
      } else if (action === 'fcm-mark-read') {
        state.adminFcm.alerts = (state.adminFcm.alerts || []).map((a) => ({ ...a, isRead: true }));
        saveAdminFcmState();
        render();
      } else if (action === 'fcm-clear-alerts') {
        state.adminFcm.alerts = [];
        saveAdminFcmState();
        showToast('Alertas limpiadas');
        render();
      } else if (action === 'preset-color') {
        state.config.accentHex = target.dataset.hex;
        saveJson(STORAGE_KEYS.CONFIG, state.config);
        render();
      } else if (action === 'toggle-avail') {
        const p = state.products.find((item) => item.id === target.dataset.id);
        if (p) {
          p.isAvailable = !p.isAvailable;
          saveJson(STORAGE_KEYS.PRODUCTS, state.products);
          dispatchAdminAlert('INVENTORY', {
            title: `${p.isAvailable ? 'Stock disponible' : 'Producto agotado'} · ${p.sku || p.id.toUpperCase()}`,
            body: `${p.name} marcado como ${p.isAvailable ? 'Disponible' : 'Agotado'}.`,
            companyLabel: getProductCompany(p),
            sku: p.sku || '',
          });
          render();
        }
      } else if (action === 'delete-product') {
        const id = target.dataset.id;
        const removed = state.products.find((p) => p.id === id);
        state.products = state.products.filter((p) => p.id !== id);
        state.wishlist = state.wishlist.filter((w) => w.productId !== id);
        state.cart = state.cart.filter((c) => c.productId !== id);
        state.compareIds = state.compareIds.filter((cid) => cid !== id);
        if (state.detailProductId === id) state.detailProductId = null;
        if (state.editingProductId === id) closeEditProductModal();
        saveJson(STORAGE_KEYS.PRODUCTS, state.products);
        saveJson(STORAGE_KEYS.WISHLIST, state.wishlist);
        saveJson(STORAGE_KEYS.CART, state.cart);
        dispatchAdminAlert('INVENTORY', {
          title: `Producto eliminado · ${removed?.sku || id.toUpperCase()}`,
          body: `${removed?.name || id} retirado del catálogo activo.`,
          companyLabel: removed ? getProductCompany(removed) : 'WIDAX GROUP',
          sku: removed?.sku || '',
        });
        showToast('Producto eliminado del catálogo');
        render();
      } else if (action === 'edit-product') {
        openEditProductModal(target.dataset.id);
      } else if (action === 'clear-new-draft-photo') {
        state.newProductDraftImage = '';
        render();
      } else if (action === 'clear-edit-photo') {
        state.editProductDraftImage = '';
        renderEditProductModal();
      } else if (action === 'clear-size-photo') {
        const pid = target.dataset.id;
        const idx = Number(target.dataset.idx);
        const prod = state.products.find((p) => p.id === pid);
        if (prod && prod.sizes && prod.sizes[idx]) {
          prod.sizes[idx].imageUri = '';
          saveJson(STORAGE_KEYS.PRODUCTS, state.products);
          showToast(`Imagen quitada de ${prod.sizes[idx].label}`);
          render();
        }
      } else if (action === 'sku-chart-range') {
        state.adminSkuRange = normalizeSkuRangeMonths(target.dataset.range);
        updateSalesBySkuInPlace();
      } else if (action === 'sku-chart-metric') {
        state.adminSkuMetric = target.dataset.metric === 'UNITS' ? 'UNITS' : 'REVENUE';
        updateSalesBySkuInPlace();
      } else if (action === 'sku-chart-focus') {
        const clickedSku = target.dataset.sku || null;
        state.adminSkuFocus = state.adminSkuFocus === clickedSku ? null : clickedSku;
        updateSalesBySkuInPlace();
      } else if (action === 'delete-expense') {
        const id = Number(target.dataset.id);
        state.expenses = state.expenses.filter((ex) => ex.id !== id);
        saveJson(STORAGE_KEYS.EXPENSES, state.expenses);
        render();
      }
    });

    document.addEventListener('input', (e) => {
      if (e.target.id === 'catalogSearchInput') {
        state.searchQuery = e.target.value;
        render();
        const nextInput = document.getElementById('catalogSearchInput');
        if (nextInput) {
          nextInput.focus();
          nextInput.setSelectionRange(nextInput.value.length, nextInput.value.length);
        }
      } else if (e.target.id === 'cardHolderInput') {
        state.checkoutGateway.cardHolder = e.target.value;
        state.checkoutGateway.error = '';
        document.querySelector('#checkoutForm .pay-error-banner')?.remove();
      } else if (e.target.id === 'cardNumInput') {
        const formatted = formatCardNumberInput(e.target.value);
        e.target.value = formatted;
        state.checkoutGateway.cardNumber = formatted;
        state.checkoutGateway.error = '';
        document.querySelector('#checkoutForm .pay-error-banner')?.remove();
        const brand = detectCardBrand(formatted);
        document.querySelectorAll('.card-brand-chip').forEach((chip) => {
          chip.classList.toggle('detected', chip.dataset.brand === brand);
        });
      } else if (e.target.id === 'cardExpInput') {
        const formatted = formatExpiryInput(e.target.value);
        e.target.value = formatted;
        state.checkoutGateway.cardExpiry = formatted;
        state.checkoutGateway.error = '';
        document.querySelector('#checkoutForm .pay-error-banner')?.remove();
      } else if (e.target.id === 'cardCvcInput') {
        const clean = e.target.value.replace(/\D/g, '').slice(0, 4);
        e.target.value = clean;
        state.checkoutGateway.cardCvc = clean;
        state.checkoutGateway.error = '';
        document.querySelector('#checkoutForm .pay-error-banner')?.remove();
      } else if (e.target.id === 'transferRefInput') {
        state.checkoutGateway.transferRef = e.target.value;
        state.checkoutGateway.error = '';
        document.querySelector('#checkoutForm .pay-error-banner')?.remove();
      } else if (e.target.id === 'adminSearchInput') {
        state.adminSearchQuery = e.target.value;
        render();
        const nextInput = document.getElementById('adminSearchInput');
        if (nextInput) {
          nextInput.focus();
          nextInput.setSelectionRange(nextInput.value.length, nextInput.value.length);
        }
      }
    });

    document.addEventListener('change', (e) => {
      if (e.target.id === 'newProdFile' && e.target.files?.[0]) {
        const file = e.target.files[0];
        e.target.value = '';
        readImageFileAsDataUrl(file, (dataUrl) => {
          state.newProductDraftImage = dataUrl;
          showToast('✓ Foto cargada para el nuevo producto');
          render();
        });
      } else if (e.target.id === 'editProdFile' && e.target.files?.[0]) {
        const file = e.target.files[0];
        e.target.value = '';
        readImageFileAsDataUrl(file, (dataUrl) => {
          state.editProductDraftImage = dataUrl;
          showToast('✓ Foto cargada en el editor');
          renderEditProductModal();
        });
      } else if (e.target.dataset.uploadId && e.target.files?.[0]) {
        const pid = e.target.dataset.uploadId;
        const file = e.target.files[0];
        e.target.value = '';
        readImageFileAsDataUrl(file, (dataUrl) => {
          const p = state.products.find((item) => item.id === pid);
          if (p) {
            p.imageUri = dataUrl;
            const ok = saveJson(STORAGE_KEYS.PRODUCTS, state.products);
            showToast(ok ? '✓ Foto actualizada en catálogo' : 'Espacio lleno; prueba una imagen más ligera');
            render();
          }
        });
      } else if (e.target.id === 'fcmSwitchSales') {
        state.adminFcm.salesEnabled = Boolean(e.target.checked);
        saveAdminFcmState();
        showToast(`✓ Alertas FCM de ventas ${state.adminFcm.salesEnabled ? 'activadas' : 'pausadas'}`);
        render();
      } else if (e.target.id === 'fcmSwitchInventory') {
        state.adminFcm.inventoryEnabled = Boolean(e.target.checked);
        saveAdminFcmState();
        showToast(`✓ Alertas FCM de inventario ${state.adminFcm.inventoryEnabled ? 'activadas' : 'pausadas'}`);
        render();
      } else if (e.target.dataset.uploadSizeProduct && e.target.files?.[0]) {
        const pid = e.target.dataset.uploadSizeProduct;
        const idx = Number(e.target.dataset.uploadSizeIdx);
        const file = e.target.files[0];
        e.target.value = '';
        readImageFileAsDataUrl(file, (dataUrl) => {
          const p = state.products.find((item) => item.id === pid);
          if (p && p.sizes && p.sizes[idx]) {
            p.sizes[idx].imageUri = dataUrl;
            const ok = saveJson(STORAGE_KEYS.PRODUCTS, state.products);
            showToast(ok ? `✓ Foto montada en ${p.name} (${p.sizes[idx].label})` : 'Espacio lleno; prueba una imagen más ligera');
            render();
          }
        });
      }
    });

    document.addEventListener('submit', (e) => {
      e.preventDefault();
      if (e.target.id === 'promoForm') {
        const code = document.getElementById('promoInput').value.trim().toUpperCase();
        if (code === 'ESENZA20') {
          state.promoCode = code;
          state.promoDiscountPercent = Number(state.config.discountPercent || 20);
          state.promoFeedback = `✓ Código aplicado: ${state.promoDiscountPercent}% de descuento`;
        } else {
          state.promoDiscountPercent = 0;
          state.promoFeedback = 'Código inválido. Prueba ESENZA20';
        }
        renderCartDrawer();
        updateCartIndicators();
      } else if (e.target.id === 'authSignInForm') {
        const name = document.getElementById('authNameInput').value.trim();
        const email = document.getElementById('authEmailInput').value.trim();
        if (!name || !email) return;
        state.user = { name, email };
        if (!state.accountDetails.fullName) state.accountDetails.fullName = name;
        saveJson(STORAGE_KEYS.USER, state.user);
        saveJson(STORAGE_KEYS.ACCOUNT, state.accountDetails);
        closeAuthModal();
        showToast(`✓ Bienvenido, ${name}`);
        render();
        if (state.pendingCheckoutAfterAuth) {
          state.pendingCheckoutAfterAuth = false;
          openCheckoutModal();
        }
      } else if (e.target.id === 'checkoutForm') {
        if (state.checkoutGateway.processing) return;
        captureCheckoutFormDraft();
        const name = document.getElementById('chkName').value.trim();
        const phone = document.getElementById('chkPhone').value.trim();
        const city = document.getElementById('chkCity').value.trim() || 'Medellín';
        const address = document.getElementById('chkAddress').value.trim();
        const payment = state.checkoutGateway.method;
        const validationError = validateCheckoutGateway();
        if (validationError) {
          state.checkoutGateway.error = validationError;
          openCheckoutModal();
          return;
        }

        const finalizeOrder = () => {
          const stats = cartStats();
          const digits = String(state.checkoutGateway.cardNumber || '').replace(/\D/g, '');
          const isCard = payment === 'Tarjeta crédito/débito';
          const isTransfer = payment === 'Nequi / Bancolombia';
          const randHex = Math.random().toString(36).slice(2, 10).toUpperCase();
          const txId = isCard ? `pi_stripe_${randHex}` : isTransfer ? `nq_pse_${randHex}` : '';
          const payStatus = isCard
            ? `Aprobado (${detectCardBrand(digits)} Sandbox)`
            : isTransfer
              ? 'Verificación Nequi / PSE'
              : 'Pendiente contra entrega';
          const order = {
            id: Math.floor(1000 + Math.random() * 9000),
            customerName: name,
            customerPhone: phone,
            city,
            address,
            paymentMethod: payment,
            paymentStatus: payStatus,
            paymentTxId: txId,
            cardLast4: isCard && digits.length >= 4 ? digits.slice(-4) : '',
            itemsSummary: state.cart.map((c) => `${c.productName} (${c.variantLabel} ×${c.quantity})`).join(' · '),
            rawItems: state.cart.map((c) => ({ ...c })),
            totalCop: stats.total,
            createdAtMillis: Date.now(),
            status: 'Confirmado',
          };
          state.orders.unshift(order);
          state.accountDetails = {
            fullName: name,
            phone,
            city,
            address,
            preferredPaymentMethod: payment,
          };
          state.cart = [];
          state.promoDiscountPercent = 0;
          state.promoCode = '';
          state.lastPlacedOrder = order;
          state.checkoutDraft = { name: '', phone: '', city: '', address: '' };
          state.checkoutGateway.processing = false;
          state.checkoutGateway.error = '';
          state.checkoutGateway.cardCvc = '';
          saveJson(STORAGE_KEYS.ORDERS, state.orders);
          saveJson(STORAGE_KEYS.ACCOUNT, state.accountDetails);
          saveJson(STORAGE_KEYS.CART, state.cart);
          const firstRaw = order.rawItems?.[0];
          const matchedProd = firstRaw ? state.products.find((p) => p.id === firstRaw.productId) : null;
          dispatchAdminAlert('SALE', {
            title: `Nueva venta #${order.id} · ${formatCop(order.totalCop)}`,
            body: `${name} (${city}) · ${order.itemsSummary}`,
            companyLabel: matchedProd ? getProductCompany(matchedProd) : 'WIDAX GROUP',
            sku: matchedProd?.sku || '',
          });
          showToast(isCard ? '✓ Pago aprobado en pasarela Stripe' : `✓ Pedido #${order.id} confirmado`);
          openCheckoutModal();
          render();
        };

        if (payment === 'Pago contra entrega') {
          finalizeOrder();
        } else {
          state.checkoutGateway.error = '';
          state.checkoutGateway.processing = true;
          openCheckoutModal();
          setTimeout(() => {
            if (!state.checkoutGateway.processing) return;
            finalizeOrder();
          }, 900);
        }
      } else if (e.target.id === 'profileForm') {
        const fullName = document.getElementById('profName').value.trim();
        if (!fullName) return;
        state.accountDetails = {
          ...state.accountDetails,
          fullName,
          phone: document.getElementById('profPhone').value.trim(),
          city: document.getElementById('profCity').value.trim() || 'Medellín',
          address: document.getElementById('profAddress').value.trim(),
        };
        if (state.user) {
          state.user.name = fullName;
          saveJson(STORAGE_KEYS.USER, state.user);
        }
        saveJson(STORAGE_KEYS.ACCOUNT, state.accountDetails);
        showToast('✓ Datos de cuenta actualizados');
        render();
      } else if (e.target.id === 'adminPinForm') {
        const pin = document.getElementById('adminPinInput').value.trim();
        if (pin === (state.config.adminPin || '2398')) {
          state.isAdminUnlocked = true;
          showToast('✓ Panel desbloqueado');
          render();
        } else {
          showToast('Contraseña incorrecta. Verifica tu clave de acceso.');
        }
      } else if (e.target.id === 'adminCompanyForm') {
        const eco = getEcosystemMeta();
        if (eco.id === 'ALL') return;
        const current = getEcosystemProfile(eco.id);
        state.ecosystemProfiles[eco.id] = {
          ...current,
          publicName: document.getElementById('compPublicName').value.trim() || eco.displayName,
          division: document.getElementById('compDivision').value.trim() || eco.division,
          spotlightLabel: document.getElementById('compSpotlight').value.trim() || eco.spotlightLabel,
          slogan: document.getElementById('compSlogan').value.trim() || eco.tagline,
          contactPhone: document.getElementById('compPhone').value.trim() || '+57 321 655 5106',
          contactEmail: document.getElementById('compEmail').value.trim() || eco.contactEmail,
          accentHex: document.getElementById('compAccent').value || current.accentHex,
        };
        saveJson(STORAGE_KEYS.ECOSYSTEM_PROFILES, state.ecosystemProfiles);
        showToast(`✓ Perfil de ${state.ecosystemProfiles[eco.id].publicName} guardado`);
        render();
      } else if (e.target.id === 'adminStoreForm') {
        const nextPin = document.getElementById('cfgNewPin')?.value.trim() || '';
        const communityUrl = document.getElementById('cfgCommunityUrl')?.value.trim() || COMMUNITY_WHATSAPP_URL;
        state.config = {
          ...state.config,
          brandName: document.getElementById('cfgBrand').value.trim() || 'ESENZA',
          slogan: document.getElementById('cfgSlogan').value.trim(),
          heroText: document.getElementById('cfgHero').value.trim(),
          phone: document.getElementById('cfgPhone').value.trim(),
          communityWhatsappUrl: communityUrl,
          freeShippingThresholdCop: Number(document.getElementById('cfgShip').value || 150000),
          discountPercent: Number(document.getElementById('cfgDisc').value || 20),
          accentHex: document.getElementById('cfgAccent').value,
          showOffer: document.getElementById('cfgShowOffer').checked,
          adminPin: nextPin.length >= 4 ? nextPin : (state.config.adminPin || '2398'),
        };
        saveJson(STORAGE_KEYS.CONFIG, state.config);
        showToast('✓ Tienda actualizada');
        render();
      } else if (e.target.id === 'adminAddProductForm') {
        const name = document.getElementById('newProdName').value.trim();
        const rawSku = document.getElementById('newProdSku')?.value.trim().toUpperCase() || '';
        const universe = document.getElementById('newProdUniverse').value;
        const companyName = document.getElementById('newProdCompany')?.value.trim() || '';
        const cat = document.getElementById('newProdCat').value.trim() || 'EDICIÓN BOUTIQUE';
        const price = Number(document.getElementById('newProdPrice').value || 0);
        const inspiredBy = document.getElementById('newProdInspired')?.value.trim() || '';
        const measuresInput = document.getElementById('newProdMeasures')?.value.trim() || '';
        const desc = document.getElementById('newProdDesc').value.trim() || 'Edición exclusiva WIDAX GROUP.';
        if (!name || price <= 0) return;
        const newId = `custom_${Date.now()}`;
        const defaultMeasures =
          universe === 'FRAGRANCE'
            ? 'Extrait 25% · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)'
            : universe === 'SUPPLEMENT'
              ? 'Contenido neto especificado por presentación · Dosificación exacta en etiqueta'
              : 'Programa digital personalizado · Seguimiento semanal con métricas';
        const defaultSizes =
          universe === 'FRAGRANCE'
            ? [
                { value: 10, label: '10 ml', priceCop: price, imageUri: '' },
                { value: 30, label: '30 ml', priceCop: Math.round(price * 2.1), imageUri: '' },
                { value: 50, label: '50 ml', priceCop: Math.round(price * 3.1), imageUri: '' },
                { value: 100, label: '100 ml', priceCop: Math.round(price * 5.0), imageUri: '' },
              ]
            : [];
        state.products.unshift({
          id: newId,
          sku: rawSku || defaultSkuFor(newId, universe),
          name,
          universe,
          companyName,
          categoryLabel: cat.toUpperCase(),
          gender: 'UNISEX',
          inspiredBy,
          exactMeasures: measuresInput || defaultMeasures,
          description: desc,
          highlights: ['Edición Boutique', 'Stock disponible'],
          olfactoryTop: '', olfactoryHeart: '', olfactoryBase: '',
          intensityLevel: 5,
          longevityText: universe === 'FRAGRANCE' ? '10 - 12 horas' : '',
          rating: 5.0,
          reviewCount: 1,
          badgeTag: 'Nuevo',
          isDiscounted: false,
          sizes: defaultSizes,
          basePriceCop: price,
          accentTintHex: state.config.accentHex,
          imageUri: state.newProductDraftImage || '',
          isAvailable: true,
        });
        state.newProductDraftImage = '';
        const ok = saveJson(STORAGE_KEYS.PRODUCTS, state.products);
        const createdProd = state.products[0];
        dispatchAdminAlert('INVENTORY', {
          title: `Nuevo producto · ${createdProd?.sku || newId.toUpperCase()}`,
          body: `${name} (${formatCop(price)}) publicado en catálogo.`,
          companyLabel: createdProd ? getProductCompany(createdProd) : 'WIDAX GROUP',
          sku: createdProd?.sku || '',
        });
        showToast(ok ? '✓ Producto añadido al catálogo' : 'Añadido (foto muy pesada para guardar en disco)');
        render();
      } else if (e.target.id === 'adminEditProductForm') {
        const prod = state.products.find((p) => p.id === state.editingProductId);
        if (!prod) return;
        const nextName = document.getElementById('editProdName').value.trim();
        if (!nextName) return;
        const nextPrice = Number(document.getElementById('editProdPrice').value || prod.basePriceCop);
        const updatedSizes = state.editProductSizesDraft.map((opt, idx) => {
          const lblInput = document.querySelector(`[data-edit-size-label="${idx}"]`);
          const priceInput = document.querySelector(`[data-edit-size-price="${idx}"]`);
          const nextLbl = lblInput ? lblInput.value.trim() : opt.label;
          const parsedPrice = priceInput ? Number(priceInput.value) : opt.priceCop;
          return {
            ...opt,
            label: nextLbl || opt.label,
            priceCop: parsedPrice > 0 ? parsedPrice : opt.priceCop,
          };
        });
        const minSizePrice = updatedSizes.length ? Math.min(...updatedSizes.map((s) => s.priceCop)) : nextPrice;
        const nextUniverse = document.getElementById('editProdUniverse').value;
        const rawEditSku = document.getElementById('editProdSku')?.value.trim().toUpperCase() || '';
        prod.name = nextName;
        prod.sku = rawEditSku || defaultSkuFor(prod.id, nextUniverse);
        prod.universe = nextUniverse;
        prod.companyName = document.getElementById('editProdCompany').value.trim();
        prod.categoryLabel = (document.getElementById('editProdCat').value.trim() || prod.categoryLabel).toUpperCase();
        prod.inspiredBy = document.getElementById('editProdInspired').value.trim();
        prod.badgeTag = document.getElementById('editProdBadge').value.trim();
        prod.exactMeasures = document.getElementById('editProdMeasures').value.trim();
        prod.description = document.getElementById('editProdDesc').value.trim();
        prod.highlights = document
          .getElementById('editProdHighlights')
          .value.split(',')
          .map((h) => h.trim())
          .filter(Boolean);
        prod.imageUri = state.editProductDraftImage;
        prod.sizes = updatedSizes;
        prod.basePriceCop = updatedSizes.length ? minSizePrice : nextPrice;
        const ok = saveJson(STORAGE_KEYS.PRODUCTS, state.products);
        dispatchAdminAlert('INVENTORY', {
          title: `Inventario actualizado · ${prod.sku}`,
          body: `${prod.name} · Precio ${formatCop(prod.basePriceCop)}`,
          companyLabel: getProductCompany(prod),
          sku: prod.sku,
        });
        closeEditProductModal();
        showToast(ok ? `✓ ${prod.name} actualizado` : 'Cambios guardados en sesión (espacio lleno)');
        render();
      } else if (e.target.id === 'adminFcmConfigForm') {
        state.adminFcm.apiKey = document.getElementById('fcmWebApiKey')?.value.trim() || '';
        state.adminFcm.appId = document.getElementById('fcmWebAppId')?.value.trim() || '';
        state.adminFcm.vapidKey = document.getElementById('fcmWebVapidKey')?.value.trim() || '';
        saveAdminFcmState();
        initWebFcm(true).then(() => {
          showToast('✓ Credenciales Firebase Web Push guardadas');
          render();
        });
      } else if (e.target.id === 'adminExpenseForm') {
        const concept = document.getElementById('expConcept').value.trim();
        const category = document.getElementById('expCat').value;
        const amount = Number(document.getElementById('expAmount').value || 0);
        if (!concept || amount <= 0) return;
        const eco = getEcosystemMeta();
        const scopedCategory =
          eco.id === 'ALL' || category.toLowerCase().includes(eco.shortLabel.toLowerCase())
            ? category
            : `${category} · ${eco.shortLabel}`;
        state.expenses.unshift({
          id: Date.now(),
          concept,
          category: scopedCategory,
          amountCop: amount,
          createdAtMillis: Date.now(),
        });
        saveJson(STORAGE_KEYS.EXPENSES, state.expenses);
        showToast(`✓ Egreso registrado (${eco.shortLabel})`);
        render();
      }
    });

    ['detailBackdrop', 'compareBackdrop', 'editBackdrop', 'cartBackdrop', 'authBackdrop', 'checkoutBackdrop'].forEach((id) => {
      document.getElementById(id)?.addEventListener('click', () => {
        state.detailProductId = null;
        state.isCompareOpen = false;
        closeEditProductModal();
        renderDetailModal();
        renderCompareModal();
        renderCartDrawer(false);
        closeAuthModal();
        closeCheckoutModal();
        updateCartIndicators();
      });
    });

    document.addEventListener('keydown', (e) => {
      if (e.key === 'Escape' && (state.isCompareOpen || state.detailProductId || state.editingProductId)) {
        state.detailProductId = null;
        state.isCompareOpen = false;
        closeEditProductModal();
        renderDetailModal();
        renderCompareModal();
        updateCartIndicators();
      }
    });
  }

  setInterval(() => {
    const grid = document.getElementById('countdownGrid');
    if (!grid) return;
    const rem = Math.max(0, Number(state.config.offerEndEpochMillis || Date.now()) - Date.now());
    const pad = (n) => String(n).padStart(2, '0');
    const values = {
      d: pad(Math.floor(rem / 86400000)),
      h: pad(Math.floor((rem % 86400000) / 3600000)),
      m: pad(Math.floor((rem % 3600000) / 60000)),
      s: pad(Math.floor((rem % 60000) / 1000)),
    };
    Object.entries(values).forEach(([k, v]) => {
      const el = grid.querySelector(`[data-cd="${k}"]`);
      if (el) el.textContent = v;
    });
  }, 1000);

  let resizeChartTimer = null;
  window.addEventListener('resize', () => {
    clearTimeout(resizeChartTimer);
    resizeChartTimer = setTimeout(() => {
      renderAdminSkuD3Chart();
    }, 180);
  });

  if (fcmAlertChannel) {
    fcmAlertChannel.onmessage = (evt) => {
      if (evt?.data?.type === 'NEW_ALERT') {
        const saved = loadJson(STORAGE_KEYS.ADMIN_FCM_STATE, {});
        if (Array.isArray(saved.alerts)) {
          state.adminFcm.alerts = saved.alerts;
          if (state.route === 'admin' && state.isAdminUnlocked) render();
        }
      }
    };
  }

  navigator.serviceWorker?.addEventListener('message', (event) => {
    if (event?.data?.type === 'WIDAX_OPEN_ADMIN_ALERTS') {
      state.route = 'admin';
      state.adminTab = 'STORE';
      render();
    }
  });

  function initLaunchSplash() {
    const overlay = document.getElementById('launchSplashOverlay');
    if (!overlay) return;
    document.body.classList.add('splash-active');
    let closed = false;
    let timerId = null;

    const dismiss = () => {
      if (closed) return;
      closed = true;
      if (timerId) {
        clearTimeout(timerId);
        timerId = null;
      }
      overlay.classList.add('is-exiting');
      setTimeout(() => {
        overlay.hidden = true;
        document.body.classList.remove('splash-active');
      }, 420);
    };

    overlay.addEventListener('click', dismiss);
    document.getElementById('launchSplashSkipBtn')?.addEventListener('click', (e) => {
      e.stopPropagation();
      dismiss();
    });
    document.addEventListener(
      'keydown',
      (e) => {
        if (!closed && e.key === 'Escape') {
          dismiss();
        }
      },
      { once: true },
    );

    const prefersReduced = window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches;
    timerId = setTimeout(dismiss, prefersReduced ? 600 : 2750);
  }

  initLaunchSplash();
  bindGlobalEvents();
  initWebFcm(false);
  render();
})();
