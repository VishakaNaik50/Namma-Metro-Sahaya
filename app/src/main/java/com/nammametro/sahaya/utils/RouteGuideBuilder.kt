package com.nammametro.sahaya.utils

import com.nammametro.sahaya.R
import com.nammametro.sahaya.data.GuideStep
import com.nammametro.sahaya.data.MetroLine
import com.nammametro.sahaya.data.RouteResult
import com.nammametro.sahaya.data.Station

object RouteGuideBuilder {
    fun build(result: RouteResult, languageCode: String, imageForStation: (Station) -> Int = { R.drawable.real_platform }): List<GuideStep> {
        val steps = mutableListOf<GuideStep>()
        val start = result.stations.first()
        val destination = result.stations.last()
        val firstTravelLine = travelLineForIndex(result.stations, 0)

        steps += GuideStep(
            title = if (languageCode == "kn") "ನಿಲ್ದಾಣಕ್ಕೆ ಪ್ರವೇಶಿಸಿ" else "Enter ${start.displayName(languageCode)}",
            description = if (languageCode == "kn") {
                "${start.displayName(languageCode)} ನಿಲ್ದಾಣಕ್ಕೆ ಹೋಗಿ. ಭದ್ರತಾ ತಪಾಸಣೆ ಮುಗಿಸಿ ಒಳಗೆ ಹೋಗಿ."
            } else {
                "Go to ${start.displayName(languageCode)} station. Finish security check and enter the paid area."
            },
            imageRes = imageForStation(start)
        )

        steps += GuideStep(
            title = if (languageCode == "kn") "ಟಿಕೆಟ್ ಅಥವಾ ಟೋಕನ್ ಪಡೆಯಿರಿ" else "Buy Ticket or Token",
            description = if (languageCode == "kn") {
                "${destination.displayName(languageCode)} ನಿಲ್ದಾಣದವರೆಗೆ ಟಿಕೆಟ್/ಟೋಕನ್ ಪಡೆಯಿರಿ. ಅಂದಾಜು ದರ ₹${result.fare}."
            } else {
                "Buy a ticket/token up to ${destination.displayName(languageCode)}. Estimated fare is ₹${result.fare}."
            },
            imageRes = R.drawable.real_token
        )

        steps += GuideStep(
            title = if (languageCode == "kn") "ಸರಿಯಾದ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗೆ ಹೋಗಿ" else "Go to the Correct Platform",
            description = if (languageCode == "kn") {
                "${lineName(firstTravelLine, languageCode)} ಬಣ್ಣದ ಫಲಕಗಳನ್ನು ಅನುಸರಿಸಿ. ${nextImportantStop(result, 0).displayName(languageCode)} ಕಡೆ ಹೋಗುವ ರೈಲು ತೆಗೆದುಕೊಳ್ಳಿ."
            } else {
                "Follow the ${lineName(firstTravelLine, languageCode)} boards. Take the train going towards ${nextImportantStop(result, 0).displayName(languageCode)}."
            },
            imageRes = R.drawable.real_platform
        )

        steps += GuideStep(
            title = if (languageCode == "kn") "ರೈಲು ಹತ್ತಿ" else "Board the Train",
            description = if (languageCode == "kn") {
                "${lineName(firstTravelLine, languageCode)} ರೈಲು ಹತ್ತಿ. ಬಾಗಿಲು ಹತ್ತಿರ ನಿಲ್ಲಬೇಡಿ ಮತ್ತು ಘೋಷಣೆಗಳನ್ನು ಗಮನಿಸಿ."
            } else {
                "Board the ${lineName(firstTravelLine, languageCode)} train. Do not stand near the door and listen for announcements."
            },
            imageRes = R.drawable.real_train
        )

        val interchangeStations = result.stations.filter { result.interchangeIds.contains(it.id) && it.id != start.id && it.id != destination.id }
        interchangeStations.forEach { interchange ->
            val index = result.stations.indexOf(interchange)
            val nextLine = travelLineForIndex(result.stations, index)
            val nextStop = nextImportantStop(result, index)
            steps += GuideStep(
                title = if (languageCode == "kn") "${interchange.displayName(languageCode)} ನಲ್ಲಿ ರೈಲು ಬದಲಿಸಿ" else "Change at ${interchange.displayName(languageCode)}",
                description = if (languageCode == "kn") {
                    "${interchange.displayName(languageCode)} ನಲ್ಲಿ ಇಳಿಯಿರಿ. ${lineName(nextLine, languageCode)} ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗೆ ಹೋಗಿ ಮತ್ತು ${nextStop.displayName(languageCode)} ಕಡೆ ಹೋಗುವ ರೈಲು ಹತ್ತಿ."
                } else {
                    "Get down at ${interchange.displayName(languageCode)}. Walk to the ${lineName(nextLine, languageCode)} platform and board the train towards ${nextStop.displayName(languageCode)}."
                },
                imageRes = imageForStation(interchange)
            )
        }

        steps += GuideStep(
            title = if (languageCode == "kn") "${destination.displayName(languageCode)} ನಲ್ಲಿ ಇಳಿಯಿರಿ" else "Get Down at ${destination.displayName(languageCode)}",
            description = if (languageCode == "kn") {
                "ನಿಮ್ಮ ಗಮ್ಯಸ್ಥಾನ ${destination.displayName(languageCode)}. ರೈಲು ನಿಂತ ನಂತರ ಸುರಕ್ಷಿತವಾಗಿ ಇಳಿಯಿರಿ."
            } else {
                "Your destination is ${destination.displayName(languageCode)}. Get down safely after the train stops."
            },
            imageRes = imageForStation(destination)
        )

        steps += GuideStep(
            title = if (languageCode == "kn") "ಸರಿಯಾದ ಗೇಟ್‌ನಿಂದ ಹೊರಡಿ" else "Exit from the Right Gate",
            description = exitDescription(destination, languageCode),
            imageRes = R.drawable.real_exit_gate
        )

        return steps
    }

    fun speechText(result: RouteResult, languageCode: String): String {
        return build(result, languageCode).joinToString(separator = ". ") { "${it.title}. ${it.description}" }
    }

    private fun nextImportantStop(result: RouteResult, startIndex: Int): Station {
        val stations = result.stations
        return stations.drop(startIndex + 1)
            .firstOrNull { result.interchangeIds.contains(it.id) || it == stations.last() }
            ?: stations.last()
    }

    private fun travelLineForIndex(stations: List<Station>, index: Int): MetroLine {
        val next = stations.getOrNull(index + 1)
        val current = stations[index]
        return when {
            current.line != MetroLine.INTERCHANGE -> current.line
            next != null && next.line != MetroLine.INTERCHANGE -> next.line
            else -> current.line
        }
    }

    private fun lineName(line: MetroLine, languageCode: String): String {
        return when (line) {
            MetroLine.GREEN -> if (languageCode == "kn") "ಹಸಿರು ಲೈನ್" else "Green Line"
            MetroLine.PURPLE -> if (languageCode == "kn") "ನೇರಳೆ ಲೈನ್" else "Purple Line"
            MetroLine.YELLOW -> if (languageCode == "kn") "ಹಳದಿ ಲೈನ್" else "Yellow Line"
            MetroLine.INTERCHANGE -> if (languageCode == "kn") "ಬದಲಾವಣೆ ಲೈನ್" else "Interchange Line"
        }
    }

    private fun exitDescription(destination: Station, languageCode: String): String {
        if (destination.exits.isEmpty()) {
            return if (languageCode == "kn") {
                "ನಿರ್ಗಮನ ಫಲಕಗಳನ್ನು ನೋಡಿ ಹೊರಗೆ ಹೋಗಿ."
            } else {
                "Follow the exit boards and leave the station."
            }
        }
        val exits = destination.exits.joinToString(separator = "  ") {
            val gate = if (languageCode == "kn") "ಗೇಟ್ ${it.gate}" else "Gate ${it.gate}"
            "$gate → ${it.destination(languageCode)}"
        }
        return if (languageCode == "kn") {
            "ಹೊರಡುವ ಮೊದಲು ಗೇಟ್ ಆಯ್ಕೆಮಾಡಿ: $exits"
        } else {
            "Before leaving, choose the best gate: $exits"
        }
    }
}
