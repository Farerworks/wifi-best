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
    // Added in version 4.
    /** Null for older records, or when the upload part failed. */
    val uploadMbps: Double? = null,
    /** Median response time while the download ran, in ms; how the network copes when busy. */
    val loadedPingMs: Int? = null,
)

/** A name the user gave a seat ("창가"), tied to that seat's fingerprint. Added in version 3. */
@Entity(tableName = "seat_labels")
data class SeatLabelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val fingerprint: String,
    val createdAtEpochMs: Long,
)

@Dao
interface SeatLabelDao {
    @Insert
    suspend fun insert(label: SeatLabelEntity): Long

    @Query("UPDATE seat_labels SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("DELETE FROM seat_labels WHERE id = :id")
    suspend fun delete(id: Long)

    /** A seat can have several fingerprints (one per "맞아요"); these act on all of them. */
    @Query("UPDATE seat_labels SET name = :newName WHERE name = :oldName")
    suspend fun renameAll(oldName: String, newName: String)

    @Query("DELETE FROM seat_labels WHERE name = :name")
    suspend fun deleteAll(name: String)

    @Query("SELECT * FROM seat_labels ORDER BY createdAtEpochMs DESC")
    fun all(): Flow<List<SeatLabelEntity>>

    @Query("DELETE FROM seat_labels")
    suspend fun clear()
}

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

    /** Every record, newest first, for the history tab and export. */
    @Query("SELECT * FROM measurements ORDER BY measuredAtEpochMs DESC")
    fun all(): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE ssid = :ssid ORDER BY measuredAtEpochMs DESC")
    fun forSsid(ssid: String): Flow<List<MeasurementEntity>>

    @Query("DELETE FROM measurements")
    suspend fun clear()
}

@Database(
    entities = [MeasurementEntity::class, SeatLabelEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4)],
)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun measurements(): MeasurementDao

    abstract fun seatLabels(): SeatLabelDao

    companion object {
        @Volatile private var instance: HistoryDatabase? = null

        fun get(context: Context): HistoryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HistoryDatabase::class.java, "history.db")
                .build()
                .also { instance = it }
        }
    }
}
