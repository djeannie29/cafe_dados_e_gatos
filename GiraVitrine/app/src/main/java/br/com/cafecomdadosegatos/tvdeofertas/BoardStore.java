package br.com.cafecomdadosegatos.tvdeofertas;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.AtomicFile;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

final class BoardStore {
    static final int MAX_OFFERS = 12;
    static final int MAX_PHOTO_BYTES = 230_000;
    static final int MAX_BODY_BYTES = 7_000_000;
    private static final int MAX_ART_BYTES = 150_000;
    static final int DEFAULT_ROTATION_SECONDS = 8;
    private static final int MIN_ROTATION_SECONDS = 3;
    private static final int MAX_ROTATION_SECONDS = 60;
    static final String DEFAULT_ACCENT = "#FFC274";

    private enum ImageKind {
        PHOTO(1280, MAX_PHOTO_BYTES, "A foto"),
        LOGO(384, MAX_PHOTO_BYTES, "A logomarca"),
        ARTWORK(1280, MAX_ART_BYTES, "A arte");

        final int maxSide, maxBytes;
        final String label;

        ImageKind(int maxSide, int maxBytes, String label) {
            this.maxSide = maxSide;
            this.maxBytes = maxBytes;
            this.label = label;
        }
    }

    private final AtomicFile file;
    private List<Offer> current;
    private long revision;
    private int rotationSeconds = DEFAULT_ROTATION_SECONDS;
    private Identity identity = new Identity("", "", "", DEFAULT_ACCENT, "");

    static final class Identity {
        final String name;
        final String logo;
        final String signature;
        final String accent;
        final String background;

        Identity(String name, String logo, String signature, String accent, String background) {
            this.name = name;
            this.logo = logo;
            this.signature = signature;
            this.accent = accent;
            this.background = background;
        }

        JSONObject toJson() throws JSONException {
            return new JSONObject().put("name", name).put("logo", logo).put("signature", signature).put("accent", accent).put("background", background);
        }
    }

    BoardStore(File privateFiles) {
        file = new AtomicFile(new File(privateFiles, "painel.json"));
        current = load();
    }

    synchronized List<Offer> snapshot() {
        return current;
    }

    synchronized Identity identity() { return identity; }

    synchronized int rotationSeconds() { return rotationSeconds; }

    synchronized JSONObject payload() throws JSONException {
        return new JSONObject().put("revision", revision).put("offers", encode(current)).put("identity", identity.toJson()).put("rotationSeconds", rotationSeconds);
    }

    synchronized String replace(JSONObject payload) throws IOException, JSONException, Validation {
        Object expected = payload.opt("revision");
        if (!(expected instanceof Integer || expected instanceof Long) || ((Number) expected).longValue() != revision) {
            throw new Validation("O painel mudou em outra aba. Atualize a página antes de salvar.");
        }
        int nextRotation = rotationSeconds;
        if (payload.has("rotationSeconds")) {
            Object value = payload.opt("rotationSeconds");
            if (!(value instanceof Integer || value instanceof Long) || !isValidRotation(((Number) value).longValue())) {
                throw new Validation("Escolha um tempo inteiro entre 3 e 60 segundos.");
            }
            nextRotation = ((Number) value).intValue();
        }
        List<Offer> next = decode(payload.getJSONArray("offers"), false);
        Identity nextIdentity = decodeIdentity(payload, false);
        String changed = null;
        LocalDate today = LocalDate.now();
        for (Offer offer : next) {
            if (offer.activeOn(today) && !offer.sameContent(findById(offer.id))) {
                changed = offer.id;
                break;
            }
        }
        byte[] bytes = new JSONObject().put("revision", revision + 1).put("offers", encode(next))
                .put("identity", nextIdentity.toJson()).put("rotationSeconds", nextRotation)
                .toString().getBytes(StandardCharsets.UTF_8);
        FileOutputStream stream = file.startWrite();
        try {
            stream.write(bytes);
            file.finishWrite(stream);
        } catch (IOException | RuntimeException error) {
            file.failWrite(stream);
            throw error;
        }
        current = Collections.unmodifiableList(next);
        identity = nextIdentity;
        rotationSeconds = nextRotation;
        revision++;
        return changed;
    }

    private static boolean isValidRotation(long seconds) {
        return seconds >= MIN_ROTATION_SECONDS && seconds <= MAX_ROTATION_SECONDS;
    }

    private Offer findById(String id) {
        if (current != null) {
            for (Offer offer : current) {
                if (offer.id.equals(id)) return offer;
            }
        }
        return null;
    }

    private List<Offer> load() {
        try {
            byte[] bytes = file.readFully();
            if (bytes.length > MAX_BODY_BYTES) throw new IOException("Painel fora do limite");
            JSONObject saved = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            List<Offer> offers = decode(saved.getJSONArray("offers"), true);
            identity = decodeIdentity(saved, true);
            revision = saved.optLong("revision", 0);
            int savedRotation = saved.optInt("rotationSeconds", DEFAULT_ROTATION_SECONDS);
            if (isValidRotation(savedRotation)) rotationSeconds = savedRotation;
            return Collections.unmodifiableList(offers);
        } catch (FileNotFoundException absent) {
            return Collections.unmodifiableList(Arrays.asList(
                    new Offer("exemplo-pao", "Pão francês", "", 1290, true, null, null, "classic", ""),
                    new Offer("exemplo-bolo", "Bolo de cenoura", "", 890, true, null, null, "classic", ""),
                    new Offer("exemplo-cafe", "Café com pão na chapa", "", 1190, true, null, null, "classic", "")));
        } catch (IOException | JSONException | Validation | RuntimeException error) {
            Log.e("TvDeOfertas", "Não foi possível ler o painel salvo", error);
            return Collections.emptyList();
        }
    }

    private static JSONArray encode(List<Offer> offers) throws JSONException {
        JSONArray array = new JSONArray();
        for (Offer offer : offers) array.put(offer.toJson());
        return array;
    }

    private List<Offer> decode(JSONArray array, boolean fromDisk) throws Validation, JSONException {
        if (array.length() > MAX_OFFERS) throw new Validation("Use no máximo " + MAX_OFFERS + " ofertas.");
        List<Offer> offers = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject input = array.getJSONObject(i);
            String id = text(input, "id");
            if (id.isEmpty() && !fromDisk) id = UUID.randomUUID().toString();
            if (!id.matches("[A-Za-z0-9_-]{1,64}") || !ids.add(id)) {
                throw new Validation("Identificador de oferta inválido.");
            }

            String name = text(input, "name").trim();
            if (name.isEmpty() || name.length() > 80 || name.chars().anyMatch(Character::isISOControl)) {
                throw new Validation("Oferta " + (i + 1) + ": use um nome de 1 a 80 caracteres.");
            }
            String description = input.has("description") ? text(input, "description").trim() : "";
            if (description.length() > 120 || description.chars().anyMatch(Character::isISOControl)) {
                throw new Validation("Oferta " + (i + 1) + ": use até 120 caracteres na descrição, sem quebras de linha.");
            }
            Object amount = input.opt("priceCents");
            if (!(amount instanceof Integer || amount instanceof Long)
                    || ((Number) amount).longValue() < 1 || ((Number) amount).longValue() > 999_999_999) {
                throw new Validation("Oferta " + (i + 1) + ": informe um preço entre R$ 0,01 e R$ 9.999.999,99.");
            }
            Object enabled = input.opt("enabled");
            if (!(enabled instanceof Boolean)) throw new Validation("Informe se a oferta está ativa.");
            String date = text(input, "expiresOn");
            LocalDate expiration = null;
            if (!date.isEmpty()) {
                if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new Validation("Data de validade inválida.");
                try {
                    expiration = LocalDate.parse(date);
                } catch (DateTimeParseException error) {
                    throw new Validation("Data de validade inválida.");
                }
                if (expiration.getYear() < 2000 || expiration.getYear() > 2100) {
                    throw new Validation("A validade precisa estar entre 2000 e 2100.");
                }
            }
            Offer previous = findById(id);
            String photo = text(input, "photo");
            if (photo.isEmpty()) {
                photo = null;
            } else {
                if (fromDisk) {
                    if (photo.length() > encodedLimit(MAX_PHOTO_BYTES)) throw new Validation("Foto fora do limite.");
                } else if (previous == null || !photo.equals(previous.photo)) {
                    photo = normalizeImage(photo, ImageKind.PHOTO);
                }
            }
            String template = input.has("template") ? text(input, "template") : "classic";
            if (!Arrays.asList("classic", "showcase", "bold", "custom").contains(template)) {
                throw new Validation("Escolha um modelo válido para a oferta.");
            }
            String artwork = input.has("artwork") ? text(input, "artwork") : "";
            if ("custom".equals(template) && artwork.isEmpty()) throw new Validation("Envie uma arte para Meu modelo.");
            if (artwork.length() > encodedLimit(MAX_ART_BYTES)) throw new Validation("A arte ultrapassa 150 KB.");
            if (!fromDisk && !artwork.isEmpty() && (previous == null || !artwork.equals(previous.artwork))) {
                artwork = normalizeImage(artwork, ImageKind.ARTWORK);
            }
            offers.add(new Offer(id, name, description, ((Number) amount).intValue(),
                    (Boolean) enabled, expiration, photo, template, artwork));
        }
        return offers;
    }

    private Identity decodeIdentity(JSONObject board, boolean fromDisk) throws JSONException, Validation {
        if (!board.has("identity")) return identity;
        JSONObject input = board.getJSONObject("identity");
        String name = text(input, "name").trim();
        if (name.length() > 60 || name.chars().anyMatch(Character::isISOControl)) {
            throw new Validation("Use até 60 caracteres no nome do comércio.");
        }
        String signature = input.has("signature") ? text(input, "signature").trim() : identity.signature;
        if (signature.length() > 60 || signature.chars().anyMatch(Character::isISOControl)) {
            throw new Validation("Use até 60 caracteres na assinatura do painel.");
        }
        String accent = input.has("accent") ? text(input, "accent") : identity.accent;
        if (!accent.matches("#[0-9a-fA-F]{6}")) {
            throw new Validation("Escolha uma cor de destaque válida.");
        }
        accent = accent.toUpperCase(java.util.Locale.ROOT);
        String background = input.has("background") ? text(input, "background") : identity.background;
        if (!background.isEmpty() && !background.matches("#[0-9a-fA-F]{6}")) {
            throw new Validation("Escolha uma cor de fundo válida.");
        }
        background = background.toUpperCase(java.util.Locale.ROOT);
        String logo = text(input, "logo");
        if (logo.length() > encodedLimit(MAX_PHOTO_BYTES)) throw new Validation("A logomarca ultrapassa 230 KB.");
        if (!fromDisk && !logo.isEmpty() && !logo.equals(identity.logo)) logo = normalizeImage(logo, ImageKind.LOGO);
        if (name.equals(identity.name) && logo.equals(identity.logo) && signature.equals(identity.signature)
                && accent.equals(identity.accent) && background.equals(identity.background)) return identity;
        return new Identity(name, logo, signature, accent, background);
    }

    private static String text(JSONObject value, String key) throws Validation {
        Object raw = value.opt(key);
        if (!(raw instanceof String)) throw new Validation("Campo inválido: " + key + ".");
        return (String) raw;
    }

    private static int encodedLimit(int maxBytes) {
        return ((maxBytes + 2) / 3) * 4;
    }

    private static String normalizeImage(String encoded, ImageKind kind) throws Validation {
        String label = kind.label;
        if (encoded.length() > encodedLimit(kind.maxBytes) || !encoded.matches("[A-Za-z0-9+/=]+")) {
            throw new Validation(label + " excede o limite depois de reduzida.");
        }
        byte[] image;
        try {
            image = Base64.decode(encoded, Base64.DEFAULT);
        } catch (IllegalArgumentException e) {
            throw new Validation("Foto inválida.");
        }
        if (image.length > kind.maxBytes) throw new Validation(label + " excede o limite depois de reduzida.");
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(image, 0, image.length, options);
        int maxSide = kind.maxSide;
        if (options.outWidth <= 0 || options.outHeight <= 0
                || options.outWidth > maxSide || options.outHeight > maxSide
                || !("image/jpeg".equals(options.outMimeType) || "image/png".equals(options.outMimeType))) {
            throw new Validation("Use uma imagem JPEG ou PNG de até " + maxSide + " pixels por lado.");
        }
        if (kind == ImageKind.ARTWORK && options.outWidth * 9 != options.outHeight * 16) {
            throw new Validation("Use uma arte horizontal em 16:9, como 1920 × 1080.");
        }
        Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
        if (bitmap == null) throw new Validation(label + " não pôde ser aberta.");
        try {
            ByteArrayOutputStream safe = new ByteArrayOutputStream();
            if (kind == ImageKind.LOGO) {
                if (bitmap.compress(Bitmap.CompressFormat.PNG, 100, safe) && safe.size() <= kind.maxBytes) {
                    return Base64.encodeToString(safe.toByteArray(), Base64.NO_WRAP);
                }
                throw new Validation("Reduza a logomarca antes de salvar.");
            }
            for (int quality : new int[]{82, 68, 52, 38}) {
                safe.reset();
                if (bitmap.compress(Bitmap.CompressFormat.JPEG, quality, safe) && safe.size() <= kind.maxBytes) {
                    return Base64.encodeToString(safe.toByteArray(), Base64.NO_WRAP);
                }
            }
            throw new Validation(label + " não pôde ser reduzida. Escolha outra imagem.");
        } finally {
            bitmap.recycle();
        }
    }

    static final class Validation extends Exception {
        Validation(String message) { super(message); }
    }
}
