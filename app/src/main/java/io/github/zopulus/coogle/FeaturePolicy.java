package io.github.zopulus.coogle;

/** Defaults for user-controlled settings; scope-controlled integrations have no switch. */
public final class FeaturePolicy {
    public static final String NAVIGATION="navigation", GMS="gms",
            GOOGLE_ENTRY="google_entry", SEARCH_BAR="search_bar", HEY_GOOGLE="hey_google",
            ANDROID_AUTO="android_auto", LENS="lens",
            WALLET="wallet", QUICK_ENTRIES="quick_entries", ACTION_BUTTON_LENS="action_button_lens",
            GALLERY_LENS="gallery_lens";
    // Locator/cache identifier for the camera integration.
    public static final String CAMERA_LENS="camera_lens";
    public static boolean defaultValue(String key) {
        // ColorOS 16 full-feature build: request every application feature by default.
        // HEY_GOOGLE and ANDROID_AUTO still require the companion module to be ready.
        return NAVIGATION.equals(key) || GMS.equals(key) || GOOGLE_ENTRY.equals(key)
                || SEARCH_BAR.equals(key) || HEY_GOOGLE.equals(key) || LENS.equals(key)
                || WALLET.equals(key) || QUICK_ENTRIES.equals(key)
                || ACTION_BUTTON_LENS.equals(key) || GALLERY_LENS.equals(key);
    }
    public static boolean requiresCompanion(String key) {
        return HEY_GOOGLE.equals(key) || ANDROID_AUTO.equals(key);
    }
    public static boolean requiresReboot(String key) {
        return NAVIGATION.equals(key) || SEARCH_BAR.equals(key) || GMS.equals(key);
    }
    private FeaturePolicy() {}
}
