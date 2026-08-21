package dk.lottotracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Purchase::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun purchaseDao(): PurchaseDao

    companion object {
        /**
         * 1 → 2: tabelstrukturen blev IKKE ændret (versionsnummeret blev blot hævet).
         * En tom migration betyder at dine data bevares i stedet for at blive slettet.
         *
         * Fremtidige ændringer i databasen tilføjes her som MIGRATION_2_3 osv. med
         * konkrete SQL-instruktioner (fx "tilføj en ny kolonne") — så data altid bevares.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Ingen strukturændring — dine køb beholdes uændret.
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lotto.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    // Sletter KUN data hvis man installerer en ÆLDRE version (nedgradering),
                    // hvilket næsten aldrig sker. Ved normale opdateringer bevares data.
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
