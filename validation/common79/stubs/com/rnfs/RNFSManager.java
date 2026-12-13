package com.rnfs;
import com.facebook.react.bridge.Promise;
public final class RNFSManager { public int calls; public String seen; public Promise promise; public void exists(String path, Promise p){calls++;seen=path;promise=p;p.resolve(Boolean.FALSE);} }
