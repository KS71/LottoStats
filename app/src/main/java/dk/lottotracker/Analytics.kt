package dk.lottotracker

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Valgfri, anonym brugsstatistik via Firebase Analytics.
 *
 * Indsamlingen er slået fra i manifestet og startes først, når brugeren selv har sagt ja.
 * Der logges aldrig beløb, navne på spil/lotterier/klubber eller andre indtastede data —
 * kun hvilke skærme og handlinger der bruges.
 */
object Analytics {
    private const val PREFS = "lotto_settings"
    private const val KEY_CONSENT = "analytics_consent"
    private const val KEY_ASKED = "analytics_asked"

    private var firebase: FirebaseAnalytics? = null

    fun init(context: Context) {
        val app = context.applicationContext
        firebase = FirebaseAnalytics.getInstance(app)
        firebase?.setAnalyticsCollectionEnabled(isEnabled(app))
    }

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_CONSENT, false)

    /** Er brugeren blevet spurgt endnu? Bruges til den ene gang-dialog ved første start. */
    fun hasAsked(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ASKED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_CONSENT, enabled)
            .putBoolean(KEY_ASKED, true)
            .apply()
        firebase?.setAnalyticsCollectionEnabled(enabled)
    }

    fun logScreen(route: String) {
        log(FirebaseAnalytics.Event.SCREEN_VIEW, FirebaseAnalytics.Param.SCREEN_NAME to route)
    }

    fun log(event: String, vararg params: Pair<String, String>) {
        val bundle = Bundle().apply { params.forEach { (k, v) -> putString(k, v) } }
        firebase?.logEvent(event, bundle)
    }
}
