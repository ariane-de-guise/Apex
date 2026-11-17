package cstjean.mobile2.mobile2_tp1.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 3 : les champs du formulaire (titre, type, lieu, extérieur,
 * intensité, note) passent du 1er exercice de chaque séance à la table
 * `sessions`. Ce 1er exercice est ensuite retiré : la table `exercises` ne
 * contient plus que les exercices MoveBase.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE `sessions_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, `type` TEXT NOT NULL, `place` TEXT NOT NULL, " +
                "`isOutside` INTEGER NOT NULL, `intensity` INTEGER NOT NULL, `note` TEXT NOT NULL, " +
                "`completed` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL)"
        )
        db.execSQL(
            "INSERT INTO `sessions_new` SELECT s.id, COALESCE(e.title, ''), COALESCE(e.type, 'COURSE'), " +
                "COALESCE(e.place, ''), COALESCE(e.isOutside, 0), COALESCE(e.intensity, 0), " +
                "COALESCE(e.note, ''), s.completed, s.isFavorite " +
                "FROM `sessions` s LEFT JOIN `exercises` e " +
                "ON e.id = (SELECT MIN(id) FROM `exercises` WHERE sessionId = s.id)"
        )

        // Copie temporaire (sans clé étrangère) des exercices MoveBase, pour que la
        // suppression de l'ancienne table `sessions` ne les efface pas en cascade
        db.execSQL(
            "CREATE TABLE `exercises_tmp` AS SELECT id, sessionId, title, moveBaseId, category, " +
                "equipment, target, muscleGroup, secondaryMuscles, instructionSteps, imageUrl, gifUrl, " +
                "sets, reps, load, completed FROM `exercises` " +
                "WHERE id NOT IN (SELECT MIN(id) FROM `exercises` GROUP BY sessionId)"
        )
        db.execSQL("DROP TABLE `exercises`")
        db.execSQL("DROP TABLE `sessions`")
        db.execSQL("ALTER TABLE `sessions_new` RENAME TO `sessions`")

        db.execSQL(
            "CREATE TABLE `exercises` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`sessionId` INTEGER NOT NULL, `title` TEXT NOT NULL, `moveBaseId` TEXT, " +
                "`category` TEXT, `equipment` TEXT, `target` TEXT, `muscleGroup` TEXT, " +
                "`secondaryMuscles` TEXT NOT NULL, `instructionSteps` TEXT NOT NULL, " +
                "`imageUrl` TEXT, `gifUrl` TEXT, `sets` INTEGER, `reps` INTEGER, `load` REAL, " +
                "`completed` INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL("INSERT INTO `exercises` SELECT * FROM `exercises_tmp`")
        db.execSQL("DROP TABLE `exercises_tmp`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_exercises_sessionId` ON `exercises` (`sessionId`)")

        db.execSQL("ALTER TABLE `sessions` ADD COLUMN `scheduledAt` TEXT")
        db.execSQL("ALTER TABLE `sessions` ADD COLUMN `isReminderEnabled` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `sessions` ADD COLUMN `isReminderSent` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `sessions` ADD COLUMN `distanceMeters` REAL")
        db.execSQL("ALTER TABLE `sessions` ADD COLUMN `duration` INTEGER")
    }
}
