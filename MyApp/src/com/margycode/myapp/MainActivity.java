package com.margycode.myapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {

    private MediaPlayer clickSound;
    private MediaPlayer videoPlayer;
    private TextureView videoTexture;
    private boolean videoPlaying = false;
    private final Random random = new Random();
    private final ArrayList<ImageView> bombs = new ArrayList<>();
    private FrameLayout bombLayer;
    private Runnable bombSpawnRunnable;
    private TextView counterText;
    private int bombCount = 0;
    private int levelGoal = 15;
    private Typeface gameFont;
    private View mainMenu;
    private boolean levelCompleting = false;
    private boolean firstLevelDone = false;
    private boolean secondLevelDone = false;
    private boolean levelTwoMode = false;
    private boolean levelThreeMode = false;
    private boolean skipAnimations = false;
    private boolean ukrainianLanguage = false;
    private View settingsWindow;
    private MediaPlayer runMusic;
    private int level3Phase = 1;
    private Runnable level3PhaseRunnable;
    private Runnable level3LoseRunnable;
    private Runnable level3TimerRunnable;
    private int level3TimeLeftSec = 60;
    private boolean level3Win = false;
    private ImageView level3Background;
    private TextView level3TimerText;
    private ImageView level3Bomb;
    private View level3Layer;
    private View levelChooserScreen;
    private View textWindow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        final FrameLayout menu = new FrameLayout(this);
        mainMenu = menu;
        root.addView(menu, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.background);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        menu.addView(background, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        final ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setAlpha(0f);
        FrameLayout.LayoutParams logoParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        logoParams.setMargins(8, 8, 8, 0);
        menu.addView(logo, logoParams);
        logo.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() != MotionEvent.ACTION_DOWN) {
                    return false;
                }
                float rx = event.getX() / Math.max(1f, v.getWidth());
                float ry = event.getY() / Math.max(1f, v.getHeight());
                if (rx >= 0.84f && rx <= 0.99f
                        && ry >= 0.53f && ry <= 0.77f) {
                    openTextWindow(root);
                    return true;
                }
                return false;
            }
        });

        final ImageView play = new ImageView(this);
        play.setImageResource(R.drawable.play_button);
        play.setScaleType(ImageView.ScaleType.FIT_CENTER);
        play.setAdjustViewBounds(true);
        int size = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 170, getResources().getDisplayMetrics()));
        int playHeight = Math.round(size * 1145f / 1280f);
        FrameLayout.LayoutParams playParams = new FrameLayout.LayoutParams(
                size, playHeight, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        playParams.bottomMargin = Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 130, getResources().getDisplayMetrics()));
        menu.addView(play, playParams);

        ImageView settings = new ImageView(this);
        settings.setImageResource(R.drawable.settings_button);
        settings.setScaleType(ImageView.ScaleType.FIT_CENTER);
        settings.setAdjustViewBounds(true);
        int settingsSize = dp(130);
        FrameLayout.LayoutParams settingsParams = new FrameLayout.LayoutParams(
                settingsSize, Math.round(settingsSize * 1145f / 1280f),
                Gravity.BOTTOM | Gravity.START);
        settingsParams.leftMargin = dp(24);
        settingsParams.bottomMargin = dp(130);
        menu.addView(settings, settingsParams);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings(root);
            }
        });

        ImageView levelChooser = new ImageView(this);
        levelChooser.setImageResource(R.drawable.lvl_chooser_button);
        levelChooser.setScaleType(ImageView.ScaleType.FIT_CENTER);
        levelChooser.setAdjustViewBounds(true);
        int chooserSize = dp(120);
        FrameLayout.LayoutParams chooserParams = new FrameLayout.LayoutParams(
                chooserSize, Math.round(chooserSize * 1145f / 1280f),
                Gravity.BOTTOM | Gravity.END);
        chooserParams.rightMargin = dp(24);
        chooserParams.bottomMargin = dp(130);
        menu.addView(levelChooser, chooserParams);
        levelChooser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLevelChooser(root);
            }
        });

        clickSound = MediaPlayer.create(this, R.raw.play_button_sound);

        play.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (clickSound != null) {
                    clickSound.seekTo(0);
                    clickSound.start();
                }
                ObjectAnimator downX = ObjectAnimator.ofFloat(play, View.SCALE_X, 1f, 0.88f);
                ObjectAnimator downY = ObjectAnimator.ofFloat(play, View.SCALE_Y, 1f, 0.88f);
                ObjectAnimator upX = ObjectAnimator.ofFloat(play, View.SCALE_X, 0.88f, 1f);
                ObjectAnimator upY = ObjectAnimator.ofFloat(play, View.SCALE_Y, 0.88f, 1f);
                AnimatorSet tap = new AnimatorSet();
                tap.play(downX).with(downY);
                tap.play(upX).with(upY).after(downX);
                tap.setDuration(120);
                tap.start();

                if (!videoPlaying) {
                    boolean ending = secondLevelDone;
                    int levelVideo;
                    if (ending) {
                        levelVideo = ukrainianLanguage
                                ? R.raw.animation3ukr : R.raw.animation3eng;
                    } else {
                        levelVideo = firstLevelDone
                                ? R.raw.animation2 : R.raw.animation1;
                    }
                    if (skipAnimations) {
                        menu.setVisibility(View.GONE);
                        if (ending) {
                            resetProgress();
                            finishVideo(root, menu, R.raw.animation1);
                        } else {
                            finishVideo(root, menu, levelVideo);
                        }
                    } else {
                        playVideo(root, menu, levelVideo);
                    }
                }
            }
        });

        setContentView(root);

        logo.post(new Runnable() {
            @Override
            public void run() {
                logo.setPivotX(logo.getWidth() / 2f);
                logo.setPivotY(logo.getHeight() / 2f);

                ObjectAnimator fade = ObjectAnimator.ofFloat(logo, View.ALPHA, 0f, 1f);
                ObjectAnimator slide = ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, -80f, 0f);
                ObjectAnimator growX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.75f, 1f);
                ObjectAnimator growY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.75f, 1f);
                AnimatorSet intro = new AnimatorSet();
                intro.playTogether(fade, slide, growX, growY);
                intro.setDuration(800);
                intro.setInterpolator(new DecelerateInterpolator());
                intro.start();

                ObjectAnimator pulseX = ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 1.05f, 1f);
                ObjectAnimator pulseY = ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 1.05f, 1f);
                pulseX.setDuration(2400);
                pulseY.setDuration(2400);
                pulseX.setStartDelay(800);
                pulseY.setStartDelay(800);
                pulseX.setRepeatCount(ValueAnimator.INFINITE);
                pulseY.setRepeatCount(ValueAnimator.INFINITE);
                pulseX.start();
                pulseY.start();
            }
        });
    }

    private void openTextWindow(final FrameLayout root) {
        if (textWindow != null && textWindow.getParent() != null) {
            return;
        }
        ensureFont();

        final FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.argb(170, 0, 0, 0));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(22), dp(22), dp(22), dp(22));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(28, 52, 104));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(2), Color.WHITE);
        panel.setBackground(bg);

        final EditText input = new EditText(this);
        input.setHint("Type text...");
        input.setHintTextColor(Color.rgb(120, 120, 120));
        input.setTextColor(Color.BLACK);
        input.setTypeface(uiFont());
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        input.setSingleLine(true);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(Color.WHITE);
        inputBg.setCornerRadius(dp(10));
        input.setBackground(inputBg);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        panel.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView ok = new TextView(this);
        ok.setText("OK");
        ok.setTypeface(uiFont());
        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        ok.setTextColor(Color.WHITE);
        ok.setGravity(Gravity.CENTER);
        ok.setPadding(dp(8), dp(18), dp(8), dp(4));
        panel.addView(ok, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String code = input.getText().toString().trim();
                InputMethodManager imm = (InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                }
                root.removeView(overlay);
                textWindow = null;
                startLevelByCode(code, root);
            }
        });

        overlay.addView(panel, new FrameLayout.LayoutParams(
                dp(300), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        textWindow = overlay;

        input.requestFocus();
        input.post(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        });
    }

    private void startLevelByCode(String code, FrameLayout root) {
        String key = code == null ? "" : code.trim().toLowerCase();
        if (!key.equals("cufx1") && !key.equals("cufx2") && !key.equals("cufx3")) {
            return;
        }
        resetProgress();
        videoPlaying = false;
        if (mainMenu != null) {
            mainMenu.setVisibility(View.GONE);
        }
        if (key.equals("cufx1")) {
            finishVideo(root, mainMenu, R.raw.animation1);
        } else if (key.equals("cufx2")) {
            finishVideo(root, mainMenu, R.raw.animation2);
        } else {
            startLevelThree(root);
        }
    }

    private void openLevelChooser(final FrameLayout root) {
        if (levelChooserScreen != null && levelChooserScreen.getParent() != null) {
            return;
        }
        ensureFont();

        final FrameLayout screen = new FrameLayout(this);
        ImageView background = new ImageView(this);
        background.setImageResource(R.drawable.lvl_chooser_background);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        screen.addView(background, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        TextView close = new TextView(this);
        close.setText("X");
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        close.setTextColor(Color.WHITE);
        close.setShadowLayer(5, 0, 0, Color.BLACK);
        close.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        closeParams.topMargin = dp(16);
        closeParams.rightMargin = dp(18);
        screen.addView(close, closeParams);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                root.removeView(screen);
                levelChooserScreen = null;
            }
        });

        screen.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        root.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        levelChooserScreen = screen;
    }

    private void openSettings(final FrameLayout root) {
        if (settingsWindow != null && settingsWindow.getParent() != null) {
            return;
        }
        ensureFont();

        final FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.argb(170, 0, 0, 0));

        FrameLayout window = new FrameLayout(this);
        ImageView windowImage = new ImageView(this);
        windowImage.setImageResource(R.drawable.settings_window);
        windowImage.setScaleType(ImageView.ScaleType.FIT_XY);
        window.addView(windowImage, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        final ImageView toggle = new ImageView(this);
        toggle.setImageResource(skipAnimations
                ? R.drawable.turned_on : R.drawable.turned_off);
        toggle.setScaleType(ImageView.ScaleType.FIT_CENTER);
        toggle.setAdjustViewBounds(true);
        int toggleWidth = dp(100);
        FrameLayout.LayoutParams toggleParams = new FrameLayout.LayoutParams(
                toggleWidth, Math.round(toggleWidth * 444f / 1229f),
                Gravity.TOP | Gravity.START);
        toggleParams.leftMargin = dp(20);
        toggleParams.topMargin = dp(70);
        window.addView(toggle, toggleParams);

        toggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                skipAnimations = !skipAnimations;
                toggle.setImageResource(skipAnimations
                        ? R.drawable.turned_on : R.drawable.turned_off);
            }
        });

        final TextView toggleLabel = new TextView(this);
        toggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        toggleLabel.setTextColor(Color.WHITE);
        toggleLabel.setShadowLayer(4, 0, 0, Color.BLACK);
        toggleLabel.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams labelParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.START);
        labelParams.leftMargin = dp(20) + toggleWidth + dp(10);
        labelParams.topMargin = dp(77);
        window.addView(toggleLabel, labelParams);

        int langWidth = dp(40);
        int langHeight = Math.round(langWidth * 1278f / 619f);

        final ImageView langLeft = new ImageView(this);
        langLeft.setImageResource(R.drawable.language_left);
        langLeft.setScaleType(ImageView.ScaleType.FIT_CENTER);
        langLeft.setAdjustViewBounds(true);
        FrameLayout.LayoutParams leftParams = new FrameLayout.LayoutParams(
                langWidth, langHeight, Gravity.TOP | Gravity.START);
        leftParams.leftMargin = dp(20);
        leftParams.topMargin = dp(130);
        window.addView(langLeft, leftParams);

        final TextView languageLabel = new TextView(this);
        languageLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        languageLabel.setTextColor(Color.WHITE);
        languageLabel.setShadowLayer(4, 0, 0, Color.BLACK);
        languageLabel.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams languageParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        languageParams.topMargin = dp(155);
        window.addView(languageLabel, languageParams);

        final ImageView langRight = new ImageView(this);
        langRight.setImageResource(R.drawable.language_right);
        langRight.setScaleType(ImageView.ScaleType.FIT_CENTER);
        langRight.setAdjustViewBounds(true);
        FrameLayout.LayoutParams rightParams = new FrameLayout.LayoutParams(
                langWidth, langHeight, Gravity.TOP | Gravity.END);
        rightParams.rightMargin = dp(20);
        rightParams.topMargin = dp(130);
        window.addView(langRight, rightParams);

        final Runnable refreshLanguage = new Runnable() {
            @Override
            public void run() {
                toggleLabel.setText(localizedText(
                        "Disabled Cutscenes", "Вимкнені катсцени"));
                toggleLabel.setTypeface(uiFont());
                languageLabel.setText(localizedText("English", "Українська"));
                languageLabel.setTypeface(uiFont());
                langLeft.setAlpha(ukrainianLanguage ? 0.45f : 1f);
                langRight.setAlpha(ukrainianLanguage ? 1f : 0.45f);
            }
        };
        refreshLanguage.run();

        langLeft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ukrainianLanguage = false;
                refreshLanguage.run();
            }
        });
        langRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ukrainianLanguage = true;
                refreshLanguage.run();
            }
        });

        TextView close = new TextView(this);
        close.setText("X");
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        close.setTextColor(Color.WHITE);
        close.setShadowLayer(4, 0, 0, Color.BLACK);
        close.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        closeParams.topMargin = dp(8);
        closeParams.rightMargin = dp(14);
        window.addView(close, closeParams);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                root.removeView(overlay);
                settingsWindow = null;
            }
        });

        int windowWidth = dp(320);
        int windowHeight = dp(390);
        overlay.addView(window, new FrameLayout.LayoutParams(
                windowWidth, windowHeight, Gravity.CENTER));
        root.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        settingsWindow = overlay;
    }

    private void playVideo(final FrameLayout root, final View menu, final int videoResId) {
        videoPlaying = true;
        menu.setVisibility(View.GONE);

        videoTexture = new TextureView(this);
        root.addView(videoTexture, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        videoTexture.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        videoTexture.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                startVideo(new Surface(surface), root, menu, videoResId);
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                applyVideoTransform(width, height);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                if (videoPlayer != null) {
                    videoPlayer.release();
                    videoPlayer = null;
                }
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            }
        });
    }

    private void startVideo(Surface surface, final FrameLayout root, final View menu,
                            final int videoResId) {
        videoPlayer = new MediaPlayer();
        try {
            videoPlayer.setDataSource(this, Uri.parse("android.resource://"
                    + getPackageName() + "/" + videoResId));
            videoPlayer.setSurface(surface);
            videoPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    applyVideoTransform(videoTexture.getWidth(), videoTexture.getHeight());
                    if (clickSound != null) {
                        clickSound.pause();
                    }
                    mp.start();
                }
            });
            videoPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    finishVideo(root, menu, videoResId);
                }
            });
            videoPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    finishVideo(root, menu, videoResId);
                    return true;
                }
            });
            videoPlayer.prepareAsync();
        } catch (IOException e) {
            finishVideo(root, menu, videoResId);
        }
    }

    private void applyVideoTransform(int width, int height) {
        if (videoPlayer == null || videoTexture == null || width <= 0 || height <= 0) {
            return;
        }
        int videoWidth = videoPlayer.getVideoWidth();
        int videoHeight = videoPlayer.getVideoHeight();
        if (videoWidth <= 0 || videoHeight <= 0) {
            return;
        }
        Matrix matrix = new Matrix();
        matrix.setScale((float) width / videoWidth, (float) height / videoHeight);
        videoTexture.setTransform(matrix);
    }

    private void finishVideo(FrameLayout root, View menu, int videoResId) {
        if (videoTexture != null) {
            root.removeView(videoTexture);
            videoTexture = null;
        }
        if (videoPlayer != null) {
            videoPlayer.release();
            videoPlayer = null;
        }

        if (videoResId == R.raw.animation3eng || videoResId == R.raw.animation3ukr) {
            startLevelThree(root);
            return;
        }

        levelTwoMode = videoResId == R.raw.animation2;
        if (levelTwoMode) {
            bombCount = 0;
            levelGoal = 30;
            ensureFont();

            FrameLayout secondLayer = new FrameLayout(this);
            ImageView secondBackground = new ImageView(this);
            secondBackground.setImageResource(R.drawable.ingame_background2);
            secondBackground.setScaleType(ImageView.ScaleType.CENTER_CROP);
            secondLayer.addView(secondBackground, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            TextView secondTitle = new TextView(this);
            secondTitle.setText(localizedText("Second Level", "Другий рівень"));
            secondTitle.setTypeface(uiFont());
            secondTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
            secondTitle.setTextColor(Color.WHITE);
            secondTitle.setShadowLayer(5, 0, 0, Color.BLACK);
            secondTitle.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            FrameLayout.LayoutParams secondTitleParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            secondTitleParams.topMargin = dp(24);
            secondLayer.addView(secondTitle, secondTitleParams);

            counterText = new TextView(this);
            counterText.setTypeface(gameFont);
            counterText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            counterText.setTextColor(Color.WHITE);
            counterText.setShadowLayer(5, 0, 0, Color.BLACK);
            counterText.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            FrameLayout.LayoutParams secondCounterParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            secondCounterParams.topMargin = dp(66);
            secondLayer.addView(counterText, secondCounterParams);
            updateCounter();

            secondLayer.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            root.addView(secondLayer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            startBombSpawner(secondLayer);
            videoPlaying = false;
            return;
        }

        FrameLayout inGameLayer = new FrameLayout(this);
        ImageView inGame = new ImageView(this);
        inGame.setImageResource(R.drawable.ingame_background);
        inGame.setScaleType(ImageView.ScaleType.CENTER_CROP);
        inGameLayer.addView(inGame, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        bombCount = 0;
        levelGoal = 15;
        ensureFont();

        TextView title = new TextView(this);
        title.setText(localizedText("First Level", "Перший рівень"));
        title.setTypeface(uiFont());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        title.setTextColor(Color.WHITE);
        title.setShadowLayer(5, 0, 0, Color.BLACK);
        title.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        titleParams.topMargin = dp(24);
        inGameLayer.addView(title, titleParams);

        counterText = new TextView(this);
        counterText.setTypeface(gameFont);
        counterText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        counterText.setTextColor(Color.WHITE);
        counterText.setShadowLayer(5, 0, 0, Color.BLACK);
        counterText.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams counterParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        counterParams.topMargin = dp(66);
        inGameLayer.addView(counterText, counterParams);
        updateCounter();

        inGameLayer.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        root.addView(inGameLayer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        startBombSpawner(inGameLayer);
        videoPlaying = false;
    }

    private void completeLevel() {
        levelCompleting = true;
        if (bombLayer != null && bombSpawnRunnable != null) {
            bombLayer.removeCallbacks(bombSpawnRunnable);
        }
        for (ImageView bomb : new ArrayList<>(bombs)) {
            removeBomb(bomb);
        }

        final View layer = bombLayer;
        Object parent = layer != null ? layer.getParent() : null;
        if (!(parent instanceof ViewGroup)) {
            markLevelCompleted();
            returnToMenu();
            return;
        }

        final ViewGroup root = (ViewGroup) parent;
        final View overlay = new View(this);
        overlay.setBackgroundColor(Color.BLACK);
        overlay.setAlpha(0f);
        root.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ObjectAnimator fade = ObjectAnimator.ofFloat(overlay, View.ALPHA, 0f, 1f);
        fade.setDuration(900);
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                root.removeView(overlay);
                if (layer != null) {
                    root.removeView(layer);
                }
                markLevelCompleted();
                returnToMenu();
            }
        });
        fade.start();
    }

    private void markLevelCompleted() {
        if (levelTwoMode) {
            secondLevelDone = true;
        } else {
            firstLevelDone = true;
        }
    }

    private void resetProgress() {
        firstLevelDone = false;
        secondLevelDone = false;
        levelTwoMode = false;
        levelThreeMode = false;
    }

    private void clearLevelThreeTimers() {
        if (level3Background != null && level3PhaseRunnable != null) {
            level3Background.removeCallbacks(level3PhaseRunnable);
        }
        if (level3Background != null && level3LoseRunnable != null) {
            level3Background.removeCallbacks(level3LoseRunnable);
        }
        if (level3Background != null && level3TimerRunnable != null) {
            level3Background.removeCallbacks(level3TimerRunnable);
        }
        level3PhaseRunnable = null;
        level3LoseRunnable = null;
        level3TimerRunnable = null;
    }

    private int level3BackgroundRes(int phase) {
        if (phase <= 1) return R.drawable.ingame_background3_1;
        if (phase == 2) return R.drawable.ingame_background3_2;
        if (phase == 3) return R.drawable.ingame_background3_3;
        if (phase == 4) return R.drawable.ingame_background3_4;
        return R.drawable.ingame_background3_5;
    }

    private void updateLevel3Background() {
        if (level3Background != null) {
            level3Background.setImageResource(level3BackgroundRes(level3Phase));
        }
    }

    private void triggerLevel3DangerEffect() {
        if (!(level3Layer instanceof ViewGroup)) return;
        final ViewGroup layer = (ViewGroup) level3Layer;
        ObjectAnimator shake = ObjectAnimator.ofFloat(layer, View.TRANSLATION_X,
                0f, 18f, -18f, 14f, -14f, 8f, -8f, 0f);
        shake.setDuration(500);
        shake.start();
        final View flash = new View(this);
        flash.setBackgroundColor(Color.argb(120, 255, 0, 0));
        layer.addView(flash, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        flash.animate().alpha(0f).setDuration(400).withEndAction(new Runnable() {
            @Override
            public void run() {
                if (flash.getParent() != null) {
                    ((ViewGroup) flash.getParent()).removeView(flash);
                }
            }
        }).start();
    }

    private void stopLevel3Music() {
        if (runMusic != null) {
            try {
                runMusic.stop();
            } catch (Exception ignored) {
            }
            runMusic.release();
            runMusic = null;
        }
    }

    private void startLevelThree(final FrameLayout root) {
        resetProgress();
        levelThreeMode = true;
        level3Win = false;
        level3Phase = 1;
        level3TimeLeftSec = 60;
        ensureFont();
        clearLevelThreeTimers();
        stopLevel3Music();

        final FrameLayout layer = new FrameLayout(this);
        level3Layer = layer;
        level3Background = new ImageView(this);
        level3Background.setImageResource(level3BackgroundRes(1));
        level3Background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        layer.addView(level3Background, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        level3TimerText = new TextView(this);
        level3TimerText.setTypeface(gameFont);
        level3TimerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 42);
        level3TimerText.setTextColor(Color.WHITE);
        level3TimerText.setShadowLayer(6, 0, 0, Color.BLACK);
        level3TimerText.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        FrameLayout.LayoutParams timerParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        timerParams.bottomMargin = dp(30);
        layer.addView(level3TimerText, timerParams);
        updateLevel3TimerText();

        level3Bomb = null;
        level3Background.setClickable(true);
        level3Background.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (level3Win || !levelThreeMode) return;
                if (level3Phase > 1) {
                    level3Phase--;
                    updateLevel3Background();
                    if (level3Phase < 5 && level3LoseRunnable != null && level3Background != null) {
                        level3Background.removeCallbacks(level3LoseRunnable);
                        level3LoseRunnable = null;
                    }
                }
            }
        });

        layer.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        root.addView(layer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        try {
            runMusic = MediaPlayer.create(this, R.raw.run_music);
            if (runMusic != null) {
                runMusic.setLooping(true);
                runMusic.start();
            }
        } catch (Exception ignored) {
        }

        level3PhaseRunnable = new Runnable() {
            @Override
            public void run() {
                if (!levelThreeMode || level3Win) return;
                if (level3Phase < 5) {
                    level3Phase++;
                    updateLevel3Background();
                    if (level3Phase == 5) {
                        triggerLevel3DangerEffect();
                        if (level3LoseRunnable == null && !level3Win) {
                            level3LoseRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    level3LoseRunnable = null;
                                    if (level3Win) return;
                                    endLevelThree(false);
                                }
                            };
                            level3Background.postDelayed(level3LoseRunnable, 2000);
                        }
                    }
                }
                if (level3Phase < 5) {
                    level3Background.postDelayed(this, 1500);
                }
            }
        };
        level3Background.postDelayed(level3PhaseRunnable, 1500);

        level3TimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!levelThreeMode || level3Win) return;
                level3TimeLeftSec--;
                updateLevel3TimerText();
                if (level3TimeLeftSec <= 0) {
                    level3TimeLeftSec = 0;
                    updateLevel3TimerText();
                    winLevelThree();
                    return;
                }
                level3Background.postDelayed(this, 1000);
            }
        };
        level3Background.postDelayed(level3TimerRunnable, 1000);

        videoPlaying = false;
    }

    private void updateLevel3TimerText() {
        if (level3TimerText != null) {
            int m = level3TimeLeftSec / 60;
            int s = level3TimeLeftSec % 60;
            String txt = String.format("%d:%02d", m, s);
            level3TimerText.setText(txt);
        }
    }

    private void winLevelThree() {
        level3Win = true;
        clearLevelThreeTimers();
        level3Phase = 5;
        updateLevel3Background();
        if (runMusic != null) {
            runMusic.setLooping(true);
            if (!runMusic.isPlaying()) {
                try {
                    runMusic.start();
                } catch (Exception ignored) {
                }
            }
        }
        if (level3Background != null) {
            level3Background.postDelayed(new Runnable() {
                @Override
                public void run() {
                    endLevelThree(true);
                }
            }, 2000);
        } else {
            endLevelThree(true);
        }
    }

    private void endLevelThree(boolean win) {
        levelThreeMode = false;
        clearLevelThreeTimers();
        stopLevel3Music();
        if (level3Background != null && level3Background.getParent() instanceof ViewGroup) {
            ViewGroup p = (ViewGroup) level3Background.getParent();
            p.removeAllViews();
            if (p.getParent() instanceof ViewGroup) {
                ((ViewGroup) p.getParent()).removeView(p);
            }
        }
        level3Background = null;
        level3TimerText = null;
        level3Bomb = null;
        level3Layer = null;
        resetProgress();
        returnToMenu();
    }

    private void returnToMenu() {
        if (mainMenu != null) {
            mainMenu.setVisibility(View.VISIBLE);
        }
        bombCount = 0;
        bombLayer = null;
        levelCompleting = false;
        videoPlaying = false;
    }

    private void ensureFont() {
        if (gameFont == null) {
            try {
                gameFont = Typeface.createFromAsset(getAssets(), "fonts/zero-cool.ttf");
            } catch (Exception e) {
                gameFont = Typeface.DEFAULT;
            }
        }
    }

    private String localizedText(String english, String ukrainian) {
        return ukrainianLanguage ? ukrainian : english;
    }

    private Typeface uiFont() {
        ensureFont();
        return gameFont;
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void updateCounter() {
        if (counterText != null) {
            counterText.setText(bombCount + "/" + levelGoal);
        }
    }

    private void changeBombCount(int delta) {
        bombCount = Math.max(0, bombCount + delta);
        updateCounter();
        if (bombCount >= levelGoal && !levelCompleting) {
            completeLevel();
        }
    }

    private void startBombSpawner(final FrameLayout layer) {
        if (bombLayer != null && bombSpawnRunnable != null) {
            bombLayer.removeCallbacks(bombSpawnRunnable);
        }
        bombs.clear();
        bombLayer = layer;
        for (int i = 0; i < 3; i++) {
            spawnBomb(layer);
        }
        bombSpawnRunnable = new Runnable() {
            @Override
            public void run() {
                if (bombs.size() < 3) {
                    spawnBomb(layer);
                }
                layer.postDelayed(this, 500);
            }
        };
        layer.post(bombSpawnRunnable);
    }

    private void spawnBomb(final FrameLayout layer) {
        final AnimationDrawable frames = new AnimationDrawable();
        final int frameDuration = 350;
        frames.addFrame(getResources().getDrawable(R.drawable.bomb_frame_1), frameDuration);
        frames.addFrame(getResources().getDrawable(R.drawable.bomb_frame_2), frameDuration);
        frames.addFrame(getResources().getDrawable(R.drawable.bomb_frame_3), frameDuration);
        frames.addFrame(getResources().getDrawable(R.drawable.bomb_frame_4), frameDuration);
        frames.addFrame(getResources().getDrawable(R.drawable.bomb_frame_5), frameDuration);
        frames.setOneShot(true);

        final ImageView bomb = new ImageView(this);
        bomb.setImageDrawable(frames);
        bomb.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int width = dp(110);
        int height = Math.round(width * 364f / 406f);
        bomb.setLayoutParams(new FrameLayout.LayoutParams(
                width, height, Gravity.TOP | Gravity.START));
        layer.addView(bomb);
        bombs.add(bomb);
        placeBombRandomly(bomb);

        final Runnable explodeTask = new Runnable() {
            @Override
            public void run() {
                changeBombCount(-1);
                removeBomb(bomb);
            }
        };

        bomb.post(new Runnable() {
            @Override
            public void run() {
                frames.start();
                bomb.postDelayed(explodeTask, frameDuration * 5L);
            }
        });
        bomb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bomb.removeCallbacks(explodeTask);
                changeBombCount(1);
                removeBomb(bomb);
            }
        });
    }

    private void removeBomb(ImageView bomb) {
        Drawable drawable = bomb.getDrawable();
        if (drawable instanceof AnimationDrawable) {
            ((AnimationDrawable) drawable).stop();
        }
        bomb.setOnClickListener(null);
        bomb.setClickable(false);
        bombs.remove(bomb);

        final ViewGroup parent = bomb.getParent() instanceof ViewGroup
                ? (ViewGroup) bomb.getParent() : null;
        ObjectAnimator fade = ObjectAnimator.ofFloat(bomb, View.ALPHA, bomb.getAlpha(), 0f);
        fade.setDuration(300);
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (parent != null) {
                    parent.removeView(bomb);
                }
            }
        });
        fade.start();
    }

    private void placeBombRandomly(ImageView bomb) {
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenWidth = metrics.widthPixels;
        int screenHeight = metrics.heightPixels;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) bomb.getLayoutParams();
        int bombWidth = params.width > 0 ? params.width : bomb.getWidth();
        int bombHeight = params.height > 0 ? params.height : bomb.getHeight();
        if (bombWidth <= 0 || bombHeight <= 0) {
            return;
        }

        Rect sign;
        Rect car;
        Rect water = new Rect(0, (int) (screenHeight * 0.90f),
                screenWidth, screenHeight);
        Rect hud;
        if (levelTwoMode) {
            sign = new Rect((int) (screenWidth * 0.05f), (int) (screenHeight * 0.03f),
                    (int) (screenWidth * 0.45f), (int) (screenHeight * 0.25f));
            car = new Rect((int) (screenWidth * 0.30f), (int) (screenHeight * 0.58f),
                    screenWidth, (int) (screenHeight * 0.92f));
            hud = new Rect(0, 0, 0, 0);
        } else {
            sign = new Rect((int) (screenWidth * 0.12f), (int) (screenHeight * 0.08f),
                    (int) (screenWidth * 0.55f), (int) (screenHeight * 0.32f));
            car = new Rect((int) (screenWidth * 0.68f), 0,
                    screenWidth, (int) (screenHeight * 0.40f));
            hud = new Rect((int) (screenWidth * 0.20f), 0,
                    (int) (screenWidth * 0.80f), dp(115));
        }

        ArrayList<Rect> occupied = new ArrayList<>();
        for (ImageView other : bombs) {
            if (other == bomb || other.getLayoutParams() == null) {
                continue;
            }
            FrameLayout.LayoutParams otherParams =
                    (FrameLayout.LayoutParams) other.getLayoutParams();
            int x = otherParams.leftMargin;
            int y = otherParams.topMargin;
            occupied.add(new Rect(x, y, x + otherParams.width, y + otherParams.height));
        }

        int padding = 8;
        int maxX = Math.max(padding, screenWidth - bombWidth - padding);
        int maxY = Math.max(padding, screenHeight - bombHeight - padding);
        int rangeX = Math.max(1, maxX - padding + 1);
        int rangeY = Math.max(1, maxY - padding + 1);

        for (int attempt = 0; attempt < 80; attempt++) {
            int x = padding + random.nextInt(rangeX);
            int y = padding + random.nextInt(rangeY);
            Rect candidate = new Rect(x, y, x + bombWidth, y + bombHeight);
            boolean overlapsBomb = false;
            for (Rect rect : occupied) {
                if (Rect.intersects(candidate, rect)) {
                    overlapsBomb = true;
                    break;
                }
            }
            if (!overlapsBomb
                    && !Rect.intersects(candidate, sign)
                    && !Rect.intersects(candidate, car)
                    && !Rect.intersects(candidate, water)
                    && !Rect.intersects(candidate, hud)) {
                params.leftMargin = x;
                params.topMargin = y;
                bomb.setLayoutParams(params);
                return;
            }
        }

        params.leftMargin = padding + random.nextInt(rangeX);
        params.topMargin = (int) (screenHeight * 0.45f);
        bomb.setLayoutParams(params);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bombLayer != null && bombSpawnRunnable != null) {
            bombLayer.removeCallbacks(bombSpawnRunnable);
        }
        for (ImageView bomb : bombs) {
            Drawable drawable = bomb.getDrawable();
            if (drawable instanceof AnimationDrawable) {
                ((AnimationDrawable) drawable).stop();
            }
        }
        bombs.clear();
        if (clickSound != null) {
            clickSound.release();
            clickSound = null;
        }
        if (videoPlayer != null) {
            videoPlayer.release();
            videoPlayer = null;
        }
    }
}
