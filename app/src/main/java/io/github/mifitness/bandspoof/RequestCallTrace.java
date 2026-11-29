package io.github.mifitness.bandspoof;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Exact, bounded metadata receiver. Never outputs a rejected input string. */
final class RequestCallTrace {
    static final String PREFIX = "/__mi_fitness_req74__/";
    private static final Pattern RECORD = Pattern.compile(
        "\\{\"id\":([1-9]|[12][0-9]|3[0-2]),\"stage\":\"(REQUEST|RETURN)\",\"route\":\"(MANAGER|DETAIL)\","
        + "\"model\":\"(SOURCE|TARGET|OTHER|ABSENT|OPAQUE)\",\"trial\":\"(TRUE|FALSE|OTHER|ABSENT|OPAQUE)\","
        + "\"kind\":\"(undefined|null|object|array|string|number|boolean|function|symbol|bigint)\",\"code\":(null|-?(?:0|[1-9][0-9]{0,9})),"
        + "\"hasResult\":(true|false),\"hasDownloadInfo\":(true|false),\"hasConfigFile\":(true|false),\"hasConfigFileV2\":(true|false)\\}");
    private final Consumer<String> sink;
    private int accepted;

    RequestCallTrace(Consumer<String> sink) { this.sink=sink; }

    synchronized void observe(Object value) {
        if (!(value instanceof String) || accepted >= 128) return;
        String text=(String)value;
        if (text.length()>600 || !text.startsWith(PREFIX)) return;
        Matcher m=RECORD.matcher(text.substring(PREFIX.length()));
        if (!m.matches()) return;
        if (!"null".equals(m.group(7))) {
            try { Integer.parseInt(m.group(7)); } catch (NumberFormatException invalid) { return; }
        }
        accepted++;
        try {
            sink.accept("REQTRACE74 local="+m.group(1)+" stage="+m.group(2)+" route="+m.group(3)
                +" model="+m.group(4)+" trial="+m.group(5)+" kind="+m.group(6)+" code="+m.group(7)
                +" hasResult="+m.group(8)+" hasDownloadInfo="+m.group(9)
                +" hasConfigFile="+m.group(10)+" hasConfigFileV2="+m.group(11));
        } catch (Throwable ignored) { /* A diagnostic sink cannot affect the RNFS call. */ }
    }
}
