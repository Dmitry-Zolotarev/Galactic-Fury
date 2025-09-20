package com.dimazed04.galactic_fury

import android.content.Intent
import android.content.pm.ActivityInfo
import android.media.MediaPlayer
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewTreeObserver
import androidx.appcompat.app.AppCompatActivity
import com.dimazed04.galactic_fury.databinding.ActivityMainMenuBinding
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import java.io.File
import java.util.Timer
import java.util.TimerTask
import kotlin.math.roundToInt


var record: Int = 0
var timer2 = Timer()
lateinit var music: MediaPlayer
class MainMenu : AppCompatActivity() {
    lateinit var binding: ActivityMainMenuBinding
    var banner1: BannerAdView? = null
    var banner2: BannerAdView? = null
    private val adSize: BannerAdSize
        get() {
            val screen = DisplayMetrics()
            windowManager.defaultDisplay.getMetrics(screen)
            W = screen.widthPixels
            return BannerAdSize.stickySize(this, (W / resources.displayMetrics.density).roundToInt())
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        val screen = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(screen)
        W = screen.widthPixels
        H = screen.heightPixels
        binding.banner1.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.banner1.viewTreeObserver.removeOnGlobalLayoutListener(this);
                banner1 = loadBannerAd1(adSize)
            }
        })
        binding.banner2.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.banner2.viewTreeObserver.removeOnGlobalLayoutListener(this);
                banner2 = loadBannerAd2(adSize)
            }
        })
        music = MediaPlayer.create(this, R.raw.music)

        music.start()
        try {
            record = File(this.getExternalFilesDir(null),"score.txt").readText().toInt()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        var menuview: MenuView = findViewById(R.id.best)
        menuview.invalidate()
        val task = object: TimerTask() {
            override fun run() {
                if(isPaused) music.pause()
                else music.start()
            }
        }
        timer2.schedule(task, 0, 20)
    }
    private fun loadBannerAd1(adSize: BannerAdSize): BannerAdView {
        return binding.banner1.apply {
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
        return binding.banner2.apply {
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
    fun startGame(v: View) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        android.os.Process.killProcess(android.os.Process.myPid())
    }
    override fun onPause() {
        super.onPause()
        isPaused = true
    }
    override fun onResume() {
        super.onResume()
        isPaused = false
    }
}