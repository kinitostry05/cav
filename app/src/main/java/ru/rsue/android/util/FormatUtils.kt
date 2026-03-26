package ru.rsue.android.util

class FormatUtils {
    companion object {
        fun formatCount(count: Int): String {
            return when {
                count >= 1_000_000 -> {
                    val millions = count / 1_000_000.0
                    if ((millions * 10) % 10 <= 0.5) {
                        "${Math.round(millions)}M"
                    } else {
                        "%.1fM".format(millions)
                    }
                }
                count >= 10_000 -> {
                    "${count / 1000}K"
                }
                count >= 1_000 -> {
                    val thousands = count / 1000.0
                    if ((thousands * 10) % 10 <= 0.5) {
                        "${Math.round(thousands)}K"
                    } else {
                        "%.1fK".format(thousands)
                    }
                }
                else -> "$count"
            }
        }
    }
}
