// Yandex's video translation service (api.browser.yandex.ru), as Yandex Browser asks it: the requests are protobuf
// messages, each signed (HMAC-SHA256 of its body with the browser's key) and named by a session the service hands out
// for an hour. What is asked and how is taken from the voice-over-translation project's library (@vot.js 3.3.0,
// github.com/FOSWLY/vot.js): the constants below are its, and change with Yandex Browser's versions.
//
// A video the service has not translated before is answered with AUDIO_REQUESTED: its sound is to be sent first, in
// pieces of MIN_PIECE bytes (upload), after which it is translated in about the video's length. The requests go from
// OkHttp, never from the web view: the service refuses (402) a request named Sec-Fetch-Mode: cors, which a browser's
// fetch always sends.
package io.yash.meetube.tv;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

final class Vot {
    static final String HOST = "https://api.browser.yandex.ru";
    /** Yandex Browser's key for the requests' signatures, and the version and names it gives (@vot.js config) */
    private static final String HMAC = "bt8xH3VOlb4mqf0nqAibnDOoiPlXsisf";
    private static final String COMPONENT = "26.11.3.960";
    private static final String AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) "
            + "Chrome/154.0.0.0 YaBrowser/26.11.0.0 Safari/537.36";
    private static final String CH_UA = "\"Chromium\";v=\"154\", \"YaBrowser\";v=\"26.11\", \"Not A(Brand\";v=\"99\", \"Yowser\";v=\"2.5\"";
    private static final String CH_UA_FULL = "\"Chromium\";v=\"154.0.8037.960\", \"YaBrowser\";v=\"26.11.3.960\", "
            + "\"Not A(Brand\";v=\"99.0.0.0\", \"Yowser\";v=\"2.5\"";
    /** The size of each piece of a video's sound sent (the last one smaller) */
    static final int MIN_PIECE = 5295308;
    private static final MediaType PROTOBUF = MediaType.get("application/x-protobuf");
    private static final SecureRandom RANDOM = new SecureRandom();

    /** What a translation request is answered with */
    static final int FAILED = 0, FINISHED = 1, WAITING = 2, LONG_WAITING = 3, PART_CONTENT = 5, AUDIO_REQUESTED = 6,
            SESSION_REQUIRED = 7;

    /** The service's answer to a translation request */
    static final class Answer {
        int status;
        String url = "";
        int remaining = -1;
        String id = "";
        /** The video's language as the service heard it ('' not told) */
        String language = "";
        String message = "";
        boolean lively;
    }

    /** One of a video's subtitles the service has: in its language, and translated */
    static final class Subtitles {
        String language = "";
        String url = "";
        String translatedLanguage = "";
        String translatedUrl = "";
    }

    /** A refusal of the service's: its HTTP status (0: no answer) */
    static final class Refused extends IOException {
        final int status;

        Refused(int status, String what) {
            super(what + ": HTTP " + status);
            this.status = status;
        }
    }

    /** Made at the first request, off the app's thread (a start of the app loads nothing of it) */
    private OkHttpClient client;
    private String uuid;
    private String secret;
    /** When the session ends (ms, the device's clock) */
    private long sessionEnds;

    private synchronized OkHttpClient client() {
        if (client == null) {
            client = Net.client().newBuilder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS).build();
        }
        return client;
    }

    /** Asks for the translation of a YouTube video (id) from one language (from: 'auto' or a code) into another */
    Answer translate(String id, double duration, String from, String to, String title, String token) throws IOException {
        Proto p = new Proto();
        p.string(3, "https://youtu.be/" + id);
        p.bool(5, true);
        p.fixed64(6, Double.doubleToLongBits(duration > 0 ? duration : 310));
        p.bool(7, true);
        p.string(8, from);
        p.bool(9, false);
        p.bool(10, false);
        p.bool(13, false);
        p.string(14, to);
        p.bool(15, true);
        p.varint(16, 2);
        p.bool(17, false);
        p.bool(18, token != null);
        p.string(19, title == null ? "" : title);
        byte[] body = p.bytes();
        Request.Builder r = signed("/video-translation/translate", "Vtrans", body);
        if (token != null) {
            r.header("Authorization", "OAuth " + token);
        }
        byte[] got = send(r.post(RequestBody.create(body, PROTOBUF)), "translate");
        Answer a = new Answer();
        Proto.Reader in = new Proto.Reader(got);
        while (in.next()) {
            switch (in.field) {
                case 1: a.url = in.string(); break;
                case 4: a.status = (int) in.varint(); break;
                case 5: a.remaining = (int) in.varint(); break;
                case 7: a.id = in.string(); break;
                case 8: a.language = in.string(); break;
                case 9: a.message = in.string(); break;
                case 10: a.lively = in.varint() != 0; break;
                default: in.skip();
            }
        }
        return a;
    }

    /** Sends piece i (of all) of a video's sound, file: the name its pieces share */
    void upload(String id, String translation, String file, int i, int all, byte[] piece) throws IOException {
        Proto audio = new Proto();
        audio.varint(1, i);
        audio.bytes(2, piece);
        Proto chunk = new Proto();
        chunk.message(1, audio);
        chunk.varint(2, all);
        chunk.string(3, file);
        chunk.varint(4, 1);
        Proto p = new Proto();
        p.string(1, translation);
        p.string(2, "https://youtu.be/" + id);
        p.message(4, chunk);
        byte[] body = p.bytes();
        send(signed("/video-translation/audio", "Vtrans", body).put(RequestBody.create(body, PROTOBUF)), "audio");
    }

    /** The video's subtitles the service has, as it heard it in language from ('' none yet) */
    List<Subtitles> subtitles(String id, String from) throws IOException {
        Proto p = new Proto();
        p.string(1, "https://youtu.be/" + id);
        p.string(2, from);
        byte[] body = p.bytes();
        byte[] got = send(signed("/video-subtitles/get-subtitles", "Vsubs", body).post(RequestBody.create(body, PROTOBUF)), "subtitles");
        List<Subtitles> all = new ArrayList<>();
        Proto.Reader in = new Proto.Reader(got);
        while (in.next()) {
            if (in.field != 2) {
                in.skip();
                continue;
            }
            Subtitles s = new Subtitles();
            Proto.Reader one = new Proto.Reader(in.chunk());
            while (one.next()) {
                switch (one.field) {
                    case 1: s.language = one.string(); break;
                    case 2: s.url = one.string(); break;
                    case 4: s.translatedLanguage = one.string(); break;
                    case 5: s.translatedUrl = one.string(); break;
                    default: one.skip();
                }
            }
            all.add(s);
        }
        return all;
    }

    /** A subtitles file of the service's (its JSON: {subtitles: [{text, startMs, durationMs}]}) as the page takes it:
     * [[start ms, end ms, text], ...] */
    JSONArray cues(String url) throws IOException {
        try (Response r = client().newCall(new Request.Builder().url(url).header("User-Agent", AGENT).build()).execute()) {
            if (r.code() != 200) {
                throw new Refused(r.code(), "subtitles file");
            }
            JSONArray list = new JSONObject(r.body().string()).getJSONArray("subtitles");
            JSONArray cues = new JSONArray();
            for (int i = 0; i < list.length(); i++) {
                JSONObject c = list.getJSONObject(i);
                long start = Math.round(c.optDouble("startMs", 0));
                cues.put(new JSONArray().put(start).put(start + Math.round(c.optDouble("durationMs", 0))).put(c.optString("text")));
            }
            return cues;
        } catch (JSONException e) {
            throw new IOException("subtitles file", e);
        }
    }

    /** A request of the service's with the browser's headers and the session's signature (kind: Vtrans, Vsubs) */
    private Request.Builder signed(String path, String kind, byte[] body) throws IOException {
        session();
        String token = uuid + ":" + path + ":" + COMPONENT;
        return browser(new Request.Builder().url(HOST + path))
                .header(kind + "-Signature", sign(body))
                .header("Sec-" + kind + "-Sk", secret)
                .header("Sec-" + kind + "-Token", sign(token.getBytes(StandardCharsets.UTF_8)) + ":" + token);
    }

    private static Request.Builder browser(Request.Builder r) {
        return r.header("User-Agent", AGENT)
                .header("Accept", "application/x-protobuf")
                .header("Accept-Language", "en")
                .header("Pragma", "no-cache")
                .header("Cache-Control", "no-cache")
                .header("sec-ch-ua", CH_UA)
                .header("sec-ch-ua-full-version-list", CH_UA_FULL)
                .header("Sec-Fetch-Mode", "no-cors");
    }

    /** The session the requests are signed by: a new one where it has ended (or a minute before) */
    private synchronized void session() throws IOException {
        if (secret != null && System.currentTimeMillis() < sessionEnds - 60000) {
            return;
        }
        StringBuilder id = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            id.append("0123456789ABCDEF".charAt(RANDOM.nextInt(16)));
        }
        Proto p = new Proto();
        p.string(1, id.toString());
        p.string(2, "video-translation");
        byte[] body = p.bytes();
        Request.Builder r = browser(new Request.Builder().url(HOST + "/session/create")).header("Vtrans-Signature", sign(body));
        byte[] got = send(r.post(RequestBody.create(body, PROTOBUF)), "session");
        String key = null;
        long expires = 0;
        Proto.Reader in = new Proto.Reader(got);
        while (in.next()) {
            if (in.field == 1) {
                key = in.string();
            } else if (in.field == 2) {
                expires = in.varint();
            } else {
                in.skip();
            }
        }
        if (key == null || key.isEmpty() || expires <= 0) {
            throw new IOException("session: no key");
        }
        uuid = id.toString();
        secret = key;
        sessionEnds = System.currentTimeMillis() + expires * 1000;
    }

    /** The session forgotten: the next request asks for another (the service refused this one) */
    synchronized void forget() {
        secret = null;
    }

    private byte[] send(Request.Builder r, String what) throws IOException {
        try (Response answer = client().newCall(r.build()).execute()) {
            if (answer.code() != 200) {
                throw new Refused(answer.code(), what);
            }
            return answer.body().bytes();
        }
    }

    private static String sign(byte[] data) throws IOException {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(HMAC.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] sum = mac.doFinal(data);
            StringBuilder hex = new StringBuilder(sum.length * 2);
            for (byte b : sum) {
                hex.append(Character.forDigit((b >> 4) & 15, 16)).append(Character.forDigit(b & 15, 16));
            }
            return hex.toString();
        } catch (GeneralSecurityException e) {
            throw new IOException("signature", e);
        }
    }

    /** A video's sound by its address (a guest's googlevideo one), from at to end (bytes), asked as the app's player
     * asks: by &range= */
    static byte[] sound(String url, long at, long end) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream((int) (end - at));
        int moves = 0;
        while (at < end) {
            long to = Math.min(end, at + 1024 * 1024);
            String on = Net.on(url);
            Net.Http http = Net.to(on + "&range=" + at + '-' + (to - 1), BuildConfig.USER_AGENT, false);
            try {
                int status = http.status();
                if (status != 200 && status != 206) {
                    throw new Refused(status, "sound");
                }
                InputStream in = http.body();
                byte[] piece = new byte[(int) (to - at)];
                int got = 0;
                int n;
                while (got < piece.length && (n = in.read(piece, got, piece.length - got)) > 0) {
                    got += n;
                }
                if (got != piece.length) {
                    throw new IOException("sound: cut short");
                }
                out.write(piece, 0, got);
                at = to;
            } catch (Refused e) {
                throw e;
            } catch (IOException e) {
                IOException failed = Net.failed(on, e, true);
                // (the line moved to another of YouTube's networks: asked there at once)
                if (!(failed instanceof Net.Moved)) {
                    throw failed;
                }
                if (++moves > 3) {
                    throw e;
                }
            } finally {
                Net.end(http);
            }
        }
        return out.toByteArray();
    }

    /** Protobuf, as far as the service's messages take it: written field by field, read the same way */
    static final class Proto {
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();

        private void raw(long v) {
            while ((v & ~0x7FL) != 0) {
                out.write((int) ((v & 0x7F) | 0x80));
                v >>>= 7;
            }
            out.write((int) v);
        }

        private void tag(int field, int type) {
            raw(((long) field << 3) | type);
        }

        void varint(int field, long v) {
            tag(field, 0);
            raw(v);
        }

        void bool(int field, boolean v) {
            if (v) {
                varint(field, 1);
            }
        }

        void fixed64(int field, long v) {
            tag(field, 1);
            for (int i = 0; i < 8; i++) {
                out.write((int) (v >>> (8 * i)) & 0xFF);
            }
        }

        void bytes(int field, byte[] v) {
            tag(field, 2);
            raw(v.length);
            out.write(v, 0, v.length);
        }

        void string(int field, String v) {
            if (!v.isEmpty()) {
                bytes(field, v.getBytes(StandardCharsets.UTF_8));
            }
        }

        void message(int field, Proto v) {
            bytes(field, v.bytes());
        }

        byte[] bytes() {
            return out.toByteArray();
        }

        static final class Reader {
            private final byte[] data;
            private int at;
            int field;
            private int type;

            Reader(byte[] data) {
                this.data = data;
            }

            boolean next() throws IOException {
                if (at >= data.length) {
                    return false;
                }
                long tag = raw();
                field = (int) (tag >>> 3);
                type = (int) (tag & 7);
                return true;
            }

            private long raw() throws IOException {
                long v = 0;
                for (int shift = 0; shift < 64; shift += 7) {
                    if (at >= data.length) {
                        throw new IOException("protobuf: cut short");
                    }
                    int b = data[at++] & 0xFF;
                    v |= (long) (b & 0x7F) << shift;
                    if ((b & 0x80) == 0) {
                        return v;
                    }
                }
                throw new IOException("protobuf: bad number");
            }

            long varint() throws IOException {
                return raw();
            }

            /** A length-delimited field's bytes (a string's, a message's) */
            byte[] chunk() throws IOException {
                long n = raw();
                if (n < 0 || at + n > data.length) {
                    throw new IOException("protobuf: bad length");
                }
                byte[] v = new byte[(int) n];
                System.arraycopy(data, at, v, 0, (int) n);
                at += (int) n;
                return v;
            }

            String string() throws IOException {
                return new String(chunk(), StandardCharsets.UTF_8);
            }

            void skip() throws IOException {
                switch (type) {
                    case 0: raw(); break;
                    case 1: at += 8; break;
                    case 2: chunk(); break;
                    case 5: at += 4; break;
                    default: throw new IOException("protobuf: wire type " + type);
                }
            }
        }
    }
}
