package com.kasetlofi.app;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        registerPlugin(MusicScannerPlugin.class);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        // Warna area inset bawah (bar gestur) agar menyatu dengan tema gelap aplikasi.
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0b0a0c")));
        setupInsets();
        hideStatusBar();
    }

    /**
     * Konten mengisi seluruh layar sampai tepi atas (status bar disembunyikan).
     * Inset bawah (bar navigasi / keyboard) tetap dipakai agar dock tidak tertutup.
     */
    private void setupInsets() {
        View decorView = getWindow().getDecorView();
        ViewCompat.setOnApplyWindowInsetsListener(decorView, (v, insets) -> {
            Insets nav = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            Insets cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout());
            int left = Math.max(nav.left, cutout.left);
            int right = Math.max(nav.right, cutout.right);
            // Tepi atas sengaja 0 agar konten benar-benar mengisi layar tanpa celah status bar.
            int top = 0;
            int bottom = Math.max(Math.max(nav.bottom, ime.bottom), cutout.bottom);
            v.setPadding(left, top, right, bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        decorView.requestApplyInsets();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideStatusBar();
        }
    }

    /**
     * Sembunyikan status bar (jam, sinyal, baterai) agar konten tidak tertutup.
     * Bar akan muncul sementara jika pengguna mengusap dari tepi atas.
     */
    private void hideStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (controller != null) {
            controller.hide(WindowInsetsCompat.Type.statusBars());
            controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }
}
