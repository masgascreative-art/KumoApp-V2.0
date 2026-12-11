package com.kumopoi.app

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdBlocker {
    // Domain iklan & pelacak yang umum. Tambahkan sendiri kalau masih ada iklan yang lolos.
    private val AD_HOSTS = setOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "pagead2.googlesyndication.com", "googletagservices.com",
        "google-analytics.com", "googletagmanager.com", "imasdk.googleapis.com",
        "adnxs.com", "adsrvr.org", "taboola.com", "outbrain.com", "criteo.com", "criteo.net",
        "amazon-adsystem.com", "pubmatic.com", "rubiconproject.com", "openx.net",
        "popads.net", "popcash.net", "propellerads.com", "propellerclick.com",
        "adsterra.com", "adsterratech.com", "highperformanceformat.com", "profitableratecpm.com",
        "exoclick.com", "exdynsrv.com", "juicyads.com", "trafficjunky.net", "hilltopads.net",
        "adcash.com", "clickadu.com", "monetag.com", "onclickads.net", "onclckmn.com",
        "a-ads.com", "coinzilla.com", "mgid.com", "revcontent.com", "zeydoo.com",
        "yllix.com", "admaven.com", "ad-maven.com", "galaksion.com", "richads.com",
        "effectivegatecpm.com", "displayvertising.com", "acint.net", "bidvertiser.com",
        "infolinks.com", "media.net", "adskeeper.com", "popunder.net", "dtscout.com"
    )

    // Kata yang biasa muncul di URL iklan
    private val AD_KEYWORDS = listOf("/ads/", "/adserver", "popunder", "/pop.js", "adsbygoogle", "/banner/")

    fun isAd(uri: Uri?): Boolean {
        val host = uri?.host?.lowercase() ?: return false
        if (AD_HOSTS.any { host == it || host.endsWith(".$it") }) return true
        val url = uri.toString().lowercase()
        return AD_KEYWORDS.any { url.contains(it) }
    }

    fun emptyResponse() = WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))

    // CSS untuk menyembunyikan kotak-kotak iklan yang tersisa
    const val HIDE_ADS_JS = """
        (function(){
          var css = 'ins.adsbygoogle,[id^="google_ads"],[id*="div-gpt-ad"],iframe[src*="ads"],' +
            '[class*="ad-banner"],[class*="adsbox"],[class*="ad-container"],[id*="ad-container"],' +
            '[class*="sticky-ad"],[class*="popup-ad"],[class*="advert"],[id*="advert"]' +
            '{display:none!important;height:0!important;}';
          var s = document.createElement('style'); s.textContent = css;
          (document.head || document.documentElement).appendChild(s);
          window.open = function(){ return null; };  // blokir popup
        })();
    """
}
