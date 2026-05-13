package com.nammametro.sahaya.ui

import android.content.Intent
import android.content.ActivityNotFoundException
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AutoCompleteTextView
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.LocaleHelper
import java.util.Locale

class MainActivity : BaseLocalizedActivity() {
    private lateinit var repository: MetroRepository
    private lateinit var languageCode: String
    private lateinit var fromStationInput: AutoCompleteTextView
    private lateinit var toStationInput: AutoCompleteTextView
    private lateinit var loadingProgress: ProgressBar
    private var voiceTarget: VoiceTarget = VoiceTarget.FROM

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        if (spoken.isBlank()) return@registerForActivityResult
        val matched = repository.stations.firstOrNull {
            it.nameEn.contains(spoken, ignoreCase = true) ||
                it.nameKn.contains(spoken, ignoreCase = true) ||
                spoken.contains(it.nameEn, ignoreCase = true)
        }
        val text = matched?.displayName(languageCode) ?: spoken
        if (voiceTarget == VoiceTarget.FROM) {
            fromStationInput.setText(text, false)
        } else {
            toStationInput.setText(text, false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MetroRepository.getInstance(this)
        languageCode = LocaleHelper.currentLanguage(this)

        buildUi()
        setupStationSuggestions()
    }

    private fun buildUi() = with(KotlinUi) {
        setContentView(scrollScreen(this@MainActivity) {
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(18), dp(18), dp(18), dp(18))
                setBackgroundResource(R.drawable.bg_home_header)
                elevation = dp(7).toFloat()
                addView(ImageView(this@MainActivity).apply {
                    setImageResource(R.drawable.ic_metro_logo)
                }, LinearLayout.LayoutParams(dp(74), dp(74)))
                addView(LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(TextView(this@MainActivity).apply {
                        text = getString(R.string.app_name)
                        textSize = 28f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.white))
                    })
                    addView(TextView(this@MainActivity).apply {
                        text = getString(R.string.tagline)
                        textSize = 18f
                        setTextColor(0xFFF8EEFF.toInt())
                    })
                }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(14)
                })
            })

            val languageToggle = toggleGroup(this@MainActivity)
            val english = MaterialButton(this@MainActivity).apply {
                id = R.id.englishButton
                text = getString(R.string.english)
                isAllCaps = false
                textSize = 18f
            }
            val kannada = MaterialButton(this@MainActivity).apply {
                id = R.id.kannadaButton
                text = getString(R.string.kannada)
                isAllCaps = false
                textSize = 18f
            }
            languageToggle.addView(english, LinearLayout.LayoutParams(0, dp(58), 1f))
            languageToggle.addView(kannada, LinearLayout.LayoutParams(0, dp(58), 1f))
            addView(languageToggle, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(18)
            })
            languageToggle.check(if (languageCode == "kn") R.id.kannadaButton else R.id.englishButton)
            languageToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (!isChecked) return@addOnButtonCheckedListener
                val newLanguage = if (checkedId == R.id.kannadaButton) "kn" else "en"
                if (newLanguage != languageCode) {
                    LocaleHelper.setLanguage(this@MainActivity, newLanguage)
                    recreate()
                }
            }

            val panel = vertical(this@MainActivity).apply {
                setPadding(dp(18), dp(18), dp(18), dp(18))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.WHITE, Color.rgb(250, 247, 255))
                ).apply {
                    cornerRadius = dp(8).toFloat()
                    setStroke(dp(1), Color.rgb(222, 214, 235))
                }
                elevation = dp(5).toFloat()
            }
            fromStationInput = panel.input(getString(R.string.from_station), R.drawable.ic_mic) { startVoiceInput(VoiceTarget.FROM) }
            toStationInput = panel.input(getString(R.string.to_station), R.drawable.ic_mic) { startVoiceInput(VoiceTarget.TO) }
            panel.button(getString(R.string.find_route)) {
                loadingProgress.visibility = View.VISIBLE
                panel.postDelayed({
                    loadingProgress.visibility = View.GONE
                    openRoute()
                }, 250)
            }.apply {
                icon = ContextCompat.getDrawable(this@MainActivity, R.drawable.ic_route)
                iconTint = ContextCompat.getColorStateList(this@MainActivity, android.R.color.white)
            }
            addView(panel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(18)
            })

            title(getString(R.string.more_help), 22f).layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = dp(18)
            }
            addView(GridLayout(this@MainActivity).apply {
                columnCount = 2
                addFeature(getString(R.string.open_guide)) { startActivity(Intent(this@MainActivity, GuideActivity::class.java)) }
                addFeature(getString(R.string.find_exit)) { startActivity(Intent(this@MainActivity, ExitActivity::class.java)) }
                addFeature(getString(R.string.offline_map)) { startActivity(Intent(this@MainActivity, MetroMapActivity::class.java)) }
                addFeature(getString(R.string.landmark_search)) { startActivity(Intent(this@MainActivity, LandmarkSearchActivity::class.java)) }
                addFeature(getString(R.string.qr_ticket_help)) { startActivity(Intent(this@MainActivity, TicketHelpActivity::class.java)) }
                addFeature(getString(R.string.emergency_help)) { startActivity(Intent(this@MainActivity, EmergencyActivity::class.java)) }
                addFeature(getString(R.string.favorites)) { startActivity(Intent(this@MainActivity, FavoritesActivity::class.java)) }
                addFeature(getString(R.string.accessibility_mode)) { startActivity(Intent(this@MainActivity, AccessibilityActivity::class.java)) }
                addFeature(getString(R.string.right_train)) { startActivity(Intent(this@MainActivity, TrainCheckActivity::class.java)) }
                addFeature(getString(R.string.majestic_guide)) { openFeature(FeatureInfoActivity.MODE_MAJESTIC) }
                addFeature(getString(R.string.station_facilities)) { openFeature(FeatureInfoActivity.MODE_FACILITIES) }
                addFeature(getString(R.string.offline_route_pack)) { openFeature(FeatureInfoActivity.MODE_ROUTE_PACK) }
                addFeature(getString(R.string.crowd_tips)) { openFeature(FeatureInfoActivity.MODE_CROWD) }
                addFeature(getString(R.string.women_senior_help)) { openFeature(FeatureInfoActivity.MODE_WOMEN) }
                addFeature(getString(R.string.official_ticket_options)) { openFeature(FeatureInfoActivity.MODE_QR_LINK) }
                addFeature(getString(R.string.report_issue)) { startActivity(Intent(this@MainActivity, ReportIssueActivity::class.java)) }
                addFeature(getString(R.string.admin_data)) { openFeature(FeatureInfoActivity.MODE_ADMIN) }
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

            loadingProgress = ProgressBar(this@MainActivity).apply { visibility = View.GONE }
            addView(loadingProgress, LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = dp(20)
            })
        })
    }

    private fun GridLayout.addFeature(text: String, onClick: () -> Unit) {
        addView(MaterialButton(this@MainActivity).apply {
            this.text = text
            isAllCaps = false
            textSize = 15.5f
            maxLines = 2
            gravity = Gravity.CENTER
            cornerRadius = dp(22)
            strokeWidth = dp(1)
            strokeColor = ColorStateList.valueOf(Color.rgb(222, 214, 235))
            backgroundTintList = ColorStateList.valueOf(Color.WHITE)
            setTextColor(
                ContextCompat.getColor(
                    this@MainActivity,
                    if (text.contains("Guide", true) || text.contains("Help", true) || text.contains("ಸಹಾಯ")) R.color.metro_green else R.color.metro_purple
                )
            )
            elevation = dp(2).toFloat()
            setOnClickListener { onClick() }
        }, ViewGroup.MarginLayoutParams(0, dp(70)).apply {
            width = 0
        }.let {
            GridLayout.LayoutParams().apply {
                width = 0
                height = dp(70)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(6), dp(4), dp(6))
            }
        })
    }

    private fun setupStationSuggestions() {
        val names = repository.stations.map { it.displayName(languageCode) }
        val adapter = KotlinDropdownAdapter(this, names)
        fromStationInput.setAdapter(adapter)
        toStationInput.setAdapter(adapter)
        fromStationInput.setOnClickListener { fromStationInput.showDropDown() }
        toStationInput.setOnClickListener { toStationInput.showDropDown() }
    }

    private fun openFeature(mode: String) {
        startActivity(Intent(this, FeatureInfoActivity::class.java).putExtra(FeatureInfoActivity.EXTRA_MODE, mode))
    }

    private fun startVoiceInput(target: VoiceTarget) {
        voiceTarget = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (languageCode == "kn") "kn-IN" else Locale.ENGLISH.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(if (target == VoiceTarget.FROM) R.string.from_station else R.string.to_station))
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.voice_not_supported, Toast.LENGTH_LONG).show()
        }
    }

    private fun openRoute() {
        val from = repository.stationByDisplayName(fromStationInput.text.toString(), languageCode)
        val to = repository.stationByDisplayName(toStationInput.text.toString(), languageCode)
        when {
            from == null || to == null -> showToast(R.string.invalid_station)
            from.id == to.id -> showToast(R.string.same_station)
            else -> {
                val intent = Intent(this, RouteActivity::class.java)
                    .putExtra(RouteActivity.EXTRA_FROM_ID, from.id)
                    .putExtra(RouteActivity.EXTRA_TO_ID, to.id)
                startActivity(intent)
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.fade_out)
            }
        }
    }

    private fun showToast(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show()
    }

    private enum class VoiceTarget { FROM, TO }
}
