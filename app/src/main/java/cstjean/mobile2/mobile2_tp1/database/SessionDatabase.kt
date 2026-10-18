package cstjean.mobile2.mobile2_tp1.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cstjean.mobile2.mobile2_tp1.database.dao.SessionDao
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity

@Database(
    entities = [SessionEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(SessionTypeConverters::class)
abstract class SessionDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    companion object {
        @Volatile
        private var INSTANCE: SessionDatabase? = null

        fun getInstance(context: Context): SessionDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    SessionDatabase::class.java,
                    "sessions_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
