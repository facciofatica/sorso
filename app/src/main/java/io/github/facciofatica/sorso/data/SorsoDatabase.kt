package io.github.facciofatica.sorso.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Sip::class, GoalChange::class, CustomDrink::class],
    version = 4,
    exportSchema = true,
    // 1 -> 2: sips know what was drunk (water for every older sip).
    // 3 -> 4: the user's own drinks.
    autoMigrations = [androidx.room.AutoMigration(from = 1, to = 2), androidx.room.AutoMigration(from = 3, to = 4)],
)
abstract class SorsoDatabase : RoomDatabase() {
    abstract fun dao(): SorsoDao

    companion object {
        fun open(context: Context): SorsoDatabase =
            Room.databaseBuilder(context, SorsoDatabase::class.java, "sorso.db").addMigrations(MIGRATION_2_3).build()

        /** 2 -> 3: sips keep what they added to the day. Older sips added all of it. */
        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sips ADD COLUMN counted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE sips SET counted = ml")
            }
        }
    }
}
