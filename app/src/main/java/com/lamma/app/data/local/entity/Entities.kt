package com.lamma.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "players", indices = [Index(value = ["name"], unique = true)])
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameType: String,
    val rulesJson: String,
    val player0Name: String,
    val player1Name: String,
    val player2Name: String,
    val player3Name: String,
    val startingSeat: Int = 0,
    val currentKingdom: Int = 0,
    val seat0Total: Int = 0,
    val seat1Total: Int = 0,
    val seat2Total: Int = 0,
    val seat3Total: Int = 0,
    val teamATotal: Int = 0,
    val teamBTotal: Int = 0,
    val isFinished: Boolean = false,
    val winnerLabel: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun playerNames(): List<String> = listOf(player0Name, player1Name, player2Name, player3Name)
    fun seatTotals(): List<Int> = listOf(seat0Total, seat1Total, seat2Total, seat3Total)
}

@Serializable
@Entity(
    tableName = "rounds",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class RoundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val roundNumber: Int,
    val kingdomIndex: Int = 0,
    val contractOrBidLabel: String = "",
    val payloadJson: String = "",
    val seat0Delta: Int = 0,
    val seat1Delta: Int = 0,
    val seat2Delta: Int = 0,
    val seat3Delta: Int = 0,
    val teamADelta: Int = 0,
    val teamBDelta: Int = 0,
    val isKaboot: Boolean = false,
    val isManualOverride: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun seatDeltas(): List<Int> = listOf(seat0Delta, seat1Delta, seat2Delta, seat3Delta)
}

@Serializable
@Entity(
    tableName = "audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val action: String,
    val detail: String,
    val createdAt: Long = System.currentTimeMillis()
)
