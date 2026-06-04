package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM exotic_pets ORDER BY isFavorite DESC, name ASC")
    fun getAllPets(): Flow<List<ExoticPet>>

    @Query("SELECT * FROM exotic_pets WHERE id = :id")
    fun getPetById(id: Int): Flow<ExoticPet?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: ExoticPet): Long

    @Update
    suspend fun updatePet(pet: ExoticPet)

    @Delete
    suspend fun deletePet(pet: ExoticPet)

    @Query("DELETE FROM exotic_pets WHERE id = :id")
    suspend fun deletePetById(id: Int)
}

@Dao
interface LogDao {
    @Query("SELECT * FROM activity_logs WHERE petId = :petId ORDER BY timestamp DESC")
    fun getLogsForPet(petId: Int): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog): Long

    @Delete
    suspend fun deleteLog(log: ActivityLog)

    @Query("DELETE FROM activity_logs WHERE petId = :petId")
    suspend fun deleteLogsForPet(petId: Int)
}

@Dao
interface FeederDao {
    @Query("SELECT * FROM feeder_stocks ORDER BY name ASC, size ASC")
    fun getAllFeeders(): Flow<List<FeederStock>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeder(feeder: FeederStock): Long

    @Update
    suspend fun updateFeeder(feeder: FeederStock)

    @Delete
    suspend fun deleteFeeder(feeder: FeederStock)
}

@Database(
    entities = [ExoticPet::class, ActivityLog::class, FeederStock::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
    abstract fun logDao(): LogDao
    abstract fun feederDao(): FeederDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "snekup_exotics_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
