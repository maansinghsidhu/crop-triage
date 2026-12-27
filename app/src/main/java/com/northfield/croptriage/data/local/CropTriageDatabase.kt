package com.northfield.croptriage.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "garden_beds")
data class GardenBedEntity(
    @PrimaryKey val id: String,
    val name: String,
    val cropId: String,
    val cropName: String,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "treatment_logs",
    foreignKeys = [
        ForeignKey(
            entity = GardenBedEntity::class,
            parentColumns = ["id"],
            childColumns = ["bedId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["bedId"]), Index(value = ["appliedAtMillis"])],
)
data class TreatmentLogEntity(
    @PrimaryKey val id: String,
    val bedId: String,
    val bedName: String,
    val cropName: String,
    val conditionName: String,
    val category: String,
    val inputId: String,
    val inputName: String,
    val doseSummary: String,
    val phiDays: Int,
    val appliedAtMillis: Long,
    val safeHarvestMillis: Long,
)

@Entity(
    tableName = "diagnosis_logs",
    indices = [Index(value = ["createdAtMillis"])],
)
data class DiagnosisLogEntity(
    @PrimaryKey val id: String,
    val cropId: String,
    val cropName: String,
    val conditionId: String,
    val conditionName: String,
    val category: String,
    val confidencePercent: Int,
    val notes: String,
    val createdAtMillis: Long,
)

@Dao
interface CropTriageDao {
    @Query("SELECT * FROM garden_beds ORDER BY createdAtMillis ASC")
    fun observeBeds(): Flow<List<GardenBedEntity>>

    @Query("SELECT * FROM garden_beds ORDER BY createdAtMillis ASC")
    suspend fun getBedsOnce(): List<GardenBedEntity>

    @Upsert
    suspend fun upsertBed(bed: GardenBedEntity)

    @Query("DELETE FROM garden_beds WHERE id = :bedId")
    suspend fun deleteBed(bedId: String)

    @Query("SELECT * FROM treatment_logs ORDER BY appliedAtMillis DESC")
    fun observeTreatments(): Flow<List<TreatmentLogEntity>>

    @Query("SELECT * FROM treatment_logs ORDER BY appliedAtMillis DESC")
    suspend fun getTreatmentsOnce(): List<TreatmentLogEntity>

    @Upsert
    suspend fun upsertTreatment(log: TreatmentLogEntity)

    @Query("DELETE FROM treatment_logs WHERE id = :logId")
    suspend fun deleteTreatment(logId: String)

    @Query("SELECT * FROM diagnosis_logs ORDER BY createdAtMillis DESC")
    fun observeDiagnoses(): Flow<List<DiagnosisLogEntity>>

    @Query("SELECT * FROM diagnosis_logs ORDER BY createdAtMillis DESC")
    suspend fun getDiagnosesOnce(): List<DiagnosisLogEntity>

    @Upsert
    suspend fun upsertDiagnosis(diagnosis: DiagnosisLogEntity)
}

@Database(
    entities = [GardenBedEntity::class, TreatmentLogEntity::class, DiagnosisLogEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class CropTriageDatabase : RoomDatabase() {
    abstract fun dao(): CropTriageDao

    companion object {
        @Volatile
        private var instance: CropTriageDatabase? = null

        fun getInstance(context: Context): CropTriageDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CropTriageDatabase::class.java,
                    "crop_triage.db",
                ).build().also { instance = it }
            }
    }
}
