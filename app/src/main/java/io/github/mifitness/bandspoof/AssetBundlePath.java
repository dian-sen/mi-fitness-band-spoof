package io.github.mifitness.bandspoof;

/** Exact asset scheme and safe relative index path; no URL decoding or guessed paths. */
final class AssetBundlePath {
    static String fromUrl(String url) {
        if (url == null || !url.startsWith("assets://")) return null;
        String path = url.substring(9);
        if (path.isEmpty() || path.length() > 1024 || !path.matches("[A-Za-z0-9._/-]+")) return null;
        String[] parts = path.split("/", -1);
        for (String part : parts) if (part.isEmpty() || part.equals(".") || part.equals("..")) return null;
        return parts[parts.length - 1].equals("index.android.bundle") ? path : null;
    }
    private AssetBundlePath() {}
}
