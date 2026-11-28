package ru.mesh.expressive.data.remote

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

enum class ProviderType {
    MESH,
    GOSUSLUGI_MY_SCHOOL
}

/**
 * Конфигурация региона ФГИС «Моя школа» / МЭШ / Госуслуги Моя школа.
 */
data class RegionConfig(
    val rgn: Int,
    val name: String,
    val shortName: String,
    val apiSchoolUrl: String,
    val apiBaseUrl: String,
    val authBaseUrl: String = apiSchoolUrl,
    val usesMosRuOAuth: Boolean = false,
    val providerType: ProviderType = ProviderType.MESH,
    val aliases: List<String> = emptyList()
) {
    val isGosuslugiProvider: Boolean
        get() = providerType == ProviderType.GOSUSLUGI_MY_SCHOOL

    val apiHost: String
        get() = apiSchoolUrl.toHttpUrlOrNull()?.host ?: "school.mos.ru"

    val portalHost: String
        get() = apiBaseUrl.toHttpUrlOrNull()?.host ?: apiHost
}

object RegionRegistry {
    const val REGION_MOSCOW = 77
    const val REGION_GOSUSLUGI_KRASNODAR = 23
    const val REGION_GOSUSLUGI_RF = 99
    const val REGION_CUSTOM = 0

    val MOSCOW = RegionConfig(
        rgn = 77,
        name = "Москва (МЭШ)",
        shortName = "Москва",
        apiSchoolUrl = "https://school.mos.ru",
        apiBaseUrl = "https://dnevnik.mos.ru",
        authBaseUrl = "https://school.mos.ru",
        usesMosRuOAuth = true,
        aliases = listOf("мэш", "москва", "mos", "moscow")
    )

    val GOSUSLUGI_KRASNODAR = RegionConfig(
        rgn = REGION_GOSUSLUGI_KRASNODAR,
        name = "Краснодарский край (Госуслуги Моя школа)",
        shortName = "Краснодар",
        apiSchoolUrl = "https://www.gosuslugi.ru",
        apiBaseUrl = "https://lk.gosuslugi.ru",
        authBaseUrl = "https://esia.gosuslugi.ru",
        providerType = ProviderType.GOSUSLUGI_MY_SCHOOL,
        aliases = listOf("краснодар", "краснодарский", "кубань", "сочи", "госуслуги", "моя школа", "rso23", "kuban", "krasnodar", "23")
    )

    val GOSUSLUGI_RF = RegionConfig(
        rgn = REGION_GOSUSLUGI_RF,
        name = "Госуслуги Моя школа (Вся РФ)",
        shortName = "Госуслуги",
        apiSchoolUrl = "https://www.gosuslugi.ru",
        apiBaseUrl = "https://lk.gosuslugi.ru",
        authBaseUrl = "https://esia.gosuslugi.ru",
        providerType = ProviderType.GOSUSLUGI_MY_SCHOOL,
        aliases = listOf("госуслуги", "моя школа", "епгу", "есиа", "рф", "gosuslugi", "epgu", "esia", "myschool")
    )

    val PRESET_REGIONS: List<RegionConfig> = listOf(
        MOSCOW,
        GOSUSLUGI_KRASNODAR,
        GOSUSLUGI_RF,
        RegionConfig(
            rgn = 50,
            name = "Московская область",
            shortName = "Подмосковье",
            apiSchoolUrl = "https://authedu.mosreg.ru",
            apiBaseUrl = "https://myschool.mosreg.ru",
            aliases = listOf("мо", "подмосковье", "мособласть", "mosreg")
        ),
        RegionConfig(
            rgn = 16,
            name = "Республика Татарстан",
            shortName = "Татарстан",
            apiSchoolUrl = "https://ms-edu.tatar.ru",
            apiBaseUrl = "https://school-edu.tatar.ru",
            aliases = listOf("татарстан", "казань", "tatar", "tatarstan")
        ),
        RegionConfig(
            rgn = 2,
            name = "Республика Башкортостан",
            shortName = "Башкортостан",
            apiSchoolUrl = "https://dnevnik.edurb.ru",
            apiBaseUrl = "https://dnevnik.edurb.ru",
            aliases = listOf("башкортостан", "башкирия", "уфа", "edurb", "02")
        ),
        RegionConfig(
            rgn = 72,
            name = "Тюменская область",
            shortName = "Тюмень",
            apiSchoolUrl = "https://myschool.72to.ru",
            apiBaseUrl = "https://myschool.72to.ru",
            aliases = listOf("тюмень", "тюменская", "72to")
        ),
        RegionConfig(
            rgn = 40,
            name = "Калужская область",
            shortName = "Калуга",
            apiSchoolUrl = "https://education.admoblkaluga.ru",
            apiBaseUrl = "https://dnevnik.admoblkaluga.ru",
            aliases = listOf("калуга", "калужская", "admoblkaluga")
        ),
        RegionConfig(
            rgn = 5,
            name = "Республика Дагестан",
            shortName = "Дагестан",
            apiSchoolUrl = "https://myschool.05edu.ru",
            apiBaseUrl = "https://education.05edu.ru",
            aliases = listOf("дагестан", "махачкала", "05edu", "05")
        ),
        RegionConfig(
            rgn = 89,
            name = "Ямало-Ненецкий автономный округ",
            shortName = "ЯНАО",
            apiSchoolUrl = "https://school.yanao.ru",
            apiBaseUrl = "https://yanao.ru",
            aliases = listOf("янао", "ямал", "ямало-ненецкий", "салехард", "yanao")
        ),
        RegionConfig(
            rgn = 35,
            name = "Вологодская область",
            shortName = "Вологда",
            apiSchoolUrl = "https://dnevnik.edu35.ru",
            apiBaseUrl = "https://dnevnik.edu35.ru",
            aliases = listOf("вологда", "вологодская", "череповец", "edu35")
        ),
        RegionConfig(
            rgn = 10,
            name = "Республика Карелия",
            shortName = "Карелия",
            apiSchoolUrl = "https://karelia.minedu.ru",
            apiBaseUrl = "https://karelia.minedu.ru",
            aliases = listOf("карелия", "петрозаводск", "karelia")
        ),
        RegionConfig(
            rgn = 51,
            name = "Мурманская область",
            shortName = "Мурманск",
            apiSchoolUrl = "https://edu.mso51.ru",
            apiBaseUrl = "https://edu.mso51.ru",
            aliases = listOf("мурманск", "мурманская", "mso51")
        ),
        RegionConfig(
            rgn = 69,
            name = "Тверская область",
            shortName = "Тверь",
            apiSchoolUrl = "https://dnevnik.tvobr.ru",
            apiBaseUrl = "https://dnevnik.tvobr.ru",
            aliases = listOf("тверь", "тверская", "tvobr")
        )
    )

    @Volatile
    var currentRegion: RegionConfig = MOSCOW
        private set

    fun findById(rgn: Int, customUrl: String? = null): RegionConfig {
        if (rgn == REGION_CUSTOM) {
            val normalized = normalizeBaseUrl(customUrl)
            if (normalized != null) {
                return RegionConfig(
                    rgn = REGION_CUSTOM,
                    name = "Другой регион",
                    shortName = normalized.toHttpUrlOrNull()?.host ?: "Свой сервер",
                    apiSchoolUrl = normalized,
                    apiBaseUrl = normalized,
                    authBaseUrl = normalized,
                    usesMosRuOAuth = false
                )
            }
        }
        return PRESET_REGIONS.firstOrNull { it.rgn == rgn } ?: MOSCOW
    }

    fun setActiveRegion(rgn: Int, customUrl: String? = null): RegionConfig {
        val resolved = findById(rgn, customUrl)
        currentRegion = resolved
        return resolved
    }

    fun normalizeBaseUrl(raw: String?): String? {
        val trimmed = raw?.trim()?.trimEnd('/') ?: return null
        if (trimmed.isBlank()) return null
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val parsed = withScheme.toHttpUrlOrNull() ?: return null
        return "${parsed.scheme}://${parsed.host}"
    }

    fun rewriteUrl(url: String): String {
        val target = currentRegion.apiSchoolUrl.trimEnd('/')
        if (target == "https://school.mos.ru") return url
        return when {
            url.startsWith("https://school.mos.ru") -> target + url.removePrefix("https://school.mos.ru")
            url.startsWith("http://school.mos.ru") -> target + url.removePrefix("http://school.mos.ru")
            url.startsWith("/") -> "$target$url"
            else -> url
        }
    }

    fun isKnownSchoolHost(host: String): Boolean {
        if (host.contains("school.mos.ru") || host.contains("mos.ru")) return true
        if (host == currentRegion.apiHost || host == currentRegion.portalHost) return true
        return PRESET_REGIONS.any { host == it.apiHost || host == it.portalHost }
    }

    fun searchRegions(query: String): List<RegionConfig> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return PRESET_REGIONS
        val normalizedHost = normalizeBaseUrl(trimmed)?.toHttpUrlOrNull()?.host?.lowercase()
        return PRESET_REGIONS.filter { region ->
            region.name.lowercase().contains(trimmed) ||
                region.shortName.lowercase().contains(trimmed) ||
                region.rgn.toString() == trimmed ||
                region.apiHost.lowercase().contains(trimmed) ||
                region.portalHost.lowercase().contains(trimmed) ||
                region.aliases.any { it.lowercase().contains(trimmed) } ||
                (normalizedHost != null && (
                    region.apiHost.equals(normalizedHost, ignoreCase = true) ||
                        region.portalHost.equals(normalizedHost, ignoreCase = true)
                    ))
        }
    }

    fun detectDomainFromQuery(query: String): String? {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() } || !trimmed.contains('.')) {
            return null
        }
        val normalized = normalizeBaseUrl(trimmed) ?: return null
        val host = normalized.toHttpUrlOrNull()?.host ?: return null
        val parts = host.split('.')
        if (parts.size < 2 || parts.any { it.isBlank() } || parts.last().length < 2) {
            return null
        }
        return normalized
    }
}
