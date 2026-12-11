package com.lamma.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lamma.app.data.local.entity.AuditLogEntity
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY name ASC")
    fun observeAll(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players ORDER BY name ASC")
    suspend fun getAll(): List<PlayerEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(player: PlayerEntity): Long

    @Delete
    suspend fun delete(player: PlayerEntity)

    @Query("DELETE FROM players")
    suspend fun clearAll()
}

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions ORDER BY updatedAt DESC")
    suspend fun getAll(): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE isFinished = 0 ORDER BY updatedAt DESC LIMIT 1")
    fun observeLatestActive(): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    fun observeById(sessionId: Long): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getById(sessionId: Long): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity): Long

    @Update
    suspend fun update(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)

    @Query("DELETE FROM sessions")
    suspend fun clearAll()
}

@Dao
interface RoundDao {
    @Query("SELECT * FROM rounds WHERE sessionId = :sessionId ORDER BY roundNumber ASC")
    fun observeForSession(sessionId: Long): Flow<List<RoundEntity>>

    @Query("SELECT * FROM rounds WHERE sessionId = :sessionId ORDER BY roundNumber ASC")
    suspend fun getForSession(sessionId: Long): List<RoundEntity>

    @Query("SELECT * FROM rounds ORDER BY id ASC")
    suspend fun getAll(): List<RoundEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(round: RoundEntity): Long

    @Update
    suspend fun update(round: RoundEntity)

    @Delete
    suspend fun delete(round: RoundEntity)

    @Query("DELETE FROM rounds")
    suspend fun clearAll()
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs WHERE sessionId = :sessionId ORDER BY createdAt DESC")
    fun observeForSession(sessionId: Long): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs ORDER BY id ASC")
    suspend fun getAll(): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AuditLogEntity): Long

    @Query("DELETE FROM audit_logs")
    suspend fun clearAll()
}
