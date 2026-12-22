package com.dave.asciieye;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class SupportActivity extends Page {
    private LinearLayout list;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String name = getIntent().getStringExtra("page");
        if (name == null) name = "Help & credits";
        list = scrolling(page(name));
        switch (name) {
            case "Stats" -> stats();
            case "Library licenses" -> {
                note(list, asset("THIRD_PARTY_NOTICES.txt", "See THIRD_PARTY_NOTICES.txt in the app assets."));
                note(list, asset("Apache-2.0.txt", "See Apache-2.0.txt in the app assets."));
            }
            case "What’s new" -> note(list, asset("changes.txt", "What’s new is unavailable."));
            case "Both screens" -> screens();
            default -> {
                heading(list, "Set the wallpaper");
                note(list, "Open ASCII Eye, choose a mode and tap Set wallpaper. Confirm the destination in Android’s picker. The eye watches and blinks by itself. It uses no camera, sound, ads or network connection.");
                screens();
                heading(list, "Gestures");
                note(list, "Drag across the eye to guide its gaze. Tap Predator for a burst of embers. Tap Crimson Seal three times to break it. Tap Thorny Bloom to spread the petals and again to snap them shut.");
                note(list, "Some launchers keep gestures for themselves. Double-tap to lock can switch the screen off before the seal breaks. Try spaced taps or use the in-app preview.");
                heading(list, "Look and layout");
                note(list, "React to touch and Ash and embers are optional. Character detail adjusts the number of symbols. Character edges can be sharp or smooth. Auto colour follows the mode. Set strength to zero for the original colours or fine-tune hue, saturation, brightness and contrast.");
                note(list, "Freeze holds the layout preview. Move the eye vertically or change the fit. The safe edges limit travel to keep it visible. Black areas hide particles behind the clock or dock. Avoid camera cutout uses the real screen insets.");
                heading(list, "Motion & battery");
                note(list, "Battery aims for 15 fps, Daily for 30 and Showcase for up to 120. The slider sets a custom cap. The low-battery limit caps redraws at 30 fps when charge drops to 20%. Measured redraws shows the actual rate. Lower playback priority yields to other apps.");
                note(list, "Reduce motion softens pulses and movement. Hidden and sleeping screens always pause. Turn off Pause on lock screen to animate while locked if Android allows it. Some battery managers stop wallpapers. Reapply from the app if that happens.");
                heading(list, "Reporting a problem");
                note(list, "Use Export diagnostics in Settings to share a report with the person who provided the app. Include the screen, mode and what you saw. Nothing is sent automatically.");
                heading(list, "Privacy and backup");
                note(list, "Android backup and device transfer can include your settings and counters. A diagnostics report includes these, your device model, Android version, display sizes and frame timings. Reports use private cache storage. Choose a recipient in the share sheet to send a report.");
                action(list, "Library licenses", "Android libraries and Apache License 2.0",
                        () -> startActivity(new Intent(this, SupportActivity.class).putExtra("page", "Library licenses")));
                heading(list, "Credits");
                note(list, asset("CREDITS.txt", "Original eye by Jesse C. Hale, 2026."));
                note(list, asset("LICENSE.txt", "See LICENSE.txt in the app assets."));
            }
        }
    }

    private void screens() {
        heading(list, "1   Cover screen");
        note(list, "Close the phone. Choose Cover in Layout, adjust the preview, then tap Done and Set wallpaper. Check the result behind your icons.");
        heading(list, "2   Inner screen");
        note(list, "Unfold and check the same eye. Adjust Inner in Layout. If your launcher keeps separate wallpapers, use Set wallpaper again on that screen.");
    }

    private void stats() {
        list.removeAllViews();
        note(list, "Only the applied wallpaper counts. App and picker previews are excluded.");
        var counters = text(Reports.summary(this), 17, INK, false);
        counters.setLineSpacing(dp(8), 1);
        counters.setPadding(0, dp(12), 0, dp(18));
        list.addView(counters);
        action(list, "Export stats", "Share a JSON copy of your counters.", () -> Reports.share(this, false));
        action(list, "Import stats", "Keep the higher value for each counter.", () -> Reports.chooseImport(this));
        action(list, "Reset stats", "Keep your settings and the current scene.", () -> Reports.reset(this, this::stats));
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        Reports.onResult(this, request, result, data, this::stats);
    }

    private String asset(String name, String fallback) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                getAssets().open(name), StandardCharsets.UTF_8))) {
            StringBuilder body = new StringBuilder();
            for (String line; (line = reader.readLine()) != null;) body.append(line).append('\n');
            String value = body.toString().trim();
            if (value.isEmpty() || value.indexOf('\ufffd') >= 0
                    || name.equals("changes.txt") && !value.startsWith(BuildConfig.VERSION_NAME))
                throw new IOException("Invalid bundled text");
            return value;
        } catch (IOException error) {
            Log.e("AsciiEye", "Unable to read " + name, error);
            return fallback;
        }
    }
}
