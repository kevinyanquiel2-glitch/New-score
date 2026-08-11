package com.example.data

import android.content.Context
import android.content.SharedPreferences

enum class AppThemeMode(val id: String) {
    OSCURO("oscuro"),
    CLARO("claro"),
    ROSA("rosa"),
    AZUL("azul")
}

enum class PhotoQuality(val id: String) {
    ALTA("alta"),
    MEDIA("media"),
    BAJA("baja")
}

enum class AppLanguage(val code: String, val flag: String, val nativeName: String) {
    ESPANOL("es", "🇪🇸", "Español"),
    INGLES("en", "🇺🇸", "English"),
    ITALIANO("it", "🇮🇹", "Italiano"),
    PORTUGUES("pt", "🇵🇹", "Português"),
    FRANCES("fr", "🇫🇷", "Français"),
    ALEMAN("de", "🇩🇪", "Deutsch")
}

data class SettingsState(
    val themeMode: AppThemeMode = AppThemeMode.OSCURO,
    val photoQuality: PhotoQuality = PhotoQuality.ALTA,
    val shutterSound: Boolean = true,
    val saveToGallery: Boolean = true,
    val enableReminders: Boolean = true,
    val reminderTime: String = "08:00",
    val enableChallenges: Boolean = true,
    val challengeType: String = "Reto 7 Días",
    val language: AppLanguage = AppLanguage.ESPANOL,
    val welcomeAccepted: Boolean = false
)

class SettingsPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("beauty_score_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): SettingsState {
        val themeStr = prefs.getString("theme", AppThemeMode.OSCURO.id) ?: AppThemeMode.OSCURO.id
        val themeMode = AppThemeMode.entries.find { it.id == themeStr } ?: AppThemeMode.OSCURO

        val qualityStr = prefs.getString("quality", PhotoQuality.ALTA.id) ?: PhotoQuality.ALTA.id
        val quality = PhotoQuality.entries.find { it.id == qualityStr } ?: PhotoQuality.ALTA

        val sound = prefs.getBoolean("shutter_sound", true)
        val saveGallery = prefs.getBoolean("save_gallery", true)
        val reminders = prefs.getBoolean("reminders", true)
        val reminderTime = prefs.getString("reminder_time", "08:00") ?: "08:00"
        val challenges = prefs.getBoolean("challenges", true)
        val challengeType = prefs.getString("challenge_type", "Reto 7 Días") ?: "Reto 7 Días"

        val langCode = prefs.getString("language", AppLanguage.ESPANOL.code) ?: AppLanguage.ESPANOL.code
        val language = AppLanguage.entries.find { it.code == langCode } ?: AppLanguage.ESPANOL

        val welcomeAccepted = prefs.getBoolean("welcome_accepted", false)

        return SettingsState(
            themeMode = themeMode,
            photoQuality = quality,
            shutterSound = sound,
            saveToGallery = saveGallery,
            enableReminders = reminders,
            reminderTime = reminderTime,
            enableChallenges = challenges,
            challengeType = challengeType,
            language = language,
            welcomeAccepted = welcomeAccepted
        )
    }

    fun saveSettings(state: SettingsState) {
        prefs.edit()
            .putString("theme", state.themeMode.id)
            .putString("quality", state.photoQuality.id)
            .putBoolean("shutter_sound", state.shutterSound)
            .putBoolean("save_gallery", state.saveToGallery)
            .putBoolean("reminders", state.enableReminders)
            .putString("reminder_time", state.reminderTime)
            .putBoolean("challenges", state.enableChallenges)
            .putString("challenge_type", state.challengeType)
            .putString("language", state.language.code)
            .putBoolean("welcome_accepted", state.welcomeAccepted)
            .apply()
    }

    fun incrementChallengeDay(): Int {
        val current = prefs.getInt("challenge_day", 0)
        val next = current + 1
        prefs.edit().putInt("challenge_day", next).apply()
        return next
    }

    fun getChallengeDay(): Int {
        return prefs.getInt("challenge_day", 0)
    }

    fun resetChallengeDay() {
        prefs.edit().putInt("challenge_day", 0).apply()
    }
}

object AppStrings {
    fun get(lang: AppLanguage): Map<String, String> {
        return when (lang) {
            AppLanguage.ESPANOL -> mapOf(
                "title_settings" to "Ajustes",
                "back" to "Atrás",
                "section_appearance" to "Apariencia",
                "mode_dark" to "Modo Oscuro",
                "mode_light" to "Modo Claro",
                "mode_pink" to "Color Rosa",
                "mode_blue" to "Color Azul",
                "section_camera" to "Cámara",
                "photo_resolution" to "Resolución de la foto",
                "quality_high" to "Alta Calidad",
                "quality_medium" to "Media Calidad",
                "quality_low" to "Baja Calidad",
                "shutter_sound" to "Sonido al tomar la foto",
                "save_gallery" to "Guardar fotos en la galería",
                "section_notifications" to "Notificaciones",
                "daily_reminders" to "Recordatorios diarios de cuidado",
                "reminder_time" to "Horario del recordatorio",
                "skincare_challenges" to "Retos de cuidado facial",
                "challenge_type" to "Tipo de reto",
                "section_language" to "Idioma de la aplicación",
                "saved_changes" to "Cambios guardados correctamente",
                "tab_gallery" to "Galería",
                "tab_scan" to "Clasificar",
                "tab_record" to "Récord",
                "tab_stats" to "Estadísticas"
            )
            AppLanguage.INGLES -> mapOf(
                "title_settings" to "Settings",
                "back" to "Back",
                "section_appearance" to "Appearance",
                "mode_dark" to "Dark Mode",
                "mode_light" to "Light Mode",
                "mode_pink" to "Pink Color",
                "mode_blue" to "Blue Color",
                "section_camera" to "Camera",
                "photo_resolution" to "Photo Resolution",
                "quality_high" to "High Quality",
                "quality_medium" to "Medium Quality",
                "quality_low" to "Low Quality",
                "shutter_sound" to "Shutter sound when taking photo",
                "save_gallery" to "Save photos to gallery",
                "section_notifications" to "Notifications",
                "daily_reminders" to "Daily care reminders",
                "reminder_time" to "Reminder time",
                "skincare_challenges" to "Skincare challenges",
                "challenge_type" to "Challenge type",
                "section_language" to "App Language",
                "saved_changes" to "Settings updated successfully",
                "tab_gallery" to "Gallery",
                "tab_scan" to "Classify",
                "tab_record" to "Record",
                "tab_stats" to "Stats"
            )
            AppLanguage.ITALIANO -> mapOf(
                "title_settings" to "Impostazioni",
                "back" to "Indietro",
                "section_appearance" to "Aspetto",
                "mode_dark" to "Modalità Scura",
                "mode_light" to "Modalità Chiara",
                "mode_pink" to "Colore Rosa",
                "mode_blue" to "Colore Blu",
                "section_camera" to "Fotocamera",
                "photo_resolution" to "Risoluzione foto",
                "quality_high" to "Alta Qualità",
                "quality_medium" to "Media Qualità",
                "quality_low" to "Bassa Qualità",
                "shutter_sound" to "Suono dello scatto",
                "save_gallery" to "Salva foto nella galleria",
                "section_notifications" to "Notifiche",
                "daily_reminders" to "Promemoria giornalieri di cura",
                "reminder_time" to "Orario del promemoria",
                "skincare_challenges" to "Sfide per la cura del viso",
                "challenge_type" to "Tipo di sfida",
                "section_language" to "Lingua dell'applicazione",
                "saved_changes" to "Impostazioni salvate con successo",
                "tab_gallery" to "Galleria",
                "tab_scan" to "Classifica",
                "tab_record" to "Record",
                "tab_stats" to "Statistiche"
            )
            AppLanguage.PORTUGUES -> mapOf(
                "title_settings" to "Configurações",
                "back" to "Voltar",
                "section_appearance" to "Aparência",
                "mode_dark" to "Modo Escuro",
                "mode_light" to "Modo Claro",
                "mode_pink" to "Cor Rosa",
                "mode_blue" to "Cor Azul",
                "section_camera" to "Câmera",
                "photo_resolution" to "Resolução da foto",
                "quality_high" to "Alta Qualidade",
                "quality_medium" to "Média Qualidade",
                "quality_low" to "Baixa Qualidade",
                "shutter_sound" to "Som ao tirar a foto",
                "save_gallery" to "Salvar fotos na galeria",
                "section_notifications" to "Notificações",
                "daily_reminders" to "Lembretes diários de cuidados",
                "reminder_time" to "Horário do lembrete",
                "skincare_challenges" to "Desafios de cuidados com a pele",
                "challenge_type" to "Tipo de desafio",
                "section_language" to "Idioma do aplicativo",
                "saved_changes" to "Configurações salvas com sucesso",
                "tab_gallery" to "Galeria",
                "tab_scan" to "Classificar",
                "tab_record" to "Record",
                "tab_stats" to "Estatísticas"
            )
            AppLanguage.FRANCES -> mapOf(
                "title_settings" to "Paramètres",
                "back" to "Retour",
                "section_appearance" to "Apparence",
                "mode_dark" to "Mode Sombre",
                "mode_light" to "Mode Clair",
                "mode_pink" to "Couleur Rose",
                "mode_blue" to "Couleur Bleue",
                "section_camera" to "Appareil Photo",
                "photo_resolution" to "Résolution photo",
                "quality_high" to "Haute Qualité",
                "quality_medium" to "Qualité Moyenne",
                "quality_low" to "Basse Qualité",
                "shutter_sound" to "Son del'obturateur",
                "save_gallery" to "Enregistrer dans la galerie",
                "section_notifications" to "Notifications",
                "daily_reminders" to "Rappels de soins quotidiens",
                "reminder_time" to "Heure du rappel",
                "skincare_challenges" to "Défis soins de la peau",
                "challenge_type" to "Type de défi",
                "section_language" to "Langue de l'application",
                "saved_changes" to "Modifications enregistrées",
                "tab_gallery" to "Galerie",
                "tab_scan" to "Classer",
                "tab_record" to "Record",
                "tab_stats" to "Statistiques"
            )
            AppLanguage.ALEMAN -> mapOf(
                "title_settings" to "Einstellungen",
                "back" to "Zurück",
                "section_appearance" to "Erscheinungsbild",
                "mode_dark" to "Dunkler Modus",
                "mode_light" to "Heller Modus",
                "mode_pink" to "Rosa Farbe",
                "mode_blue" to "Blaue Farbe",
                "section_camera" to "Kamera",
                "photo_resolution" to "Foto-Auflösung",
                "quality_high" to "Hohe Qualität",
                "quality_medium" to "Mittlere Qualität",
                "quality_low" to "Niedrige Qualität",
                "shutter_sound" to "Auslöser-Geräusch",
                "save_gallery" to "Fotos in Galerie speichern",
                "section_notifications" to "Benachrichtigungen",
                "daily_reminders" to "Tägliche Pflege-Erinnerungen",
                "reminder_time" to "Erinnerungszeit",
                "skincare_challenges" to "Hautpflege-Herausforderungen",
                "challenge_type" to "Herausforderungstyp",
                "section_language" to "App-Sprache",
                "saved_changes" to "Einstellungen gespeichert",
                "tab_gallery" to "Galerie",
                "tab_scan" to "Bewerten",
                "tab_record" to "Rekord",
                "tab_stats" to "Statistiken"
            )
        }
    }
}