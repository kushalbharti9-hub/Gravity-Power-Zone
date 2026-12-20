package com.gravitypowerzone.gym

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "plans")
data class Plan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val durationDays: Int,
    val price: Double
)

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val address: String = "",
    val gender: String = "Male",
    val age: Int = 0,
    val joiningDate: Long,      // epoch day
    val planId: Long,
    val planName: String,
    val startDate: Long,        // epoch day
    val expiryDate: Long,       // epoch day
    val monthlyFee: Double,
    val pendingBalance: Double = 0.0,
    val photoPath: String? = null,
    val notes: String = ""
)

// Payments are never deleted or overwritten; renewals only add new rows.
@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: Long,
    val memberName: String,
    val amount: Double,
    val method: String,
    val timestamp: Long,        // epoch millis
    val note: String = ""
)

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Member>>
    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun get(id: Long): Member?
    @Insert suspend fun insert(m: Member): Long
    @Update suspend fun update(m: Member)
    @Delete suspend fun delete(m: Member)
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM plans ORDER BY durationDays")
    fun observeAll(): Flow<List<Plan>>
    @Query("SELECT COUNT(*) FROM plans")
    suspend fun count(): Int
    @Insert suspend fun insert(p: Plan): Long
    @Update suspend fun update(p: Plan)
    @Delete suspend fun delete(p: Plan)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<Payment>>
    @Insert suspend fun insert(p: Payment): Long
}

@Database(entities = [Member::class, Plan::class, Payment::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun planDao(): PlanDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(ctx: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(ctx.applicationContext, AppDatabase::class.java, "gravity_power_zone.db")
                .build().also { instance = it }
        }
    }
}
