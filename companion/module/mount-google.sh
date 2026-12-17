#!/system/bin/sh
# Reconcile systemized priv-app directories before the selected metamodule mounts them.
prepare_privapp_dir() {
    app_dir=$1; skip_replace=$2
    [ -d "$app_dir" ] || return 1
    if [ "$skip_replace" = 1 ]; then
        rm -f "$app_dir/.replace"
    else
        # .replace only replaces a firmware-shipped directory; ColorOS 16 CN
        # firmware has no GoogleQuickSearchBox/AndroidAuto, and mounters that
        # cannot create the directory abort the whole module mount when it is present.
        relative=${app_dir#*/system/}
        if [ -d "/system/$relative" ]; then
            : > "$app_dir/.replace"
        else
            rm -f "$app_dir/.replace"
        fi
    fi
}
prepare_google_mount() {
    local google_dir="$1/system/priv-app/GoogleQuickSearchBox" auto_dir="$1/system/priv-app/AndroidAuto" backend skip_replace=0
    has_apk_set "$google_dir" "$1/google-staged-info" || return 1
    if [ -d "$auto_dir" ]; then
        has_auto_payload "$1" "$1/auto-staged-info" || return 1
    fi
    backend=$(readlink -f /data/adb/metamodule 2>/dev/null)
    # Metamodule backends (including VFS-style mounts) own the final mount
    # namespace. They do not need KernelSU's .replace marker, and probing the
    # backend driver here is too early because it may load during metamount.sh.
    if [ -f "$backend/module.prop" ] && [ ! -f "$backend/disable" ] && [ ! -f "$backend/remove" ]; then
        if grep -Eq '^metamodule=(true|1)$' "$backend/module.prop"; then
            skip_replace=1
        elif grep -q '^id=nomount$' "$backend/module.prop" && [ ! -f /data/adb/nomount/disable ]; then
            skip_replace=1
        fi
    fi
    prepare_privapp_dir "$google_dir" "$skip_replace" || return 1
    if [ -d "$auto_dir" ]; then
        prepare_privapp_dir "$auto_dir" "$skip_replace" || return 1
    fi
}
