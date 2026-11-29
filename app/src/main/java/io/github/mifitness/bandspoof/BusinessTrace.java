package io.github.mifitness.bandspoof;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Consumer;

/** Strict metadata only; never retains or emits an original response, path or token. */
final class BusinessTrace {
    static final String PREFIX = "/__mi_fitness_biz69__/";
    static final int MAX_MARKER_CHARS = 512;
    static final int MAX_TOTAL = 128;
    static final int MAX_PER_STAGE = 8;

    enum Stage {
        SERVICE_READY, DECRYPT_BEGIN, DECRYPT_OK, PARSED, DECODE_FALLBACK, RPC_CODE,
        RESULT_SELECTED, URL_SELECTED, LICENSE_BEGIN, LICENSE_OK, RPC_EXCEPTION, FILE_START, DETAIL_ENTER, DETAIL_OFFLINE, DETAIL_RPC_RETURN, DETAIL_RESULT, DETAIL_URL, DETAIL_LICENSE_BEGIN, DETAIL_LICENSE_OK, DETAIL_RPC_EXCEPTION, DETAIL_FILE_START, DETAIL_FILE_OK, DETAIL_FILE_ERROR, COMMON_READY, DETAIL_ACTION, DETAIL_ACTION_OFFLINE
    }
    enum Kind { MISSING, NULL, NON_INTEGER, FINITE_INTEGER, STRING, OTHER }

    static final class Entry {
        final Stage stage;
        final Kind kind;
        final Integer code;
        final boolean hasResult;
        final boolean hasUrl;
        final boolean hasLicense;
        final boolean hasDownloadInfo, hasConfigFile, hasConfigFileV2;

        Entry(Stage stage, Kind kind, Integer code, boolean hasResult,
              boolean hasUrl, boolean hasLicense, boolean hasDownloadInfo, boolean hasConfigFile, boolean hasConfigFileV2) {
            this.stage = stage;
            this.kind = kind;
            this.code = code;
            this.hasResult = hasResult;
            this.hasUrl = hasUrl;
            this.hasLicense = hasLicense;
            this.hasDownloadInfo = hasDownloadInfo;
            this.hasConfigFile = hasConfigFile;
            this.hasConfigFileV2 = hasConfigFileV2;
        }

        String line(int sequence) {
            if (sequence < 1 || sequence > MAX_TOTAL)
                throw new IllegalArgumentException("Invalid metadata sequence");
            return "BIZDIAG69 seq=" + sequence + " stage=" + stage.name() + " kind=" + kind.name()
                    + " code=" + (code == null ? "null" : code.toString())
                    + " hasResult=" + hasResult + " hasUrl=" + hasUrl
                    + " hasLicense=" + hasLicense + " hasDownloadInfo=" + hasDownloadInfo
                    + " hasConfigFile=" + hasConfigFile + " hasConfigFileV2=" + hasConfigFileV2;
        }
    }

    private final Consumer<String> sink;
    private final int totalLimit;
    private final int perStageLimit;
    private final AtomicIntegerArray stageCounts = new AtomicIntegerArray(Stage.values().length);
    private final AtomicInteger total = new AtomicInteger();

    BusinessTrace(Consumer<String> sink) { this(MAX_TOTAL, MAX_PER_STAGE, sink); }

    /** A test may tighten the limits, but no caller may raise either production bound. */
    BusinessTrace(int totalLimit, int perStageLimit, Consumer<String> sink) {
        if (totalLimit < 1 || totalLimit > MAX_TOTAL
                || perStageLimit < 1 || perStageLimit > MAX_PER_STAGE)
            throw new IllegalArgumentException("Invalid metadata bounds");
        this.totalLimit = totalLimit;
        this.perStageLimit = perStageLimit;
        this.sink = Objects.requireNonNull(sink);
    }

    boolean observe(Object marker) {
        Entry entry = parseMarker(marker);
        if (entry == null) return false;
        int sequence = nextSequence(entry.stage.ordinal());
        if (sequence == 0) return false;
        try {
            sink.accept(entry.line(sequence));
        } catch (Throwable ignored) {
            // Diagnostic failure cannot alter the RNFS call or undo a bounded reservation.
        }
        return true;
    }

    /** Sequence is local output order, never an HTTP request id or a cross-thread correlation. */
    private int nextSequence(int index) {
        for (;;) {
            int seen = stageCounts.get(index);
            if (seen >= perStageLimit) return 0;
            if (stageCounts.compareAndSet(index, seen, seen + 1)) break;
        }
        for (;;) {
            int seen = total.get();
            if (seen >= totalLimit) {
                stageCounts.decrementAndGet(index);
                return 0;
            }
            if (total.compareAndSet(seen, seen + 1)) return seen + 1;
        }
    }

    static Entry parseMarker(Object marker) {
        if (!(marker instanceof String)) return null;
        String path = (String) marker;
        if (path.length() > MAX_MARKER_CHARS || !path.startsWith(PREFIX)) return null;
        try {
            return new Json(path, PREFIX.length()).object();
        } catch (RuntimeException invalid) {
            return null;
        }
    }

    /** Bounded strict JSON with standard strings/numbers; no Android/mock JSON dependency. */
    private static final class Json {
        private final String text;
        private int pos;

        Json(String text, int pos) { this.text = text; this.pos = pos; }

        Entry object() {
            take('{');
            int seen = 0;
            Stage stage = null;
            Kind kind = null;
            Integer code = null;
            boolean result = false, url = false, license = false, info = false, config = false, configV2 = false;
            for (;;) {
                String key = string();
                int index;
                switch (key) {
                    case "stage": index = 0; break;
                    case "kind": index = 1; break;
                    case "code": index = 2; break;
                    case "hasResult": index = 3; break;
                    case "hasUrl": index = 4; break;
                    case "hasLicense": index = 5; break;
                    case "hasDownloadInfo": index = 6; break;
                    case "hasConfigFile": index = 7; break;
                    case "hasConfigFileV2": index = 8; break;
                    default: throw invalid();
                }
                int bit = 1 << index;
                if ((seen & bit) != 0) throw invalid();
                seen |= bit;
                take(':');
                switch (index) {
                    case 0: stage = Stage.valueOf(string()); break;
                    case 1: kind = Kind.valueOf(string()); break;
                    case 2: code = code(); break;
                    case 3: result = bool(); break;
                    case 4: url = bool(); break;
                    case 5: license = bool(); break;
                    case 6: info = bool(); break;
                    case 7: config = bool(); break;
                    case 8: configV2 = bool(); break;
                    default: throw invalid();
                }
                whitespace();
                if (accept('}')) break;
                take(',');
            }
            whitespace();
            if (seen != 511 || pos != text.length() || stage == null || kind == null)
                throw invalid();
            if ((kind == Kind.FINITE_INTEGER) != (code != null)) throw invalid();
            return new Entry(stage, kind, code, result, url, license, info, config, configV2);
        }

        private String string() {
            whitespace();
            if (!accept('"')) throw invalid();
            StringBuilder value = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') return value.toString();
                if (c < 0x20) throw invalid();
                if (c != '\\') {
                    value.append(c);
                    continue;
                }
                if (pos == text.length()) throw invalid();
                char escape = text.charAt(pos++);
                switch (escape) {
                    case '"': case '\\': case '/': value.append(escape); break;
                    case 'b': value.append('\b'); break;
                    case 'f': value.append('\f'); break;
                    case 'n': value.append('\n'); break;
                    case 'r': value.append('\r'); break;
                    case 't': value.append('\t'); break;
                    case 'u':
                        int unicode = 0;
                        for (int i = 0; i < 4; i++) {
                            if (pos == text.length()) throw invalid();
                            char h = text.charAt(pos++);
                            int digit = h >= '0' && h <= '9' ? h - '0'
                                    : h >= 'a' && h <= 'f' ? h - 'a' + 10
                                    : h >= 'A' && h <= 'F' ? h - 'A' + 10 : -1;
                            if (digit < 0) throw invalid();
                            unicode = unicode * 16 + digit;
                        }
                        value.append((char) unicode);
                        break;
                    default: throw invalid();
                }
            }
            throw invalid();
        }

        private Integer code() {
            whitespace();
            if (word("null")) return null;
            int start = pos;
            accept('-');
            if (accept('0')) {
                // A following digit remains unconsumed and fails the JSON delimiter check.
            } else {
                if (pos == text.length() || text.charAt(pos) < '1' || text.charAt(pos) > '9')
                    throw invalid();
                digits();
            }
            if (accept('.')) requireDigits();
            if (accept('e') || accept('E')) {
                if (!accept('+')) accept('-');
                requireDigits();
            }
            // Exact conversion rejects nonfinite, fractional and out-of-int32 values.
            return new BigDecimal(text.substring(start, pos)).intValueExact();
        }

        private boolean bool() {
            whitespace();
            if (word("true")) return true;
            if (word("false")) return false;
            throw invalid();
        }
        private boolean word(String word) {
            if (!text.startsWith(word, pos)) return false;
            pos += word.length();
            return true;
        }
        private void digits() {
            while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') pos++;
        }
        private void requireDigits() {
            int start = pos;
            digits();
            if (start == pos) throw invalid();
        }
        private void whitespace() {
            while (pos < text.length()) {
                char c = text.charAt(pos);
                if (c != ' ' && c != '\t' && c != '\n' && c != '\r') return;
                pos++;
            }
        }
        private boolean accept(char c) {
            if (pos == text.length() || text.charAt(pos) != c) return false;
            pos++;
            return true;
        }
        private void take(char c) {
            whitespace();
            if (!accept(c)) throw invalid();
        }
        private static IllegalArgumentException invalid() {
            return new IllegalArgumentException("Invalid business metadata");
        }
    }
}
