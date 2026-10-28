package cstjean.mobile2.mobile2_tp1.database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import cstjean.mobile2.mobile2_tp1.database.dao.ExerciseDao
import cstjean.mobile2.mobile2_tp1.database.dao.SessionDao
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity

@Database(
    entities = [SessionEntity::class, ExerciseEntity::class],
    version = 3,
    autoMigrations = [
        AutoMigration(from = 1, to = 2)
    ],
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
