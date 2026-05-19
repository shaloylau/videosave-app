package com.artikos.videosave.domain.model

enum class VideoType(val displayName: String) {
    ANIME("Anime"),
    DEPORTE("Deporte"),
    TECNOLOGIA("Tecnología"),
    HUMOR("Humor"),
    MUSICA("Música"),
    MARKETING("Marketing"),
    EMPRENDIMIENTO("Emprendimiento"),
    EDUCACION("Educación"),
    COCINA("Cocina"),
    VIAJES("Viajes"),
    FITNESS("Fitness"),
    NOTICIAS("Noticias"),
    GAMING("Gaming"),
    MODA("Moda"),
    OTRO("Otro");

    companion object {
        fun fromName(name: String): VideoType =
            entries.firstOrNull { it.name == name } ?: OTRO
    }
}
