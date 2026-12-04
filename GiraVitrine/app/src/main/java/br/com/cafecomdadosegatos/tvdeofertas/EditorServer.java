package br.com.cafecomdadosegatos.tvdeofertas;

import android.content.res.AssetManager;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

final class EditorServer implements AutoCloseable {
    static final long OPEN_MS = 15 * 60_000L;
    static final long SESSION_MS = 10 * 60_000L;
    private static final int MAX_ATTEMPTS = 8;
    private static final String COOKIE = "tv_ofertas";
    private static final SecureRandom RANDOM = new SecureRandom();

    interface Listener {
        void onSaved(String changedOffer);
        void onPairingChanged();
        void onServerStopped();
    }

    private final BoardStore store;
    private final LanAddress lan;
    private final Listener listener;
    private final ServerSocket server;
    private final ThreadPoolExecutor workers = new ThreadPoolExecutor(
            3, 3, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(6));
    private final Set<Socket> openSockets = ConcurrentHashMap.newKeySet();
    private final Map<String, byte[]> assets = new HashMap<>();
    private final Object access = new Object();
    private final long deadline = SystemClock.elapsedRealtime() + OPEN_MS;
    private final String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
    private final String hostname;
    private volatile boolean closed;
    private int attempts;
    private long expires;
    private String token;
    private InetAddress pairedPeer;

    EditorServer(BoardStore store, LanAddress lan, AssetManager manager, String appName, String appDescription,
                 Listener listener) throws IOException {
        this.store = store;
        this.lan = lan;
        this.listener = listener;
        for (String asset : new String[]{"index.html", "editor.css", "editor.js"}) {
            try (InputStream stream = manager.open(asset)) {
                byte[] content = readAsset(stream);
                if ("index.html".equals(asset)) {
                    String html = new String(content, StandardCharsets.UTF_8)
                            .replace("@@APP_NAME@@", TextUtils.htmlEncode(appName))
                            .replace("@@APP_DESCRIPTION@@", TextUtils.htmlEncode(appDescription));
                    content = html.getBytes(StandardCharsets.UTF_8);
                }
                assets.put(asset, content);
            }
        }
        ServerSocket bound = new ServerSocket();
        try {
            bound.bind(new InetSocketAddress(lan.address, 0), 12);
            bound.setSoTimeout(1_000);
        } catch (IOException | RuntimeException error) {
            bound.close();
            throw error;
        }
        server = bound;
        hostname = lan.address.getHostAddress() + ":" + server.getLocalPort();
        Thread accept = new Thread(this::acceptLoop, "tv-ofertas-lan");
        accept.setDaemon(true);
        accept.start();
    }

    private static byte[] readAsset(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        for (int n; (n = in.read(chunk)) != -1; ) out.write(chunk, 0, n);
        return out.toByteArray();
    }

    String url() { return "http://" + hostname; }
    String code() { return code; }
    long remaining() { return Math.max(0, deadline - SystemClock.elapsedRealtime()); }
    boolean availableOn(android.content.Context context) { return !closed && lan.stillAvailable(context); }

    String pairingState() {
        synchronized (access) {
            if (token != null) return SystemClock.elapsedRealtime() < expires ? "Conectado" : "Sessão expirada";
            return attempts >= MAX_ATTEMPTS ? "Pareamento bloqueado" : "Aguardando pareamento";
        }
    }

    private void acceptLoop() {
        try {
            while (!closed && remaining() > 0) {
                Socket socket;
                try { socket = server.accept(); }
                catch (java.net.SocketTimeoutException timeout) { continue; }
                if (closed || !lan.permits(socket.getInetAddress())) {
                    closeSocket(socket);
                    continue;
                }
                try {
                    socket.setSoTimeout(5_000);
                    openSockets.add(socket);
                    workers.execute(() -> handle(socket));
                } catch (RejectedExecutionException | IOException error) {
                    openSockets.remove(socket);
                    closeSocket(socket);
                }
            }
        } catch (IOException ignored) {
            // A rede pode cair, ou a Activity pode fechar o servidor.
        } finally {
            close();
            listener.onServerStopped();
        }
    }

    private void handle(Socket socket) {
        try (Socket connection = socket) {
            BufferedInputStream input = new BufferedInputStream(connection.getInputStream());
            BufferedOutputStream output = new BufferedOutputStream(connection.getOutputStream());
            long until = SystemClock.elapsedRealtime() + 12_000;
            try {
                Request request = Request.read(input, until);
                if (request != null) serve(request, input, output, socket.getInetAddress(), until);
            } catch (HttpError failure) {
                json(output, failure.status, new JSONObject().put("error", failure.getMessage()), null);
            } catch (BoardStore.Validation failure) {
                json(output, 422, new JSONObject().put("error", failure.getMessage()), null);
            } catch (JSONException failure) {
                json(output, 400, new JSONObject().put("error", "Dados inválidos. Confira os campos."), null);
            }
        } catch (IOException | JSONException ignored) {
            // Cliente fechou a conexão ou excedeu o tempo de leitura.
        } finally {
            openSockets.remove(socket);
        }
    }

    private void serve(Request request, BufferedInputStream input, BufferedOutputStream output,
                       InetAddress peer, long until) throws IOException, JSONException, HttpError, BoardStore.Validation {
        if (closed || remaining() == 0) throw new HttpError(410, "Editor fechado na TV.");
        if (!hostname.equals(request.headers.get("host"))) throw new HttpError(403, "Abra o endereço mostrado na TV.");
        if ("GET".equals(request.method)) {
            if ("/".equals(request.path)) {
                send(output, 200, "text/html; charset=utf-8", assets.get("index.html"), null);
            } else if ("/editor.css".equals(request.path)) {
                send(output, 200, "text/css; charset=utf-8", assets.get("editor.css"), null);
            } else if ("/editor.js".equals(request.path)) {
                send(output, 200, "text/javascript; charset=utf-8", assets.get("editor.js"), null);
            } else if ("/api/session".equals(request.path)) {
                requireSession(request, peer);
                json(output, 200, new JSONObject(), null);
            } else if ("/api/board".equals(request.path)) {
                requireSession(request, peer);
                json(output, 200, store.payload(), null);
            } else {
                throw new HttpError(404, "Página não encontrada.");
            }
            return;
        }

        if (!"POST".equals(request.method) || !("/api/pair".equals(request.path) || "/api/board".equals(request.path))) {
            throw new HttpError(404, "Página não encontrada.");
        }
        if ("/api/board".equals(request.path)) requireSession(request, peer);
        if (!url().equals(request.headers.get("origin"))) throw new HttpError(403, "Abra o editor no endereço da TV.");
        if (!"application/json".equals(request.headers.get("content-type"))) throw new HttpError(415, "Envie dados JSON.");
        int limit = "/api/pair".equals(request.path) ? 128 : BoardStore.MAX_BODY_BYTES;
        JSONObject body = request.readBody(input, limit, until);

        if ("/api/pair".equals(request.path)) {
            String session = pair(body.optString("code", ""), peer);
            listener.onPairingChanged();
            long seconds = Math.max(1, Math.min(SESSION_MS, remaining()) / 1000);
            json(output, 200, store.payload(), COOKIE + "=" + session
                    + "; Path=/api; HttpOnly; SameSite=Strict; Max-Age=" + seconds);
            return;
        }

        requireSession(request, peer);
        String changed;
        try {
            changed = store.replace(body);
        } catch (IOException error) {
            throw new HttpError(500, "A TV não conseguiu salvar as ofertas. Tente novamente.");
        }
        listener.onSaved(changed);
        json(output, 200, store.payload(), null);
    }

    private String pair(String supplied, InetAddress peer) throws HttpError {
        synchronized (access) {
            if (closed || remaining() == 0) throw new HttpError(410, "Editor fechado na TV.");
            if (token != null) throw new HttpError(409, "Já houve um pareamento. Para outro, reabra o editor na TV.");
            if (attempts >= MAX_ATTEMPTS) throw new HttpError(429, "Tentativas esgotadas. Reabra o editor na TV.");
            attempts++;
            if (!MessageDigest.isEqual(code.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
                listener.onPairingChanged();
                if (attempts >= MAX_ATTEMPTS) throw new HttpError(429, "Tentativas esgotadas. Reabra o editor na TV.");
                throw new HttpError(401, "Código incorreto. Veja o código mostrado na TV.");
            }
            byte[] random = new byte[32];
            RANDOM.nextBytes(random);
            token = Base64.encodeToString(random, Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            pairedPeer = peer;
            expires = SystemClock.elapsedRealtime() + Math.min(SESSION_MS, remaining());
            return token;
        }
    }

    private void requireSession(Request request, InetAddress peer) throws HttpError {
        String given = "";
        String cookies = request.headers.get("cookie");
        if (cookies != null) {
            for (String cookie : cookies.split(";")) {
                String value = cookie.trim();
                if (value.startsWith(COOKIE + "=")) {
                    given = value.substring(COOKIE.length() + 1);
                    break;
                }
            }
        }
        synchronized (access) {
            if (closed || remaining() == 0 || token == null || SystemClock.elapsedRealtime() >= expires
                    || !peer.equals(pairedPeer) || !MessageDigest.isEqual(
                    token.getBytes(StandardCharsets.US_ASCII), given.getBytes(StandardCharsets.US_ASCII))) {
                throw new HttpError(401, "Sessão ausente ou expirada. Pareie na TV.");
            }
        }
    }

    private static void json(BufferedOutputStream out, int status, JSONObject data, String cookie) throws IOException {
        send(out, status, "application/json; charset=utf-8", data.toString().getBytes(StandardCharsets.UTF_8), cookie);
    }

    private static void send(BufferedOutputStream out, int status, String type, byte[] data, String cookie) throws IOException {
        String reason;
        switch (status) {
            case 200: reason = "OK"; break;
            case 401: reason = "Unauthorized"; break;
            case 403: reason = "Forbidden"; break;
            case 404: reason = "Not Found"; break;
            case 409: reason = "Conflict"; break;
            case 410: reason = "Gone"; break;
            case 413: reason = "Content Too Large"; break;
            case 415: reason = "Unsupported Media Type"; break;
            case 422: reason = "Unprocessable Content"; break;
            case 429: reason = "Too Many Requests"; break;
            case 500: reason = "Internal Server Error"; break;
            default: reason = "Bad Request";
        }
        String headers = "HTTP/1.1 " + status + " " + reason + "\r\nContent-Type: " + type
                + "\r\nContent-Length: " + data.length + "\r\nConnection: close"
                + "\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY"
                + "\r\nReferrer-Policy: no-referrer\r\n"
                + "Content-Security-Policy: default-src 'none'; script-src 'self'; style-src 'self'; img-src data: blob:; "
                + "connect-src 'self'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'\r\n";
        if (cookie != null) headers += "Set-Cookie: " + cookie + "\r\n";
        out.write((headers + "\r\n").getBytes(StandardCharsets.US_ASCII));
        out.write(data);
        out.flush();
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        try { server.close(); } catch (IOException ignored) { }
        for (Socket socket : openSockets) closeSocket(socket);
        workers.shutdownNow();
    }

    private static void closeSocket(Socket socket) {
        try { socket.close(); } catch (IOException ignored) { }
    }

    private static final class HttpError extends Exception {
        final int status;
        HttpError(int status, String message) { super(message); this.status = status; }
    }

    private static final class Request {
        final String method;
        final String path;
        final Map<String, String> headers = new HashMap<>();

        private Request(String method, String path) {
            this.method = method;
            this.path = path;
        }

        static Request read(InputStream input, long until) throws IOException, HttpError {
            String first = line(input, 1000, until);
            if (first == null) return null;
            String[] parts = first.split(" ", -1);
            if (parts.length != 3 || !parts[1].startsWith("/") || parts[1].startsWith("//")
                    || !("HTTP/1.1".equals(parts[2]) || "HTTP/1.0".equals(parts[2]))) {
                throw new HttpError(400, "Requisição inválida.");
            }
            Request request = new Request(parts[0], parts[1]);
            int budget = 12_288;
            for (int i = 0; i < 48; i++) {
                String header = line(input, Math.min(4096, budget), until);
                if (header == null) break;
                if (header.isEmpty()) {
                    if (request.headers.containsKey("transfer-encoding")) throw new HttpError(400, "Envio não suportado.");
                    return request;
                }
                budget -= header.length() + 2;
                int separator = header.indexOf(':');
                if (separator <= 0 || budget <= 0) break;
                String key = header.substring(0, separator).toLowerCase(Locale.ROOT);
                if (!key.matches("[a-z0-9-]{1,60}") || request.headers.containsKey(key)) break;
                request.headers.put(key, header.substring(separator + 1).trim());
            }
            throw new HttpError(400, "Cabeçalhos inválidos.");
        }

        JSONObject readBody(InputStream input, int limit, long until) throws HttpError, IOException, JSONException {
            String size = headers.get("content-length");
            if (size == null || !size.matches("[0-9]{1,8}")) throw new HttpError(400, "Tamanho ausente.");
            int count = Integer.parseInt(size);
            if (count == 0 || count > limit) throw new HttpError(413, "O arquivo ou painel ultrapassa o limite.");
            byte[] bytes = new byte[count];
            for (int offset = 0; offset < bytes.length; ) {
                if (SystemClock.elapsedRealtime() >= until) throw new IOException("Prazo excedido");
                int n = input.read(bytes, offset, Math.min(16_384, bytes.length - offset));
                if (n < 0) throw new IOException("Corpo incompleto");
                offset += n;
            }
            return new JSONObject(new String(bytes, StandardCharsets.UTF_8));
        }

        private static String line(InputStream input, int limit, long until) throws IOException, HttpError {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            for (int i = 0; i <= limit; i++) {
                if (SystemClock.elapsedRealtime() >= until) throw new IOException("Prazo excedido");
                int b = input.read();
                if (b == -1) return null;
                if (b == '\r') {
                    if (input.read() != '\n') throw new HttpError(400, "Linha inválida.");
                    return bytes.toString("ISO-8859-1");
                }
                if (b < 32 && b != '\t') throw new HttpError(400, "Linha inválida.");
                bytes.write(b);
            }
            throw new HttpError(400, "Linha longa.");
        }
    }
}
