package io.github.dian_sen.bandspoof;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class CommonRequestTraceTest {
    private static String q(String value) { return value.replace((char)39, (char)34); }
    private static String marker(String code) {
        return CommonRequestTrace.PREFIX + q("{'route':'PAID_DOWNLOAD','method':'POST',"
                + "'slot':'DATA','localId':1,'modelClass':'SOURCE','trial':'FALSE',"
                + "'stage':'RETURN','code':" + code + ",'hasResult':false,'hasDownloadInfo':false}");
    }

    @Test public void exactMetadataOnly() {
        List<String> lines = new ArrayList<>();
        new CommonRequestTrace(lines::add).observe(marker("-8"));
        assertEquals(List.of("COMMONREQ79 route=PAID_DOWNLOAD method=POST slot=DATA localId=1"
                + " modelClass=SOURCE trial=FALSE stage=RETURN code=-8 hasResult=false hasDownloadInfo=false"), lines);
    }

    @Test public void everyWhitelistedClassificationAndStageIsAccepted() {
        List<String> lines = new ArrayList<>();
        CommonRequestTrace trace = new CommonRequestTrace(lines::add);
        for (String route : new String[]{"PAID_DOWNLOAD","DETAIL","DETAIL_V4","EXTEND_INFO","CATALOG"})
            trace.observe(marker("null").replace("PAID_DOWNLOAD", route));
        for (String model : new String[]{"SOURCE","TARGET","OTHER","ABSENT","OPAQUE"})
            trace.observe(marker("0").replace("SOURCE", model));
        for (String trial : new String[]{"TRUE","FALSE","OTHER","ABSENT","OPAQUE"})
            trace.observe(marker("0").replace("FALSE", trial));
        for (String stage : new String[]{"REQUEST","RETURN","ERROR"})
            trace.observe(marker("0").replace("RETURN", stage));
        for (String method : new String[]{"GET","POST","OTHER","ABSENT","OPAQUE"})
            trace.observe(marker("0").replace("POST", method));
        for (String slot : new String[]{"DATA","PARAMS","ABSENT","OPAQUE"})
            trace.observe(marker("0").replace(q("'slot':'DATA'"),q("'slot':'"+slot+"'")));
        assertEquals(27, lines.size());
    }

    @Test public void integerBoundariesAndBooleansAreExact() {
        List<String> lines = new ArrayList<>();
        CommonRequestTrace trace = new CommonRequestTrace(lines::add);
        for (String code : new String[]{"null","0","-8","-2147483648","2147483647"})
            trace.observe(marker(code).replace("false","true"));
        trace.observe(marker("0").replace(q("'localId':1"),q("'localId':32")));
        assertEquals(6, lines.size());
        assertTrue(lines.get(0).endsWith("hasResult=true hasDownloadInfo=true"));
    }

    @Test public void malformedSensitiveOrInjectableMarkersAreRejected() {
        List<String> lines = new ArrayList<>();
        CommonRequestTrace trace = new CommonRequestTrace(lines::add);
        for (Object bad : new Object[]{null, 1, new Object(), "",
                marker("2147483648"),marker("-2147483649"),marker("1.5"),marker("1e2"),
                marker("01"),marker("-0"),marker("NaN"),marker(q("'-8'")),
                marker("0").replace("SOURCE","SECRET_MODEL"),
                marker("0").replace("PAID_DOWNLOAD","/ops/v1/paidwatchface/download"),
                marker("0").replace("POST","post"),
                marker("0").replace(q("'trial':'FALSE'"),q("'trial':false")),
                marker("0").replace(q("'localId':1"),q("'localId':0")),
                marker("0").replace(q("'localId':1"),q("'localId':33")),
                marker("0").replace("RETURN","ERROR"+(char)10+"SECRET"),
                marker("0").replace("false}",q("false,'did':'SECRET'}")),
                marker("0").replace("false}",q("false,'url':'https://secret.invalid'}")),
                marker("0").replace(q("'modelClass':'SOURCE'"),q("'modelClass':'SOURCE','modelClass':'SOURCE'")),
                marker("0")+(char)10, " "+marker("0"), marker("0").replace("false","0"),
                CommonRequestTrace.PREFIX+"x".repeat(600)}) trace.observe(bad);
        assertTrue(lines.isEmpty());
        trace.observe(marker("-8"));
        assertEquals(1, lines.size());
    }

    @Test public void boundedEvenWhenSinkThrows() {
        int[] count = {0};
        CommonRequestTrace trace = new CommonRequestTrace(line -> {count[0]++;throw new AssertionError("SECRET");});
        for (int i=0;i<200;i++) trace.observe(marker("0"));
        assertEquals(64, count[0]);
        new CommonRequestTrace(null).observe(marker("0"));
    }

    @Test public void concurrentCallsCannotExceedBudget() throws Exception {
        List<String> lines = Collections.synchronizedList(new ArrayList<>());
        CommonRequestTrace trace = new CommonRequestTrace(lines::add);
        List<Thread> threads = new ArrayList<>();
        for (int i=0;i<8;i++) {
            Thread thread = new Thread(() -> {for(int j=0;j<30;j++)trace.observe(marker("0"));});
            threads.add(thread);thread.start();
        }
        for(Thread thread:threads)thread.join();
        assertEquals(64,lines.size());
    }
}
