package com.nammametro.sahaya.ui

import android.os.Bundle
import android.widget.AutoCompleteTextView
import android.widget.TextView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.LocaleHelper
import com.nammametro.sahaya.utils.PathFinder

class TrainCheckActivity : BaseLocalizedActivity() {
    private lateinit var repository: MetroRepository
    private lateinit var language: String
    private lateinit var currentInput: AutoCompleteTextView
    private lateinit var destinationInput: AutoCompleteTextView
    private lateinit var nextInput: AutoCompleteTextView
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MetroRepository.getInstance(this)
        language = LocaleHelper.currentLanguage(this)
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.right_train))
            bodyCard(getString(R.string.right_train_hint), 18f)
            currentInput = input(getString(R.string.current_station))
            destinationInput = input(getString(R.string.destination_station))
            nextInput = input(getString(R.string.next_station))
            button(getString(R.string.check_now)) { checkTrain() }
            resultText = bodyCard(if (language == "kn") "ರೈಲಿನಲ್ಲಿ ಕೇಳುವ ಮುಂದಿನ ನಿಲ್ದಾಣವನ್ನು ಆಯ್ಕೆಮಾಡಿ." else "Select the next station announced inside the train.", 22f)
        })
        setupSuggestions()
    }

    private fun setupSuggestions() {
        val names = repository.stations.map { it.displayName(language) }
        val adapter = KotlinDropdownAdapter(this, names)
        listOf(currentInput, destinationInput, nextInput).forEach { input ->
            input.setAdapter(adapter)
            input.setOnClickListener { input.showDropDown() }
        }
    }

    private fun checkTrain() {
        val current = repository.stationByDisplayName(currentInput.text.toString(), language)
        val destination = repository.stationByDisplayName(destinationInput.text.toString(), language)
        val announcedNext = repository.stationByDisplayName(nextInput.text.toString(), language)
        if (current == null || destination == null || announcedNext == null) {
            resultText.text = if (language == "kn") "ದಯವಿಟ್ಟು ಮೂರು ನಿಲ್ದಾಣಗಳನ್ನೂ ಸರಿಯಾಗಿ ಆಯ್ಕೆಮಾಡಿ." else "Please select all three stations correctly."
            return
        }
        val route = PathFinder(repository.stations, repository.connections).shortestRoute(current.id, destination.id)
        val expectedNext = route?.stations?.drop(1)?.firstOrNull()
        resultText.text = when {
            route == null || expectedNext == null -> if (language == "kn") "ಮಾರ್ಗ ಸಿಗಲಿಲ್ಲ." else "Route was not found."
            expectedNext.id == announcedNext.id -> if (language == "kn") {
                "ಹೌದು, ನೀವು ಸರಿಯಾದ ದಿಕ್ಕಿನಲ್ಲಿದ್ದೀರಿ.\nಮುಂದಿನ ನಿಲ್ದಾಣ: ${expectedNext.displayName(language)}"
            } else {
                "Yes, you are going in the correct direction.\nNext station: ${expectedNext.displayName(language)}"
            }
            else -> if (language == "kn") {
                "ಎಚ್ಚರಿಕೆ: ಇದು ಸರಿಯಾದ ದಿಕ್ಕು ಇರದೇ ಇರಬಹುದು.\nನಿಮ್ಮ ಮಾರ್ಗದ ಮುಂದಿನ ನಿಲ್ದಾಣ: ${expectedNext.displayName(language)}"
            } else {
                "Warning: this may not be the correct direction.\nYour route's next station should be: ${expectedNext.displayName(language)}"
            }
        }
    }
}
