package io.geekcrimesunit.carriercraft.data

import io.geekcrimesunit.carriercraft.model.CarrierPreset
import io.geekcrimesunit.carriercraft.model.RegionGroup

object CarrierPresets {
    val all: List<CarrierPreset> = listOf(
        // East Asia
        CarrierPreset("jp_docomo", "🇯🇵", "Japan", RegionGroup.EAST_ASIA, "NTT DOCOMO", "440", "10", "jp"),
        CarrierPreset("jp_softbank", "🇯🇵", "Japan", RegionGroup.EAST_ASIA, "SoftBank", "440", "20", "jp"),
        CarrierPreset("jp_au", "🇯🇵", "Japan", RegionGroup.EAST_ASIA, "au (KDDI)", "440", "50", "jp"),
        CarrierPreset("jp_rakuten", "🇯🇵", "Japan", RegionGroup.EAST_ASIA, "Rakuten Mobile", "440", "11", "jp"),
        CarrierPreset("kr_skt", "🇰🇷", "South Korea", RegionGroup.EAST_ASIA, "SK Telecom", "450", "05", "kr"),
        CarrierPreset("kr_kt", "🇰🇷", "South Korea", RegionGroup.EAST_ASIA, "KT", "450", "08", "kr"),
        CarrierPreset("kr_lgu", "🇰🇷", "South Korea", RegionGroup.EAST_ASIA, "LG U+", "450", "06", "kr"),
        CarrierPreset("tw_cht", "🇹🇼", "Taiwan", RegionGroup.EAST_ASIA, "Chunghwa Telecom", "466", "92", "tw"),
        CarrierPreset("tw_twm", "🇹🇼", "Taiwan", RegionGroup.EAST_ASIA, "Taiwan Mobile", "466", "97", "tw"),
        CarrierPreset("tw_fet", "🇹🇼", "Taiwan", RegionGroup.EAST_ASIA, "FarEasTone", "466", "01", "tw"),
        CarrierPreset("hk_csl", "🇭🇰", "Hong Kong", RegionGroup.EAST_ASIA, "csl.", "454", "00", "hk"),
        CarrierPreset("hk_3hk", "🇭🇰", "Hong Kong", RegionGroup.EAST_ASIA, "3 HK", "454", "03", "hk"),
        CarrierPreset("hk_cmhk", "🇭🇰", "Hong Kong", RegionGroup.EAST_ASIA, "CMHK", "454", "12", "hk"),
        CarrierPreset("mo_ctm", "🇲🇴", "Macao", RegionGroup.EAST_ASIA, "CTM", "455", "01", "mo"),
        CarrierPreset("cn_cmcc", "🇨🇳", "China", RegionGroup.EAST_ASIA, "CMCC", "460", "00", "cn"),
        CarrierPreset("cn_cucc", "🇨🇳", "China", RegionGroup.EAST_ASIA, "China Unicom", "460", "01", "cn"),
        CarrierPreset("cn_ctcc", "🇨🇳", "China", RegionGroup.EAST_ASIA, "China Telecom", "460", "03", "cn"),

        // North America
        CarrierPreset("us_tmobile", "🇺🇸", "United States", RegionGroup.NORTH_AMERICA, "T-Mobile", "310", "260", "us"),
        CarrierPreset("us_att", "🇺🇸", "United States", RegionGroup.NORTH_AMERICA, "AT&T", "310", "410", "us"),
        CarrierPreset("us_verizon", "🇺🇸", "United States", RegionGroup.NORTH_AMERICA, "Verizon", "311", "480", "us"),
        CarrierPreset("ca_rogers", "🇨🇦", "Canada", RegionGroup.NORTH_AMERICA, "Rogers", "302", "720", "ca"),
        CarrierPreset("ca_bell", "🇨🇦", "Canada", RegionGroup.NORTH_AMERICA, "Bell", "302", "610", "ca"),
        CarrierPreset("mx_telcel", "🇲🇽", "Mexico", RegionGroup.NORTH_AMERICA, "Telcel", "334", "020", "mx"),

        // Europe
        CarrierPreset("gb_ee", "🇬🇧", "United Kingdom", RegionGroup.EUROPE, "EE", "234", "30", "gb"),
        CarrierPreset("gb_vodafone", "🇬🇧", "United Kingdom", RegionGroup.EUROPE, "Vodafone UK", "234", "15", "gb"),
        CarrierPreset("de_telekom", "🇩🇪", "Germany", RegionGroup.EUROPE, "Telekom.de", "262", "01", "de"),
        CarrierPreset("de_vodafone", "🇩🇪", "Germany", RegionGroup.EUROPE, "Vodafone.de", "262", "02", "de"),
        CarrierPreset("fr_orange", "🇫🇷", "France", RegionGroup.EUROPE, "Orange F", "208", "01", "fr"),
        CarrierPreset("nl_kpn", "🇳🇱", "Netherlands", RegionGroup.EUROPE, "KPN", "204", "08", "nl"),
        CarrierPreset("ch_swisscom", "🇨🇭", "Switzerland", RegionGroup.EUROPE, "Swisscom", "228", "01", "ch"),
        CarrierPreset("it_tim", "🇮🇹", "Italy", RegionGroup.EUROPE, "TIM", "222", "01", "it"),
        CarrierPreset("es_movistar", "🇪🇸", "Spain", RegionGroup.EUROPE, "Movistar", "214", "07", "es"),
        CarrierPreset("tr_turkcell", "🇹🇷", "Turkey", RegionGroup.EUROPE, "Turkcell", "286", "01", "tr"),
        CarrierPreset("ru_mts", "🇷🇺", "Russia", RegionGroup.EUROPE, "MTS", "250", "01", "ru"),

        // SE & South Asia
        CarrierPreset("sg_singtel", "🇸🇬", "Singapore", RegionGroup.SEA_SOUTH_ASIA, "Singtel", "525", "01", "sg"),
        CarrierPreset("my_maxis", "🇲🇾", "Malaysia", RegionGroup.SEA_SOUTH_ASIA, "Maxis", "502", "12", "my"),
        CarrierPreset("th_ais", "🇹🇭", "Thailand", RegionGroup.SEA_SOUTH_ASIA, "AIS", "520", "03", "th"),
        CarrierPreset("vn_viettel", "🇻🇳", "Vietnam", RegionGroup.SEA_SOUTH_ASIA, "Viettel", "452", "04", "vn"),
        CarrierPreset("ph_globe", "🇵🇭", "Philippines", RegionGroup.SEA_SOUTH_ASIA, "Globe", "515", "02", "ph"),
        CarrierPreset("id_telkomsel", "🇮🇩", "Indonesia", RegionGroup.SEA_SOUTH_ASIA, "Telkomsel", "510", "10", "id"),
        CarrierPreset("in_jio", "🇮🇳", "India", RegionGroup.SEA_SOUTH_ASIA, "Jio 4G", "405", "840", "in"),

        // Oceania & South America
        CarrierPreset("au_telstra", "🇦🇺", "Australia", RegionGroup.OCEANIA_SA, "Telstra", "505", "01", "au"),
        CarrierPreset("nz_spark", "🇳🇿", "New Zealand", RegionGroup.OCEANIA_SA, "Spark NZ", "530", "05", "nz"),
        CarrierPreset("br_vivo", "🇧🇷", "Brazil", RegionGroup.OCEANIA_SA, "Vivo", "724", "06", "br"),
        CarrierPreset("ar_claro", "🇦🇷", "Argentina", RegionGroup.OCEANIA_SA, "Claro AR", "722", "310", "ar"),
    )

    private val byId = all.associateBy { it.id }

    fun findById(id: String?): CarrierPreset? = id?.let { byId[it] }

    fun findByNumeric(mcc: String, mnc: String): CarrierPreset? =
        all.firstOrNull { it.mcc == mcc && it.mnc == mnc }
}
