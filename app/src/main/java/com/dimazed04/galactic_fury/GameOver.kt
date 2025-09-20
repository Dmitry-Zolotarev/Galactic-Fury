package com.dimazed04.galactic_fury

import android.content.Intent
import android.content.pm.ActivityInfo
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.ViewTreeObserver
import android.widget.TextView
import com.dimazed04.galactic_fury.databinding.ActivityGameOverBinding
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import java.io.File
import kotlin.math.roundToInt


class GameOver : AppCompatActivity() {
    lateinit var binding: ActivityGameOverBinding
    var banner1: BannerAdView? = null
    var banner2: BannerAdView? = null
    private val adSize: BannerAdSize
        get() {
            return BannerAdSize.stickySize(this, (W / resources.displayMetrics.density).roundToInt())
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGameOverBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.banner3.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.banner3.viewTreeObserver.removeOnGlobalLayoutListener(this);
                banner1 = loadBannerAd1(adSize)
            }
        })
        binding.banner4.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.banner4.viewTreeObserver.removeOnGlobalLayoutListener(this);
                banner2 = loadBannerAd2(adSize)
            }
        })
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        var points: TextView = findViewById(R.id.points)
        points.text = score.toString()
        setupUncaughtExceptionHandling()
    }
    private fun loadBannerAd1(adSize: BannerAdSize): BannerAdView {
        return binding.banner3.apply {
            setAdSize(adSize)
            setAdUnitId("R-M-6667743-1")
            setBannerAdEventListener(object : BannerAdEventListener {
                override fun onAdLoaded() {
                    // If this callback occurs after the activity is destroyed, you
                    // must call destroy and return or you may get a memory leak.
                    // Note `isDestroyed` is a method on Activity.
                    if (isDestroyed) {
                        banner1?.destroy()
                        return
                    }
                }

                override fun onAdFailedToLoad(adRequestError: AdRequestError) {
                    // Ad failed to load with AdRequestError.
                    // Attempting to load a new ad from the onAdFailedToLoad() method is strongly discouraged.
                }

                override fun onAdClicked() {
                    // Called when a click is recorded for an ad.
                }

                override fun onLeftApplication() {
                    // Called when user is about to leave application (e.g., to go to the browser), as a result of clicking on the ad.
                }

                override fun onReturnedToApplication() {
                    // Called when user returned to application after click.
                }

                override fun onImpression(impressionData: ImpressionData?) {
                    // Called when an impression is recorded for an ad.
                }
            })
            loadAd(
                AdRequest.Builder()
                    // Methods in the AdRequest.Builder class can be used here to specify individual options settings.
                    .build()
            )
        }
    }
    private fun loadBannerAd2(adSize: BannerAdSize): BannerAdView {
        return binding.banner4.apply {
            setAdSize(adSize)
            setAdUnitId("R-M-6667743-1")
            setBannerAdEventListener(object : BannerAdEventListener {
                override fun onAdLoaded() {
                    // If this callback occurs after the activity is destroyed, you
                    // must call destroy and return or you may get a memory leak.
                    // Note `isDestroyed` is a method on Activity.
                    if (isDestroyed) {
                        banner1?.destroy()
                        return
                    }
                }

                override fun onAdFailedToLoad(adRequestError: AdRequestError) {
                    // Ad failed to load with AdRequestError.
                    // Attempting to load a new ad from the onAdFailedToLoad() method is strongly discouraged.
                }

                override fun onAdClicked() {
                    // Called when a click is recorded for an ad.
                }

                override fun onLeftApplication() {
                    // Called when user is about to leave application (e.g., to go to the browser), as a result of clicking on the ad.
                }

                override fun onReturnedToApplication() {
                    // Called when user returned to application after click.
                }

                override fun onImpression(impressionData: ImpressionData?) {
                    // Called when an impression is recorded for an ad.
                }
            })
            loadAd(
                AdRequest.Builder()
                    // Methods in the AdRequest.Builder class can be used here to specify individual options settings.
                    .build()
            )
        }
    }
    fun setupUncaughtExceptionHandling() {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }
    fun exitToMenu() {
        android.os.Process.killProcess(android.os.Process.myPid())
    }
    override fun onBackPressed() {
        super.onBackPressed()
        exitToMenu()
    }

    override fun onPause() {
        super.onPause()
        exitToMenu()
    }
}