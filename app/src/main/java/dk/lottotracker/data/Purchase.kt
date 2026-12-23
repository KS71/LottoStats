package dk.lottotracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Et enkelt køb eller en lotteri-hændelse.
 *
 * [category] er "Lotto" eller "Lotteri" (se CATEGORY_LOTTO/CATEGORY_LOTTERI).
 *
 * Lotto: [club] er navnet på klubben, [won] == null betyder "afventer resultat",
 * en værdi (også 0.0 = tabt) betyder at købet er gjort op.
 *
 * Lotteri: der findes ingen klub og ingen "afventer". [club] er tom streng ("").
 * En betaling er en række med price > 0 og won = 0.0 (færdig med det samme).
 * En gevinst er en separat række med price = 0.0 og won = beløbet.
 * Statistik lægger blot alle price'r og won'er sammen pr. lotteri (game).
 */
@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String = "Lotto",
    val game: String,
    val club: String,
    val price: Double,
    val timestamp: Long,
    val won: Double? = null
) : java.io.Serializable {
    val isResolved: Boolean get() = won != null
}
