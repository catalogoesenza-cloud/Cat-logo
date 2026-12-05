package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.local.ExpenseEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.WishlistEntity
import com.example.data.model.CartItem
import com.example.data.model.ExpenseRecord
import com.example.data.model.GenderCategory
import com.example.data.model.OrderRecord
import com.example.data.model.Product
import com.example.data.model.ProductSizeOption
import com.example.data.model.ProductUniverse
import com.example.data.model.StoreConfig
import com.example.data.model.UserAccountDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class EsenzaRepository(
    private val database: EsenzaDatabase,
    private val dataStore: EsenzaDataStore,
) {
    private val productDao = database.productDao()
    private val cartDao = database.cartDao()
    private val expenseDao = database.expenseDao()
    private val orderDao = database.orderDao()
    private val wishlistDao = database.wishlistDao()

    val storeConfig: Flow<StoreConfig> = dataStore.storeConfig
    val userAccountDetails: Flow<UserAccountDetails> = dataStore.userAccountDetails
    val wishlistItems: Flow<List<WishlistEntity>> = wishlistDao.observeWishlist()

    val catalogProducts: Flow<List<Product>> = combine(
        productDao.observeAllProducts(),
        wishlistItems,
        dataStore.storeConfig,
    ) { entities, wishlist, config ->
        val favIds = wishlist.map { it.productId }.toSet()
        val discountLabel = "-${config.discountPercent}%"
        entities.map { entity ->
            val universe = runCatching { ProductUniverse.valueOf(entity.universeName) }
                .getOrDefault(ProductUniverse.FRAGRANCE)
            val gender = runCatching { GenderCategory.valueOf(entity.genderName) }
                .getOrDefault(GenderCategory.UNISEX)
            Product(
                id = entity.id,
                name = entity.name,
                universe = universe,
                categoryLabel = entity.categoryLabel,
                gender = gender,
                inspiredBy = entity.inspiredBy,
                description = entity.description,
                highlights = entity.highlights,
                olfactoryTop = entity.olfactoryTop,
                olfactoryHeart = entity.olfactoryHeart,
                olfactoryBase = entity.olfactoryBase,
                intensityLevel = entity.intensityLevel,
                longevityText = entity.longevityText,
                rating = entity.rating,
                reviewCount = entity.reviewCount,
                badgeTag = if (entity.isDiscounted) discountLabel else entity.badgeTag,
                isDiscounted = entity.isDiscounted,
                sizes = entity.sizes,
                basePriceCop = entity.basePriceCop,
                accentTintHex = entity.accentTintHex,
                imageUri = entity.imageUri,
                isFavorite = favIds.contains(entity.id),
                isAvailable = entity.isAvailable,
            )
        }
    }

    val cartItems: Flow<List<CartItem>> = cartDao.observeCart().map { list ->
        list.map { entity ->
            CartItem(
                id = entity.id,
                productId = entity.productId,
                productName = entity.productName,
                variantLabel = entity.variantLabel,
                unitPriceCop = entity.unitPriceCop,
                quantity = entity.quantity,
                universe = runCatching { ProductUniverse.valueOf(entity.universeName) }
                    .getOrDefault(ProductUniverse.FRAGRANCE),
            )
        }
    }

    val orders: Flow<List<OrderRecord>> = orderDao.observeOrders().map { list ->
        list.map { e ->
            OrderRecord(
                id = e.id,
                customerName = e.customerName,
                customerPhone = e.customerPhone,
                city = e.city,
                address = e.address,
                paymentMethod = e.paymentMethod,
                itemsSummary = e.itemsSummary,
                subtotalCop = e.subtotalCop,
                discountCop = e.discountCop,
                shippingCop = e.shippingCop,
                totalCop = e.totalCop,
                createdAtMillis = e.createdAtMillis,
                status = e.status,
            )
        }
    }

    val expenses: Flow<List<ExpenseRecord>> = expenseDao.observeExpenses().map { list ->
        list.map { e ->
            ExpenseRecord(
                id = e.id,
                concept = e.concept,
                category = e.category,
                amountCop = e.amountCop,
                createdAtMillis = e.createdAtMillis,
            )
        }
    }

    suspend fun initializeDefaults() {
        dataStore.ensureOfferEndInitialized()
        if (productDao.count() == 0) {
            productDao.insertAll(initialBoutiqueEntities())
        } else {
            // Upgrade core Drako supplements if still on legacy pre-photo seed
            val legacyCreatine = productDao.findById("sup_creatina")
            if (legacyCreatine != null && (legacyCreatine.sizes.isEmpty() || legacyCreatine.imageUri.isBlank())) {
                productDao.upsert(drakoCreatinaEntity())
            }
            val legacyProtein = productDao.findById("sup_whey_gold")
            if (legacyProtein != null && (legacyProtein.sizes.isEmpty() || legacyProtein.imageUri.isBlank())) {
                productDao.upsert(drakoMassEvolutionEntity())
            }
        }
        if (!dataStore.isFinanceSeeded() && expenseDao.count() == 0) {
            val now = System.currentTimeMillis()
            expenseDao.insertAll(
                listOf(
                    ExpenseEntity(
                        concept = "Compra de inventario",
                        category = "Inventario",
                        amountCop = 1_850_000L,
                        createdAtMillis = now - 3 * 86_400_000L,
                    ),
                    ExpenseEntity(
                        concept = "Publicidad Instagram",
                        category = "Publicidad",
                        amountCop = 420_000L,
                        createdAtMillis = now - 2 * 86_400_000L,
                    ),
                    ExpenseEntity(
                        concept = "Envíos y domicilios",
                        category = "Envíos",
                        amountCop = 310_000L,
                        createdAtMillis = now - 86_400_000L,
                    ),
                    ExpenseEntity(
                        concept = "Arriendo local",
                        category = "Arriendo",
                        amountCop = 900_000L,
                        createdAtMillis = now - 5 * 86_400_000L,
                    ),
                )
            )
        }
    }

    suspend fun addToCart(
        product: Product,
        variantLabel: String,
        unitPriceCop: Long,
        quantityToAdd: Int = 1,
    ) {
        val existing = cartDao.findByProductAndVariant(product.id, variantLabel)
        if (existing != null) {
            cartDao.updateQuantity(existing.id, existing.quantity + quantityToAdd)
        } else {
            cartDao.upsert(
                CartItemEntity(
                    productId = product.id,
                    productName = product.name,
                    variantLabel = variantLabel,
                    unitPriceCop = unitPriceCop,
                    quantity = quantityToAdd,
                    universeName = product.universe.name,
                )
            )
        }
    }

    suspend fun updateCartQuantity(itemId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteById(itemId)
        } else {
            cartDao.updateQuantity(itemId, newQuantity)
        }
    }

    suspend fun removeCartItem(itemId: Long) {
        cartDao.deleteById(itemId)
    }

    suspend fun clearCart() {
        cartDao.clearAll()
    }

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        city: String,
        address: String,
        paymentMethod: String,
        items: List<CartItem>,
        subtotalCop: Long,
        discountCop: Long,
        shippingCop: Long,
        totalCop: Long,
    ): Long {
        val summary = items.joinToString(" · ") { "${it.productName} (${it.variantLabel} ×${it.quantity})" }
        val orderId = orderDao.insert(
            OrderEntity(
                customerName = customerName,
                customerPhone = customerPhone,
                city = city,
                address = address,
                paymentMethod = paymentMethod,
                itemsSummary = summary,
                subtotalCop = subtotalCop,
                discountCop = discountCop,
                shippingCop = shippingCop,
                totalCop = totalCop,
                createdAtMillis = System.currentTimeMillis(),
                status = "Confirmado",
            )
        )
        cartDao.clearAll()
        return orderId
    }

    suspend fun toggleFavorite(productId: String): Boolean {
        val product = productDao.findById(productId)
        return wishlistDao.toggleWishlist(
            productId = productId,
            productName = product?.name.orEmpty(),
            categoryLabel = product?.categoryLabel.orEmpty(),
            basePriceCop = product?.basePriceCop ?: 0L,
            universeName = product?.universeName.orEmpty(),
        )
    }

    suspend fun addExpense(concept: String, category: String, amountCop: Long) {
        expenseDao.insert(
            ExpenseEntity(
                concept = concept,
                category = category,
                amountCop = amountCop,
                createdAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteExpense(id: Long) {
        expenseDao.deleteById(id)
    }

    suspend fun updateStoreConfig(transform: (StoreConfig) -> StoreConfig) {
        dataStore.updateStoreConfig(transform)
    }

    suspend fun updateUserAccountDetails(details: UserAccountDetails) {
        dataStore.updateUserAccountDetails(details)
    }

    suspend fun setProductAvailability(productId: String, available: Boolean, @Suppress("UNUSED_PARAMETER") featured: Boolean) {
        productDao.updateAvailability(productId, available)
    }

    suspend fun updateProductPhoto(productId: String, imageUri: String) {
        productDao.updateImageUri(productId, imageUri)
    }

    suspend fun deleteProduct(productId: String) {
        productDao.deleteById(productId)
        wishlistDao.delete(productId)
    }

    suspend fun addCustomProduct(
        name: String,
        universe: ProductUniverse,
        categoryLabel: String,
        description: String,
        priceCop: Long,
        badgeTag: String,
        imageUri: String = "",
    ) {
        val id = "custom_${System.currentTimeMillis()}"
        val currentCount = productDao.count()
        productDao.upsert(
            ProductEntity(
                id = id,
                name = name,
                universeName = universe.name,
                categoryLabel = categoryLabel,
                genderName = GenderCategory.UNISEX.name,
                inspiredBy = "",
                description = description,
                highlights = listOf("Edición Boutique", "Stock local"),
                olfactoryTop = "",
                olfactoryHeart = "",
                olfactoryBase = "",
                intensityLevel = 4,
                longevityText = "",
                rating = 5.0f,
                reviewCount = 1,
                badgeTag = badgeTag,
                isDiscounted = false,
                sizes = emptyList(),
                basePriceCop = priceCop,
                accentTintHex = 0xFFC9A961,
                imageUri = imageUri,
                isAvailable = true,
                sortOrder = 100 + currentCount,
            )
        )
    }

    private fun initialBoutiqueEntities(): List<ProductEntity> = listOf(
        ProductEntity(
            id = "frag_noir_absolu",
            name = "Noir Absolu",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "HOMBRE · EXTRAIT DE PARFUM",
            genderName = GenderCategory.HOMBRE.name,
            inspiredBy = "Inspirado en Sauvage",
            description = "Estela magnética de bergamota calabresa, pimienta de Sichuan y ambroxan amaderado de alta fijación.",
            highlights = listOf("Fijación +10h", "Alta proyección", "Maceración artesanal"),
            olfactoryTop = "Bergamota de Calabria, Pimienta Rosa",
            olfactoryHeart = "Lavanda Silvestre, Geranio, Vetiver",
            olfactoryBase = "Ambroxan, Cedro Negro, Ládano",
            intensityLevel = 5,
            longevityText = "10 - 12 horas",
            rating = 5.0f,
            reviewCount = 42,
            badgeTag = "Destacado",
            isDiscounted = false,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 35_000L),
                ProductSizeOption(30, "30 ml", 75_000L),
                ProductSizeOption(50, "50 ml", 110_000L),
                ProductSizeOption(100, "100 ml", 180_000L),
            ),
            basePriceCop = 35_000L,
            accentTintHex = 0xFFC9A961,
            sortOrder = 1,
        ),
        ProductEntity(
            id = "frag_oud_royale",
            name = "Oud Royale",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "UNISEX · OUD DE AUTOR",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "Inspirado en Oud Wood",
            description = "Madera de agar ahumada envuelta en cardamomo especiado, sándalo cremoso y vainilla oscura.",
            highlights = listOf("Edición Oro", "Oud Ahumado", "Larga duración"),
            olfactoryTop = "Cardamomo Negro, Palo de Rosa",
            olfactoryHeart = "Madera de Oud, Sándalo Australiano",
            olfactoryBase = "Haba Tonka, Ámbar Seco, Vetiver",
            intensityLevel = 5,
            longevityText = "12+ horas",
            rating = 5.0f,
            reviewCount = 68,
            badgeTag = "-20%",
            isDiscounted = true,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 40_000L),
                ProductSizeOption(30, "30 ml", 85_000L),
                ProductSizeOption(50, "50 ml", 130_000L),
                ProductSizeOption(100, "100 ml", 210_000L),
            ),
            basePriceCop = 40_000L,
            accentTintHex = 0xFFD99B52,
            sortOrder = 2,
        ),
        ProductEntity(
            id = "frag_rose_eternelle",
            name = "Rose Éternelle",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "MUJER · FLORAL CHYPRE",
            genderName = GenderCategory.MUJER.name,
            inspiredBy = "Inspirado en Miss Dior",
            description = "Bouquet aterciopelado de rosa de Grasse, peonía luminosa y almizcle blanco sedoso.",
            highlights = listOf("Elegancia diaria", "Floral aterciopelado", "Fijación 9h"),
            olfactoryTop = "Mandarina Sanguina, Pera Fresca",
            olfactoryHeart = "Rosa Centifolia, Peonía, Lirio",
            olfactoryBase = "Almizcle Blanco, Pachulí Suave",
            intensityLevel = 4,
            longevityText = "8 - 10 horas",
            rating = 5.0f,
            reviewCount = 35,
            badgeTag = "Destacado",
            isDiscounted = false,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 35_000L),
                ProductSizeOption(30, "30 ml", 75_000L),
                ProductSizeOption(50, "50 ml", 110_000L),
                ProductSizeOption(100, "100 ml", 180_000L),
            ),
            basePriceCop = 35_000L,
            accentTintHex = 0xFFD4958A,
            sortOrder = 3,
        ),
        ProductEntity(
            id = "frag_vanille_noir",
            name = "Vanille Noir",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "MUJER · ORIENTAL GOURMAND",
            genderName = GenderCategory.MUJER.name,
            inspiredBy = "Inspirado en Black Opium",
            description = "Café espresso recién molido fundido con vainilla de Madagascar, flor de azahar y cedro.",
            highlights = listOf("Noche & Gala", "Vainilla Bourbon", "Adicción intensa"),
            olfactoryTop = "Pimienta Rosa, Flor de Naranjo",
            olfactoryHeart = "Café Negro, Jazmín Sambac",
            olfactoryBase = "Vainilla Negra, Pachulí, Cedro",
            intensityLevel = 5,
            longevityText = "10 - 12 horas",
            rating = 5.0f,
            reviewCount = 73,
            badgeTag = "-20%",
            isDiscounted = true,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 40_000L),
                ProductSizeOption(30, "30 ml", 80_000L),
                ProductSizeOption(50, "50 ml", 120_000L),
                ProductSizeOption(100, "100 ml", 200_000L),
            ),
            basePriceCop = 40_000L,
            accentTintHex = 0xFFC77D63,
            sortOrder = 4,
        ),
        ProductEntity(
            id = "frag_ambre_imperial",
            name = "Ambre Impérial",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "HOMBRE · AMADERADO AROMÁTICO",
            genderName = GenderCategory.HOMBRE.name,
            inspiredBy = "Inspirado en Bleu de Chanel",
            description = "Frescura cítrica cristalina sobre incienso noble, jengibre y sándalo de Nueva Caledonia.",
            highlights = listOf("Versátil 24/7", "Firma ejecutiva", "Estela limpia"),
            olfactoryTop = "Pomelo, Limón Siciliano, Menta",
            olfactoryHeart = "Jengibre, Nuez Moscada, Jazmín",
            olfactoryBase = "Incienso, Sándalo, Cedro",
            intensityLevel = 4,
            longevityText = "9 - 11 horas",
            rating = 4.9f,
            reviewCount = 51,
            badgeTag = "Nuevo",
            isDiscounted = false,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 38_000L),
                ProductSizeOption(30, "30 ml", 82_000L),
                ProductSizeOption(50, "50 ml", 125_000L),
                ProductSizeOption(100, "100 ml", 195_000L),
            ),
            basePriceCop = 38_000L,
            accentTintHex = 0xFF8FA7C4,
            sortOrder = 5,
        ),
        ProductEntity(
            id = "frag_bois_cedre",
            name = "Bois de Cèdre",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "UNISEX · CUERO & SÁNDALO",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "Inspirado en Santal 33",
            description = "Acorde icónico de sándalo cremoso, cuero suave, iris empolvado y papiro especiado.",
            highlights = listOf("Nicho Unisex", "Pureza botánica", "Alta concentración"),
            olfactoryTop = "Cardamomo, Violeta, Iris",
            olfactoryHeart = "Sándalo, Cedro de Virginia",
            olfactoryBase = "Cuero Blanco, Papiro, Ámbar",
            intensityLevel = 4,
            longevityText = "10 horas",
            rating = 4.9f,
            reviewCount = 29,
            badgeTag = "Exclusivo",
            isDiscounted = false,
            sizes = listOf(
                ProductSizeOption(10, "10 ml", 42_000L),
                ProductSizeOption(30, "30 ml", 88_000L),
                ProductSizeOption(50, "50 ml", 135_000L),
                ProductSizeOption(100, "100 ml", 215_000L),
            ),
            basePriceCop = 42_000L,
            accentTintHex = 0xFFA5B58C,
            sortOrder = 6,
        ),
        drakoMassEvolutionEntity(),
        drakoCreatinaEntity(),
        ProductEntity(
            id = "sup_ignite",
            name = "Pre-Entreno Ignite",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "30 SERVICIOS · FOCO EXTREMO",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Matriz de L-Citrulina, Beta-Alanina y cafeína anhidra para congestión muscular y enfoque láser.",
            highlights = listOf("6g Citrulina", "Energía sostenida", "Sin crash"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 5,
            longevityText = "",
            rating = 5.0f,
            reviewCount = 64,
            badgeTag = "Energía",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 120_000L,
            accentTintHex = 0xFFE07A5F,
            sortOrder = 9,
        ),
        ProductEntity(
            id = "sup_shaker",
            name = "Shaker Premium",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "700 ML · ACERO & ORO",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Mezclador hermético libre de BPA con rejilla silenciosa y compartimento inferior para dosis.",
            highlights = listOf("Antifugas 100%", "Acabado mate", "700 ml"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 4,
            longevityText = "",
            rating = 5.0f,
            reviewCount = 42,
            badgeTag = "",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 45_000L,
            accentTintHex = 0xFFB8C0CC,
            sortOrder = 10,
        ),
        ProductEntity(
            id = "sup_bcaa_elite",
            name = "BCAA Recovery Elite",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "30 SERVICIOS · 2:1:1 + ELECTRO",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Aminoácidos esenciales ramificados con electrolitos marinos para entrenar sin fatiga ni calambres.",
            highlights = listOf("Ratio 2:1:1", "Hidratación celular", "Cero calorías"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 4,
            longevityText = "",
            rating = 4.9f,
            reviewCount = 38,
            badgeTag = "Recuperación",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 95_000L,
            accentTintHex = 0xFF4CA67A,
            sortOrder = 11,
        ),
        ProductEntity(
            id = "sup_omega3",
            name = "Omega-3 Ultra Pure",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "90 CÁPSULAS · EPA/DHA",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Aceite marino destilado molecularmente para salud cardiovascular, articular y cognitiva.",
            highlights = listOf("1000mg EPA/DHA", "Sin retrogusto", "90 días"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 4,
            longevityText = "",
            rating = 4.8f,
            reviewCount = 31,
            badgeTag = "",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 72_000L,
            accentTintHex = 0xFF7CA9C9,
            sortOrder = 12,
        ),
        ProductEntity(
            id = "trn_esencia_4s",
            name = "Plan Esencia 4 Semanas",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "COACHING · ONLINE 1:1",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Rutina periodizada a tu biotipo, guía nutricional flexible por macros y check-in semanal por WhatsApp.",
            highlights = listOf("Plan a medida", "Guía de macros", "Check-in semanal"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 4,
            longevityText = "",
            rating = 5.0f,
            reviewCount = 44,
            badgeTag = "Inicio Ideal",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 140_000L,
            accentTintHex = 0xFFC9A961,
            sortOrder = 13,
        ),
        ProductEntity(
            id = "trn_transformacion_12s",
            name = "Transformación 12 Semanas",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "COACHING · CAMBIO TOTAL",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Programa integral de recomposición corporal con ajustes quincenales, videos de técnica y soporte diario.",
            highlights = listOf("3 meses completos", "Soporte WhatsApp", "Corrección técnica"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 5,
            longevityText = "",
            rating = 5.0f,
            reviewCount = 81,
            badgeTag = "Más Elegido",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 360_000L,
            accentTintHex = 0xFFE6CF95,
            sortOrder = 14,
        ),
        ProductEntity(
            id = "trn_elite_stack",
            name = "Coaching Élite + Stack",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "VIP · ENTRENO + SUPLEMENTOS",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "",
            description = "Asesoría mensual VIP más Creatina Monohidratada y asesoría de suplementación según tus metas.",
            highlights = listOf("Incluye Creatina", "Acceso prioritario", "Protocolo completo"),
            olfactoryTop = "",
            olfactoryHeart = "",
            olfactoryBase = "",
            intensityLevel = 5,
            longevityText = "",
            rating = 5.0f,
            reviewCount = 53,
            badgeTag = "VIP",
            isDiscounted = false,
            sizes = emptyList(),
            basePriceCop = 240_000L,
            accentTintHex = 0xFF4CA67A,
            sortOrder = 15,
        ),
    )

    private fun drakoMassEvolutionEntity() = ProductEntity(
        id = "sup_whey_gold",
        name = "Mass Evolution",
        universeName = ProductUniverse.SUPPLEMENT.name,
        categoryLabel = "2, 4 Y 10 LB · GANADOR DE PESO",
        genderName = GenderCategory.UNISEX.name,
        inspiredBy = "Smart Nutrition · Vainilla",
        description = "Proteína hipercalórica ganadora de peso Smart Nutrition (150 g por servicio). Ideal para aumentar masa muscular con presentaciones de 2 lb, 4 lb y 10 lb.",
        highlights = listOf("150 g por servicio", "Smart Nutrition", "2 lb · 4 lb · 10 lb"),
        olfactoryTop = "",
        olfactoryHeart = "",
        olfactoryBase = "",
        intensityLevel = 5,
        longevityText = "",
        rating = 5.0f,
        reviewCount = 84,
        badgeTag = "Top Ventas",
        isDiscounted = false,
        sizes = listOf(
            ProductSizeOption(2, "2 lb", 89_000L),
            ProductSizeOption(4, "4 lb", 159_000L),
            ProductSizeOption(10, "10 lb", 329_000L),
        ),
        basePriceCop = 89_000L,
        accentTintHex = 0xFFD94A38,
        imageUri = "drawable://mass_evolution",
        sortOrder = 7,
    )

    private fun drakoCreatinaEntity() = ProductEntity(
        id = "sup_creatina",
        name = "Creatina Healthy Sports",
        universeName = ProductUniverse.SUPPLEMENT.name,
        categoryLabel = "50 Y 100 SERVICIOS · MICRONIZADA",
        genderName = GenderCategory.UNISEX.name,
        inspiredBy = "Creatine Monohydrate 3000",
        description = "Creatina Monohidratada micronizada de 3000 mg por porción (Healthy Sports). Máxima fuerza explosiva, rendimiento y recuperación muscular.",
        highlights = listOf("3000 mg por porción", "50 y 100 servicios", "Micronizada pura"),
        olfactoryTop = "",
        olfactoryHeart = "",
        olfactoryBase = "",
        intensityLevel = 5,
        longevityText = "",
        rating = 5.0f,
        reviewCount = 112,
        badgeTag = "Más Vendida",
        isDiscounted = false,
        sizes = listOf(
            ProductSizeOption(50, "50 servicios", 85_000L),
            ProductSizeOption(100, "100 servicios", 145_000L),
        ),
        basePriceCop = 85_000L,
        accentTintHex = 0xFFE68A2E,
        imageUri = "drawable://creatina_healthy_sports",
        sortOrder = 8,
    )
}
