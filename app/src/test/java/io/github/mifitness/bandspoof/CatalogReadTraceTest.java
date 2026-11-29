package io.github.mifitness.bandspoof;
import java.util.*;
import java.util.concurrent.*;
import org.junit.Test;
import static org.junit.Assert.*;
public final class CatalogReadTraceTest {
 private static String record(int route,String before,String after,boolean changed){return CatalogReadTrace.PREFIX+"{\"route\":"+route+",\"before\":\""+before+"\",\"after\":\""+after+"\",\"changed\":"+changed+"}";}
 @Test public void fixedReadRouteAndClassificationsOnly(){
  List<String> lines=new ArrayList<>();CatalogReadTrace t=new CatalogReadTrace(lines::add);
  for(int i=0;i<20;i++)t.observe(record(i,"SOURCE","TARGET",true));
  t.observe(record(0,"OTHER","OTHER",false));assertEquals(21,lines.size());
  assertTrue(lines.get(0).contains("CATTRACE75 #1"));assertTrue(lines.get(0).contains("before=SOURCE after=TARGET changed=true"));
 }
 @Test public void rejectsMalformedExtraDuplicateAndUnrelatedMarkers(){
  List<String> lines=new ArrayList<>();CatalogReadTrace t=new CatalogReadTrace(lines::add);String ok=record(0,"SOURCE","TARGET",true);
  for(Object x:new Object[]{null,7,new Object(),"",ok+"extra",ok.replace("}",",\"did\":\"secret\"}"),ok.replace("\"route\":0","\"route\":0,\"route\":0"),ok.replace("\"route\":0","\"route\":00"),ok.replace("true","1"),ok.replace("SOURCE","miwear.watch.n67cn"),ok.replace(CatalogReadTrace.PREFIX,"/__mi_fitness_req74__/"),"x".repeat(257)})t.observe(x);
  assertTrue(lines.isEmpty());
 }
 @Test public void rejectsImpossibleClassificationTransitions(){
  List<String> lines=new ArrayList<>();CatalogReadTrace t=new CatalogReadTrace(lines::add);
  t.observe(record(20,"SOURCE","TARGET",true));t.observe(record(0,"TARGET","SOURCE",true));t.observe(record(0,"SOURCE","TARGET",false));t.observe(record(0,"ABSENT","ABSENT",true));
  assertTrue(lines.isEmpty());t.observe(record(0,"OPAQUE","OPAQUE",false));assertEquals(1,lines.size());
 }
 @Test public void budgetIs128AndSinkCannotThrowIntoRNFS(){
  List<String> lines=new ArrayList<>();CatalogReadTrace t=new CatalogReadTrace(lines::add);
  for(int i=0;i<256;i++)t.observe(record(0,"SOURCE","TARGET",true));assertEquals(128,lines.size());
  CatalogReadTrace failing=new CatalogReadTrace(s->{throw new AssertionError("private path");});
  for(int i=0;i<256;i++)failing.observe(record(0,"SOURCE","TARGET",true));
 }
 @Test public void concurrencyDoesNotOverrunBudget() throws Exception{
  List<String> lines=Collections.synchronizedList(new ArrayList<>());CatalogReadTrace t=new CatalogReadTrace(lines::add);
  ExecutorService workers=Executors.newFixedThreadPool(8);List<Future<?>> results=new ArrayList<>();
  try{for(int i=0;i<32;i++)results.add(workers.submit(()->{for(int j=0;j<16;j++)t.observe(record(0,"SOURCE","TARGET",true));}));for(Future<?> f:results)f.get();}
  finally{workers.shutdownNow();}
  assertEquals(128,lines.size());assertEquals(128,new HashSet<>(lines).size());
 }
}
