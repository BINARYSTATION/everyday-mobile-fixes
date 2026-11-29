#!/usr/bin/env bash
# Real-time check on a device or emulator: open the app, tap "Add item" three times, count the
# rows on screen, then type a trip name and count again. Repeats RUNS times in BEFORE and AFTER.
#
# Usage: scripts/measure-packing.sh [runs] [output-file]
# Needs: adb on PATH (or ADB set), the debug app installed, one device connected.
set -euo pipefail

RUNS="${1:-5}"
OUT="${2:-/dev/stdout}"
ADB="${ADB:-adb}"
PKG="io.github.binarystation.packinglist"
ITEMS='Passport|Charger|Sunscreen|Snacks|Umbrella|Sandals|Camera|Toothbrush'

# Prints "x y" for the center of the first node whose text, or content description, matches $1.
center_of() {
    "$ADB" shell uiautomator dump /sdcard/ui.xml >/dev/null
    "$ADB" shell cat /sdcard/ui.xml | tr '>' '\n' | grep -E "(text|content-desc)=\"$1\"|class=\"android.widget.EditText\"" |
        grep -E "$2" | head -1 |
        sed -E 's/.*bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]".*/\1 \2 \3 \4/' |
        awk '{ printf "%d %d\n", ($1 + $3) / 2, ($2 + $4) / 2 }'
}

# Prints the tap counter text and the number of item rows currently in the UI tree.
screen_state() {
    "$ADB" shell uiautomator dump /sdcard/ui.xml >/dev/null
    local nodes
    nodes=$("$ADB" shell cat /sdcard/ui.xml | tr '>' '\n')
    local taps rows
    taps=$(echo "$nodes" | grep -o 'text="Taps: [0-9]*"' | sed -E 's/text="(.*)"/\1/' | head -1)
    rows=$(echo "$nodes" | grep -cE "text=\"($ITEMS)\"" || true)
    echo "$taps | rows on screen: $rows"
}

"$ADB" wait-for-device

{
    echo "# $(date '+%Y-%m-%d %H:%M:%S') runs=$RUNS device=$("$ADB" shell getprop ro.product.model | tr -d '\r') api=$("$ADB" shell getprop ro.build.version.sdk | tr -d '\r')"
    for mode in before after; do
        extra=()
        [ "$mode" = "after" ] && extra=(--ez fixed true)
        for run in $(seq 1 "$RUNS"); do
            "$ADB" shell am force-stop "$PKG"
            "$ADB" shell am start -W -n "$PKG/.MainActivity" ${extra[@]+"${extra[@]}"} >/dev/null
            sleep 1.5
            read -r bx by < <(center_of 'Add item' 'Add item')
            for _ in 1 2 3; do
                "$ADB" shell input tap "$bx" "$by"
                sleep 0.7
            done
            sleep 0.5
            after_taps=$(screen_state)
            read -r ex ey < <(center_of '' 'EditText')
            "$ADB" shell input tap "$ex" "$ey"
            "$ADB" shell input text "Goa"
            sleep 1
            after_typing=$(screen_state)
            echo "$mode run $run: after 3 taps: $after_taps | after typing a trip name: ${after_typing#*| }"
        done
    done
    "$ADB" shell am force-stop "$PKG"
} | tee "$OUT"
