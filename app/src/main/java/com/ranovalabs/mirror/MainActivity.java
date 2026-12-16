package com.ranovalabs.mirror;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.media3.ui.PlayerView;

import com.github.serezhka.airplay.server.Playback;

/**
 * Full-screen player and idle screen. The receiver itself lives in {@link AirPlayService}; this
 * screen just shows mirroring/video while it's in front. When the service opened it for a
 * session, it closes itself when that session ends, returning to whatever was on screen before.
 */
public class MainActivity extends Activity implements AirPlayService.Listener {

    private AspectFrameLayout mirrorFrame;
    private View idleOverlay;
    private TextView statusText;
    private TextView audioBadge;
    private TextView overlayHint;
    private Button overlayButton;
    private PlayerView playerView;

    private AirPlayService service;
    private Surface surface;
    private boolean autoOpened;
    private boolean sessionSeen;
    private Prefs prefs;
    private View rateCard;
    private android.app.AlertDialog authorizeDialog;
    private boolean allowedJustNow;
    private android.app.AlertDialog settingsDialog;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            service = ((AirPlayService.LocalBinder) binder).service();
            showName();
            playerView.setPlayer(service.player());
            service.setSurface(surface);
            service.setPlayerVisible(true);
            service.setListener(MainActivity.this);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            service = null;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);

        mirrorFrame = findViewById(R.id.mirror_frame);
        idleOverlay = findViewById(R.id.idle_overlay);
        statusText = findViewById(R.id.status_text);
        audioBadge = findViewById(R.id.audio_badge);
        overlayHint = findViewById(R.id.overlay_hint);
        overlayButton = findViewById(R.id.overlay_button);
        playerView = findViewById(R.id.player_view);
        overlayButton.setOnClickListener(v -> requestOverlayPermission());
        findViewById(R.id.about_button).setOnClickListener(v -> showAbout());
        findViewById(R.id.settings_button).setOnClickListener(v -> showSettings());
        prefs = new Prefs(this);
        rateCard = findViewById(R.id.rate_card);
        findViewById(R.id.rate_button).setOnClickListener(v -> openPlayStore());
        findViewById(R.id.rate_later_button).setOnClickListener(v -> {
            prefs.ratingPromptDone();
            rateCard.setVisibility(View.GONE);
        });

        SurfaceView mirrorSurface = findViewById(R.id.mirror_surface);
        mirrorSurface.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder holder) {
                surface = holder.getSurface();
                if (service != null) {
                    service.setSurface(surface);
                }
            }

            @Override
            public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            }

            @Override
            public void surfaceDestroyed(SurfaceHolder holder) {
                surface = null;
                if (service != null) {
                    service.setSurface(null);
                }
            }
        });

        autoOpened = getIntent().getBooleanExtra(AirPlayService.EXTRA_AUTO_OPENED, false);
        AirPlayService.start(this); // first launch after install: switch the receiver on
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        autoOpened = intent.getBooleanExtra(AirPlayService.EXTRA_AUTO_OPENED, false);
        sessionSeen = false;
    }

    @Override
    protected void onStart() {
        super.onStart();
        bindService(new Intent(this, AirPlayService.class), connection, BIND_AUTO_CREATE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean needsPermission = !AirPlayService.canAutoOpen(this);
        overlayHint.setVisibility(needsPermission ? View.VISIBLE : View.GONE);
        overlayButton.setVisibility(needsPermission ? View.VISIBLE : View.GONE);
        if (needsPermission) {
            overlayButton.requestFocus();
        }
        mirrorFrame.setCover(prefs.fillScreen());
        rateCard.setVisibility(prefs.shouldAskForRating() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        dismiss(authorizeDialog);
        authorizeDialog = null;
        if (service != null) {
            service.setListener(null);
            service.setPlayerVisible(false);
            service.setSurface(null);
            service = null;
        }
        playerView.setPlayer(null);
        unbindService(connection);
    }

    // --- AirPlayService.Listener ----------------------------------------------------------

    @Override
    public void onState(AirPlayService.Mode mode, boolean audioOnly) {
        boolean media = mode == AirPlayService.Mode.MEDIA;
        boolean mirroring = mode == AirPlayService.Mode.MIRRORING;
        playerView.setVisibility(media ? View.VISIBLE : View.GONE);
        idleOverlay.setVisibility(media || mirroring ? View.GONE : View.VISIBLE);
        audioBadge.setVisibility(audioOnly ? View.VISIBLE : View.GONE);

        if (mode != AirPlayService.Mode.IDLE) {
            sessionSeen = true;
            dismiss(settingsDialog);
        } else if (autoOpened && sessionSeen) {
            finish(); // session over: hand the screen back
        } else if (sessionSeen) {
            rateCard.setVisibility(prefs.shouldAskForRating() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onVideoSize(int width, int height) {
        mirrorFrame.setAspectRatio(width, height);
    }

    @Override
    public void onStatus(String status) {
        statusText.setText(status);
    }

    @Override
    public void onAuthorizeRequest(Playback.Peer peer) {
        dismiss(authorizeDialog);
        authorizeDialog = null;
        if (peer == null) {
            if (autoOpened && !sessionSeen && !allowedJustNow) {
                finish(); // opened only to ask, and the answer was no (or none came)
            }
            return;
        }
        allowedJustNow = false;
        String who = peer.name() != null && !peer.name().isEmpty() ? peer.name() : getString(R.string.ask_unknown_device);
        authorizeDialog = new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.ask_title)
                .setMessage(getString(R.string.ask_body, who))
                .setPositiveButton(R.string.ask_allow, (d, w) -> answer(true))
                .setNegativeButton(R.string.ask_deny, (d, w) -> answer(false))
                .setOnCancelListener(d -> answer(false))
                .show();
        // Deny is the safe default for a stray "OK" press.
        authorizeDialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).requestFocus();
    }

    private void answer(boolean allow) {
        authorizeDialog = null;
        // Mirroring follows an "Allow" within a moment: stay open for it.
        allowedJustNow = allow;
        if (service != null) {
            service.answerAuthorization(allow);
        }
    }

    private static void dismiss(android.app.Dialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    private void showName() {
        if (service != null) {
            ((TextView) findViewById(R.id.name_text)).setText(service.receiverNameForDisplay());
        }
    }

    // --- Settings --------------------------------------------------------------------------

    private void showSettings() {
        if (service == null) {
            return;
        }
        String on = getString(R.string.state_on);
        String off = getString(R.string.state_off);
        int allowed = prefs.allowedDevices().size();
        String[] items = {
                getString(R.string.setting_name, service.receiverNameForDisplay()),
                getString(R.string.setting_ask, prefs.askBeforeConnect() ? on : off),
                getString(R.string.setting_fill, prefs.fillScreen() ? on : off),
                getString(R.string.setting_forget, allowed),
        };
        settingsDialog = new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.settings_title)
                .setItems(items, (d, which) -> {
                    switch (which) {
                        case 0:
                            showRename();
                            return;
                        case 1:
                            boolean ask = !prefs.askBeforeConnect();
                            prefs.setAskBeforeConnect(ask);
                            if (ask && !AirPlayService.canAutoOpen(this)) {
                                android.widget.Toast.makeText(this, R.string.ask_needs_overlay,
                                        android.widget.Toast.LENGTH_LONG).show();
                            }
                            break;
                        case 2:
                            prefs.setFillScreen(!prefs.fillScreen());
                            mirrorFrame.setCover(prefs.fillScreen());
                            break;
                        case 3:
                            prefs.forgetAllowedDevices();
                            android.widget.Toast.makeText(this, R.string.forgot_devices,
                                    android.widget.Toast.LENGTH_SHORT).show();
                            break;
                    }
                    showSettings(); // reopen with the new values
                })
                .setNegativeButton(R.string.about_close, null)
                .show();
    }

    private void showRename() {
        if (service == null) {
            return;
        }
        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
        String chosen = prefs.receiverName();
        input.setText(chosen != null ? chosen : "");
        input.setHint(service.systemName());
        input.setSelection(input.getText().length());
        TextView hint = new TextView(this);
        hint.setText(getString(R.string.name_hint, service.systemName()));
        hint.setTextSize(13);
        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);
        box.addView(hint);
        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.name_title)
                .setView(box)
                .setPositiveButton(R.string.save, (d, w) -> {
                    if (service != null) {
                        service.rename(input.getText().toString());
                        showName();
                    }
                    showSettings();
                })
                .setNegativeButton(R.string.cancel, (d, w) -> showSettings())
                .show();
        input.requestFocus();
    }

    // --- Rating -----------------------------------------------------------------------------

    private void openPlayStore() {
        prefs.ratingPromptDone();
        rateCard.setVisibility(View.GONE);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
            } catch (ActivityNotFoundException ignored) {
                // No store and no browser: nothing to open.
            }
        }
    }

    // --- About / open-source notices ------------------------------------------------------

    private void showAbout() {
        String version;
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            version = "";
        }
        StringBuilder text = new StringBuilder(getString(R.string.about_body, version));
        try (java.io.InputStream in = getAssets().open("open_source_licenses.txt");
             java.io.BufferedReader reader = new java.io.BufferedReader(
                     new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8))) {
            // The file is hard-wrapped for plain-text readers; reflow paragraphs so they wrap to
            // the dialog. Indented lines (list entries, URLs) keep their own line.
            String line;
            boolean inParagraph = false;
            while ((line = reader.readLine()) != null) {
                if (line.matches("-{5,}")) {
                    continue; // plain-text divider rules
                }
                if (line.trim().isEmpty()) {
                    text.append("\n\n");
                    inParagraph = false;
                } else if (line.startsWith(" ") || line.startsWith("-") || !inParagraph) {
                    if (inParagraph) {
                        text.append('\n');
                    }
                    text.append(line.trim());
                    inParagraph = true;
                } else {
                    text.append(' ').append(line.trim());
                }
            }
        } catch (java.io.IOException e) {
            text.append("https://github.com/RanovaLabs/mirrora");
        }

        int pad = Math.round(24 * getResources().getDisplayMetrics().density);
        TextView body = new TextView(this);
        body.setText(text);
        body.setTextSize(13);
        body.setPadding(0, pad / 2, 0, 0);

        // Nobody types a web address with a TV remote: let a phone open the support page.
        android.widget.ImageView qr = new android.widget.ImageView(this);
        qr.setImageResource(R.drawable.qr_support);
        qr.setContentDescription(getString(R.string.about_scan));
        TextView scan = new TextView(this);
        scan.setText(R.string.about_scan);
        scan.setTextSize(16);
        scan.setPadding(pad, 0, 0, 0);
        android.widget.LinearLayout help = new android.widget.LinearLayout(this);
        help.setGravity(android.view.Gravity.CENTER_VERTICAL);
        help.addView(qr);
        help.addView(scan);

        android.widget.LinearLayout content = new android.widget.LinearLayout(this);
        content.setOrientation(android.widget.LinearLayout.VERTICAL);
        content.setPadding(pad, pad / 2, pad, pad);
        content.addView(help);
        content.addView(body);
        // Focusable so the remote's up/down keys scroll the text.
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setFocusable(true);
        scroll.addView(content);

        new android.app.AlertDialog.Builder(this)
                .setTitle(R.string.about_title)
                .setView(scroll)
                .setPositiveButton(R.string.about_close, null)
                .show();
        scroll.requestFocus();
    }

    // --- "Display over other apps" --------------------------------------------------------

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            try {
                // Some TV builds only have the list screen, not the per-app one.
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
            } catch (ActivityNotFoundException e2) {
                // No settings screen at all on this TV: show the adb command instead.
                overlayHint.setText(getString(R.string.overlay_adb, getPackageName()));
                overlayButton.setVisibility(View.GONE);
            }
        }
    }
}
