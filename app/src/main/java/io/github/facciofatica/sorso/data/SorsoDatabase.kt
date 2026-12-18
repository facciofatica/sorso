package io.github.facciofatica.sorso.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Sip::class, GoalChange::class],
    version = 2,
    exportSchema = true,
    // 1 -> 2: sips know what was drunk (water for every older sip).
    autoMigrations = [androidx.room.AutoMigration(from = 1, to = 2)],
)
abstract class SorsoDatabase : RoomDatabase() {
    abstract fun dao(): SorsoDao

    companion object {
        fun open(context: Context): SorsoDatabase =
            Room.databaseBuilder(context, SorsoDatabase::class.java, "sorso.db").build()
    }
}
