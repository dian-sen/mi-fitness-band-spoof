package io.github.mifitness.bandspoof;

/** Inspected instance-method model slots, never country/firmware/id/callback slots. */
final class NativeCatalogModels {
    private NativeCatalogModels() {}

    static int modelArgument(String name) {
        if ("getFaceOperationList".equals(name)) return 3;
        if ("getFaceEntranceV4".equals(name) || "getFaceEntranceV2".equals(name)
                || "getFaceDetail".equals(name)) return 0;
        return -1;
    }

    static boolean replace(String name, Object[] args, ModelPolicy policy) {
        int slot = modelArgument(name);
        if (!policy.spoofModel || args == null || slot < 0 || slot >= args.length
                || !(args[slot] instanceof String)) return false;
        String actual = (String) args[slot];
        String replacement = policy.replacementFor(actual);
        if (actual.equals(replacement)) return false;
        args[slot] = replacement;
        return true;
    }
}
