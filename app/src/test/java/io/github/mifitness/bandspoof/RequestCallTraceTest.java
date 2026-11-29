package io.github.mifitness.bandspoof;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class RequestCallTraceTest {
 static String data(String code){return RequestCallTrace.PREFIX+"{\"id\":1,\"stage\":\"RETURN\",\"route\":\"DETAIL\",\"model\":\"TARGET\",\"trial\":\"TRUE\",\"kind\":\"object\",\"code\":"+code+",\"hasResult\":false,\"hasDownloadInfo\":false,\"hasConfigFile\":false,\"hasConfigFileV2\":false}";}
 @Test public void exactMetadataOnly(){List<String> a=new ArrayList<>();RequestCallTrace t=new RequestCallTrace(a::add);t.observe(data("-8"));assertEquals(1,a.size());assertTrue(a.get(0).contains("code=-8"));assertTrue(a.get(0).contains("model=TARGET trial=TRUE"));assertFalse(a.get(0).contains("/__mi"));}
 @Test public void malformedAndSensitiveFieldsRejected(){List<String>a=new ArrayList<>();RequestCallTrace t=new RequestCallTrace(a::add);for(Object s:new Object[]{null,1,data("2147483648"),data("-2147483649"),data("1.5"),data("0").replace("TARGET","secret-token"),data("0").replace("false}","false,\"url\":\"secret\"}"),data("0")+"\n",data("0").replace("\"id\":1","\"id\":33"),data("0").replace("\"trial\":\"TRUE\"","\"trial\":true"),data("0").replace("\"model\":\"TARGET\"","\"model\":\"TARGET\",\"model\":\"TARGET\"")})t.observe(s);assertTrue(a.isEmpty());t.observe(data("0"));assertEquals(1,a.size());}
 @Test public void integerBoundsAccepted(){List<String>a=new ArrayList<>();RequestCallTrace t=new RequestCallTrace(a::add);for(String code:new String[]{"null","0","-2147483648","2147483647"})t.observe(data(code));assertEquals(4,a.size());}
 @Test public void boundedEvenWithThrowingSink(){int[] n={0};RequestCallTrace t=new RequestCallTrace(x->{n[0]++;throw new AssertionError();});for(int i=0;i<200;i++)t.observe(data("-8"));assertEquals(128,n[0]);}
 @Test public void concurrentCallsCannotExceedBudget()throws Exception{List<String>a=Collections.synchronizedList(new ArrayList<>());RequestCallTrace t=new RequestCallTrace(a::add);List<Thread> threads=new ArrayList<>();for(int i=0;i<8;i++){Thread q=new Thread(()->{for(int j=0;j<30;j++)t.observe(data("0"));});threads.add(q);q.start();}for(Thread q:threads)q.join();assertEquals(128,a.size());}
}
