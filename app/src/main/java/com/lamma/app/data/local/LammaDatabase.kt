package com.lamma.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lamma.app.data.local.dao.AuditLogDao
import com.lamma.app.data.local.dao.PlayerDao
import com.lamma.app.data.local.dao.RoundDao
import com.lamma.app.data.local.dao.SessionDao
import com.lamma.app.data.local.entity.AuditLogEntity
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity

@Database(
    entities = [
        PlayerEntity::class,
        SessionEntity::class,
        RoundEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class LammaDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun sessionDao(): SessionDao
    abstract fun roundDao(): RoundDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        private const val DB_NAME = "lamma_offline.db"

        // Future migrations registered here to preserve user data across app updates
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Reserved for future schema upgrades without data loss
            }
        }

        @Volatile
        private var INSTANCE: LammaDatabase? = null

        fun getInstance(context: Context): LammaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LammaDatabase::class.java,
                    DB_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
