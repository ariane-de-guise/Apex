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

/**
 * Base de données Room de l'application, contenant les séances et leurs exercices.
 */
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

    /** Fournit l'accès aux opérations de persistance des séances. */
    abstract fun sessionDao(): SessionDao

    /** Fournit l'accès aux opérations de persistance des exercices. */
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Retourne l'instance partagée de la base de données, en la créant au besoin.
         *
         * @param context Contexte de l'application utilisé pour ouvrir la base.
         * @return Instance unique de [AppDatabase].
         */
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
