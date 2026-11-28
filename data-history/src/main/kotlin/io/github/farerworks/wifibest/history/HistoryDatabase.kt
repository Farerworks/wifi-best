package io.github.farerworks.wifibest.history

import android.content.Context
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
 * One speed test of one network. There is deliberately no location column: the app never collects
 * GPS or location data.
 */
@Entity(tableName = "measurements", indices = [Index("ssid"), Index("measuredAtEpochMs")])
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ssid: String,
    val bssid: String,
    val measuredAtEpochMs: Long,
    /** Null when the download part failed. */
    val downloadMbps: Double?,
    /** Null when the latency part failed. */
    val pingMs: Int?,
)

@Dao
interface MeasurementDao {
    @Insert
    suspend fun insert(measurement: MeasurementEntity): Long

    /** The newest measurement for every SSID. */
    @Query(
        """
        SELECT * FROM measurements AS m
        WHERE m.measuredAtEpochMs = (SELECT MAX(measuredAtEpochMs) FROM measurements WHERE ssid = m.ssid)
        """,
    )
    fun latestPerSsid(): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE ssid = :ssid ORDER BY measuredAtEpochMs DESC")
    fun forSsid(ssid: String): Flow<List<MeasurementEntity>>

    @Query("DELETE FROM measurements")
    suspend fun clear()
}

@Database(entities = [MeasurementEntity::class], version = 1, exportSchema = true)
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
