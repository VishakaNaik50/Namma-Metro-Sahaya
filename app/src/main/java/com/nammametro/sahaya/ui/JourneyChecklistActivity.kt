package com.nammametro.sahaya.ui

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.data.RouteResult
import com.nammametro.sahaya.utils.LocaleHelper
import com.nammametro.sahaya.utils.PathFinder

class JourneyChecklistActivity : BaseLocalizedActivity() {
    private lateinit var repository: MetroRepository
    private lateinit var languageCode: String
    private lateinit var routeKey: String
    private val checkBoxes = mutableListOf<CheckBox>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MetroRepository.getInstance(this)
        languageCode = LocaleHelper.currentLanguage(this)

        val fromId = intent.getStringExtra(RouteActivity.EXTRA_FROM_ID).orEmpty()
        val toId = intent.getStringExtra(RouteActivity.EXTRA_TO_ID).orEmpty()
        routeKey = "$fromId-$toId"
        val route = PathFinder(repository.stations, repository.connections).shortestRoute(fromId, toId)

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.journey_checklist))
            addRouteCard(route)
            bodyCard(getString(R.string.checklist_intro), 19f)
            checklistItems().forEachIndexed { index, text ->
                addView(checkRow(index, text), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(10)
                })
            }
            button(getString(R.string.reset_checklist), outlined = true) { resetChecklist() }
        })
        loadState()
    }

    private fun LinearLayout.addRouteCard(route: RouteResult?) {
        val text = if (route == null) {
            getString(R.string.route_not_found)
        } else {
            val from = route.stations.first().displayName(languageCode)
            val to = route.stations.last().displayName(languageCode)
            val change = route.stations
                .filter { route.interchangeIds.contains(it.id) && it.id != route.stations.first().id }
                .joinToString { it.displayName(languageCode) }
                .ifBlank { if (languageCode == "kn") "ಬದಲಾವಣೆ ಇಲ್ಲ" else "No interchange" }
            if (languageCode == "kn") {
                "$from -> $to\nದರ: \u20B9${route.fare}     ಸಮಯ: ${route.totalMinutes} min\nಬದಲಾವಣೆ: $change"
            } else {
                "$from -> $to\nFare: \u20B9${route.fare}     Time: ${route.totalMinutes} min\nInterchange: $change"
            }
        }
        featureCard(if (languageCode == "kn") "ಈ ಪ್ರಯಾಣ" else "This Journey", text, ContextCompat.getColor(context, R.color.metro_purple))
    }

    private fun checklistItems(): List<String> = listOf(
        getString(R.string.check_ticket),
        getString(R.string.check_entry_gate),
        getString(R.string.check_platform),
        getString(R.string.check_boarded),
        getString(R.string.check_interchange),
        getString(R.string.check_exit_gate)
    )

    private fun checkRow(index: Int, text: String): CheckBox {
        return CheckBox(this).apply {
            this.text = text
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(ContextCompat.getColor(this@JourneyChecklistActivity, R.color.text_primary))
            buttonTintList = ColorStateList.valueOf(ContextCompat.getColor(this@JourneyChecklistActivity, R.color.metro_green))
            setBackgroundResource(R.drawable.bg_card)
            gravity = Gravity.CENTER_VERTICAL
            minHeight = dp(68)
            setPadding(dp(18), dp(12), dp(18), dp(12))
            elevation = dp(3).toFloat()
            setOnCheckedChangeListener { _, isChecked -> saveItem(index, isChecked) }
            checkBoxes.add(this)
        }
    }

    private fun loadState() {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        checkBoxes.forEachIndexed { index, box ->
            box.isChecked = prefs.getBoolean(itemKey(index), false)
        }
    }

    private fun saveItem(index: Int, checked: Boolean) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit {
            putBoolean(itemKey(index), checked)
        }
    }

    private fun resetChecklist() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit {
            checklistItems().indices.forEach { remove(itemKey(it)) }
        }
        checkBoxes.forEach { it.isChecked = false }
        Toast.makeText(this, R.string.checklist_reset, Toast.LENGTH_SHORT).show()
    }

    private fun itemKey(index: Int): String = "$routeKey-$index"

    companion object {
        private const val PREFS = "journey_checklist"
    }
}
