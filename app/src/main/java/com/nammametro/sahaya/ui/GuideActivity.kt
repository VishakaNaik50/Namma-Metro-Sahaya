package com.nammametro.sahaya.ui

import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.GuideStep
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.ImageResolver
import com.nammametro.sahaya.utils.LocaleHelper
import com.nammametro.sahaya.utils.PathFinder
import com.nammametro.sahaya.utils.RouteGuideBuilder

class GuideActivity : BaseLocalizedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.first_timer_guide))
            recycler().apply {
                layoutManager = LinearLayoutManager(this@GuideActivity)
                adapter = GuideStepAdapter(resolveSteps())
            }
        })
    }

    private fun resolveSteps(): List<GuideStep> {
        val fromId = intent.getStringExtra(RouteActivity.EXTRA_FROM_ID)
        val toId = intent.getStringExtra(RouteActivity.EXTRA_TO_ID)
        val languageCode = LocaleHelper.currentLanguage(this)

        if (!fromId.isNullOrBlank() && !toId.isNullOrBlank()) {
            val repository = MetroRepository.getInstance(this)
            val route = PathFinder(repository.stations, repository.connections).shortestRoute(fromId, toId)
            if (route != null) return RouteGuideBuilder.build(route, languageCode) { station ->
                ImageResolver.stationImage(this, station)
            }
        }

        return listOf(
            GuideStep(getString(R.string.step_1_title), getString(R.string.step_1_desc), R.drawable.real_station_entry),
            GuideStep(getString(R.string.step_2_title), getString(R.string.step_2_desc), R.drawable.real_token),
            GuideStep(getString(R.string.step_3_title), getString(R.string.step_3_desc), R.drawable.real_platform),
            GuideStep(getString(R.string.step_4_title), getString(R.string.step_4_desc), R.drawable.real_train),
            GuideStep(getString(R.string.step_5_title), getString(R.string.step_5_desc), R.drawable.real_exit_gate)
        )
    }
}
