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
    private static Object callback(Class<?> type, java.util.function.Consumer<Object[]> body) {
        return java.lang.reflect.Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},(proxy,method,args) -> {
            body.accept(args); return null;
        });
    }
    private static void nativeIdentityBoundary() throws Throwable {
        int start=assertions;
        try(URLClassLoader classes=loader()) {
            Engine engine=new Engine(0,null,false,false);
            check(NativeCatalogHooks.install(name -> Class.forName(name,false,classes),new ModelPolicy(true,"source-model","target-model"),engine)==4,"exact four native reads");
            java.util.Map<String,Object> response=new java.util.LinkedHashMap<>();
            response.put("paid",Boolean.TRUE);response.put("trial",Boolean.FALSE);
            response.put("did",new String("real-device"));response.put("license",new Object());response.put("sign",new Object());
            java.util.Map<String,Object> beforeResponse=new java.util.LinkedHashMap<>(response);
            Class<?> fn=Class.forName("kotlin.jvm.functions.Function1",false,classes);
            Method invoke=fn.getMethod("invoke",Object.class);
            RuntimeException failure=new IllegalStateException("original callback error");
            for(Entry entry:engine.installed) {
                List<Object> delivered=new ArrayList<>();
                Object ok=callback(fn,args -> delivered.add(args[0]));
                Object fail=callback(fn,args -> {throw failure;});
                Object[] args=values(entry.method);int slot=NativeCatalogModels.modelArgument(entry.method.getName());
                for(int i=0;i<args.length;i++) if(entry.method.getParameterTypes()[i]==String.class) args[i]=new String("source-model");
                args[slot]="source-model";args[args.length-2]=ok;args[args.length-1]=fail;
                Object[] original=args.clone();HookCall call=new HookCall(entry.method,null,args);
                entry.callback.beforeHookedMethod(call);
                check(!call.returnsEarly() && args[slot].equals("target-model"),"only read request model replaced");
                for(int i=0;i<args.length;i++) if(i!=slot) check(args[i]==original[i],"id/did/firmware/country/callback identity preserved");
                check(delivered.isEmpty(),"hook never fabricates callback success");
                invoke.invoke(args[args.length-2],response);
                check(delivered.size()==1 && delivered.get(0)==response,"original callback receives original response identity");
                call.originalCompleted(response,null);entry.callback.afterHookedMethod(call);
                check(call.getResult()==response && !call.hasThrowable(),"raw original result is retained");
                for(String field:beforeResponse.keySet()) check(response.get(field)==beforeResponse.get(field),"paid/trial/did/license/sign response field retained: "+field);
                try {invoke.invoke(args[args.length-1],failure);throw new AssertionError("expected callback failure");}
                catch(java.lang.reflect.InvocationTargetException expected) {check(expected.getCause()==failure,"original callback exception identity retained");}
                call.originalCompleted(null,failure);entry.callback.afterHookedMethod(call);
                check(call.getThrowable()==failure && call.getResult()==null,"original read exception is retained");
            }
            check(engine.installed.stream().allMatch(e -> Arrays.asList(NativeCatalogModels.METHODS).contains(e.method.getName())),"paid/trial/license/sign/install endpoints are never hooked");
        }
        record("native_request_and_original_callback_identity_boundary",assertions-start);
    }
    private static void guardCallbackBoundary() throws Throwable {
        int start=assertions;DownloadOnlyResources.reset();
        try(URLClassLoader classes=loader()) {
            Engine engine=new Engine(0,null,true,false);
            check(DownloadOnlyGuard.install(context,classes,engine),"guard behavior fixture active");
            Entry send=engine.installed.stream().filter(e->e.method.getName().equals("sendFile")).findFirst().orElseThrow();
            List<Object[]> deliveries=new ArrayList<>();
            Object finish=callback(send.method.getParameterTypes()[5],args -> deliveries.add(args));
            Object[] sendArgs={"real-did",1,0,"download.bin",0,finish,0};HookCall sendCall=new HookCall(send.method,null,sendArgs);
            send.callback.beforeHookedMethod(sendCall);
            check(Integer.valueOf(-1).equals(sendCall.getResult()) && sendCall.returnsEarly(),"watchface file rejects as failure");
            check(deliveries.size()==1 && deliveries.get(0)[0].equals("real-did") && Integer.valueOf(-1).equals(deliveries.get(0)[1]),"file callback retains real did and failure");
            Entry structured=engine.installed.stream().filter(e->e.method.getName().equals("call") && e.method.getParameterCount()==5).findFirst().orElseThrow();
            Object packet=structured.method.getParameterTypes()[1].getConstructor().newInstance();
            Object error=callback(structured.method.getParameterTypes()[3],args -> deliveries.add(args));
            Object[] packetArgs={"real-did",packet,false,error,0};HookCall packetCall=new HookCall(structured.method,null,packetArgs);
            structured.callback.beforeHookedMethod(packetCall);
            check(packetCall.returnsEarly() && Integer.valueOf(-1).equals(packetCall.getResult()),"structured prepare remains blocked");
            check(deliveries.size()==2 && deliveries.get(1)[0].equals("real-did") && Integer.valueOf(4).equals(deliveries.get(1)[1]) && Integer.valueOf(-1).equals(deliveries.get(1)[2]),"packet rejection preserves did/type/failure");
            structured.method.getParameterTypes()[1].getField("e").setInt(packet,2);
            HookCall unrelated=new HookCall(structured.method,null,packetArgs.clone());structured.callback.beforeHookedMethod(unrelated);
            check(!unrelated.returnsEarly() && deliveries.size()==2,"unrelated structured transport remains original");
            Entry raw=engine.installed.stream().filter(e->e.method.getName().equals("call") && e.method.getParameterCount()==6).findFirst().orElseThrow();
            for(byte[] data:new byte[][]{null,new byte[0],new byte[]{4,4}}) {
                HookCall call=new HookCall(raw.method,null,new Object[]{"real-did",101,data,false,error,0});raw.callback.beforeHookedMethod(call);
                check(call.returnsEarly() && Integer.valueOf(-1).equals(call.getResult()),"protected invalid/watchface raw packet blocked");
            }
            HookCall rawAllowed=new HookCall(raw.method,null,new Object[]{"real-did",101,new byte[]{2,1},false,error,0});raw.callback.beforeHookedMethod(rawAllowed);
            check(!rawAllowed.returnsEarly(),"classified unrelated raw packet remains original");
            HookCall otherChannel=new HookCall(raw.method,null,new Object[]{"real-did",100,null,false,error,0});raw.callback.beforeHookedMethod(otherChannel);
            check(!otherChannel.returnsEarly(),"unrelated raw channel remains original");
            Object throwsFinish=callback(send.method.getParameterTypes()[5],args -> {throw new IllegalStateException("callback error");});
            HookCall callbackError=new HookCall(send.method,null,new Object[]{"real-did",1,0,"download.bin",0,throwsFinish,0});send.callback.beforeHookedMethod(callbackError);
            check(callbackError.returnsEarly() && Integer.valueOf(-1).equals(callbackError.getResult()),"callback exception cannot reenable transfer");
            for(Entry entry:engine.installed) {
                String name=entry.method.getName();
                if(!name.equals("preInstall") && !name.equals("doInstall") && !name.equals("syncSkin") && !name.equals("installWatchFace"))continue;
                Object[] args=values(entry.method);for(int i=0;i<args.length;i++)if(entry.method.getParameterTypes()[i]==String.class)args[i]="real-value";
                int index=name.equals("preInstall")?8:name.equals("doInstall")?3:1;
                List<Object[]> out=new ArrayList<>();args[index]=callback(entry.method.getParameterTypes()[index],params -> out.add(params));
                HookCall call=new HookCall(entry.method,null,args);entry.callback.beforeHookedMethod(call);
                check(call.returnsEarly() && call.getResult()==null && out.size()==1,"controller/Huami rejection calls original failure callback");
                Object[] delivered=out.get(0);
                if(name.equals("preInstall") || name.equals("doInstall"))check(Boolean.FALSE.equals(delivered[0]) && Integer.valueOf(-1).equals(delivered[1]),"no fabricated controller success");
                else if(name.equals("syncSkin"))check(Integer.valueOf(-1).equals(delivered[0]),"no fabricated skin success");
                else check(Integer.valueOf(-1).equals(((Object[])delivered[0])[0]),"no fabricated RN install success");
            }
        }
        record("guard_packet_and_failure_callback_boundaries",assertions-start);
    }
    private static void contractProbes() throws Throwable {
        int start=assertions;
        Set<String> probed=new HashSet<>();
        try(URLClassLoader classes=loader()) {
            NativeGuardContract.Detection d=NativeGuardContract.detect(name -> {
                probed.add(name); return Class.forName(name,false,classes);
            });
            check(d.contract!=null && d.matches==1 && !d.error,"exactly one complete inspected contract");
            check(d.contract.wire.packetClass.equals(profile),"actual packet selected by complete shape");
            check(d.contract.parsePacket.getReturnType()==d.contract.packetType.getDeclaringClass(),"parser returns selected packet");
            check(d.contract.parsePacket.getName().equals(profile.equals("oyt")?"L":"M"),"correct parser, unrelated L is ignored");
        }
        probed.removeIf(name -> (name.equals("oyt") || name.equals("cku") || name.equals("vxu")) && !name.equals(profile));
        for(String absent:probed) {
            DownloadOnlyResources.reset();
            try(URLClassLoader classes=loader(absent)) {
                NativeGuardContract.Detection d=NativeGuardContract.detect(classes);
                check(d.contract==null && d.matches==0,"missing required class rejects complete contract (including dependent linkage failure): "+absent);
                Engine engine=new Engine(0,null,true,false);
                check(!DownloadOnlyGuard.install(context,classes,engine),"missing required class refuses install: "+absent);
                check(engine.attempts.isEmpty(),"missing contract has zero hook side effects");
                check(DownloadOnlyResources.created==0,"missing contract has zero storage side effects");
            }
        }
        for(String unavailable:probed) {
            try(URLClassLoader classes=loader()) {
                NativeGuardContract.Detection d=NativeGuardContract.detect(name -> {
                    if(name.equals(unavailable)) throw new LinkageError("injected required probe error");
                    return Class.forName(name,false,classes);
                });
                check(d.contract==null && d.error,"exceptional required probe cannot select a contract: "+unavailable);
            }
        }
        for(String alternate:new String[]{"oyt","cku","vxu"}) {
            if(alternate.equals(profile)) continue;
            try(URLClassLoader classes=loader()) {
                NativeGuardContract.Detection d=NativeGuardContract.detect(name -> {
                    if(name.equals(alternate)) throw new LinkageError("injected alternative probe error");
                    return Class.forName(name,false,classes);
                });
                check(d.contract==null && d.matches==1 && d.error,"alternate probe exception rejects otherwise unique complete shape");
            }
        }
        NativeGuardContract.Detection global=NativeGuardContract.detect(name -> {throw new SecurityException("all probes denied");});
        check(global.contract==null && global.matches==0 && global.error,"global probe exception fails closed");
        record("contract_unique_missing_exception_matrix",assertions-start);
    }
    private static void ambiguousContracts() throws Throwable {
        int start=assertions;
        try(URLClassLoader classes=loader()) {
            NativeGuardContract.Detection d=NativeGuardContract.detect(classes);
            check(d.contract==null && d.matches==3 && !d.error,"three complete contracts cannot choose newest");
            Engine engine=new Engine(0,null,true,false);DownloadOnlyResources.reset();
            check(!DownloadOnlyGuard.install(context,classes,engine),"ambiguity refuses install");
            check(engine.attempts.isEmpty() && DownloadOnlyResources.created==0,"ambiguity has no hook/storage side effects");
        }
        for(String absent:new String[]{"oyt","cku","vxu"}) {
            try(URLClassLoader classes=loader()) {
                NativeGuardContract.Detection d=NativeGuardContract.detect(name -> {
                    if(name.equals(absent)) throw new ClassNotFoundException("intentionally absent candidate "+name);
                    return Class.forName(name,false,classes);
                });
                check(d.contract==null && d.matches==2 && !d.error,"any complete pair is ambiguous");
            }
        }
        record("contract_all_ambiguous_pairs_and_triple",assertions-start);
    }
    public static void main(String[] args) throws Throwable {
        target=new File(args[0]).toURI().toURL();profile=args[1];context=new Context(new File(args[2]));
        if(profile.equals("ambiguous")) {
            ambiguousContracts();
            System.out.println("{\"profile\":\"ambiguous\",\"scenario\":\"summary\",\"passed\":true,\"assertions\":"+assertions+"}");
            return;
        }
        contractProbes();guardFailures(false);guardFailures(true);guardSuccess();missingGuardCapability();
        guardCallbackBoundary();nativeIdentityBoundary();
        optional(null,null,false);
        for(String name:new String[]{RN,YRN,ASSET,NATIVE}) optional(name,null,false);
        for(String key:expectedOptional()) optional(null,key,false);
        optional(null,null,true);
        System.out.println("{\"profile\":\""+profile+"\",\"scenario\":\"summary\",\"passed\":true,\"assertions\":"+assertions+"}");
    }
}
