
/*

By MoonPower (Momo-AUX1) GPLv3 License
   This file is part of ARMSX2.

   ARMSX2 is free software: you can redistribute it and/or modify
   it under the terms of the GNU General Public License as published by
   the Free Software Foundation, either version 3 of the License, or
   (at your option) any later version.

   ARMSX2 is distributed in the hope that it will be useful,
   but WITHOUT ANY WARRANTY; without even implied warranty of
   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
   GNU General Public License for more details.

   You should have received a copy of the GNU General Public License
   along with ARMSX2.  If not, see <http://www.gnu.org/licenses/>.

*/

package kr.co.iefriends.pcsx2;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StyleRes;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.color.DynamicColors;

import kr.co.iefriends.pcsx2.R;
import kr.co.iefriends.pcsx2.utils.AppLocaleManager;
import kr.co.iefriends.pcsx2.utils.DiscordBridge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class App extends Application {

    private static final String PREFS = "armsx2";
    private static final String PREF_THEME_MODE = "pref_theme_mode";
    public static final String THEME_SYSTEM = "system";
    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_AURA_COBALT_LIGHT = "aura_cobalt_light";
    public static final String THEME_AURA_EMERALD_LIGHT = "aura_emerald_light";
    public static final String THEME_AURA_AMETHYST_DARK = "aura_amethyst_dark";
    public static final String THEME_AURA_NEON_DARK = "aura_neon_dark";

    private static @StyleRes int sThemeOverlayRes = 0;
    private static final Set<Activity> sActiveActivities =
            Collections.newSetFromMap(new WeakHashMap<Activity, Boolean>());

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppLocaleManager.attach(base));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        AppLocaleManager.applyAppLocale(this);
        applyThemePreference();
        // Apply Material You !
        DynamicColors.applyToActivitiesIfAvailable(this);
        DiscordBridge.initialize(this);
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, Bundle savedInstanceState) {
                synchronized (sActiveActivities) {
                    sActiveActivities.add(activity);
                }
                if (sThemeOverlayRes != 0) {
                    activity.getTheme().applyStyle(sThemeOverlayRes, true);
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                DiscordBridge.onActivityResumed(activity);
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
                DiscordBridge.onActivityPaused(activity);
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                synchronized (sActiveActivities) {
                    sActiveActivities.remove(activity);
                }
            }
        });
    }

    private void applyThemePreference() {
        applyThemePreference(this);
    }

    public static void applyThemePreference(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String preference = prefs.getString(PREF_THEME_MODE, THEME_SYSTEM);
        @StyleRes int overlay = 0;
        int nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        if (THEME_DARK.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_YES;
        } else if (THEME_LIGHT.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_NO;
        } else if (THEME_AURA_COBALT_LIGHT.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_NO;
            overlay = R.style.ThemeOverlay_ARMSX2_Aura_CobaltLight;
        } else if (THEME_AURA_EMERALD_LIGHT.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_NO;
            overlay = R.style.ThemeOverlay_ARMSX2_Aura_EmeraldLight;
        } else if (THEME_AURA_AMETHYST_DARK.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_YES;
            overlay = R.style.ThemeOverlay_ARMSX2_Aura_AmethystDark;
        } else if (THEME_AURA_NEON_DARK.equals(preference)) {
            nightMode = AppCompatDelegate.MODE_NIGHT_YES;
            overlay = R.style.ThemeOverlay_ARMSX2_Aura_NeonDark;
        }
        sThemeOverlayRes = overlay;
        AppCompatDelegate.setDefaultNightMode(nightMode);
        requestThemeRecreation(context instanceof Activity ? (Activity) context : null);
    }

    public static void persistThemePreference(Context context, String value) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(PREF_THEME_MODE, value).apply();
    }

    public static String getSavedThemePreference(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(PREF_THEME_MODE, THEME_SYSTEM);
    }

    private static void requestThemeRecreation(@Nullable Activity exceptActivity) {
        final ArrayList<Activity> activities;
        synchronized (sActiveActivities) {
            activities = new ArrayList<>(sActiveActivities);
        }
        for (Activity activity : activities) {
            if (activity == null || activity == exceptActivity) {
                continue;
            }
            if (activity.isFinishing()) {
                continue;
            }
            // Check if destroyed (API 17+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed()) {
                continue;
            }
            activity.runOnUiThread(() -> {
                try {
                    if (activity.isFinishing()) {
                        return;
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed()) {
                        return;
                    }
                    // Post recreate to avoid conflicts with ongoing animations
                    activity.getWindow().getDecorView().post(() -> {
                        try {
                            if (!activity.isFinishing() && 
                                !(Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && activity.isDestroyed())) {
                                activity.recreate();
                            }
                        } catch (Exception e) {
                            // Ignore recreate failures to prevent crash
                        }
                    });
                } catch (Exception e) {
                    // Ignore failures to prevent crash
                }
            });
        }
    }
}
