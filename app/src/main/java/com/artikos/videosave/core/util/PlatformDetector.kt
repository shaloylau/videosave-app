package com.artikos.videosave.core.util

import com.artikos.videosave.domain.model.VideoPlatform

object PlatformDetector {
    fun detect(url: String): VideoPlatform {
        val lower = url.lowercase()
        return when {
            lower.contains("facebook.com") || lower.contains("fb.watch") ||
                lower.contains("fb.me") -> VideoPlatform.FACEBOOK
            lower.contains("instagram.com") || lower.contains("instagr.am") ->
                VideoPlatform.INSTAGRAM
            lower.contains("tiktok.com") || lower.contains("vm.tiktok.com") ||
                lower.contains("vt.tiktok.com") -> VideoPlatform.TIKTOK
            else -> VideoPlatform.UNKNOWN
        }
    }
}
