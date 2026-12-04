package br.com.cafecomdadosegatos.tvdeofertas;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.PointerIcon;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final String HIDE_EDITOR_BUTTON = "hide_editor_button";
    private static final int BACKGROUND = Color.rgb(24, 22, 19);
    private static final int INK = Color.rgb(37, 27, 17);
    private static final int PAPER = Color.rgb(255, 237, 203);
    private static final int MUTED = Color.rgb(215, 193, 163);
    private static final int AMBER = Color.rgb(255, 194, 116);
    private static final Locale BRAZIL = new Locale("pt", "BR");

    private final Handler main = new Handler(Looper.getMainLooper());
    private final DateTimeFormatter dateLabel = DateTimeFormatter.ofPattern("dd/MM/yyyy", BRAZIL);
    private final NumberFormat amount = NumberFormat.getNumberInstance(BRAZIL);
    private BoardStore store;
    private TextView editButton, name, description, price, validity, slideNumber, editorAddress, editorCode, editorState;
    private LinearLayout editorPanel, productPhoto;
    private ImageView image, logoView, artworkView;
    private View artworkShade;
    private TextView brandView, signatureView;
    private LinearLayout root, body;
    private BoardStore.Identity shownIdentity;
    private View progress;
    private ClipDrawable progressFill;
    private ColorDrawable progressAccent, progressTrack;
    private int accent = AMBER;
    private List<Offer> active = new ArrayList<>();
    private int index;
    private long slideStarted;
    private long displayMs;
    private long nextNetworkCheck;
    private Bitmap shownBitmap;
    private EditorServer editor;
    private int editorGeneration;
    private boolean editorButtonHidden;
    private boolean handlingEditorKey;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            List<Offer> fresh = activeOffers();
            if (!active.equals(fresh)) updateOffers(null);
            if (active.size() > 1) {
                if (now - slideStarted >= displayMs) move(1);
                progressFill.setLevel((int) Math.min(10_000, Math.max(0, (now - slideStarted) * 10_000 / displayMs)));
            }
            if (editor != null && now >= nextNetworkCheck) {
                nextNetworkCheck = now + 1000;
                if (editor.remaining() == 0 || !editor.availableOn(MainActivity.this)) {
                    stopEditor();
                } else {
                    renderEditor();
                }
            }
            main.postDelayed(this, 200);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        store = new BoardStore(getFilesDir());
        editorButtonHidden = getPreferences(MODE_PRIVATE).getBoolean(HIDE_EDITOR_BUTTON, false);
        amount.setMinimumFractionDigits(2);
        amount.setMaximumFractionDigits(2);
        buildPanel();
        hideSystemBars();
    }

    @Override protected void onStart() {
        super.onStart();
        updateOffers(null);
        main.post(tick);
    }

    @Override protected void onStop() {
        main.removeCallbacks(tick);
        stopEditor();
        super.onStop();
    }

    @Override protected void onDestroy() {
        releaseImage();
        super.onDestroy();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) hideSystemBars();
    }

    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    private List<Offer> activeOffers() {
        LocalDate today = LocalDate.now();
        List<Offer> list = new ArrayList<>();
        for (Offer offer : store.snapshot()) if (offer.activeOn(today)) list.add(offer);
        return list;
    }

    private void updateOffers(String preferred) {
        String current = active.isEmpty() ? null : active.get(index).id;
        active = activeOffers();
        index = 0;
        String target = preferred == null ? current : preferred;
        if (target != null) {
            for (int i = 0; i < active.size(); i++) {
                if (active.get(i).id.equals(target)) { index = i; break; }
            }
        }
        showSlide();
    }

    private void move(int direction) {
        if (active.isEmpty()) return;
        index = (index + direction + active.size()) % active.size();
        showSlide();
    }

    private void showSlide() {
        displayMs = store.rotationSeconds() * 1_000L;
        slideStarted = SystemClock.elapsedRealtime();
        progressFill.setLevel(0);
        updateIdentity();
        releaseImage();
        Offer offer = active.isEmpty() ? null : active.get(index);
        boolean hasArtwork = offer != null && "custom".equals(offer.template) && showArtwork(offer.artwork);
        applyTemplate(offer == null ? "classic" : offer.template, hasArtwork);
        if (offer == null) {
            name.setText("Ofertas em breve");
            description.setVisibility(View.GONE);
            price.setVisibility(View.GONE);
            validity.setVisibility(View.VISIBLE);
            validity.setText("Acompanhe as novidades nesta tela");
            slideNumber.setText("Sem ofertas ativas");
            progress.setVisibility(View.INVISIBLE);
            return;
        }
        name.setText(offer.name);
        description.setText(offer.description);
        description.setVisibility(offer.description.isEmpty() ? View.GONE : View.VISIBLE);
        price.setVisibility(View.VISIBLE);
        price.setText("R$ " + amount.format(offer.priceCents / 100.0));
        validity.setVisibility(offer.expiresOn == null ? View.GONE : View.VISIBLE);
        if (offer.expiresOn != null) validity.setText("Válida até " + dateLabel.format(offer.expiresOn));
        slideNumber.setText((index + 1) + " / " + active.size());
        progress.setVisibility(active.size() > 1 ? View.VISIBLE : View.INVISIBLE);

        if (offer.photo != null) {
            try {
                byte[] bytes = Base64.decode(offer.photo, Base64.DEFAULT);
                shownBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            } catch (IllegalArgumentException ignored) {
                // Um painel salvo com imagem ilegível ainda pode exibir o preço.
            }
            if (shownBitmap != null) {
                image.setImageBitmap(shownBitmap);
                productPhoto.setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateIdentity() {
        BoardStore.Identity identity = store.identity();
        if (identity == shownIdentity) return;
        shownIdentity = identity;
        accent = Color.parseColor(identity.accent);
        progressAccent.setColor(accent);
        Bitmap logo = null;
        if (!identity.logo.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(identity.logo, Base64.DEFAULT);
                logo = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            } catch (IllegalArgumentException ignored) {
                // Mantém a identificação legível mesmo se a imagem local estiver inválida.
            }
        }
        boolean useDefaultBrand = logo == null && identity.name.isEmpty() && identity.signature.isEmpty();
        if (logo == null) {
            logoView.setLayoutParams(new LinearLayout.LayoutParams(dp(47), dp(52)));
            logoView.setImageResource(R.drawable.ic_tv);
        } else {
            logoView.setLayoutParams(new LinearLayout.LayoutParams(dp(118), dp(52)));
            logoView.setImageBitmap(logo);
        }
        logoView.setVisibility(logo != null || useDefaultBrand ? View.VISIBLE : View.GONE);
        brandView.setText(useDefaultBrand ? getString(R.string.app_name) : identity.name);
        brandView.setVisibility(brandView.length() > 0 ? View.VISIBLE : View.GONE);
        signatureView.setText(identity.signature);
        signatureView.setVisibility(identity.signature.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void applyTemplate(String template, boolean hasArtwork) {
        boolean showcase = "showcase".equals(template);
        boolean bold = "bold".equals(template);
        int photoPosition = showcase ? 0 : 1;
        if (body.indexOfChild(productPhoto) != photoPosition) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) productPhoto.getLayoutParams();
            params.setMargins(dp(showcase ? 0 : 17), 0, dp(showcase ? 17 : 0), 0);
            body.removeView(productPhoto);
            body.addView(productPhoto, photoPosition, params);
        }
        int background = showcase ? 0xff0e2524 : (bold ? 0xff292018 : BACKGROUND);
        if (!shownIdentity.background.isEmpty()) background = Color.parseColor(shownIdentity.background);
        root.setBackgroundColor(hasArtwork ? Color.TRANSPARENT : background);
        int textBackground = hasArtwork ? 0xff6d6c6b : background;
        int mainText = readableText(showcase ? 0xffeef9ee : PAPER, textBackground);
        int secondaryText = readableText(MUTED, textBackground);
        name.setTextColor(mainText);
        description.setTextColor(secondaryText);
        brandView.setTextColor(mainText);
        signatureView.setTextColor(secondaryText);
        validity.setTextColor(secondaryText);
        slideNumber.setTextColor(secondaryText);
        progressTrack.setColor(Color.luminance(textBackground) > 0.45 ? 0xffb8b4ad : 0xff4c3830);
        boolean useBand = bold || hasArtwork || contrast(accent, background) < 4.5;
        int ink = contrast(accent, Color.BLACK) >= contrast(accent, Color.WHITE) ? Color.BLACK : Color.WHITE;
        price.setTextColor(useBand ? ink : accent);
        price.setBackground(useBand ? round(accent, 19) : null);
        price.setPadding(dp(useBand ? 18 : 0), 0, dp(useBand ? 18 : 0), 0);
        price.setGravity(Gravity.CENTER_VERTICAL | (bold ? Gravity.CENTER_HORIZONTAL : Gravity.START));
    }

    private static int readableText(int preferred, int background) {
        if (contrast(preferred, background) >= 4.5) return preferred;
        return contrast(Color.BLACK, background) >= contrast(Color.WHITE, background) ? Color.BLACK : Color.WHITE;
    }

    private static double contrast(int first, int second) {
        double a = Color.luminance(first);
        double b = Color.luminance(second);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    private boolean showArtwork(String encoded) {
        try {
            byte[] bytes = Base64.decode(encoded, Base64.DEFAULT);
            Bitmap artwork = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (artwork != null) {
                artworkView.setImageBitmap(artwork);
                artworkView.setVisibility(View.VISIBLE);
                artworkShade.setVisibility(View.VISIBLE);
                return true;
            }
        } catch (IllegalArgumentException ignored) {
            // O painel continua com o fundo sólido se a arte local estiver inválida.
        }
        return false;
    }

    private void releaseImage() {
        artworkView.setImageDrawable(null);
        artworkView.setVisibility(View.GONE);
        artworkShade.setVisibility(View.GONE);
        if (image != null) image.setImageDrawable(null);
        if (productPhoto != null) productPhoto.setVisibility(View.GONE);
        // O Android pode ainda ter um quadro em renderização. A imagem anterior fica para o GC.
        shownBitmap = null;
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        int key = event.getKeyCode();
        if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER
                || key == KeyEvent.KEYCODE_NUMPAD_ENTER || key == KeyEvent.KEYCODE_BUTTON_A) {
            if (handlingEditorKey) {
                if (event.getAction() == KeyEvent.ACTION_UP) handlingEditorKey = false;
                return true;
            }
            if ((editor != null || editorButtonHidden)
                    && event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                handlingEditorKey = true;
                if (editor != null) closeEditorAndHideButton();
                else setEditorButtonHidden(false);
                return true;
            }
        }
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT && active.size() > 1) {
                move(-1);
                return true;
            }
            if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT && active.size() > 1) {
                move(1);
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public void onBackPressed() {
        if (editor != null) closeEditorAndHideButton(); else super.onBackPressed();
    }

    private void closeEditorAndHideButton() {
        setEditorButtonHidden(true);
        stopEditor();
    }

    private void setEditorButtonHidden(boolean hidden) {
        editorButtonHidden = hidden;
        getPreferences(MODE_PRIVATE).edit().putBoolean(HIDE_EDITOR_BUTTON, hidden).apply();
        updateEditorButtonVisibility();
        if (!hidden) editButton.requestFocus();
    }

    private void updateEditorButtonVisibility() {
        editButton.setVisibility(editorButtonHidden ? View.GONE : View.VISIBLE);
    }

    private void askToStart() {
        if (editor != null) {
            closeEditorAndHideButton();
            return;
        }
        if (LanAddress.find(this) == null) {
            toast("Conecte a TV a uma rede local por Wi-Fi ou cabo.");
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Editar pela rede local")
                .setMessage("Use somente o Wi-Fi privado do comércio. A conexão é em HTTP. Evite redes abertas ou de clientes e mantenha as portas do roteador fechadas.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Iniciar editor", (d, which) -> startEditor())
                .create();
        dialog.show();
        PointerIcon hand = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_HAND);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setPointerIcon(hand);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setPointerIcon(hand);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).requestFocus();
    }

    private void startEditor() {
        if (editor != null) return;
        LanAddress local = LanAddress.find(this);
        if (local == null) {
            toast("Rede local indisponível.");
            return;
        }
        int generation = ++editorGeneration;
        try {
            editor = new EditorServer(store, local, getAssets(), getString(R.string.app_name),
                    getString(R.string.app_description), new EditorServer.Listener() {
                @Override public void onSaved(String preferred) {
                    main.post(() -> {
                        if (generation == editorGeneration) updateOffers(preferred);
                    });
                }

                @Override public void onPairingChanged() {
                    main.post(() -> {
                        if (generation == editorGeneration) renderEditor();
                    });
                }

                @Override public void onServerStopped() {
                    main.post(() -> {
                        if (generation == editorGeneration) stopEditor();
                    });
                }
            });
            nextNetworkCheck = 0;
            renderEditor();
            editButton.requestFocus();
        } catch (IOException error) {
            toast("Não foi possível iniciar o editor nesta rede.");
        }
    }

    private void stopEditor() {
        editorGeneration++;
        if (editor != null) {
            editor.close();
            editor = null;
        }
        renderEditor();
    }

    private void renderEditor() {
        if (editorPanel == null) return;
        if (editor == null) {
            editorPanel.setVisibility(View.GONE);
            updateText(editButton, "Editar pelo celular ou computador");
            return;
        }
        updateText(editButton, "Desligar editor");
        editorPanel.setVisibility(View.VISIBLE);
        updateText(editorAddress, editor.url());
        String pairing = editor.pairingState();
        updateText(editorCode, "Aguardando pareamento".equals(pairing) ? "Código: " + editor.code() : pairing);
        long minutes = (editor.remaining() + 59_999) / 60_000;
        updateText(editorState, "Editor aberto · " + minutes + " min restantes");
    }

    private static void updateText(TextView view, String text) {
        if (!TextUtils.equals(view.getText(), text)) view.setText(text);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void buildPanel() {
        root = vertical();
        root.setPadding(dp(34), dp(24), dp(34), dp(22));
        root.setBackgroundColor(BACKGROUND);
        FrameLayout layers = new FrameLayout(this);
        layers.setBackgroundColor(BACKGROUND);
        artworkView = new ImageView(this);
        artworkView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        artworkView.setVisibility(View.GONE);
        layers.addView(artworkView, new FrameLayout.LayoutParams(-1, -1));
        artworkShade = new View(this);
        artworkShade.setBackgroundColor(0x990c0a08);
        artworkShade.setVisibility(View.GONE);
        layers.addView(artworkShade, new FrameLayout.LayoutParams(-1, -1));
        layers.addView(root, new FrameLayout.LayoutParams(-1, -1));
        setContentView(layers);

        LinearLayout header = horizontal();
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOnClickListener(view -> setEditorButtonHidden(false));
        header.setClickable(false);
        header.setFocusable(false);
        header.setOnTouchListener((view, event) -> {
            if (!editorButtonHidden || event.getX() > dp(280)) return false;
            if (event.getActionMasked() == MotionEvent.ACTION_UP) view.performClick();
            return true;
        });
        logoView = new ImageView(this);
        logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        header.addView(logoView, new LinearLayout.LayoutParams(dp(47), dp(52)));
        brandView = text(getString(R.string.app_name), 23, PAPER, true);
        LinearLayout identityLabels = vertical();
        identityLabels.setPadding(dp(8), 0, dp(10), 0);
        brandView.setMaxLines(2);
        brandView.setEllipsize(TextUtils.TruncateAt.END);
        identityLabels.addView(brandView, new LinearLayout.LayoutParams(-1, -2));
        signatureView = text("", 14, MUTED, false);
        signatureView.setSingleLine(true);
        signatureView.setEllipsize(TextUtils.TruncateAt.END);
        identityLabels.addView(signatureView, new LinearLayout.LayoutParams(-1, -2));
        header.addView(identityLabels, new LinearLayout.LayoutParams(0, -2, 1));
        editButton = new android.widget.Button(this);
        editButton.setText("Editar pelo celular ou computador");
        editButton.setTextSize(17);
        editButton.setTextColor(INK);
        editButton.setAllCaps(false);
        editButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        editButton.setPadding(dp(15), dp(7), dp(15), dp(7));
        editButton.setMinHeight(dp(46));
        editButton.setBackground(buttonBackground());
        editButton.setPointerIcon(PointerIcon.getSystemIcon(this, PointerIcon.TYPE_HAND));
        editButton.setOnClickListener(v -> askToStart());
        header.addView(editButton, new LinearLayout.LayoutParams(-2, -2));
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        body = horizontal();
        body.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, 0, 1);
        bodyParams.topMargin = dp(9);
        bodyParams.bottomMargin = dp(10);
        root.addView(body, bodyParams);

        LinearLayout copy = vertical();
        copy.setGravity(Gravity.CENTER_VERTICAL);
        body.addView(copy, new LinearLayout.LayoutParams(0, -1, 1.35f));
        name = text("", 49, PAPER, true);
        name.setMaxLines(2);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setAutoSizeTextTypeUniformWithConfiguration(23, 76, 2, TypedValue.COMPLEX_UNIT_SP);
        copy.addView(name, new LinearLayout.LayoutParams(-1, 0, 1));
        name.setGravity(Gravity.BOTTOM | Gravity.START);

        description = text("", 26, MUTED, false);
        description.setMaxLines(3);
        description.setEllipsize(TextUtils.TruncateAt.END);
        description.setPadding(0, dp(4), 0, 0);
        description.setGravity(Gravity.TOP | Gravity.START);
        description.setAutoSizeTextTypeUniformWithConfiguration(16, 34, 2, TypedValue.COMPLEX_UNIT_SP);
        description.setVisibility(View.GONE);
        copy.addView(description, new LinearLayout.LayoutParams(-1, 0, 0.85f));

        price = text("", 110, AMBER, true);
        price.setMaxLines(1);
        price.setHorizontallyScrolling(false);
        price.setAutoSizeTextTypeUniformWithConfiguration(28, 158, 2, TypedValue.COMPLEX_UNIT_SP);
        price.setLetterSpacing(-0.035f);
        price.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        copy.addView(price, new LinearLayout.LayoutParams(-1, 0, 1.75f));

        validity = text("", 18, MUTED, false);
        validity.setPadding(0, 0, 0, dp(4));
        copy.addView(validity, new LinearLayout.LayoutParams(-1, -2));

        productPhoto = vertical();
        productPhoto.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams photoParams = new LinearLayout.LayoutParams(0, -1, 1);
        photoParams.leftMargin = dp(17);
        body.addView(productPhoto, photoParams);
        FrameLayout photoFrame = new FrameLayout(this);
        photoFrame.setBackground(round(0xff3a2b1e, 18));
        photoFrame.setClipToOutline(true);
        productPhoto.addView(photoFrame, new LinearLayout.LayoutParams(-1, -1));
        image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photoFrame.addView(image, new FrameLayout.LayoutParams(-1, -1));
        productPhoto.setVisibility(View.GONE);

        editorPanel = vertical();
        editorPanel.setPadding(dp(15), dp(9), dp(15), dp(9));
        editorPanel.setBackground(round(0xff392b1e, 11));
        LinearLayout pairLine = horizontal();
        pairLine.setGravity(Gravity.CENTER_VERTICAL);
        editorAddress = text("", 21, PAPER, true);
        editorAddress.setSingleLine(true);
        editorAddress.setAutoSizeTextTypeUniformWithConfiguration(12, 24, 1, TypedValue.COMPLEX_UNIT_SP);
        pairLine.addView(editorAddress, new LinearLayout.LayoutParams(0, dp(32), 1.35f));
        editorCode = text("", 23, AMBER, true);
        editorCode.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        editorCode.setSingleLine(true);
        editorCode.setAutoSizeTextTypeUniformWithConfiguration(12, 25, 1, TypedValue.COMPLEX_UNIT_SP);
        pairLine.addView(editorCode, new LinearLayout.LayoutParams(0, dp(32), 1));
        editorPanel.addView(pairLine, new LinearLayout.LayoutParams(-1, -2));
        editorState = text("", 14, MUTED, false);
        editorPanel.addView(editorState, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams editorParams = new LinearLayout.LayoutParams(-1, -2);
        editorParams.bottomMargin = dp(12);
        root.addView(editorPanel, editorParams);
        editorPanel.setVisibility(View.GONE);

        LinearLayout footer = horizontal();
        footer.setGravity(Gravity.CENTER_VERTICAL);
        progress = new View(this);
        progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        progressAccent = new ColorDrawable(AMBER);
        progressFill = new ClipDrawable(progressAccent, Gravity.LEFT, ClipDrawable.HORIZONTAL);
        progressTrack = new ColorDrawable(0xff4c3830);
        progress.setBackground(new LayerDrawable(new Drawable[]{progressTrack, progressFill}));
        footer.addView(progress, new LinearLayout.LayoutParams(0, dp(8), 1));
        slideNumber = text("", 15, MUTED, true);
        slideNumber.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        slideNumber.setPadding(dp(13), 0, 0, 0);
        footer.addView(slideNumber, new LinearLayout.LayoutParams(-2, -2));
        root.addView(footer, new LinearLayout.LayoutParams(-1, -2));
        updateEditorButtonVisibility();
        if (!editorButtonHidden) editButton.requestFocus();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return view;
    }

    private LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        return layout;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private StateListDrawable buttonBackground() {
        StateListDrawable states = new StateListDrawable();
        GradientDrawable pressed = round(0xffdc9148, 12);
        pressed.setStroke(dp(3), PAPER);
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        GradientDrawable hovered = round(0xffffd29a, 12);
        hovered.setStroke(dp(3), PAPER);
        states.addState(new int[]{android.R.attr.state_hovered}, hovered);
        GradientDrawable focused = round(AMBER, 12);
        focused.setStroke(dp(3), PAPER);
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(new int[]{}, round(0xffeab275, 12));
        return states;
    }

    private int dp(int value) { return (int) (getResources().getDisplayMetrics().density * value + 0.5f); }
}
