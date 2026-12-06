package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.EsenzaDataStore
import com.example.data.local.EsenzaDatabase
import com.example.data.local.ExpenseEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.WishlistEntity
import com.example.data.model.AdminAlertCategory
import com.example.data.model.AdminAlertRecord
import com.example.data.model.AdminPushConfig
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
    val adminSelectedCompanyName: Flow<String> = dataStore.adminSelectedCompanyName
    val adminSelectedTabName: Flow<String> = dataStore.adminSelectedTabName
    val adminPushConfig: Flow<AdminPushConfig> = dataStore.adminPushConfig
    val adminAlerts: Flow<List<AdminAlertRecord>> = dataStore.adminAlerts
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
                sku = entity.sku,
                name = entity.name,
                universe = universe,
                categoryLabel = entity.categoryLabel,
                gender = gender,
                inspiredBy = entity.inspiredBy,
                exactMeasures = entity.exactMeasures,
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
            // Populate exactMeasures and sku for existing seeded products if still empty
            initialBoutiqueEntities().forEach { seed ->
                val existing = productDao.findById(seed.id)
                if (existing != null) {
                    val needsMeasures = existing.exactMeasures.isBlank() && seed.exactMeasures.isNotBlank()
                    val needsSku = existing.sku.isBlank() && seed.sku.isNotBlank()
                    if (needsMeasures || needsSku) {
                        productDao.upsert(
                            existing.copy(
                                sku = if (needsSku) seed.sku else existing.sku,
                                exactMeasures = if (needsMeasures) seed.exactMeasures else existing.exactMeasures,
                                description = if (needsMeasures) seed.description else existing.description,
                            )
                        )
                    }
                }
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

    suspend fun setAdminSelectedCompanyName(name: String) {
        dataStore.setAdminSelectedCompanyName(name)
    }

    suspend fun setAdminSelectedTabName(name: String) {
        dataStore.setAdminSelectedTabName(name)
    }

    suspend fun saveAdminFcmToken(token: String) {
        dataStore.saveAdminFcmToken(token)
    }

    suspend fun setAdminPushPreference(category: AdminAlertCategory, enabled: Boolean) {
        when (category) {
            AdminAlertCategory.SALE -> dataStore.setAdminPushPreference(salesEnabled = enabled)
            AdminAlertCategory.INVENTORY -> dataStore.setAdminPushPreference(inventoryEnabled = enabled)
        }
    }

    suspend fun appendAdminAlert(record: AdminAlertRecord) {
        dataStore.appendAdminAlert(record)
    }

    suspend fun markAllAdminAlertsRead() {
        dataStore.markAllAdminAlertsRead()
    }

    suspend fun clearAdminAlerts() {
        dataStore.clearAdminAlerts()
    }

    suspend fun setProductAvailability(productId: String, available: Boolean, @Suppress("UNUSED_PARAMETER") featured: Boolean) {
        productDao.updateAvailability(productId, available)
    }

    suspend fun updateProductPhoto(productId: String, imageUri: String) {
        productDao.updateImageUri(productId, imageUri)
    }

    suspend fun updateProductPresentationPhoto(
        productId: String,
        sizeIndex: Int,
        imageUri: String,
    ) {
        val existing = productDao.findById(productId) ?: return
        if (sizeIndex !in existing.sizes.indices) return
        val updatedSizes = existing.sizes.mapIndexed { idx, opt ->
            if (idx == sizeIndex) opt.copy(imageUri = imageUri) else opt
        }
        productDao.upsert(existing.copy(sizes = updatedSizes))
    }

    suspend fun upsertProduct(product: Product) {
        val existing = productDao.findById(product.id)
        val sortOrder = existing?.sortOrder ?: (100 + productDao.count())
        val normalizedSizes = if (product.sizes.isNotEmpty()) {
            product.sizes
        } else {
            existing?.sizes.orEmpty()
        }
        val minSizePrice = if (normalizedSizes.isNotEmpty()) normalizedSizes.minOf { it.priceCop } else product.basePriceCop
        val normalizedSku = product.sku.trim().uppercase()
            .ifBlank { existing?.sku.orEmpty().ifBlank { generateFallbackSku(product.id, product.universe) } }
        productDao.upsert(
            ProductEntity(
                id = product.id,
                sku = normalizedSku,
                name = product.name.trim(),
                universeName = product.universe.name,
                categoryLabel = product.categoryLabel.trim(),
                genderName = product.gender.name,
                inspiredBy = product.inspiredBy.trim(),
                exactMeasures = product.exactMeasures.trim(),
                description = product.description.trim(),
                highlights = product.highlights,
                olfactoryTop = product.olfactoryTop.trim(),
                olfactoryHeart = product.olfactoryHeart.trim(),
                olfactoryBase = product.olfactoryBase.trim(),
                intensityLevel = product.intensityLevel.coerceIn(1, 5),
                longevityText = product.longevityText.trim(),
                rating = product.rating,
                reviewCount = product.reviewCount,
                badgeTag = product.badgeTag.trim(),
                isDiscounted = product.isDiscounted,
                sizes = normalizedSizes,
                basePriceCop = if (normalizedSizes.isNotEmpty()) minSizePrice else product.basePriceCop,
                accentTintHex = product.accentTintHex,
                imageUri = product.imageUri,
                isAvailable = product.isAvailable,
                sortOrder = sortOrder,
            )
        )
    }

    suspend fun deleteProduct(productId: String) {
        productDao.deleteById(productId)
        wishlistDao.delete(productId)
        cartDao.deleteByProductId(productId)
    }

    suspend fun addCustomProduct(
        name: String,
        universe: ProductUniverse,
        categoryLabel: String,
        description: String,
        priceCop: Long,
        badgeTag: String,
        imageUri: String = "",
        exactMeasures: String = "",
        inspiredBy: String = "",
        sizes: List<ProductSizeOption> = emptyList(),
        sku: String = "",
    ) {
        val id = "custom_${System.currentTimeMillis()}"
        val currentCount = productDao.count()
        val resolvedSku = sku.trim().uppercase().ifBlank { generateFallbackSku(id, universe) }
        val effectiveSizes = if (sizes.isNotEmpty()) {
            sizes
        } else if (universe == ProductUniverse.FRAGRANCE) {
            listOf(
                ProductSizeOption(10, "10 ml", priceCop),
                ProductSizeOption(30, "30 ml", (priceCop * 2.1).toLong()),
                ProductSizeOption(50, "50 ml", (priceCop * 3.1).toLong()),
                ProductSizeOption(100, "100 ml", (priceCop * 5.0).toLong()),
            )
        } else {
            emptyList()
        }
        val effectiveMeasures = exactMeasures.ifBlank {
            when (universe) {
                ProductUniverse.FRAGRANCE -> "Extrait 25% · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)"
                ProductUniverse.SUPPLEMENT -> "Contenido neto especificado por presentación · Dosificación exacta en etiqueta"
                ProductUniverse.TRAINING -> "Programa digital personalizado · Seguimiento semanal con métricas"
            }
        }
        productDao.upsert(
            ProductEntity(
                id = id,
                sku = resolvedSku,
                name = name,
                universeName = universe.name,
                categoryLabel = categoryLabel,
                genderName = GenderCategory.UNISEX.name,
                inspiredBy = inspiredBy,
                exactMeasures = effectiveMeasures,
                description = description,
                highlights = listOf("Edición Boutique", "Stock local"),
                olfactoryTop = "",
                olfactoryHeart = "",
                olfactoryBase = "",
                intensityLevel = 4,
                longevityText = if (universe == ProductUniverse.FRAGRANCE) "10 - 12 horas" else "",
                rating = 5.0f,
                reviewCount = 1,
                badgeTag = badgeTag,
                isDiscounted = false,
                sizes = effectiveSizes,
                basePriceCop = priceCop,
                accentTintHex = 0xFFC9A961,
                imageUri = imageUri,
                isAvailable = true,
                sortOrder = 100 + currentCount,
            )
        )
    }

    private fun generateFallbackSku(productId: String, universe: ProductUniverse): String {
        val prefix = when (universe) {
            ProductUniverse.FRAGRANCE -> "ESZ-FRG"
            ProductUniverse.SUPPLEMENT -> "DRK-SUP"
            ProductUniverse.TRAINING -> "WDX-TRN"
        }
        val tail = productId.filter { it.isLetterOrDigit() }.takeLast(4).uppercase().padStart(4, '0')
        return "$prefix-$tail"
    }

    private fun initialBoutiqueEntities(): List<ProductEntity> = listOf(
        ProductEntity(
            id = "frag_noir_absolu",
            sku = "ESZ-FRG-001",
            name = "Noir Absolu",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "HOMBRE · EXTRAIT DE PARFUM",
            genderName = GenderCategory.HOMBRE.name,
            inspiredBy = "Inspirado en Sauvage",
            exactMeasures = "Concentración 28% Extrait · 10 ml (0.34 fl oz · 140 sprays), 30 ml (1.0 fl oz · 420 sprays), 50 ml (1.7 fl oz · 700 sprays), 100 ml (3.4 fl oz · 1.400 sprays)",
            description = "Extrait de Parfum al 28% de concentración oleosa. Estela magnética de bergamota calabresa, pimienta de Sichuan y ambroxan amaderado. Disponible en 10 ml (0.34 fl oz / ~140 atomizaciones), 30 ml (1.0 fl oz / ~420), 50 ml (1.7 fl oz / ~700) y 100 ml (3.4 fl oz / ~1.400).",
            highlights = listOf("Fijación +10h", "28% Extrait", "10–100 ml exactos"),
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
            sku = "ESZ-FRG-002",
            name = "Oud Royale",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "UNISEX · OUD DE AUTOR",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "Inspirado en Oud Wood",
            exactMeasures = "Concentración 30% Oud Extrait · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz) · Atomizador micro-bruma 0.07 ml/spray",
            description = "Concentración pura del 30% en madera de agar ahumada, cardamomo especiado, sándalo cremoso y vainilla oscura. Presentaciones selladas de 10 ml (9.2 cm bolso), 30 ml, 50 ml y 100 ml con atomizador de alta precisión (0.07 ml por pulsación).",
            highlights = listOf("30% Concentración", "Oud Ahumado", "12+ horas en piel"),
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
            sku = "ESZ-FRG-003",
            name = "Rose Éternelle",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "MUJER · FLORAL CHYPRE",
            genderName = GenderCategory.MUJER.name,
            inspiredBy = "Inspirado en Miss Dior",
            exactMeasures = "Concentración 24% Eau de Parfum Intense · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)",
            description = "Bouquet aterciopelado al 24% de concentración con rosa de Grasse, peonía luminosa y almizcle blanco sedoso. Envasado al vacío en vidrio UV en 10 ml (140 sprays), 30 ml (420 sprays), 50 ml (700 sprays) y 100 ml (1.400 sprays).",
            highlights = listOf("24% EDP Intense", "Vidrio UV sellado", "Fijación 9h+"),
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
            sku = "ESZ-FRG-004",
            name = "Vanille Noir",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "MUJER · ORIENTAL GOURMAND",
            genderName = GenderCategory.MUJER.name,
            inspiredBy = "Inspirado en Black Opium",
            exactMeasures = "Concentración 27% Extrait Gourmand · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)",
            description = "Fórmula de alta densidad (27% esencia pura): café espresso recién molido fundido con vainilla de Madagascar, flor de azahar y cedro. Frascos medidos con precisión de 10 ml, 30 ml, 50 ml y 100 ml.",
            highlights = listOf("27% Extrait", "Vainilla Bourbon", "Proyección 1.5 m"),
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
            sku = "ESZ-FRG-005",
            name = "Ambre Impérial",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "HOMBRE · AMADERADO AROMÁTICO",
            genderName = GenderCategory.HOMBRE.name,
            inspiredBy = "Inspirado en Bleu de Chanel",
            exactMeasures = "Concentración 25% Parfum · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)",
            description = "Parfum equilibrado al 25% con frescura cítrica cristalina sobre incienso noble, jengibre y sándalo de Nueva Caledonia. Presentaciones exactas de 10 ml (viaje), 30 ml, 50 ml y 100 ml.",
            highlights = listOf("25% Parfum", "Maceración 30 días", "Estela limpia 10h"),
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
            sku = "ESZ-FRG-006",
            name = "Bois de Cèdre",
            universeName = ProductUniverse.FRAGRANCE.name,
            categoryLabel = "UNISEX · CUERO & SÁNDALO",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "Inspirado en Santal 33",
            exactMeasures = "Concentración 28% Niche Extrait · 10 ml (0.34 fl oz), 30 ml (1.0 fl oz), 50 ml (1.7 fl oz), 100 ml (3.4 fl oz)",
            description = "Acorde icónico al 28% de sándalo cremoso, cuero suave, iris empolvado y papiro especiado. Calibrado en formatos exactos de 10 ml (140 aplicaciones), 30 ml, 50 ml y 100 ml.",
            highlights = listOf("28% Niche Extrait", "Pureza botánica", "4 tamaños reales"),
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
            sku = "DRK-SUP-003",
            name = "Pre-Entreno Ignite",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "360 G NETOS · 30 SERVICIOS",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "DRAKO Nitro Formula",
            exactMeasures = "Peso neto 360 g · 30 servicios de 12 g (1 scoop) · 6.000 mg L-Citrulina, 3.200 mg Beta-Alanina, 200 mg Cafeína",
            description = "Envase de 360 g netos con 30 servicios exactos de 12 g (1 scoop raso). Cada dosis aporta 6.000 mg de L-Citrulina Malato, 3.200 mg de Beta-Alanina y 200 mg de cafeína anhidra para congestión muscular sin bajón.",
            highlights = listOf("360 g · 30 serv", "6.000 mg Citrulina", "12 g por scoop"),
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
            sku = "DRK-SUP-004",
            name = "Shaker Premium",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "700 ML · 22.5 × 9.5 CM",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "DRAKO Gear",
            exactMeasures = "Capacidad 700 ml (24 oz) + compartimento polvo 120 ml · Altura 22.5 cm × Diámetro 9.5 cm · Peso 210 g",
            description = "Vaso mezclador hermético libre de BPA de 700 ml (24 oz) con rosca de 22.5 cm de alto × 9.5 cm de diámetro, rejilla mezcladora silenciosa de 65 mm y compartimento inferior enroscable de 120 ml (~60 g de polvo).",
            highlights = listOf("700 ml (24 oz)", "22.5 × 9.5 cm", "Extra 120 ml base"),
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
            sku = "DRK-SUP-005",
            name = "BCAA Recovery Elite",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "390 G NETOS · 30 SERVICIOS",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "DRAKO Amino 2:1:1",
            exactMeasures = "Peso neto 390 g · 30 servicios de 13 g · 7.000 mg BCAA (3.5 g Leucina, 1.75 g Isoleucina, 1.75 g Valina) + 1.000 mg Electrolitos",
            description = "Tarro de 390 g netos con 30 porciones de 13 g. Entrega 7.000 mg de aminoácidos ramificados ratio exacto 2:1:1 (3.500 mg L-Leucina) más 1.000 mg de electrolitos (Sodio 300 mg, Potasio 400 mg, Magnesio 300 mg).",
            highlights = listOf("390 g · 30 serv", "7.000 mg BCAA 2:1:1", "1.000 mg Electro"),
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
            sku = "DRK-SUP-006",
            name = "Omega-3 Ultra Pure",
            universeName = ProductUniverse.SUPPLEMENT.name,
            categoryLabel = "90 CÁPSULAS · 1.200 MG C/U",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "DRAKO Essentials",
            exactMeasures = "Frasco 90 cápsulas blandas (108 g netos) · 1.200 mg aceite/cápsula · 600 mg EPA + 400 mg DHA por servicio (2 cáps.)",
            description = "Frasco sellado con 90 cápsulas blandas de 1.200 mg c/u (108 g netos · 45–90 días). Destilado molecularmente con aporte certificado de 1.000 mg EPA/DHA totales cada 2 cápsulas (600 mg EPA + 400 mg DHA).",
            highlights = listOf("90 cáps × 1.200 mg", "600 EPA / 400 DHA", "Sin retrogusto"),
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
            sku = "WDX-TRN-001",
            name = "Plan Esencia 4 Semanas",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "28 DÍAS · 4–5 SESIONES/SEM",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "WIDAX Coaching 1:1",
            exactMeasures = "Duración 4 semanas (28 días) · 4 a 5 sesiones/sem (45–60 min) · 4 check-ins semanales + cálculo exacto kcal/macros",
            description = "Protocolo de 28 días exactos con 4–5 entrenamientos semanales (45–60 min por sesión), distribución exacta de calorías y macronutrientes (g/kg de peso corporal) y 4 evaluaciones semanales 1:1 por WhatsApp.",
            highlights = listOf("28 días · 4 check-ins", "45–60 min/sesión", "Macros g/kg"),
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
            sku = "WDX-TRN-002",
            name = "Transformación 12 Semanas",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "84 DÍAS · 6 AJUSTES QUINCENALES",
            genderName = GenderCategory.UNISEX.name,
            inspiredBy = "WIDAX Recomposición Pro",
            exactMeasures = "Duración 12 semanas (84 días) · 3 bloques de 4 semanas · 6 ajustes quincenales de cargas/macros + revisión técnica 48h",
            description = "Programa integral de 84 días dividido en 3 mesociclos de 4 semanas. Incluye 6 reajustes quincenales de volumen, intensidad (RIR/RPE) y macros, más análisis de videos técnicos con respuesta menor a 48 horas.",
            highlights = listOf("84 días (3 bloques)", "6 ajustes quincenales", "Control RIR/RPE"),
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
            sku = "WDX-TRN-003",
            name = "Coaching Élite + Stack",
            universeName = ProductUniverse.TRAINING.name,
            categoryLabel = "30 DÍAS VIP + CREATINA 300 G",
            genderName = ProductUniverse.TRAINING.name,
            inspiredBy = "WIDAX × DRAKO Bundle",
            exactMeasures = "30 días coaching prioritario + Creatina 300 g (100 servicios de 3.000 mg) · Respuesta < 12h + protocolo timing",
            description = "Membresía mensual VIP de 30 días junto a 1 tarro físico de Creatina Monohidratada de 300 g (100 servicios exactos de 3.000 mg), guía de timing peri-entreno y soporte prioritario diario.",
            highlights = listOf("Incluye 300 g Creatina", "30 días soporte VIP", "Timing exacto"),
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
        sku = "DRK-SUP-001",
        name = "Mass Evolution",
        universeName = ProductUniverse.SUPPLEMENT.name,
        categoryLabel = "2, 4 Y 10 LB · GANADOR DE PESO",
        genderName = GenderCategory.UNISEX.name,
        inspiredBy = "Smart Nutrition · Vainilla",
        exactMeasures = "Servicio 150 g (3 scoops · 600 kcal · 40 g proteína) · Formatos: 2 lb (908 g · 6 serv), 4 lb (1.816 g · 12 serv), 10 lb (4.540 g · 30 serv)",
        description = "Proteína hipercalórica Smart Nutrition de 150 g por servicio (3 scoops = 600 kcal y 40 g de proteína). Pesos netos exactos: bolsa 2 lb (908 g / 6 serv), tarro 4 lb (1.816 g / 12 serv) y bolsa 10 lb (4.540 g / 30 serv).",
        highlights = listOf("150 g (3 scoops)", "908 g / 1.816 g / 4.540 g", "40 g proteína/serv"),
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
            ProductSizeOption(2, "2 lb (908 g)", 89_000L),
            ProductSizeOption(4, "4 lb (1.81 kg)", 159_000L),
            ProductSizeOption(10, "10 lb (4.54 kg)", 329_000L),
        ),
        basePriceCop = 89_000L,
        accentTintHex = 0xFFD94A38,
        imageUri = "drawable://mass_evolution",
        sortOrder = 7,
    )

    private fun drakoCreatinaEntity() = ProductEntity(
        id = "sup_creatina",
        sku = "DRK-SUP-002",
        name = "Creatina Healthy Sports",
        universeName = ProductUniverse.SUPPLEMENT.name,
        categoryLabel = "50 Y 100 SERVICIOS · MICRONIZADA",
        genderName = GenderCategory.UNISEX.name,
        inspiredBy = "Creatine Monohydrate 3000",
        exactMeasures = "Dosis 3.000 mg (3 g · 1 scoop raso) · 50 servicios (150 g netos) y 100 servicios (300 g netos) · Pureza 99.9% malla 200",
        description = "Creatina Monohidratada micronizada malla 200 de 3.000 mg (3 g exactos por scoop). Disponible en tarro de 50 servicios (150 g peso neto) y 100 servicios (300 g peso neto) con cuchara dosificadora interna.",
        highlights = listOf("3.000 mg (3 g) scoop", "150 g (50) / 300 g (100)", "Micronizada 99.9%"),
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
            ProductSizeOption(50, "50 serv (150 g)", 85_000L),
            ProductSizeOption(100, "100 serv (300 g)", 145_000L),
        ),
        basePriceCop = 85_000L,
        accentTintHex = 0xFFE68A2E,
        imageUri = "drawable://creatina_healthy_sports",
        sortOrder = 8,
    )
}
