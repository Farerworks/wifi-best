package io.github.farerworks.wifibest.history

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * One record of one network: a speed test, a stability summary from a visit, or both.
 *
 * There is deliberately no location column: the app never collects GPS or location data. The
 * [fingerprint] lists nearby access points and their signal, which the app uses only to tell
 * whether a later visit is at the same place or seat; it stays on the phone.
 */
@Entity(tableName = "measurements", indices = [Index("ssid"), Index("measuredAtEpochMs")])
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ssid: String,
    val bssid: String,
    val measuredAtEpochMs: Long,
    /** Null when the download part failed, or for a stability-only record. */
    val downloadMbps: Double?,
    /** Null when the latency part failed, or for a stability-only record. */
    val pingMs: Int?,
    // Added in version 2.
    val fingerprint: String? = null,
    val stabilitySamples: Int? = null,
    val stabilityWindowMs: Long? = null,
    val lossRate: Double? = null,
    val jitterMs: Double? = null,
    val rssiStdDb: Double? = null,
    val drops: Int? = null,
)

@Dao
interface MeasurementDao {
    @Insert
    suspend fun insert(measurement: MeasurementEntity): Long

    /** The newest speed test for every SSID. Stability-only records are skipped. */
    @Query(
        """
        SELECT * FROM measurements AS m
        WHERE m.downloadMbps IS NOT NULL
          AND m.measuredAtEpochMs = (
            SELECT MAX(measuredAtEpochMs) FROM measurements WHERE ssid = m.ssid AND downloadMbps IS NOT NULL
          )
        """,
    )
    fun latestSpeedPerSsid(): Flow<List<MeasurementEntity>>

    /** Records with a fingerprint since [sinceEpochMs], newest first, for matching places and seats. */
    @Query("SELECT * FROM measurements WHERE fingerprint IS NOT NULL AND measuredAtEpochMs >= :sinceEpochMs ORDER BY measuredAtEpochMs DESC")
    fun withFingerprintSince(sinceEpochMs: Long): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE ssid = :ssid ORDER BY measuredAtEpochMs DESC")
    fun forSsid(ssid: String): Flow<List<MeasurementEntity>>

    @Query("DELETE FROM measurements")
    suspend fun clear()
}

@Database(
    entities = [MeasurementEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun measurements(): MeasurementDao

    companion object {
        @Volatile private var instance: HistoryDatabase? = null

        fun get(context: Context): HistoryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HistoryDatabase::class.java, "history.db")
                .build()
                .also { instance = it }
        }
    }
}
