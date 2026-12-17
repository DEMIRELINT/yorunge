package com.demirelint.yorunge.data

import com.google.gson.annotations.SerializedName

data class Uydu(
    val no: Int,
    val ad: String,
    val grup: String,
    val tur: String,
    val kurum: String,
    val tarih: String,
    val gorev: String,
    val digerAdlar: List<String>,
    val kaynak: String,
    val model: String,
    val tamAd: String? = null,
    val modelKaynagi: String? = null,
    val onizlemeKaynagi: String? = null
)

// NORAD numarası, katalogla farklı kaynaklardan gelen yörünge verisini eşleştirir.
data class YorungeKaydi(
    @SerializedName("norad_cat_id") val no: Int,
    @SerializedName("tle1") val ilkSatir: String,
    @SerializedName("tle2") val ikinciSatir: String,
    @SerializedName("tle_source") val kaynak: String
)
