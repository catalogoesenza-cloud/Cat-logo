package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ProductSizeOption
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String = "",
    val name: String,
    val universeName: String,
    val categoryLabel: String,
    val genderName: String,
    val inspiredBy: String,
    val exactMeasures: String = "",
    val description: String,
    val highlights: List<String>,
    val olfactoryTop: String,
    val olfactoryHeart: String,
    val olfactoryBase: String,
    val intensityLevel: Int,
    val longevityText: String,
    val rating: Float,
    val reviewCount: Int,
    val badgeTag: String,
    val isDiscounted: Boolean,
    val sizes: List<ProductSizeOption>,
    val basePriceCop: Long,
    val accentTintHex: Long,
    val imageUri: String = "",
    val isAvailable: Boolean = true,
    val sortOrder: Int = 0,
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: String,
    val productName: String,
    val variantLabel: String,
    val unitPriceCop: Long,
    val quantity: Int,
    val universeName: String,
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val concept: String,
    val category: String,
    val amountCop: Long,
    val createdAtMillis: Long,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerPhone: String,
    val city: String,
    val address: String,
    val paymentMethod: String,
    val itemsSummary: String,
    val subtotalCop: Long,
    val discountCop: Long,
    val shippingCop: Long,
    val totalCop: Long,
    val createdAtMillis: Long,
    val status: String,
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val productName: String = "",
    val categoryLabel: String = "",
    val basePriceCop: Long = 0L,
    val universeName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

class EsenzaConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val array = JSONArray()
        list.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { idx -> array.optString(idx) }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromSizeList(list: List<ProductSizeOption>): String {
        val array = JSONArray()
        list.forEach { opt ->
            val obj = JSONObject()
            obj.put("value", opt.value)
            obj.put("label", opt.label)
            obj.put("priceCop", opt.priceCop)
            if (opt.imageUri.isNotBlank()) {
                obj.put("imageUri", opt.imageUri)
            }
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toSizeList(raw: String): List<ProductSizeOption> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { idx ->
                val obj = array.getJSONObject(idx)
                ProductSizeOption(
                    value = obj.optInt("value", 0),
                    label = obj.optString("label", ""),
                    priceCop = obj.optLong("priceCop", 0L),
                    imageUri = obj.optString("imageUri", ""),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY sortOrder ASC, id ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun findById(productId: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(product: ProductEntity)

    @Query("UPDATE products SET isAvailable = :available WHERE id = :productId")
    suspend fun updateAvailability(productId: String, available: Boolean)

    @Query("UPDATE products SET imageUri = :imageUri WHERE id = :productId")
    suspend fun updateImageUri(productId: String, imageUri: String)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteById(productId: String)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY id ASC")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND variantLabel = :variantLabel LIMIT 1")
    suspend fun findByProductAndVariant(productId: String, variantLabel: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: Long, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteByProductId(productId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY createdAtMillis DESC, id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun count(): Int
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC, id DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY createdAtMillis DESC")
    fun observeWishlist(): Flow<List<WishlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE productId = :productId")
    suspend fun delete(productId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist WHERE productId = :productId)")
    suspend fun isInWishlist(productId: String): Boolean

    @Query("DELETE FROM wishlist")
    suspend fun clearAll()

    @Transaction
    suspend fun toggleWishlist(
        productId: String,
        productName: String,
        categoryLabel: String,
        basePriceCop: Long,
        universeName: String,
        createdAtMillis: Long = System.currentTimeMillis(),
    ): Boolean {
        return if (isInWishlist(productId)) {
            delete(productId)
            false
        } else {
            insert(
                WishlistEntity(
                    productId = productId,
                    productName = productName,
                    categoryLabel = categoryLabel,
                    basePriceCop = basePriceCop,
                    universeName = universeName,
                    createdAtMillis = createdAtMillis,
                )
            )
            true
        }
    }
}

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        ExpenseEntity::class,
        OrderEntity::class,
        WishlistEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
@TypeConverters(EsenzaConverters::class)
abstract class EsenzaDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao

    companion object {
        @Volatile
        private var INSTANCE: EsenzaDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wishlist` (
                        `productId` TEXT NOT NULL,
                        `productName` TEXT NOT NULL,
                        `categoryLabel` TEXT NOT NULL,
                        `basePriceCop` INTEGER NOT NULL,
                        `universeName` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`productId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `wishlist` (`productId`, `productName`, `categoryLabel`, `basePriceCop`, `universeName`, `createdAtMillis`)
                    SELECT f.`productId`,
                           COALESCE(p.`name`, ''),
                           COALESCE(p.`categoryLabel`, ''),
                           COALESCE(p.`basePriceCop`, 0),
                           COALESCE(p.`universeName`, ''),
                           f.`createdAtMillis`
                    FROM `favorites` f
                    LEFT JOIN `products` p ON p.`id` = f.`productId`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE IF EXISTS `favorites`")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `products` ADD COLUMN `exactMeasures` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `products` ADD COLUMN `sku` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getInstance(context: Context): EsenzaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EsenzaDatabase::class.java,
                    "esenza_luxury.db",
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
