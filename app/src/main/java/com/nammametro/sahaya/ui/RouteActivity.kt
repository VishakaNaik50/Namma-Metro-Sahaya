package com.nammametro.sahaya.ui

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.edit
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.data.RouteResult
import com.nammametro.sahaya.utils.LocaleHelper
import com.nammametro.sahaya.utils.PathFinder
import com.nammametro.sahaya.utils.RouteGuideBuilder
import java.util.Locale

class RouteActivity : BaseLocalizedActivity(), TextToSpeech.OnInitListener {
    private lateinit var repository: MetroRepository
    private lateinit var languageCode: String
    private var routeResult: RouteResult? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var fromId = ""
    private var toId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MetroRepository.getInstance(this)
        languageCode = LocaleHelper.currentLanguage(this)
        tts = TextToSpeech(this, this)
        fromId = intent.getStringExtra(EXTRA_FROM_ID).orEmpty()
        toId = intent.getStringExtra(EXTRA_TO_ID).orEmpty()
        routeResult = PathFinder(repository.stations, repository.connections).shortestRoute(fromId, toId)
        val result = routeResult
        if (result == null) {
            Toast.makeText(this, R.string.route_not_found, Toast.LENGTH_LONG).show()
            finish()
            return
        }
        buildUi(result)
    }

    private fun buildUi(result: RouteResult) {
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.route_summary))
            val summary = bodyCard("", 22f).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(Color.rgb(250, 239, 255), Color.rgb(235, 249, 238))
                ).apply {
                    cornerRadius = dp(8).toFloat()
                    setStroke(dp(1), Color.rgb(211, 198, 230))
                }
                elevation = dp(5).toFloat()
                typeface = Typeface.DEFAULT_BOLD
                text = routeSummaryText(result)
            }
            summary.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            title(getString(R.string.route_path), 26f)
            recycler().apply {
                layoutManager = LinearLayoutManager(this@RouteActivity)
                adapter = RouteStationAdapter(result.stations, result.interchangeIds, languageCode)
            }
            button(getString(R.string.speak)) { speakRoute() }
            button(getString(R.string.open_guide), outlined = true) { openRouteGuide() }
            button(getString(R.string.open_checklist), outlined = true) { openChecklist() }
            button(getString(R.string.share_family), outlined = true) { shareWithFamily() }
            button(getString(R.string.save_favorite), outlined = true) { saveFavorite() }
        })
    }

    private fun routeSummaryText(result: RouteResult): String {
        return "${getString(R.string.total_fare)}: ₹${result.fare}\n\n" +
            "${getString(R.string.travel_time)}: ${result.totalMinutes} min     ${getString(R.string.stations)}: ${result.stations.size}\n\n" +
            "${platformDirection(result)}\n\n" +
            "${wrongTrainWarning(result)}\n\n" +
            nearbyPlaces(result)
    }

    private fun openRouteGuide() {
        startActivity(Intent(this, GuideActivity::class.java).putExtra(EXTRA_FROM_ID, fromId).putExtra(EXTRA_TO_ID, toId))
    }

    private fun openChecklist() {
        startActivity(Intent(this, JourneyChecklistActivity::class.java).putExtra(EXTRA_FROM_ID, fromId).putExtra(EXTRA_TO_ID, toId))
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        tts?.language = if (languageCode == "kn") Locale("kn", "IN") else Locale.US
    }

    private fun speakRoute() {
        val result = routeResult ?: return
        if (!ttsReady) {
            Toast.makeText(this, R.string.loading, Toast.LENGTH_SHORT).show()
            return
        }
        tts?.speak(RouteGuideBuilder.speechText(result, languageCode), TextToSpeech.QUEUE_FLUSH, null, "route_guidance")
    }

    private fun saveFavorite() {
        val result = routeResult ?: return
        val routeName = "${result.stations.first().displayName(languageCode)} → ${result.stations.last().displayName(languageCode)}"
        val prefs = getSharedPreferences("favorites", MODE_PRIVATE)
        val routes = prefs.getStringSet("routes", emptySet()).orEmpty().toMutableSet()
        routes.add(routeName)
        prefs.edit { putStringSet("routes", routes) }
        Toast.makeText(this, R.string.favorite_saved, Toast.LENGTH_SHORT).show()
    }

    private fun shareWithFamily() {
        val result = routeResult ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, routeShareText(result))
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_route_title)))
    }

    private fun routeShareText(result: RouteResult): String {
        val from = result.stations.first().displayName(languageCode)
        val to = result.stations.last().displayName(languageCode)
        val interchanges = result.stations
            .filter { result.interchangeIds.contains(it.id) && it.id != result.stations.first().id }
            .joinToString { it.displayName(languageCode) }
            .ifBlank { if (languageCode == "kn") "ಬದಲಾವಣೆ ಇಲ್ಲ" else "No interchange" }
        val path = result.stations.joinToString(" -> ") { it.displayName(languageCode) }
        return if (languageCode == "kn") {
            "ನಾನು $from ಇಂದ $to ಗೆ Namma Metro ನಲ್ಲಿ ಪ್ರಯಾಣಿಸುತ್ತಿದ್ದೇನೆ.\n" +
                "ದರ: \u20B9${result.fare}\n" +
                "ಸಮಯ: ${result.totalMinutes} min\n" +
                "ಬದಲಾವಣೆ: $interchanges\n" +
                "ಮಾರ್ಗ: $path\n" +
                "Namma Metro Sahaya ಮೂಲಕ ಕಳುಹಿಸಲಾಗಿದೆ."
        } else {
            "I am travelling by Namma Metro from $from to $to.\n" +
                "Fare: \u20B9${result.fare}\n" +
                "Time: ${result.totalMinutes} min\n" +
                "Interchange: $interchanges\n" +
                "Route: $path\n" +
                "Sent from Namma Metro Sahaya."
        }
    }

    private fun platformDirection(result: RouteResult): String {
        val first = result.stations.first()
        val destination = result.stations.last()
        val terminal = terminalFor(first.line.raw, first.id, destination.id)
        return "${getString(R.string.platform_direction)}: Take ${first.line.raw.replaceFirstChar { it.uppercase() }} Line towards $terminal"
    }

    private fun wrongTrainWarning(result: RouteResult): String {
        val interchanges = result.stations.filter { result.interchangeIds.contains(it.id) && it != result.stations.first() }
        return if (interchanges.isEmpty()) {
            "${getString(R.string.wrong_train_warning)}: Stay on the same line until destination."
        } else {
            "${getString(R.string.wrong_train_warning)}: Change only at ${interchanges.joinToString { it.displayName(languageCode) }}."
        }
    }

    private fun nearbyPlaces(result: RouteResult): String {
        val places = result.stations.last().exits.joinToString { it.destination(languageCode) }
        return "${getString(R.string.nearby_places)}: $places"
    }

    private fun terminalFor(line: String, from: String, to: String): String {
        val order = when (line) {
            "purple" -> purpleOrder
            "green" -> greenOrder
            "yellow" -> yellowOrder
            else -> emptyList()
        }
        val fromIndex = order.indexOf(from)
        val toIndex = order.indexOf(to)
        return when (line) {
            "purple" -> if (toIndex > fromIndex) "Challaghatta" else "Whitefield (Kadugodi)"
            "green" -> if (toIndex > fromIndex) "Silk Institute" else "Madavara"
            "yellow" -> if (toIndex > fromIndex) "Bommasandra" else "RV Road"
            else -> repository.stationById(to)?.displayName(languageCode).orEmpty()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_FROM_ID = "extra_from_id"
        const val EXTRA_TO_ID = "extra_to_id"

        private val purpleOrder = listOf("whitefield", "hopefarm_channasandra", "kadugodi_tree_park", "pattandur_agrahara", "sathya_sai_hospital", "nallurhalli", "kundalahalli", "seetharamapalya", "hoodi", "garudacharpalya", "singayyanapalya", "krishnarajapura", "benniganahalli", "baiyappanahalli", "swami_vivekananda_road", "indiranagar", "halasuru", "trinity", "mg_road", "cubbon_park", "vidhana_soudha", "sir_m_visveshwaraya", "majestic", "city_railway_station", "magadi_road", "hosahalli", "vijayanagar", "attiguppe", "deepanjali_nagar", "mysore_road", "pantharapalya_nayandahalli", "rajarajeshwari_nagar", "jnanabharathi", "pattangere", "kengeri_bus_terminal", "kengeri", "challaghatta")
        private val greenOrder = listOf("madavara", "chikbidarakallu", "manjunath_nagar", "nagasandra", "dasarahalli", "jalahalli", "peenya_industry", "peenya", "goraguntepalya", "yeshwanthpur", "sandal_soap_factory", "mahalakshmi", "rajajinagar", "kuvempu_road", "srirampura", "mantri_square", "majestic", "chickpete", "kr_market", "national_college", "lalbagh", "south_end_circle", "jayanagar", "rashtreeya_vidyalaya_road", "banashankari", "jaya_prakash_nagar", "yelachenahalli", "konanakunte_cross", "dodakallasandra", "vajrahalli", "thalaghattapura", "silk_institute")
        private val yellowOrder = listOf("rashtreeya_vidyalaya_road", "ragigudda", "jayadeva_hospital", "btm_layout", "central_silk_board", "bommanahalli", "hongasandra", "kudlu_gate", "singasandra", "hosa_road", "beratena_agrahara", "electronic_city", "infosys_foundation_konappana_agrahara", "huskuru", "biocon_hebbagodi", "delta_electronics_bommasandra")
    }
}
