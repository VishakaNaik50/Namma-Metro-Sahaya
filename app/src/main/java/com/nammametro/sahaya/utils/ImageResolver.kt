package com.nammametro.sahaya.utils

import android.content.Context
import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.Station

object ImageResolver {
    fun stationImage(context: Context, station: Station): Int {
        return drawableByName(context, station.imageName)
    }

    fun drawableByName(context: Context, name: String): Int {
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.real_platform
    }
}
