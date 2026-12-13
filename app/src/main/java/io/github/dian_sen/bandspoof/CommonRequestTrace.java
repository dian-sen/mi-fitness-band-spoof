package io.github.dian_sen.bandspoof;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strict, bounded metadata whitelist. No input body, path or rejected value is ever emitted. */
final class CommonRequestTrace {
    static final String PREFIX = "/__mi_fitness_common79__/";
    static final int MAX_MARKER_CHARACTERS = 512;
    static final int MAX_TOTAL = 64;
    private static final Pattern RECORD = Pattern.compile(
            "\\{\"route\":\"(PAID_DOWNLOAD|DETAIL|DETAIL_V4|EXTEND_INFO|CATALOG)\","
            + "\"method\":\"(GET|POST|OTHER|ABSENT|OPAQUE)\","
            + "\"slot\":\"(DATA|PARAMS|ABSENT|OPAQUE)\",\"localId\":([1-9]|[12][0-9]|3[0-2]),"
            + "\"modelClass\":\"(SOURCE|TARGET|OTHER|ABSENT|OPAQUE)\","
            + "\"trial\":\"(TRUE|FALSE|OTHER|ABSENT|OPAQUE)\","
            + "\"stage\":\"(REQUEST|RETURN|ERROR)\",\"code\":(null|0|-?[1-9][0-9]{0,9}),"
            + "\"hasResult\":(true|false),\"hasDownloadInfo\":(true|false)\\}");
    private final Consumer<String> sink;
    private int accepted;

    CommonRequestTrace(Consumer<String> sink) { this.sink = sink; }

    synchronized void observe(Object value) {
        try {
            if (!(value instanceof String) || accepted >= MAX_TOTAL) return;
            String text = (String) value;
            if (text.length() > MAX_MARKER_CHARACTERS || !text.startsWith(PREFIX)) return;
            Matcher record = RECORD.matcher(text.substring(PREFIX.length()));
            if (!record.matches()) return;
            String code = record.group(8);
            if (!"null".equals(code)) {
                try { code = Integer.toString(Integer.parseInt(code)); }
                catch (NumberFormatException invalid) { return; }
            }
            ++accepted; // A failing sink still consumes this bounded reservation.
            sink.accept("COMMONREQ79 route=" + record.group(1) + " method=" + record.group(2)
                    + " slot=" + record.group(3) + " localId=" + record.group(4)
                    + " modelClass=" + record.group(5) + " trial=" + record.group(6)
                    + " stage=" + record.group(7) + " code=" + code
                    + " hasResult=" + record.group(9) + " hasDownloadInfo=" + record.group(10));
        } catch (Throwable ignored) {
            // Never propagate a diagnostic failure, or echo any exception message or original value.
        }
    }
}
