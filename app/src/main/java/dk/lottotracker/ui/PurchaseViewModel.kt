package dk.lottotracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dk.lottotracker.data.AppDatabase
import dk.lottotracker.data.Purchase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class PurchaseViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.getInstance(app).purchaseDao()
    private val prefs = app.getSharedPreferences("lotto_settings", Context.MODE_PRIVATE)

    val purchases: StateFlow<List<Purchase>> =
        dao.getAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _customGames = MutableStateFlow(prefs.getStringSet("custom_games", emptySet())?.toList() ?: emptyList())
    private val _customLotterier = MutableStateFlow(prefs.getStringSet("custom_lotterier", emptySet())?.toList() ?: emptyList())
    private val _customSkrabelodder = MutableStateFlow(prefs.getStringSet("custom_skrabelodder", emptySet())?.toList() ?: emptyList())
    private val _customTips = MutableStateFlow(prefs.getStringSet("custom_tips", emptySet())?.toList() ?: emptyList())
    private val _customClubs = MutableStateFlow(prefs.getStringSet("custom_clubs", emptySet())?.toList() ?: emptyList())

    /**
     * Navne brugeren har fjernet fra listerne. Standardnavnene er hardkodede og kan
     * ikke slettes fra selve listen, så i stedet husker vi hvilke der skal skjules.
     * Eventuelle køb med navnet bevares — kun valgmuligheden forsvinder.
     */
    private val _hiddenGames = MutableStateFlow(prefs.getStringSet("hidden_games", emptySet()) ?: emptySet())
    private val _hiddenLotterier = MutableStateFlow(prefs.getStringSet("hidden_lotterier", emptySet()) ?: emptySet())
    private val _hiddenSkrabelodder = MutableStateFlow(prefs.getStringSet("hidden_skrabelodder", emptySet()) ?: emptySet())
    private val _hiddenTips = MutableStateFlow(prefs.getStringSet("hidden_tips", emptySet()) ?: emptySet())
    private val _hiddenClubs = MutableStateFlow(prefs.getStringSet("hidden_clubs", emptySet()) ?: emptySet())

    val customGames: StateFlow<List<String>> = _customGames
    val customLotterier: StateFlow<List<String>> = _customLotterier
    val customSkrabelodder: StateFlow<List<String>> = _customSkrabelodder
    val customTips: StateFlow<List<String>> = _customTips
    val customClubs: StateFlow<List<String>> = _customClubs

    /**
     * Til/fra for de dele af appen man måske slet ikke bruger. Slås en funktion fra,
     * skjules den i hele appen og tælles ikke med i statistikken — men intet slettes.
     * Slår man den til igen, er alle gamle køb der stadig.
     */
    private val _clubsEnabled = MutableStateFlow(prefs.getBoolean("clubs_enabled", true))
    val clubsEnabled: StateFlow<Boolean> = _clubsEnabled

    private val _lotterierEnabled = MutableStateFlow(prefs.getBoolean("lotterier_enabled", true))
    val lotterierEnabled: StateFlow<Boolean> = _lotterierEnabled

    private val _skrabelodderEnabled = MutableStateFlow(prefs.getBoolean("skrabelodder_enabled", true))
    val skrabelodderEnabled: StateFlow<Boolean> = _skrabelodderEnabled

    private val _tipsEnabled = MutableStateFlow(prefs.getBoolean("tips_enabled", true))
    val tipsEnabled: StateFlow<Boolean> = _tipsEnabled

    fun setClubsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("clubs_enabled", enabled).apply()
        _clubsEnabled.value = enabled
    }

    fun setLotterierEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("lotterier_enabled", enabled).apply()
        _lotterierEnabled.value = enabled
    }

    fun setSkrabelodderEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("skrabelodder_enabled", enabled).apply()
        _skrabelodderEnabled.value = enabled
    }

    fun setTipsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("tips_enabled", enabled).apply()
        _tipsEnabled.value = enabled
    }

    private val _lastBackupTime = MutableStateFlow(prefs.getLong("last_backup_time", 0L))
    val lastBackupTime: StateFlow<Long> = _lastBackupTime

    private val _lastBackupCount = MutableStateFlow(prefs.getInt("last_backup_count", 0))
    val lastBackupCount: StateFlow<Int> = _lastBackupCount

    /** Alle lotto-spil (Standard + Custom), minus dem brugeren har fjernet. */
    val availableGames: StateFlow<List<String>> = combine(
        _customGames,
        _hiddenGames
    ) { custom, hidden ->
        (GAMES + custom).distinct().filterNot { it in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GAMES)

    /** Alle lotterier (Standard + Custom), minus dem brugeren har fjernet. */
    val availableLotterier: StateFlow<List<String>> = combine(
        _customLotterier,
        _hiddenLotterier
    ) { custom, hidden ->
        (DEFAULT_LOTTERIER + custom).distinct().filterNot { it in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DEFAULT_LOTTERIER)

    /** Alle skrabelod-typer (Standard + Custom), minus dem brugeren har fjernet. */
    val availableSkrabelodder: StateFlow<List<String>> = combine(
        _customSkrabelodder,
        _hiddenSkrabelodder
    ) { custom, hidden ->
        (DEFAULT_SKRABELODDER + custom).distinct().filterNot { it in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DEFAULT_SKRABELODDER)

    /** Alle tipskuponer (Standard + Custom), minus dem brugeren har fjernet. */
    val availableTips: StateFlow<List<String>> = combine(
        _customTips,
        _hiddenTips
    ) { custom, hidden ->
        (DEFAULT_TIPS + custom).distinct().filterNot { it in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DEFAULT_TIPS)

    /** Klubber fra data + custom, minus dem brugeren har fjernet. */
    val availableClubs: StateFlow<List<String>> = combine(
        dao.getClubs(),
        _customClubs,
        _hiddenClubs
    ) { dbClubs, custom, hidden ->
        (custom + dbClubs).distinct().filterNot { it in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Lokal automatisk sikkerhedskopi (ligger i appens egen mappe på telefonen). */
    private val autoBackupFile = File(app.filesDir, "auto_backup.json")

    init {
        initData()
        startAutoBackup()
    }

    /**
     * Ved opstart: er databasen tom, gendannes den fra den automatiske lokale
     * backup, hvis der findes en. Ellers starter appen tom — nye brugere skal
     * naturligvis ikke have fremmede køb. Alt i try/catch så det aldrig kan
     * crashe appen.
     */
    private fun initData() {
        viewModelScope.launch {
            try {
                if (dao.count() == 0) {
                    restoreFromAutoBackup()
                }
            } catch (_: Exception) {
                // Må aldrig kunne lukke appen ned.
            }
        }
    }

    /**
     * Skriver løbende en lokal sikkerhedskopi af alle køb til telefonens app-mappe.
     * Skrives kun når der ER data, så en midlertidigt tom database aldrig kan
     * overskrive en god backup. Netværk er ikke involveret — alt er lokalt.
     */
    @OptIn(FlowPreview::class)
    private fun startAutoBackup() {
        viewModelScope.launch {
            purchases.debounce(1500).collect { list ->
                if (list.isNotEmpty()) writeAutoBackup(list)
            }
        }
    }

    private suspend fun writeAutoBackup(list: List<Purchase>) = withContext(Dispatchers.IO) {
        try {
            val tmp = File(autoBackupFile.parentFile, "auto_backup.tmp")
            tmp.writeText(listToJson(list))
            tmp.copyTo(autoBackupFile, overwrite = true)
            tmp.delete()
        } catch (_: Exception) {
            // En fejlet backup må aldrig påvirke appen.
        }
    }

    private suspend fun restoreFromAutoBackup(): Boolean {
        return try {
            if (!autoBackupFile.exists()) return false
            val json = withContext(Dispatchers.IO) { autoBackupFile.readText() }
            val arr = JSONArray(json)
            if (arr.length() == 0) return false
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                dao.insert(
                    Purchase(
                        category = obj.optString("category", "Lotto"),
                        game = obj.getString("game"),
                        club = obj.getString("club"),
                        price = obj.getDouble("price"),
                        timestamp = obj.getLong("timestamp"),
                        won = if (obj.isNull("won")) null else obj.getDouble("won")
                    )
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    // ─── Spil, lotterier og klubber ────────────────────────────────
    //
    // Fælles mønster: standardnavnene er hardkodede, så de kan ikke fjernes fra
    // listen. I stedet gemmes de i en "skjult"-liste. Egne navne fjernes helt.
    // Omdøbning skjuler det gamle navn, tilføjer det nye som eget navn, og
    // opdaterer navnet på alle eksisterende køb — så det virker ens uanset
    // om der er tale om et standardnavn eller et navn brugeren selv har lavet.

    private fun saveGames(custom: List<String>, hidden: Set<String>) {
        prefs.edit()
            .putStringSet("custom_games", custom.toSet())
            .putStringSet("hidden_games", hidden)
            .apply()
        _customGames.value = custom
        _hiddenGames.value = hidden
    }

    private fun saveLotterier(custom: List<String>, hidden: Set<String>) {
        prefs.edit()
            .putStringSet("custom_lotterier", custom.toSet())
            .putStringSet("hidden_lotterier", hidden)
            .apply()
        _customLotterier.value = custom
        _hiddenLotterier.value = hidden
    }

    private fun saveSkrabelodder(custom: List<String>, hidden: Set<String>) {
        prefs.edit()
            .putStringSet("custom_skrabelodder", custom.toSet())
            .putStringSet("hidden_skrabelodder", hidden)
            .apply()
        _customSkrabelodder.value = custom
        _hiddenSkrabelodder.value = hidden
    }

    private fun saveTips(custom: List<String>, hidden: Set<String>) {
        prefs.edit()
            .putStringSet("custom_tips", custom.toSet())
            .putStringSet("hidden_tips", hidden)
            .apply()
        _customTips.value = custom
        _hiddenTips.value = hidden
    }

    private fun saveClubs(custom: List<String>, hidden: Set<String>) {
        prefs.edit()
            .putStringSet("custom_clubs", custom.toSet())
            .putStringSet("hidden_clubs", hidden)
            .apply()
        _customClubs.value = custom
        _hiddenClubs.value = hidden
    }

    fun addCustomGame(game: String) {
        val trimmed = game.trim()
        if (trimmed.isBlank()) return
        // Var navnet skjult, dukker det bare op igen.
        val hidden = _hiddenGames.value - trimmed
        val custom = if (GAMES.contains(trimmed) || _customGames.value.contains(trimmed)) {
            _customGames.value
        } else {
            _customGames.value + trimmed
        }
        saveGames(custom, hidden)
    }

    /** Fjerner navnet fra listen. Eksisterende køb med navnet bevares. */
    fun deleteGame(game: String) {
        saveGames(_customGames.value - game, _hiddenGames.value + game)
    }

    fun renameGame(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isBlank() || oldName == trimmedNew) return

        val custom = (_customGames.value - oldName)
            .let { if (GAMES.contains(trimmedNew) || it.contains(trimmedNew)) it else it + trimmedNew }
        val hidden = (_hiddenGames.value - trimmedNew)
            .let { if (GAMES.contains(oldName)) it + oldName else it }
        saveGames(custom, hidden)

        viewModelScope.launch { dao.renameGame(oldName, trimmedNew) }
    }

    fun addCustomLotteri(lotteri: String) {
        val trimmed = lotteri.trim()
        if (trimmed.isBlank()) return
        val hidden = _hiddenLotterier.value - trimmed
        val custom = if (DEFAULT_LOTTERIER.contains(trimmed) || _customLotterier.value.contains(trimmed)) {
            _customLotterier.value
        } else {
            _customLotterier.value + trimmed
        }
        saveLotterier(custom, hidden)
    }

    fun deleteLotteri(lotteri: String) {
        saveLotterier(_customLotterier.value - lotteri, _hiddenLotterier.value + lotteri)
    }

    fun renameLotteri(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isBlank() || oldName == trimmedNew) return

        val custom = (_customLotterier.value - oldName)
            .let { if (DEFAULT_LOTTERIER.contains(trimmedNew) || it.contains(trimmedNew)) it else it + trimmedNew }
        val hidden = (_hiddenLotterier.value - trimmedNew)
            .let { if (DEFAULT_LOTTERIER.contains(oldName)) it + oldName else it }
        saveLotterier(custom, hidden)

        viewModelScope.launch { dao.renameGame(oldName, trimmedNew) }
    }

    fun addCustomSkrabelod(skrabelod: String) {
        val trimmed = skrabelod.trim()
        if (trimmed.isBlank()) return
        val hidden = _hiddenSkrabelodder.value - trimmed
        val custom = if (DEFAULT_SKRABELODDER.contains(trimmed) || _customSkrabelodder.value.contains(trimmed)) {
            _customSkrabelodder.value
        } else {
            _customSkrabelodder.value + trimmed
        }
        saveSkrabelodder(custom, hidden)
    }

    fun deleteSkrabelod(skrabelod: String) {
        saveSkrabelodder(_customSkrabelodder.value - skrabelod, _hiddenSkrabelodder.value + skrabelod)
    }

    fun renameSkrabelod(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isBlank() || oldName == trimmedNew) return

        val custom = (_customSkrabelodder.value - oldName)
            .let { if (DEFAULT_SKRABELODDER.contains(trimmedNew) || it.contains(trimmedNew)) it else it + trimmedNew }
        val hidden = (_hiddenSkrabelodder.value - trimmedNew)
            .let { if (DEFAULT_SKRABELODDER.contains(oldName)) it + oldName else it }
        saveSkrabelodder(custom, hidden)

        viewModelScope.launch { dao.renameGame(oldName, trimmedNew) }
    }

    fun addCustomTips(tips: String) {
        val trimmed = tips.trim()
        if (trimmed.isBlank()) return
        val hidden = _hiddenTips.value - trimmed
        val custom = if (DEFAULT_TIPS.contains(trimmed) || _customTips.value.contains(trimmed)) {
            _customTips.value
        } else {
            _customTips.value + trimmed
        }
        saveTips(custom, hidden)
    }

    fun deleteTips(tips: String) {
        saveTips(_customTips.value - tips, _hiddenTips.value + tips)
    }

    fun renameTips(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isBlank() || oldName == trimmedNew) return

        val custom = (_customTips.value - oldName)
            .let { if (DEFAULT_TIPS.contains(trimmedNew) || it.contains(trimmedNew)) it else it + trimmedNew }
        val hidden = (_hiddenTips.value - trimmedNew)
            .let { if (DEFAULT_TIPS.contains(oldName)) it + oldName else it }
        saveTips(custom, hidden)

        viewModelScope.launch { dao.renameGame(oldName, trimmedNew) }
    }

    fun addCustomClub(club: String) {
        val trimmed = club.trim()
        if (trimmed.isBlank()) return
        val hidden = _hiddenClubs.value - trimmed
        val custom = if (_customClubs.value.contains(trimmed)) {
            _customClubs.value
        } else {
            _customClubs.value + trimmed
        }
        saveClubs(custom, hidden)
    }

    fun deleteClub(club: String) {
        saveClubs(_customClubs.value - club, _hiddenClubs.value + club)
    }

    fun renameClub(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isBlank() || oldName == trimmedNew) return

        val custom = (_customClubs.value - oldName)
            .let { if (it.contains(trimmedNew)) it else it + trimmedNew }
        val hidden = _hiddenClubs.value - trimmedNew
        saveClubs(custom, hidden)

        viewModelScope.launch { dao.renameClub(oldName, trimmedNew) }
    }

    fun addPurchase(club: String, game: String, price: Double, timestamp: Long) {
        // Skriver man en klub ind som tidligere er fjernet, skal den ikke forblive skjult.
        val trimmedClub = club.trim()
        if (trimmedClub in _hiddenClubs.value) {
            saveClubs(_customClubs.value, _hiddenClubs.value - trimmedClub)
        }
        dk.lottotracker.Analytics.log("add_purchase", "category" to "lotto")
        viewModelScope.launch {
            dao.insert(
                Purchase(
                    category = CATEGORY_LOTTO,
                    game = game,
                    club = club.trim(),
                    price = price,
                    timestamp = timestamp
                )
            )
        }
    }

    /**
     * Ny tipskupon. Kampene spilles efter købet, så gevinsten står åben indtil
     * resultatet tastes ind - ligesom lotto. Tips spilles uden klub.
     */
    fun addTipsPurchase(tips: String, price: Double, timestamp: Long) {
        dk.lottotracker.Analytics.log("add_purchase", "category" to "tips")
        viewModelScope.launch {
            dao.insert(
                Purchase(
                    category = CATEGORY_TIPS,
                    game = tips,
                    club = "",
                    price = price,
                    timestamp = timestamp
                )
            )
        }
    }

    /**
     * Nyt skrabelod. Køb og resultat sker samtidig, så gevinsten gemmes med det
     * samme — 0 kr betyder at loddet ikke gav noget. Der findes ingen "afventer".
     */
    fun addScratchCard(type: String, price: Double, won: Double, timestamp: Long) {
        dk.lottotracker.Analytics.log("add_purchase", "category" to "scratch_card")
        viewModelScope.launch {
            dao.insert(
                Purchase(
                    category = CATEGORY_SKRABELOD,
                    game = type,
                    club = "",
                    price = price,
                    timestamp = timestamp,
                    won = won
                )
            )
        }
    }

    /** Ny lotteri-betaling. Gemmes med det samme, færdig — der findes ingen "afventer" for lotterier. */
    fun addLotteryPayment(lotteri: String, price: Double, timestamp: Long) {
        dk.lottotracker.Analytics.log("add_purchase", "category" to "lottery_payment")
        viewModelScope.launch {
            dao.insert(
                Purchase(
                    category = CATEGORY_LOTTERI,
                    game = lotteri,
                    club = "",
                    price = price,
                    timestamp = timestamp,
                    won = 0.0
                )
            )
        }
    }

    /** Ny lotteri-gevinst. Uafhængig af en bestemt betaling — bare knyttet til lotteriet. */
    fun addLotteryWin(lotteri: String, amount: Double, timestamp: Long = System.currentTimeMillis()) {
        dk.lottotracker.Analytics.log("add_purchase", "category" to "lottery_win")
        viewModelScope.launch {
            dao.insert(
                Purchase(
                    category = CATEGORY_LOTTERI,
                    game = lotteri,
                    club = "",
                    price = 0.0,
                    timestamp = timestamp,
                    won = amount
                )
            )
        }
    }

    /** Sæt resultat: et beløb (0.0 = tabt), eller null for at nulstille til "afventer". */
    fun setResult(purchase: Purchase, won: Double?) {
        viewModelScope.launch { dao.update(purchase.copy(won = won)) }
    }

    fun delete(purchase: Purchase) {
        viewModelScope.launch { dao.delete(purchase) }
    }

    /** Generel opdatering — bruges til at rette en lotteri-betaling eller -gevinst. */
    fun updatePurchase(purchase: Purchase) {
        viewModelScope.launch { dao.update(purchase) }
    }

    // ─── Backup / Restore ──────────────────────────────────────────

    /** Byg en JSON-streng ud fra en liste af køb (fælles format for backup og eksport). */
    private fun listToJson(list: List<Purchase>): String {
        val arr = JSONArray()
        for (p in list) {
            arr.put(JSONObject().apply {
                put("category", p.category)
                put("game", p.game)
                put("club", p.club)
                put("price", p.price)
                put("timestamp", p.timestamp)
                if (p.won != null) put("won", p.won) else put("won", JSONObject.NULL)
            })
        }
        return arr.toString(2)
    }

    /** Eksportér alle køb som en JSON-streng. */
    suspend fun exportAsJson(): String = listToJson(dao.getAllOnce())

    /** Kaldes når UI har gemt backup'en med succes. */
    fun markBackupTaken(count: Int) {
        val now = System.currentTimeMillis()
        prefs.edit()
            .putLong("last_backup_time", now)
            .putInt("last_backup_count", count)
            .apply()
        _lastBackupTime.value = now
        _lastBackupCount.value = count
    }

    /** Importér køb fra JSON — sletter alle eksisterende køb først. */
    fun importFromJson(json: String): Result<Int> {
        return try {
            val arr = JSONArray(json)
            val purchases = mutableListOf<Purchase>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                purchases.add(
                    Purchase(
                        category = obj.optString("category", "Lotto"),
                        game = obj.getString("game"),
                        club = obj.getString("club"),
                        price = obj.getDouble("price"),
                        timestamp = obj.getLong("timestamp"),
                        won = if (obj.isNull("won")) null else obj.getDouble("won")
                    )
                )
            }
            viewModelScope.launch {
                dao.deleteAll()
                purchases.forEach { dao.insert(it) }
            }
            Result.success(purchases.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

