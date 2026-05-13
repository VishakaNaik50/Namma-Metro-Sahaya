package com.nammametro.sahaya.ui

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.LocaleHelper

class ReportIssueActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = MetroRepository.getInstance(this)
        val language = LocaleHelper.currentLanguage(this)
        lateinit var stationInput: AutoCompleteTextView
        lateinit var issueInput: TextInputEditText
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.report_issue))
            stationInput = input(getString(R.string.select_station))
            issueInput = multilineInput(getString(R.string.what_is_wrong))
            button(getString(R.string.save_report)) {
                val station = stationInput.text.toString().trim()
                val issue = issueInput.text?.toString()?.trim().orEmpty()
                if (station.isBlank() || issue.isBlank()) {
                    Toast.makeText(this@ReportIssueActivity, R.string.report_missing, Toast.LENGTH_LONG).show()
                    return@button
                }
                val prefs = getSharedPreferences("reports", MODE_PRIVATE)
                val old = prefs.getString("items", "").orEmpty()
                prefs.edit().putString("items", old + "\n- $station: $issue").apply()
                issueInput.text?.clear()
                Toast.makeText(this@ReportIssueActivity, R.string.report_saved, Toast.LENGTH_LONG).show()
            }
        })
        stationInput.setAdapter(KotlinDropdownAdapter(this, repository.stations.map { it.displayName(language) }))
        stationInput.setOnClickListener { stationInput.showDropDown() }
    }
}
