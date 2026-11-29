package io.github.dian_sen.bandspoof;

import android.content.Context;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/** Runs actual install methods with signature-exact target classes and explicit boundary fakes. */
public final class NativeAdaptiveIntegration {
    private static final String RN="com.facebook.react.bridge.CatalystInstanceImpl";
    private static final String YRN="com.facebook.yrn.cxx.bridge.YRNCatalystInstanceImpl";
    private static final String ASSET="com.facebook.react.bridge.JSBundleLoader";
    private static final String NATIVE="com.xiaomi.fitness.watch.face.request.FaceApiRequestV2";
    private static final String RNFS="com.rnfs.RNFSManager";
    private static int assertions;
    private static String profile;
    private static URL target;
    private static Context context;

    private static void check(boolean value,String detail) {
        assertions++;
        if (!value) throw new AssertionError(profile+": "+detail);
    }
    private static void record(String scenario, int checks) {
        System.out.println("{\"profile\":\""+profile+"\",\"scenario\":\""+scenario+"\",\"passed\":true,\"assertions\":"+checks+"}");
    }
    private static URLClassLoader loader(String... absent) {
        Set<String> denied=new HashSet<>(Arrays.asList(absent));
        return new URLClassLoader(new URL[]{target},NativeAdaptiveIntegration.class.getClassLoader()) {
            @Override protected Class<?> loadClass(String name,boolean resolve) throws ClassNotFoundException {
                if (denied.contains(name)) throw new ClassNotFoundException("intentionally absent "+name);
                return super.loadClass(name,resolve);
            }
        };
    }
    private static Object[] values(Method method) {
        Class<?>[] types=method.getParameterTypes(); Object[] args=new Object[types.length];
        for(int i=0;i<types.length;i++) {
            if(types[i]==int.class) args[i]=0;
            else if(types[i]==long.class) args[i]=0L;
            else if(types[i]==boolean.class) args[i]=false;
        }
        return args;
    }
    private static boolean guardActive(HookCallback callback) throws Exception {
        for (Field field:callback.getClass().getDeclaredFields()) {
            if (field.getType()!=DownloadOnlyGuard.class) continue;
            field.setAccessible(true); Object guard=field.get(callback);
            Field active=DownloadOnlyGuard.class.getDeclaredField("active"); active.setAccessible(true);
            return ((AtomicBoolean)active.get(guard)).get();
        }
        throw new AssertionError("callback lost guard owner");
    }
    private static final class Entry {
        final Method method; final HookCallback callback; final int order;
        Entry(Method method,HookCallback callback,int order){this.method=method;this.callback=callback;this.order=order;}
    }
    private static final class Engine implements HookEngine {
        final int failAt;
        final String failKey;
        final boolean guard;
        final boolean throwOnUnhook;
        final List<Entry> attempts=new ArrayList<>();
        final List<Entry> installed=new ArrayList<>();
        final List<Integer> undo=new ArrayList<>();
        Engine(int failAt,String failKey,boolean guard,boolean throwOnUnhook) {
            this.failAt=failAt;this.failKey=failKey;this.guard=guard;this.throwOnUnhook=throwOnUnhook;
        }
        public HookCallback.Unhook hook(Method method,HookCallback callback) {
            Entry e=new Entry(method,callback,attempts.size()+1); attempts.add(e);
            if(guard) {
                try {
                    check(!guardActive(callback),"all callbacks inactive before full commit, registration "+e.order);
                    HookCall call=new HookCall(method,null,values(method));
                    callback.beforeHookedMethod(call); callback.afterHookedMethod(call);
                    check(!call.returnsEarly(),"registration-time callback preserved original "+e.order);
                    check(DownloadOnlyResources.blocks==0 && DownloadOnlyResources.captures==0,"no registration-time I/O");
                } catch(Throwable failure) { throw new AssertionError(failure); }
            }
            if(e.order==failAt || key(e).equals(failKey)) throw new IllegalStateException("injected registration failure "+e.order);
            installed.add(e);
            return () -> { undo.add(e.order); if(throwOnUnhook) throw new IllegalStateException("injected undo failure"); };
        }
        Set<String> keys() {
            Set<String> keys=new HashSet<>(); for(Entry e:installed) keys.add(key(e)); return keys;
        }
        static String key(Entry e) { return e.method.getDeclaringClass().getName()+"#"+e.method.getName(); }
    }
    private static void guardFailures(boolean undoThrows) throws Throwable {
        for(int fail=1;fail<=18;fail++) {
            int start=assertions; DownloadOnlyResources.reset();
            try(URLClassLoader classes=loader()) {
                Engine engine=new Engine(fail,null,true,undoThrows);
                check(!DownloadOnlyGuard.install(context,classes,engine),"failed guard must return false at "+fail);
                check(engine.attempts.size()==fail,"must stop at failed registration");
                check(engine.installed.size()==fail-1,"exact prior installed hooks");
                check(engine.undo.size()==fail-1,"must attempt every rollback");
                for(int i=0;i<engine.undo.size();i++) check(engine.undo.get(i)==fail-1-i,"rollback in reverse order");
                check(DownloadOnlyResources.created==1 && DownloadOnlyResources.closed==1,"failed guard closes resources");
                for(Entry entry:engine.attempts) {
                    check(!guardActive(entry.callback),"retained failed callback must stay inactive");
                    HookCall call=new HookCall(entry.method,null,values(entry.method));
                    entry.callback.beforeHookedMethod(call); entry.callback.afterHookedMethod(call);
                    check(!call.returnsEarly(),"failed callback cannot alter original");
                }
                check(DownloadOnlyResources.blocks==0 && DownloadOnlyResources.captures==0,"rollback callbacks cannot touch resources");
            }
            record("guard_failure_"+fail+(undoThrows?"_undo_throws":""),assertions-start);
        }
    }
    private static void guardSuccess() throws Throwable {
        int start=assertions; DownloadOnlyResources.reset();
        try(URLClassLoader classes=loader()) {
            Engine engine=new Engine(0,null,true,false);
            check(DownloadOnlyGuard.install(context,classes,engine),"complete guard must activate");
            check(engine.attempts.size()==18 && engine.installed.size()==18,"exactly all 18 real registrations");
            check(engine.undo.isEmpty(),"committed hooks must not roll back");
            check(DownloadOnlyResources.created==1 && DownloadOnlyResources.closed==0,"active resource edge retained");
            for(Entry entry:engine.installed) check(guardActive(entry.callback),"every complete guard callback active");
            Entry send=engine.installed.stream().filter(e->e.method.getName().equals("sendFile")).findFirst().orElseThrow();
            Object[] parameters={"real-did",1,0,"cache.bin",0,null,0};
            HookCall blocked=new HookCall(send.method,null,parameters); send.callback.beforeHookedMethod(blocked);
            check(blocked.returnsEarly() && Integer.valueOf(-1).equals(blocked.getResult()),"active watchface transfer remains blocked as failure");
            check(parameters[0].equals("real-did"),"real did remains untouched");
            check(DownloadOnlyResources.blocks==1,"one rejection after active only");
            Object[] gallery={"real-did",3,0,"gallery.bin",0,null,0};
            HookCall allowed=new HookCall(send.method,null,gallery); send.callback.beforeHookedMethod(allowed);
            check(!allowed.returnsEarly(),"generic gallery is not globally suppressed");
        }
        record("guard_all_18_success",assertions-start);
    }
    private static void missingGuardCapability() throws Exception {
        int start=assertions; DownloadOnlyResources.reset();
        try(URLClassLoader classes=loader(RNFS)) {
            Engine engine=new Engine(0,null,true,false);
            check(!DownloadOnlyGuard.install(context,classes,engine),"mandatory observer missing must refuse spoof readiness");
            check(engine.attempts.isEmpty(),"missing mandatory observer rejects before first hook");
            check(DownloadOnlyResources.created==1 && DownloadOnlyResources.closed==1,"observer failure closes resources");
        }
        record("guard_missing_rnfs",assertions-start);
    }
    private static Set<String> expectedOptional() {
        Set<String> expected=new HashSet<>();
        expected.add(RN+"#loadScriptFromFile");expected.add(YRN+"#loadScriptFromFile");expected.add(ASSET+"#createAssetLoader");
        for(String method:NativeCatalogModels.METHODS) expected.add(NATIVE+"#"+method);
        return expected;
    }
    private static void optional(String absent,String failKey,boolean noStorage) throws Throwable {
        int start=assertions; BundleFilePatcher.unavailable=noStorage;
        try(URLClassLoader classes=absent==null?loader():loader(absent)) {
            Engine engine=new Engine(0,failKey,false,false);
            CatalogRequestHooks.install(context,classes,new ModelPolicy(true,"source-model","target-model"),engine,true);
            Set<String> expected=expectedOptional();
            if(absent!=null) expected.removeIf(k->k.startsWith(absent+"#"));
            if(failKey!=null) expected.remove(failKey);
            if(noStorage) expected.removeIf(k->!k.startsWith(NATIVE+"#"));
            check(expected.equals(engine.keys()),"optional failure changed unrelated registrations: expected="+expected+" actual="+engine.keys());
            check(engine.undo.isEmpty(),"optional failure must not undo independent successful capabilities");
            for(Entry e:engine.installed) {
                if(!e.method.getDeclaringClass().getName().equals(NATIVE)) continue;
                Object callbackA=new Object(), callbackB=new Object();
                Object[] args=values(e.method); int slot=NativeCatalogModels.modelArgument(e.method.getName());
                args[slot]="source-model";args[args.length-2]=callbackA;args[args.length-1]=callbackB;
                Object[] original=args.clone(); HookCall call=new HookCall(e.method,null,args);
                e.callback.beforeHookedMethod(call);
                check(args[slot].equals("target-model") && !call.returnsEarly(),"independent native read active");
                for(int i=0;i<args.length;i++) if(i!=slot) check(args[i]==original[i],"native callback/region/id/firmware argument preserved");
            }
        } finally { BundleFilePatcher.unavailable=false; }
        record("optional_"+(noStorage?"storage_missing":absent!=null?"class_missing_"+absent:failKey!=null?"hook_failure_"+failKey:"complete"),assertions-start);
    }
    public static void main(String[] args) throws Throwable {
        target=new File(args[0]).toURI().toURL();profile=args[1];context=new Context(new File(args[2]));
        guardFailures(false);guardFailures(true);guardSuccess();missingGuardCapability();
        optional(null,null,false);
        for(String name:new String[]{RN,YRN,ASSET,NATIVE}) optional(name,null,false);
        for(String key:expectedOptional()) optional(null,key,false);
        optional(null,null,true);
        System.out.println("{\"profile\":\""+profile+"\",\"scenario\":\"summary\",\"passed\":true,\"assertions\":"+assertions+"}");
    }
}
