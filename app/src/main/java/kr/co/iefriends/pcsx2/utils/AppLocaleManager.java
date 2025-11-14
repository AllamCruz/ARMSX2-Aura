package kr.co.iefriends.pcsx2.utils;

import android.app.LocaleManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import java.util.Locale;

/**
 * Gerencia o idioma escolhido pelo usuário em todo o aplicativo.
 */
public final class AppLocaleManager {

    private static final String PREFS = "armsx2";
    private static final String PREF_LANGUAGE = "pref_language";
    public static final String LANGUAGE_SYSTEM = "system";

    private AppLocaleManager() {}

    public static Context attach(@NonNull Context context) {
        return updateContextLocale(context, getSavedLanguage(context));
    }

    public static void setNewLocale(@NonNull Context context, @NonNull String languageTag) {
        persistLanguage(context, languageTag);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LocaleManager localeManager = context.getSystemService(LocaleManager.class);
            if (localeManager != null) {
                if (TextUtils.equals(languageTag, LANGUAGE_SYSTEM)) {
                    localeManager.setApplicationLocales(LocaleList.getEmptyLocaleList());
                } else {
                    localeManager.setApplicationLocales(new LocaleList(Locale.forLanguageTag(languageTag)));
                }
            }
        }
    }

    public static void applyAppLocale(@NonNull Context context) {
        String languageTag = getSavedLanguage(context);
        updateContextLocale(context, languageTag);
    }

    public static String getCurrentLanguage(@NonNull Context context) {
        return getSavedLanguage(context);
    }

    private static void persistLanguage(@NonNull Context context, @NonNull String languageTag) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(PREF_LANGUAGE, languageTag).apply();
    }

    @NonNull
    private static String getSavedLanguage(@NonNull Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getString(PREF_LANGUAGE, LANGUAGE_SYSTEM);
    }

    @NonNull
    private static Context updateContextLocale(@NonNull Context context, @NonNull String languageTag) {
        if (TextUtils.isEmpty(languageTag) || TextUtils.equals(languageTag, LANGUAGE_SYSTEM)) {
            return context;
        }

        Locale locale = Locale.forLanguageTag(languageTag);
        Locale.setDefault(locale);

        Resources res = context.getResources();
        Configuration config = new Configuration(res.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList localeList = new LocaleList(locale);
            config.setLocales(localeList);
            return context.createConfigurationContext(config);
        } else {
            // noinspection deprecation
            config.setLocale(locale);
            return context.createConfigurationContext(config);
        }
    }
}

