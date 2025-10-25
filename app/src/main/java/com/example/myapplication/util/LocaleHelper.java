package com.example.myapplication.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;

import java.util.Locale;

public final class LocaleHelper {

    private static final String PREFS = "settings";
    private static final String KEY_LANG = "lang";

    private LocaleHelper() {}

    /** Applique la locale et la stocke en préférences. */
    public static void applyLocale(Activity activity, String langCode) {
        if (langCode == null) return;
        setLocale(activity, langCode);
        SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_LANG, langCode).apply();
    }

    /** À appeler (optionnel) au démarrage si tu veux réappliquer la langue sauvegardée. */
    public static void applySavedLocale(Activity activity) {
        SharedPreferences sp = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String lang = sp.getString(KEY_LANG, null);
        if (lang != null) setLocale(activity, lang);
    }

    private static void setLocale(Activity activity, String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration(activity.getResources().getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
            activity.getApplicationContext().createConfigurationContext(config);
        } else {
            config.locale = locale;
        }
        activity.getResources().updateConfiguration(config, activity.getResources().getDisplayMetrics());
    }
}
