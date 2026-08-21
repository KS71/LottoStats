package dk.lottotracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Insert
    suspend fun insert(purchase: Purchase): Long

    @Update
    suspend fun update(purchase: Purchase)

    @Delete
    suspend fun delete(purchase: Purchase)

    @Query("SELECT * FROM purchases ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Purchase>>

    @Query("SELECT * FROM purchases ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<Purchase>

    @Query("SELECT DISTINCT club FROM purchases WHERE club != '' ORDER BY club")
    fun getClubs(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM purchases")
    suspend fun count(): Int

    @Query("DELETE FROM purchases")
    suspend fun deleteAll()

    @Query("UPDATE purchases SET game = :newName WHERE game = :oldName")
    suspend fun renameGame(oldName: String, newName: String)

    @Query("UPDATE purchases SET club = :newName WHERE club = :oldName")
    suspend fun renameClub(oldName: String, newName: String)
}
