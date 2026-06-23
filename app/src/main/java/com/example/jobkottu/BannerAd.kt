package com.example.jobkottu

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAd() {

    AndroidView(
        factory = { context ->

            AdView(context).apply {
                setAdSize(AdSize.BANNER)

                adUnitId =
                    "ca-app-pub-3940256099942544/6300978111"

                loadAd(
                    AdRequest.Builder().build()
                )

                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        }
    )
}