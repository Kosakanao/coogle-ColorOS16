package io.github.zopulus.coogle;

import java.util.regex.Pattern;

/** Shared platform eligibility for the supported ColorOS 16 and 17 hook routes. */
public final class SystemCompatibility {
    private static final Pattern COLOR_OS_VERSION = Pattern.compile(
            "(?i)^V?(?:16|17)(?:\\.[0-9]+)*(?:(?:[_-][A-Za-z0-9][A-Za-z0-9().-]*)|(?:\\([A-Za-z0-9.-]+\\)))?$");

    private SystemCompatibility() { }

    public static boolean isSupportedColorOs() {
        try {
            Class<?> properties = Class.forName("android.os.SystemProperties");
            String version = (String) properties.getMethod("get", String.class)
                    .invoke(null, "ro.build.version.oplusrom");
            if (version != null && !version.trim().isEmpty()) return matchesVersion(version);
            String display = (String) properties.getMethod("get", String.class)
                    .invoke(null, "ro.build.version.oplusrom.display");
            return matchesVersion(display);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return false;
        }
    }

    static boolean matchesVersion(String value) {
        return value != null && COLOR_OS_VERSION.matcher(value.trim()).matches();
    }
}
