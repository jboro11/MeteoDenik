package cz.utb.meteodenik.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import cz.utb.meteodenik.Mesto
import cz.utb.meteodenik.StavPocasi
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "mesta",
    indices = [Index(value = ["nazev"], unique = true)]
)
data class MestoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nazev: String,
    val latitude: Double?,
    val longitude: Double?,
    val teplota: Double? = null,
    val vlhkost: Int? = null,
    val vitr: Double? = null,
    @ColumnInfo(name = "stav_pocasi") val stavPocasi: String? = null,
    @ColumnInfo(name = "cas_mereni") val casMereni: String? = null
)

fun MestoEntity.toDomain(): Mesto = Mesto(
    id = id,
    nazev = nazev,
    latitude = latitude,
    longitude = longitude,
    teplota = teplota,
    vlhkost = vlhkost,
    vitr = vitr,
    stavPocasi = stavPocasi?.let { runCatching { StavPocasi.valueOf(it) }.getOrNull() },
    casMereni = casMereni
)

@Dao
interface MestoDao {
    @Query("SELECT * FROM mesta ORDER BY id ASC")
    fun sledujVse(): Flow<List<MestoEntity>>

    @Query("SELECT * FROM mesta ORDER BY id ASC")
    suspend fun nactiVse(): List<MestoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun vloz(mesto: MestoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun vlozVse(mesta: List<MestoEntity>)

    @Query("DELETE FROM mesta WHERE id = :id")
    suspend fun smaz(id: Int)

    @Query("SELECT COUNT(*) FROM mesta")
    suspend fun pocet(): Int
}

@Database(
    entities = [MestoEntity::class],
    version = 1,
    exportSchema = true
)
abstract class DenikDatabaze : RoomDatabase() {
    abstract fun mestoDao(): MestoDao
}
