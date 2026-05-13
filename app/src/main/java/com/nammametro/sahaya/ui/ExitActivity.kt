package com.nammametro.sahaya.ui

import android.os.Bundle
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.ImageResolver
import com.nammametro.sahaya.utils.LocaleHelper

class ExitActivity : BaseLocalizedActivity() {
    private lateinit var repository: MetroRepository
    private lateinit var languageCode: String
    private lateinit var exitAdapter: ExitAdapter
    private lateinit var stationInput: AutoCompleteTextView
    private lateinit var stationPhoto: ImageView
    private lateinit var emptyText: TextView
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = MetroRepository.getInstance(this)
        languageCode = LocaleHelper.currentLanguage(this)
        exitAdapter = ExitAdapter(emptyList(), languageCode)

        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.exit_finder))
            stationInput = input(getString(R.string.select_station))
            stationPhoto = image(R.drawable.real_station_entry, 190).apply { visibility = View.GONE }
            emptyText = bodyCard(getString(R.string.no_exits)).apply { visibility = View.GONE }
            recycler = recycler().apply {
                layoutManager = LinearLayoutManager(this@ExitActivity)
                adapter = exitAdapter
            }
        })

        val names = repository.stations.map { it.displayName(languageCode) }
        stationInput.setAdapter(KotlinDropdownAdapter(this, names))
        stationInput.setOnClickListener { stationInput.showDropDown() }
        stationInput.setOnItemClickListener { _, _, _, _ -> updateExits() }
    }

    private fun updateExits() {
        val station = repository.stationByDisplayName(stationInput.text.toString(), languageCode)
        val exits = station?.exits.orEmpty()
        if (station != null) {
            stationPhoto.visibility = View.VISIBLE
            stationPhoto.setImageResource(ImageResolver.stationImage(this, station))
        } else {
            stationPhoto.visibility = View.GONE
        }
        emptyText.visibility = if (exits.isEmpty()) View.VISIBLE else View.GONE
        recycler.visibility = if (exits.isEmpty()) View.GONE else View.VISIBLE
        exitAdapter.submitList(exits)
    }
}
