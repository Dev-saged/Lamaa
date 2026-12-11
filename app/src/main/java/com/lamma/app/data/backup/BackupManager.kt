package com.lamma.app.data.backup

import androidx.room.withTransaction
import com.lamma.app.data.local.LammaDatabase
import com.lamma.app.data.local.entity.AuditLogEntity
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LammaBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val players: List<PlayerEntity>,
    val sessions: List<SessionEntity>,
    val rounds: List<RoundEntity>,
    val auditLogs: List<AuditLogEntity>
)

class BackupManager(private val db: LammaDatabase) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToJson(): String {
        val payload = LammaBackupPayload(
            players = db.playerDao().getAll(),
            sessions = db.sessionDao().getAll(),
            rounds = db.roundDao().getAll(),
            auditLogs = db.auditLogDao().getAll()
        )
        return json.encodeToString(payload)
    }

    suspend fun importFromJson(rawJson: String): Result<Int> = runCatching {
        val payload = json.decodeFromString<LammaBackupPayload>(rawJson)
        db.withTransaction {
            db.auditLogDao().clearAll()
            db.roundDao().clearAll()
            db.sessionDao().clearAll()
            db.playerDao().clearAll()

            payload.players.forEach { db.playerDao().insertIgnore(it) }
            payload.sessions.forEach { db.sessionDao().insert(it) }
            payload.rounds.forEach { db.roundDao().insert(it) }
            payload.auditLogs.forEach { db.auditLogDao().insert(it) }
        }
        payload.sessions.size
    }
}
