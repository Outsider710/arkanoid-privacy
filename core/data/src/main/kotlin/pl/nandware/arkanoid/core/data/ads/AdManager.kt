package pl.nandware.arkanoid.core.data.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import timber.log.Timber

/**
 * Manager zarządzający reklamami Google AdMob.
 *
 * Obsługuje:
 * - Banner Ads (reklamy banerowe)
 * - Interstitial Ads (reklamy pełnoekranowe)
 * - Rewarded Ads (reklamy z nagrodą)
 */
class AdManager(private val context: Context) {

    companion object {
        // UWAGA: Użyj testowych ID Google aby sprawdzić czy reklamy działają
        // Twoje prawdziwe ID mogą potrzebować do 24h aktywacji w AdMob
        
        private const val USE_TEST_ADS = true // Zmień na false gdy testowe zadziałają
        
        // TESTOWE ID GOOGLE (działają od razu):
        private const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
        private const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
        private const val TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
        
        // TWOJE PRAWDZIWE ID (aktywują się po kilku godzinach):
        private const val PROD_BANNER_MENU_ID = "ca-app-pub-1640114040673142/2517197796"
        private const val PROD_BANNER_RANKING_ID = "ca-app-pub-1640114040673142/8891034456"
        private const val PROD_INTERSTITIAL_ID = "ca-app-pub-1640114040673142/9520213129"
        private const val PROD_REWARDED_ID = "ca-app-pub-1640114040673142/9776806957"
        
        // ID używane w aplikacji:
        private val BANNER_MENU_ID = if (USE_TEST_ADS) TEST_BANNER_ID else PROD_BANNER_MENU_ID
        private val BANNER_RANKING_ID = if (USE_TEST_ADS) TEST_BANNER_ID else PROD_BANNER_RANKING_ID
        private val INTERSTITIAL_ID = if (USE_TEST_ADS) TEST_INTERSTITIAL_ID else PROD_INTERSTITIAL_ID
        private val REWARDED_ID = if (USE_TEST_ADS) TEST_REWARDED_ID else PROD_REWARDED_ID

        // Częstotliwość wyświetlania interstitial (co ile gier)
        private const val INTERSTITIAL_FREQUENCY = 3
    }

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var interstitialAdCount = 0

    init {
        // Załaduj reklamy przy inicjalizacji
        loadInterstitialAd()
        loadRewardedAd()
    }

    /**
     * Ładuje reklamę Interstitial w tle.
     */
    fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            INTERSTITIAL_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Timber.d("✅ Interstitial ad loaded successfully")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    Timber.e("❌ Interstitial ad failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Pokazuje reklamę Interstitial z kontrolą częstotliwości.
     *
     * @param activity Aktywność do wyświetlenia reklamy
     * @param onAdDismissed Callback wywoływany po zamknięciu reklamy
     */
    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        interstitialAdCount++

        // Pokaż reklamę tylko co N gier (aby nie irytować użytkownika)
        if (interstitialAdCount % INTERSTITIAL_FREQUENCY != 0) {
            Timber.d("⏭️ Skipping interstitial ad (count: $interstitialAdCount)")
            onAdDismissed()
            return
        }

        interstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Timber.d("✅ Interstitial ad dismissed")
                    interstitialAd = null
                    loadInterstitialAd() // Załaduj kolejną reklamę
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Timber.e("❌ Interstitial ad failed to show: ${error.message}")
                    interstitialAd = null
                    onAdDismissed()
                }

                override fun onAdShowedFullScreenContent() {
                    Timber.d("📺 Interstitial ad showed")
                }
            }
            ad.show(activity)
        } ?: run {
            Timber.w("⚠️ Interstitial ad not ready")
            onAdDismissed()
        }
    }

    /**
     * Ładuje reklamę Rewarded w tle.
     */
    fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            REWARDED_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    Timber.d("✅ Rewarded ad loaded successfully")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    Timber.e("❌ Rewarded ad failed to load: ${error.message}")
                }
            }
        )
    }

    /**
     * Pokazuje reklamę Rewarded z nagrodą dla użytkownika.
     *
     * @param activity Aktywność do wyświetlenia reklamy
     * @param onRewarded Callback wywoływany gdy użytkownik obejrzy całą reklamę
     * @param onAdDismissed Callback wywoływany po zamknięciu reklamy
     */
    fun showRewardedAd(
        activity: Activity,
        onRewarded: () -> Unit,
        onAdDismissed: () -> Unit
    ) {
        rewardedAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Timber.d("✅ Rewarded ad dismissed")
                    rewardedAd = null
                    loadRewardedAd() // Załaduj kolejną reklamę
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Timber.e("❌ Rewarded ad failed to show: ${error.message}")
                    rewardedAd = null
                    onAdDismissed()
                }

                override fun onAdShowedFullScreenContent() {
                    Timber.d("📺 Rewarded ad showed")
                }
            }

            ad.show(activity) { rewardItem ->
                // Nagroda przyznana! Użytkownik obejrzał całą reklamę
                Timber.d("🎁 User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                onRewarded()
            }
        } ?: run {
            Timber.w("⚠️ Rewarded ad not ready")
            onAdDismissed()
        }
    }

    /**
     * Sprawdza czy reklama Rewarded jest gotowa do wyświetlenia.
     */
    fun isRewardedAdReady(): Boolean = rewardedAd != null

    /**
     * Tworzy widok bannera reklamowego.
     *
     * @param isMenuBanner True dla bannera w menu, false dla rankingu
     * @return AdView gotowy do dodania do UI
     */
    fun createBannerAd(isMenuBanner: Boolean): AdView {
        return AdView(context).apply {
            adUnitId = if (isMenuBanner) BANNER_MENU_ID else BANNER_RANKING_ID
            setAdSize(AdSize.BANNER)

            // Załaduj reklamę
            val adRequest = AdRequest.Builder().build()
            loadAd(adRequest)

            Timber.d("📰 Banner ad created (menu: $isMenuBanner)")
        }
    }

    /**
     * Resetuje licznik interstitial (np. przy restarcie aplikacji).
     */
    fun resetInterstitialCounter() {
        interstitialAdCount = 0
        Timber.d("🔄 Interstitial counter reset")
    }
}

