package com.nammametro.sahaya.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import com.google.android.material.textfield.TextInputEditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.MetroRepository
import com.nammametro.sahaya.utils.LocaleHelper

class LandmarkSearchActivity : BaseLocalizedActivity() {
    private lateinit var adapter: InfoAdapter
    private lateinit var allItems: List<InfoItem>
    private lateinit var input: TextInputEditText
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val languageCode = LocaleHelper.currentLanguage(this)
        val repository = MetroRepository.getInstance(this)
        allItems = repository.stations.flatMap { station ->
            station.exits.map { exit ->
                InfoItem(
                    title = "${station.displayName(languageCode)} - ${getString(R.string.gate)} ${exit.gate}",
                    body = exit.destination(languageCode)
                )
            }
        }
        adapter = InfoAdapter(allItems)
        setContentView(KotlinUi.scrollScreen(this) {
            header(getString(R.string.landmark_search))
            input = multilineInput(getString(R.string.landmark_hint))
            recycler = recycler().apply {
                layoutManager = LinearLayoutManager(this@LandmarkSearchActivity)
                adapter = this@LandmarkSearchActivity.adapter
            }
        })
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString().orEmpty().trim()
                adapter.submitList(
                    if (query.isBlank()) allItems else allItems.filter {
                        it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true)
                    }
                )
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }
}
