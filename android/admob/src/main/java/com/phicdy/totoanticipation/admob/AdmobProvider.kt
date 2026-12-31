package com.phicdy.totoanticipation.admob

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.phicdy.totoanticipation.advertisement.AdProvider

class AdmobProvider : AdProvider {

    override fun init(context: Context) {
        MobileAds.initialize(context) {}
    }

    @Composable
    override fun GameListBanner(modifier: Modifier) {
        val unitId = stringResource(R.string.ad_unit_id_main)
        // AdMob provides the banner only as a View
        AndroidView(
            modifier = modifier,
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = unitId
                    loadAd(AdRequest.Builder().build())
                }
            },
            onRelease = { it.destroy() }
        )
    }
}
