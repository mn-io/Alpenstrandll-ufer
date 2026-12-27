package net.mnio.alpenstrandlaufer.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirplaneSessionDao {
    @Insert
    suspend fun insert(session: AirplaneSession)

    @Query("SELECT * FROM airplane_sessions ORDER BY id DESC")
    fun getAll(): Flow<List<AirplaneSession>>

    @Delete
    suspend fun delete(session: AirplaneSession)
}
