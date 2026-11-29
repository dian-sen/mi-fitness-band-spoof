package com.facebook.yrn.cxx.bridge;
/** OFFLINE TEST STUB: records the exact loadScriptFromFile arguments; executes no RN code. */
public final class YRNCatalystInstanceImpl {
    public String file, sourceUrl;
    public boolean sync;
    public int calls;
    public void loadScriptFromFile(String file, String sourceUrl, boolean sync) {
        this.file = file; this.sourceUrl = sourceUrl; this.sync = sync; calls++;
    }
}
