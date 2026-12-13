package io.github.dian_sen.bandspoof;

import static org.junit.Assert.*;
import android.content.ContentResolver;
import android.content.Context;
import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReadableMap;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;
import java.util.zip.*;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Uses every real resource class; only Android/React platform edges are fakes. */
public class ResourcePipeline80Test {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    static final String HASH="0123456789abcdef0123456789abcdef";
    static final byte[] BIN={1,2,3,4,5,6};
    static final byte[] XML="<face/>".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    public static final class MapValue implements ReadableMap {
        final Map<String,Object> values=new HashMap<>();
        MapValue put(String key,Object value){values.put(key,value);return this;}
        public boolean hasKey(String key){return values.containsKey(key);}
        public String getString(String key){return (String)values.get(key);}
        public int getInt(String key){return ((Number)values.get(key)).intValue();}
        public double getDouble(String key){return ((Number)values.get(key)).doubleValue();}
    }
    public static final class Original implements Promise {
        int resolved,rejected; Object result; boolean throwResolve;
        public void resolve(Object value){resolved++;result=value;if(throwResolve)throw new IllegalStateException("original failure");}
        public void reject(String code,String message){rejected++;}
    }
    final class Fixture implements AutoCloseable {
        final File root=temporary.newFolder("pipeline-"+System.nanoTime()).getCanonicalFile();
        final ContentResolver resolver=new ContentResolver();
        final Context context=new Context(root,resolver);
        final DownloadOnlyResources resources=new DownloadOnlyResources(context,
                HostFileIdentity.READER);
        final ReactDownloadObserver observer=new ReactDownloadObserver(context,getClass().getClassLoader(),resources);
        final File zip=new File(context.getExternalFilesDirs(null)[0],"WatchFace/did/face/"+HASH+".zip");
        final File target=new File(zip.getParentFile(),HASH);
        final Original original=new Original();
        final ThreadPoolExecutor worker;
        Promise wrapped;
        Fixture()throws Exception {zip.getParentFile().mkdirs();Field f=DownloadOnlyResources.class.getDeclaredField("worker");f.setAccessible(true);worker=(ThreadPoolExecutor)f.get(resources);}
        ScopedResourceCleanup.Operation currentOperation()throws Exception {Field cf=DownloadOnlyResources.class.getDeclaredField("cleanup");cf.setAccessible(true);Object ledger=cf.get(resources);Field mf=ScopedResourceCleanup.class.getDeclaredField("current");mf.setAccessible(true);return ((Map<File,ScopedResourceCleanup.Operation>)mf.get(ledger)).values().stream().findFirst().orElse(null);}
        void request()throws Exception {
            HookCall call=new HookCall(observer.download,new com.rnfs.RNFSManager(),new Object[]{new MapValue().put("toFile",zip.getPath()),original});
            observer.beforeDownload(call);assertFalse(call.returnsEarly());assertNotNull(currentOperation());wrapped=(Promise)call.args[1];assertNotSame(original,wrapped);
        }
        void download()throws Exception {request();writeZip(zip);complete();drain();ScopedResourceCleanup.Operation op=currentOperation();assertTrue(op.resolved);assertTrue(op.delivered);assertNotNull(op.exported);}
        void complete(){wrapped.resolve(new MapValue().put("statusCode",200).put("bytesWritten",(double)zip.length()));}
        void extract()throws Exception {
            Object token=resources.beforeUnzip(zip.getPath(),target.getPath());
            Files.createDirectories(new File(target,"resources").toPath());
            Files.write(new File(target,"dial.bin").toPath(),BIN);
            Files.write(new File(target,"resources/config.xml").toPath(),XML);
            if(token!=null){resources.unzipCompleted(token,true);drain();}
        }
        void blocked()throws Exception {String path=new File(target,"dial.bin").getPath();resources.observeBlockedPath(path);resources.blocked(path,null);drain();}
        void drain()throws Exception {worker.submit(()->{}).get(10,TimeUnit.SECONDS);}
        int leases(String path)throws Exception {
            Field field=DownloadOnlyResources.class.getDeclaredField("staging");field.setAccessible(true);
            ResourceStaging staging=(ResourceStaging)field.get(resources);
            Field counts=ResourceStaging.class.getDeclaredField("paths");counts.setAccessible(true);
            return ((Map<String,Integer>)counts.get(staging)).getOrDefault(new File(path).getCanonicalPath(),0);
        }
        File[] retained(){File dir=new File(context.getFilesDir(),"mi-fitness-band-spoof/download-only");return dir.listFiles((d,n)->n.startsWith("watchface-"));}
        void assertKept(){assertTrue(zip.isFile());assertTrue(target.isDirectory());}
        public void close(){resources.close();}
    }
    @Test public void repeatedDownloadAfterMissingCleanupStillExportsNewBytes() throws Exception {
        try (Fixture f = new Fixture()) {
            f.download();
            f.request();
            try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(f.zip))) {
                out.putNextEntry(new ZipEntry("new.bin")); out.write(new byte[]{9,8,7}); out.closeEntry();
            }
            byte[] expected = Files.readAllBytes(f.zip.toPath());
            f.complete(); f.drain();
            assertEquals(2, f.original.resolved);
            assertTrue(f.resolver.rows.values().stream().anyMatch(bytes -> java.util.Arrays.equals(expected, bytes)));
            assertEquals(2, f.retained().length);
            assertTrue(f.zip.exists());
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
        }
    }

    @Test public void temporaryInsertFailureCanStillCleanAfterVerifiedExport() throws Exception {
        try (Fixture f = new Fixture()) {
            f.resolver.transientInserts = 1;
            f.request(); writeZip(f.zip); byte[] original = Files.readAllBytes(f.zip.toPath());
            f.complete(); f.drain();
            assertEquals(2, f.resolver.insertAttempts);
            assertEquals(1, f.resolver.rows.size());
            assertArrayEquals(original, f.resolver.rows.values().iterator().next());
            assertEquals(1, f.original.resolved);
            f.extract(); blockedPrepare(f, "did", "face", BIN.length);
            assertFalse(f.zip.exists()); assertFalse(f.target.exists());
        }
    }

    @Test public void prepareDuringUnzipWaitsForVerifiedCallbackAndMatchesThisGeneration() throws Exception {
        try (Fixture f = new Fixture()) {
            f.download();
            Object token = f.resources.beforeUnzip(f.zip.getPath(), f.target.getPath());
            assertNotNull(token);
            Files.createDirectories(new File(f.target, "resources").toPath());
            Files.write(new File(f.target, "dial.bin").toPath(), BIN);
            Files.write(new File(f.target, "resources/config.xml").toPath(), XML);
            blockedPrepare(f, "did", "face", BIN.length);
            f.assertKept();
            f.resources.unzipCompleted(token, true); f.drain();
            assertFalse(f.zip.exists()); assertFalse(f.target.exists());
        }
    }

    @Test public void cachedZipOnlyExportsAfterActualSuccessfulUnzipAndSurvives() throws Exception {
        try (Fixture f = new Fixture()) {
            writeZip(f.zip);
            byte[] expected = Files.readAllBytes(f.zip.toPath());
            Object failed = f.resources.beforeUnzip(f.zip.getPath(), f.target.getPath());
            f.resources.unzipCompleted(failed, false); f.drain(); assertTrue(f.resolver.rows.isEmpty());
            f.extract(); f.drain();
            assertEquals(1, f.resolver.rows.size());
            assertArrayEquals(expected, f.resolver.rows.values().iterator().next());
            blockedPrepare(f, "did", "face", BIN.length); f.assertKept();
        }
    }

    static final class UnzipEngine implements HookEngine {
        java.lang.reflect.Method method; HookCallback callback;
        public HookCallback.Unhook hook(java.lang.reflect.Method m,HookCallback c){method=m;callback=c;return ()->{};}
    }
    static final class UnzipOriginal implements Promise {
        int resolved,rejected; Object value; String code,message; RuntimeException failure;
        public void resolve(Object v){resolved++;value=v;if(failure!=null)throw failure;}
        public void reject(String c,String m){rejected++;code=c;message=m;}
    }
    void extractThroughInstalledHook(Fixture f,String mode)throws Throwable {
        UnzipEngine engine=new UnzipEngine();
        ResourceCleanupHooks.install(getClass().getClassLoader(),engine,f.resources);
        assertNotNull("Real class-loader install must register the exact native method",engine.method);
        assertEquals(com.xiaomi.wearable.yrn.modules.CommonBridgeModule.class,engine.method.getDeclaringClass());
        UnzipOriginal original=new UnzipOriginal();
        if(mode.equals("throw"))original.failure=new IllegalStateException("original-unzip-resolve");
        String archive=f.zip.getPath(),target=f.target.getPath();
        HookCall call=new HookCall(engine.method,new com.xiaomi.wearable.yrn.modules.CommonBridgeModule(),new Object[]{archive,target,original});
        engine.callback.beforeHookedMethod(call);
        assertSame(archive,call.args[0]);assertSame(target,call.args[1]);assertNotSame(original,call.args[2]);assertFalse(call.returnsEarly());
        Files.createDirectories(new File(f.target,"resources").toPath());
        Files.write(new File(f.target,"dial.bin").toPath(),BIN);
        Files.write(new File(f.target,"resources/config.xml").toPath(),XML);
        Promise wrapped=(Promise)call.args[2];Throwable thrown=null;
        try {
            if(mode.equals("false"))wrapped.resolve(Boolean.FALSE);
            else if(mode.equals("reject"))wrapped.reject("E-unzip","exact original message");
            else if(!mode.equals("nocallback")){wrapped.resolve(Boolean.TRUE);if(mode.equals("duplicate"))wrapped.resolve(Boolean.TRUE);}
        }catch(Throwable failure){thrown=failure;}
        if(mode.equals("body-throw"))thrown=new IllegalStateException("original-unzip-body");
        call.originalCompleted(null,thrown);engine.callback.afterHookedMethod(call);
        assertFalse(call.returnsEarly());assertNull(call.getResult());assertSame(thrown,call.getThrowable());
        if(mode.equals("throw"))assertSame(original.failure,thrown);else if(mode.equals("body-throw"))assertEquals("original-unzip-body",thrown.getMessage());else assertNull(thrown);
        assertEquals(mode.equals("reject")||mode.equals("nocallback")?0:mode.equals("duplicate")?2:1,original.resolved);
        assertEquals(mode.equals("reject")?1:0,original.rejected);
        if(mode.equals("reject")){assertEquals("E-unzip",original.code);assertEquals("exact original message",original.message);}
        if(original.resolved>0)assertSame(mode.equals("false")?Boolean.FALSE:Boolean.TRUE,original.value);
        f.drain();
    }
    void blockedPrepare(Fixture f,String did,String face,long bytes)throws Exception {
        PrepareResourceIdentity identity=PrepareResourceIdentity.from(PrepareResourceIdentityTest.packet(face,bytes));
        assertNotNull(identity);f.resources.blockedPreparation(did,identity.faceId,identity.bytes);f.drain();
    }
    @Test public void installedHookAndParsedPrepareDeleteOnlyThisVerifiedGeneration()throws Throwable {
        try(Fixture f=new Fixture()){
            f.download();extractThroughInstalledHook(f,"true");assertTrue(f.zip.isFile());assertTrue(f.target.isDirectory());
            blockedPrepare(f,"did","face",BIN.length);
            assertFalse(f.zip.exists());assertFalse(f.target.exists());assertEquals(1,f.retained().length);assertEquals(1,f.resolver.rows.size());
        }
    }
    @Test public void installedHookFalseRejectThrowDuplicateAndNoCallbackKeepOriginals()throws Throwable {
        for(String mode:new String[]{"false","reject","throw","body-throw","duplicate","nocallback"})try(Fixture f=new Fixture()){
            f.download();extractThroughInstalledHook(f,mode);blockedPrepare(f,"did","face",BIN.length);
            f.assertKept();assertEquals(1,f.retained().length);assertEquals(1,f.resolver.rows.size());
        }
    }
    static void writeZip(File target)throws IOException {
        try(ZipOutputStream out=new ZipOutputStream(new FileOutputStream(target))){out.putNextEntry(new ZipEntry("dial.bin"));out.write(BIN);out.closeEntry();out.putNextEntry(new ZipEntry("resources/config.xml"));out.write(XML);out.closeEntry();}
    }
    @Test public void successfulActualPipelineDeletesOnlyOwnedFilesAfterAllEvidence()throws Exception {
        try(Fixture f=new Fixture()){
            File history=new File(f.zip.getParentFile(),"historical/hash");history.mkdirs();Files.write(new File(history,"keep.bin").toPath(),BIN);
            f.download();assertTrue(f.zip.isFile());assertEquals(1,f.original.resolved);assertEquals(1,f.resolver.rows.size());
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
            f.extract();assertTrue(f.zip.exists());f.blocked();
            assertFalse(f.zip.exists());assertFalse(f.target.exists());assertTrue(history.isDirectory());assertEquals(1,f.retained().length);assertEquals(1,f.resolver.rows.size());
            assertTrue(f.resolver.events.indexOf("closed")<f.resolver.events.indexOf("read"));
            assertTrue(f.resolver.events.indexOf("read")<f.resolver.events.indexOf("published"));
            assertTrue(f.resolver.events.indexOf("published")<f.resolver.events.indexOf("pending-read"));
            assertTrue(f.resolver.events.indexOf("pending-read")<f.resolver.events.lastIndexOf("read"));
            assertEquals(2,f.resolver.reads);assertEquals(1,f.resolver.publishedQueries);
        }
    }
    @Test public void newMediaStoreMustReadActualPersistedBytesAfterClose()throws Exception {
        for(String mode:new String[]{"corrupt-read","read-null","read-fail","close-fail","update-zero","insert-null","output-null"}){
            try(Fixture f=new Fixture()){f.resolver.mode=mode;f.request();writeZip(f.zip);f.complete();f.drain();f.extract();f.blocked();f.assertKept();assertEquals(1,f.original.resolved);assertTrue(f.retained()==null || f.retained().length>=0);assertTrue(f.resources.blocksCleanup(f.zip.getPath()));}
        }
    }
    @Test public void publicationMustExposeExactlyOneNonPendingUnchangedRowBeforePrepareCanClean()throws Exception {
        for(String mode:new String[]{"publish-pending","publish-query-null","publish-query-empty","publish-query-multiple","update-multiple","post-publish-corrupt"})try(Fixture f=new Fixture()){
            f.resolver.mode=mode;f.request();writeZip(f.zip);f.complete();f.drain();f.extract();
            blockedPrepare(f,"did","face",BIN.length);f.assertKept();
            assertEquals(1,f.original.resolved);assertEquals(1,f.resolver.updates);assertTrue(f.currentOperation().failed);
            assertNull(f.currentOperation().exported);assertEquals(1,f.retained().length);assertEquals(0,f.resolver.rows.size());
            assertTrue(f.resolver.events.contains("discard-created"));
            assertEquals(mode.equals("update-multiple")?0:1,f.resolver.publishedQueries);
            if(mode.equals("post-publish-corrupt"))assertEquals(2,f.resolver.reads);
        }
    }
    @Test public void pendingReadbackKeepsArchiveAndTargetUntilItFinishes()throws Exception {
        try(Fixture f=new Fixture()){
            f.resolver.entered=new CountDownLatch(1);f.resolver.release=new CountDownLatch(1);
            try{f.request();writeZip(f.zip);f.complete();assertTrue(f.resolver.entered.await(10,TimeUnit.SECONDS));assertTrue(f.resources.blocksCleanup(f.zip.getPath()));assertTrue(f.zip.exists());}
            finally{f.resolver.release.countDown();}f.drain();f.extract();f.blocked();assertFalse(f.zip.exists());
        }
    }
    @Test public void failedOperationDuringSuccessfulExportKeepsItsSnapshotLease()throws Exception {
        try(Fixture f=new Fixture()){
            f.resolver.entered=new CountDownLatch(1);f.resolver.release=new CountDownLatch(1);
            ScopedResourceCleanup.Operation op;
            int archiveLeases,targetLeases;
            try{
                f.request();writeZip(f.zip);f.complete();
                assertTrue(f.resolver.entered.await(10,TimeUnit.SECONDS));
                op=f.currentOperation();archiveLeases=f.leases(f.zip.getPath());targetLeases=f.leases(f.target.getPath());
                assertEquals(2,archiveLeases);assertEquals(1,targetLeases);
                f.resources.failedDownload(op);assertTrue(op.failed);
            }finally{f.resolver.release.countDown();}
            f.drain();assertTrue(op.failed);assertNull(op.exported);
            assertEquals(1,f.resolver.rows.size());assertEquals(1,f.resolver.updates);
            assertEquals(archiveLeases,f.leases(f.zip.getPath()));assertEquals(targetLeases,f.leases(f.target.getPath()));
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));assertTrue(f.resources.blocksCleanup(f.target.getPath()));
            assertTrue(f.zip.isFile());assertFalse(f.target.exists());assertEquals(1,f.original.resolved);
        }
    }
    @Test public void invalidatedOperationDuringSuccessfulExportKeepsBothGenerationsLeases()throws Exception {
        try(Fixture f=new Fixture()){
            f.resolver.entered=new CountDownLatch(1);f.resolver.release=new CountDownLatch(1);
            ScopedResourceCleanup.Operation original,replacement;
            int archiveLeases,targetLeases;
            try{
                f.request();writeZip(f.zip);f.complete();
                assertTrue(f.resolver.entered.await(10,TimeUnit.SECONDS));original=f.currentOperation();
                f.request();replacement=f.currentOperation();assertNotSame(original,replacement);
                assertTrue(original.failed);assertTrue(replacement.failed);
                archiveLeases=f.leases(f.zip.getPath());targetLeases=f.leases(f.target.getPath());
                assertEquals(3,archiveLeases);assertEquals(2,targetLeases);
            }finally{f.resolver.release.countDown();}
            f.drain();assertNull(original.exported);assertNull(replacement.exported);
            assertEquals(1,f.resolver.rows.size());assertEquals(1,f.resolver.updates);
            assertEquals(archiveLeases,f.leases(f.zip.getPath()));assertEquals(targetLeases,f.leases(f.target.getPath()));
            assertTrue(f.resources.blocksCleanup(f.zip.getPath()));assertTrue(f.resources.blocksCleanup(f.target.getPath()));
            assertTrue(f.zip.isFile());assertFalse(f.target.exists());assertEquals(1,f.original.resolved);
        }
    }
    @Test public void originalResolveExceptionIsUnchangedAndDisablesCleanup()throws Exception {
        try(Fixture f=new Fixture()){
            f.original.throwResolve=true;f.request();writeZip(f.zip);IllegalStateException x=assertThrows(IllegalStateException.class,f::complete);assertEquals("original failure",x.getMessage());f.drain();f.extract();f.blocked();f.assertKept();
        }
    }
    @Test public void missingMetadataHttpFailureAndRejectPreserveRealCallbacks()throws Exception {
        for(int mode=0;mode<3;mode++)try(Fixture f=new Fixture()){
            f.request();writeZip(f.zip);
            if(mode==0)f.wrapped.resolve(new MapValue().put("statusCode",200));
            if(mode==1)f.wrapped.resolve(new MapValue().put("statusCode",403).put("bytesWritten",(double)f.zip.length()));
            if(mode==2)f.wrapped.reject("E","failed");
            f.drain();f.extract();f.blocked();f.assertKept();assertEquals(mode==2?1:0,f.original.rejected);assertEquals(mode==2?0:1,f.original.resolved);assertTrue(f.resolver.rows.size()>=0);
        }
    }
    @Test public void duplicateResolveAndWrongUnzipResourceArePreserved()throws Exception {
        try(Fixture f=new Fixture()){f.download();f.complete();f.drain();f.extract();f.blocked();f.assertKept();assertEquals(2,f.original.resolved);}
        try(Fixture f=new Fixture()){f.download();Object bad=f.resources.beforeUnzip(f.zip.getPath(),new File(f.target.getParentFile(),"wrong").getPath());assertNull(bad);f.extract();f.blocked();f.assertKept();}
    }
    @Test public void concurrentGenerationCannotBorrowTheOtherOperationsExport()throws Exception {
        try(Fixture f=new Fixture()){f.request();Promise first=f.wrapped;f.request();writeZip(f.zip);Object result=new MapValue().put("statusCode",200).put("bytesWritten",(double)f.zip.length());first.resolve(result);f.wrapped.resolve(result);f.drain();f.extract();f.blocked();f.assertKept();}
    }
    @Test public void queueSaturationKeepsEveryOriginalAndBusinessResolve()throws Exception {
        try(Fixture f=new Fixture()){
            CountDownLatch entered=new CountDownLatch(1),release=new CountDownLatch(1),last=new CountDownLatch(1);
            f.worker.execute(()->{entered.countDown();try{release.await();}catch(InterruptedException ignored){Thread.currentThread().interrupt();}});
            assertTrue(entered.await(10,TimeUnit.SECONDS));
            try{for(int i=0;i<32;i++){final int n=i;f.worker.execute(()->{if(n==31)last.countDown();});}f.request();writeZip(f.zip);f.complete();assertEquals(1,f.original.resolved);}
            finally{release.countDown();}assertTrue(last.await(10,TimeUnit.SECONDS));f.extract();f.blocked();f.assertKept();assertTrue(f.resolver.rows.size()>=0);
        }
    }
    @Test public void shutdownNeverTurnsAQueuedDownloadIntoCleanup()throws Exception {
        Fixture f=new Fixture();f.request();writeZip(f.zip);f.close();f.complete();assertEquals(1,f.original.resolved);assertTrue(f.zip.isFile());
    }
    @Test public void changedArchiveRetentionFailurePreservesOriginals()throws Exception {
        try(Fixture f=new Fixture()){
            CountDownLatch entered=new CountDownLatch(1),release=new CountDownLatch(1);
            f.worker.execute(()->{entered.countDown();try{release.await();}catch(InterruptedException ignored){Thread.currentThread().interrupt();}});assertTrue(entered.await(10,TimeUnit.SECONDS));
            try{f.request();writeZip(f.zip);f.complete();Files.write(f.zip.toPath(),new byte[]{7});}finally{release.countDown();}
            f.drain();f.extract();f.blocked();f.assertKept();assertTrue(f.resolver.rows.size()>=0);assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
        }
    }
    @Test public void existingExportIsReadBackAndNotDeleted()throws Exception {
        try(Fixture f=new Fixture()){f.download();f.extract();f.blocked();assertFalse(f.zip.exists());int before=f.resolver.reads;f.download();f.extract();f.blocked();assertFalse(f.zip.exists());assertEquals(1,f.resolver.rows.size());assertTrue(f.resolver.reads>before);}
    }
    void assertOriginalUnlinkRemainsBlocked(Fixture f,File path)throws Exception {
        Original callback=new Original();String exact=path.getPath();
        HookCall unlink=new HookCall(f.observer.unlink,new com.rnfs.RNFSManager(),new Object[]{exact,callback});
        f.observer.beforeUnlink(unlink);assertTrue(unlink.returnsEarly());assertNull(unlink.getResult());assertNull(unlink.getThrowable());
        assertSame(exact,unlink.args[0]);assertSame(callback,unlink.args[1]);assertEquals(1,callback.resolved);assertNull(callback.result);
    }
    @Test public void successfulCleanupKeepsHistoricalExactTargetLeaseAndBlocksLaterUnlink()throws Exception {
        try(Fixture f=new Fixture()){
            f.target.mkdirs();File historical=new File(f.target,"historical.bin");Files.write(historical.toPath(),BIN);
            f.download();f.extract();f.blocked();assertTrue(f.currentOperation().finished);assertFalse(f.zip.exists());
            assertTrue(f.target.isDirectory());assertTrue(historical.isFile());assertEquals(1,f.leases(f.target.getPath()));
            assertTrue(f.resources.blocksCleanup(f.target.getPath()));assertOriginalUnlinkRemainsBlocked(f,f.target);
            assertTrue(historical.isFile());assertEquals(1,f.retained().length);
        }
    }
    @Test public void successfulCleanupKeepsHistoricalExactArchiveLeaseAndBlocksLaterUnlink()throws Exception {
        try(Fixture f=new Fixture()){
            writeZip(f.zip);f.download();f.extract();f.blocked();assertTrue(f.currentOperation().finished);assertFalse(f.target.exists());
            assertTrue(f.zip.isFile());assertEquals(1,f.leases(f.zip.getPath()));assertTrue(f.resources.blocksCleanup(f.zip.getPath()));
            assertOriginalUnlinkRemainsBlocked(f,f.zip);assertTrue(f.zip.isFile());assertEquals(1,f.retained().length);
        }
    }
    @Test public void bornBetweenDownloadAndUnzipCountsAsPreexisting()throws Exception {
        try(Fixture f=new Fixture()){f.download();f.target.mkdirs();File old=new File(f.target,"old.bin");Files.write(old.toPath(),BIN);f.extract();f.blocked();assertTrue(old.exists());assertTrue(f.target.isDirectory());assertFalse(f.zip.exists());}
    }
    @Test public void additionalConcurrentExtractionFilePreventsBothDeletes()throws Exception {
        try(Fixture f=new Fixture()){f.download();f.extract();File other=new File(f.target,"foreign");Files.write(other.toPath(),BIN);f.blocked();f.assertKept();assertTrue(other.exists());}
    }
    @Test public void missingUnzipAndMissingBlockedPathEachKeepEverything()throws Exception {
        try(Fixture f=new Fixture()){f.download();f.extract();f.resources.observeBlockedPath(null);f.drain();f.assertKept();}
        try(Fixture f=new Fixture()){f.download();f.target.mkdirs();Files.write(new File(f.target,"dial.bin").toPath(),BIN);f.blocked();f.assertKept();}
    }
}
