package git.artdeell.mojo.fragments;

import android.app.Activity;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import git.artdeell.mojo.R;

/**
 * Optional, consent-aware banner ads for the launcher home screen.
 * Uses Google's official test IDs until the publisher supplies production IDs
 * via ADMOB_APP_ID and ADMOB_BANNER_AD_UNIT_ID Gradle properties.
 */
final class BucketAds {
    private final Activity activity;
    private final LinearLayout container;
    private ConsentInformation consentInformation;
    private AdView adView;
    private boolean destroyed;
    private boolean bannerRequested;

    BucketAds(Activity activity, LinearLayout container) {
        this.activity = activity;
        this.container = container;
    }

    void requestConsentAndLoad() {
        if (destroyed || activity.isFinishing()) return;
        consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        ConsentRequestParameters parameters = new ConsentRequestParameters.Builder().build();

        consentInformation.requestConsentInfoUpdate(
                activity,
                parameters,
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        activity,
                        formError -> finishConsentFlow()),
                error -> finishConsentFlow());
    }

    private void finishConsentFlow() {
        if (destroyed || activity.isFinishing()) return;
        showPrivacyOptionsIfRequired();
        if (consentInformation != null && consentInformation.canRequestAds()) {
            loadBanner();
        }
    }

    private void showPrivacyOptionsIfRequired() {
        if (consentInformation == null
                || consentInformation.getPrivacyOptionsRequirementStatus()
                != ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED) {
            return;
        }

        TextView privacyOptions = new TextView(activity);
        privacyOptions.setText("Ad privacy options");
        privacyOptions.setTextColor(Color.rgb(168, 189, 183));
        privacyOptions.setTextSize(11);
        privacyOptions.setGravity(Gravity.CENTER);
        privacyOptions.setPadding(8, 4, 8, 6);
        privacyOptions.setContentDescription("Open advertising privacy options");
        privacyOptions.setOnClickListener(v ->
                UserMessagingPlatform.showPrivacyOptionsForm(
                        activity,
                        formError -> {
                            if (!destroyed && consentInformation.canRequestAds()) {
                                loadBanner();
                            }
                        }));
        container.addView(privacyOptions,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        container.setVisibility(View.VISIBLE);
    }

    private void loadBanner() {
        if (destroyed || bannerRequested || activity.isFinishing()) return;
        bannerRequested = true;
        MobileAds.initialize(activity, initializationStatus -> activity.runOnUiThread(() -> {
            if (destroyed || activity.isFinishing()) return;

            TextView adLabel = new TextView(activity);
            adLabel.setText("Advertisement");
            adLabel.setTextColor(Color.rgb(168, 189, 183));
            adLabel.setTextSize(9);
            adLabel.setGravity(Gravity.CENTER);
            adLabel.setPadding(0, 2, 0, 2);
            container.addView(adLabel,
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT));

            adView = new AdView(activity);
            adView.setAdSize(AdSize.BANNER);
            adView.setAdUnitId(activity.getString(R.string.admob_banner_ad_unit_id));
            LinearLayout.LayoutParams adParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            adParams.gravity = Gravity.CENTER;
            container.addView(adView, adParams);
            container.setVisibility(View.VISIBLE);
            adView.loadAd(new AdRequest.Builder().build());
        }));
    }

    void destroy() {
        destroyed = true;
        if (adView != null) {
            adView.destroy();
            adView = null;
        }
        container.removeAllViews();
        container.setVisibility(View.GONE);
    }
}
