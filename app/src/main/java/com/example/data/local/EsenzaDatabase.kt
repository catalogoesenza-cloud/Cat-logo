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
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.ProductSizeOption
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val universeName: String,
    val categoryLabel: String,
    val genderName: String,
    val inspiredBy: String,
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

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val createdAtMillis: Long,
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
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE productId = :productId")
    suspend fun delete(productId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :productId)")
    suspend fun isFavorite(productId: String): Boolean
}

@Database(
    entities = [
        ProductEntity::class,
        CartItemEntity::class,
        ExpenseEntity::class,
        OrderEntity::class,
        FavoriteEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
@TypeConverters(EsenzaConverters::class)
abstract class EsenzaDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun orderDao(): OrderDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: EsenzaDatabase? = null

        fun getInstance(context: Context): EsenzaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EsenzaDatabase::class.java,
                    "esenza_luxury.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
