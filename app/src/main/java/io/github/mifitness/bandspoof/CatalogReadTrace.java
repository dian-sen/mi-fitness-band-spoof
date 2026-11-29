package io.github.mifitness.bandspoof;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strict, bounded, metadata-only receiver; never changes an RNFS call or RPC outcome. */
final class CatalogReadTrace {
    static final String PREFIX="/__mi_fitness_catalog75__/";
    private static final String CLASS="(SOURCE|TARGET|OTHER|ABSENT|OPAQUE)";
    private static final Pattern RECORD=Pattern.compile(Pattern.quote(PREFIX)+"\\{\"route\":(0|[1-9][0-9]?),\"before\":\""+CLASS+"\",\"after\":\""+CLASS+"\",\"changed\":(true|false)\\}");
    private final Consumer<String> sink;
    private int accepted;
    CatalogReadTrace(Consumer<String> sink) { this.sink=sink; }
    synchronized void observe(Object value) {
        if (!(value instanceof String) || accepted>=128) return;
        String text=(String)value;
        if (text.length()>256) return;
        Matcher m=RECORD.matcher(text);
        if (!m.matches()) return;
        int index=Integer.parseInt(m.group(1));
        String route=DialCatalogPatcher.route(index),before=m.group(2),after=m.group(3);
        if (route==null) return;
        boolean changed=Boolean.parseBoolean(m.group(4));
        if (changed ? !(before.equals("SOURCE")&&after.equals("TARGET")) : !before.equals(after)) return;
        accepted++;
        try { sink.accept("CATTRACE75 #"+accepted+" route="+route+" before="+before+" after="+after+" changed="+changed); }
        catch (Throwable ignored) { /* Diagnostic sink cannot alter normal business behavior. */ }
    }
}
