package com.tintcheck.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel : ViewModel() {

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("fr")
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setLanguage(lang: String) {
        if (lang in listOf("fr", "en", "ar")) {
            _currentLanguage.value = lang
        }
    }

    fun getString(key: String): String {
        return when (_currentLanguage.value) {
            "en" -> when (key) {
                "app_title" -> "VitraScan"
                "app_subtitle" -> "Smart Glass Diagnostics"
                "home" -> "Home"
                "history" -> "History"
                "scanner" -> "Scanner"
                "profile" -> "Profile & Info"
                "greeting" -> "Hello, Inspector"
                "today" -> "Today"
                "recent_scans" -> "Recent Scans"
                "view_all" -> "View all"
                "no_scans" -> "No scans recorded yet."
                "settings" -> "Settings & About"
                "dark_mode" -> "Dark Mode"
                "language" -> "Language"
                "clear_all" -> "Clear All"
                else -> key
            }
            "ar" -> when (key) {
                "app_title" -> "فيترا سكان"
                "app_subtitle" -> "تشخيص الزجاج الذكي"
                "home" -> "الرئيسية"
                "history" -> "السجل"
                "scanner" -> "مسح"
                "profile" -> "الملف الشخصي"
                "greeting" -> "مرحباً، المفتش"
                "today" -> "اليوم"
                "recent_scans" -> "العمليات الأخيرة"
                "view_all" -> "عرض الكل"
                "no_scans" -> "لا توجد عمليات مسح مسجلة بعد."
                "settings" -> "الإعدادات وحول"
                "dark_mode" -> "الوضع الليلي"
                "language" -> "اللغة"
                "clear_all" -> "مسح الكل"
                else -> key
            }
            else -> when (key) { // fr
                "app_title" -> "VitraScan"
                "app_subtitle" -> "Smart Glass Diagnostics"
                "home" -> "Accueil"
                "history" -> "Historique"
                "scanner" -> "Scanner"
                "profile" -> "Profil & Info"
                "greeting" -> "Bonjour, Inspecteur"
                "today" -> "Aujourd'hui"
                "recent_scans" -> "Scans Récents"
                "view_all" -> "Voir tout"
                "no_scans" -> "Aucun scan enregistré pour le moment."
                "settings" -> "À propos & Profil"
                "dark_mode" -> "Mode Sombre"
                "language" -> "Langue"
                "clear_all" -> "Tout effacer"
                else -> key
            }
        }
    }
}
