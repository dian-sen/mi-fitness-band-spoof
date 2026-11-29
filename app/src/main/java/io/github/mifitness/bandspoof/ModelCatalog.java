package io.github.mifitness.bandspoof;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Offline presets with per-row provenance; firmware aliases do not assert watchface support. */
final class ModelCatalog {
    static final class Entry {
        final String model;
        final String label;
        final String family;
        final boolean watchfaceConfirmed;

        Entry(String model, String label, String family) {
            this(model, label, family, true);
        }

        Entry(String model, String label, String family, boolean watchfaceConfirmed) {
            this.model = model;
            this.label = label;
            this.family = family;
            this.watchfaceConfirmed = watchfaceConfirmed;
        }
    }

    static List<Entry> load(Context context) throws Exception {
        byte[] bytes;
        try (InputStream in = context.getAssets().open("model_catalog.json");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[4096];
            int size;
            while ((size = in.read(chunk)) != -1) {
                if (out.size() + size > 128 * 1024) throw new IllegalStateException("Catalog too large");
                out.write(chunk, 0, size);
            }
            bytes = out.toByteArray();
        }
        JSONObject root = new JSONObject(new String(bytes, StandardCharsets.UTF_8));
        if (root.getInt("schema") != 1) throw new IllegalStateException("Catalog schema");
        JSONArray rows = root.getJSONArray("models");
        if (rows.length() == 0 || rows.length() > 128) throw new IllegalStateException("Catalog count");
        List<Entry> result = new ArrayList<>();
        Set<String> models = new HashSet<>();
        for (int i = 0; i < rows.length(); i++) {
            JSONObject row = rows.getJSONObject(i);
            String model = row.getString("model");
            String label = row.getString("label");
            String family = row.getString("family");
            Object watchface = row.opt("watchface");
            Object catalogOnly = row.opt("catalog_only");
            if (watchface == JSONObject.NULL) watchface = null;
            if (catalogOnly == JSONObject.NULL) catalogOnly = null;
            if (!ModelPolicy.isValidToken(model) || !validCapability(watchface, catalogOnly)
                    || !models.add(model) || label.isEmpty() || label.length() > 160
                    || family.isEmpty() || family.length() > 40) {
                throw new IllegalStateException("Invalid catalog row");
            }
            result.add(new Entry(model, label, family, Boolean.TRUE.equals(watchface)));
        }
        return result;
    }

    static boolean validCapability(Object watchface, Object catalogOnly) {
        return (watchface == null || watchface instanceof Boolean)
                && (catalogOnly == null || catalogOnly instanceof Boolean)
                && (Boolean.TRUE.equals(watchface) || Boolean.TRUE.equals(catalogOnly));
    }

    static String[] families(List<Entry> entries) {
        Set<String> result = new LinkedHashSet<>();
        for (Entry entry : entries) result.add(entry.family);
        return result.toArray(new String[0]);
    }

    private ModelCatalog() {}
}
