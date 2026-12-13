package io.github.dian_sen.bandspoof;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.junit.Test;
public class PrepareResourceIdentityTest {
 static Object make(String name)throws Exception {return Class.forName(name).getConstructor().newInstance();}
 static void set(Object o,String name,Object value)throws Exception {Field f=o.getClass().getField(name);f.set(o,value);}
 static Object packet(String face,long bytes)throws Exception {Object p=make("vxu"),w=make("vvu"),i=make("tvu");set(i,"c",face);set(i,"e",bytes);set(w,"c",6);set(w,"d",i);set(p,"e",4);set(p,"f",4);set(p,"c",6);set(p,"d",w);return p;}
 @Test public void exactPacketReadsOnlyIdentity()throws Exception {PrepareResourceIdentity i=PrepareResourceIdentity.from(packet("face-id",321));assertNotNull(i);assertEquals("face-id",i.faceId);assertEquals(321,i.bytes);}
 @Test public void invalidAndDifferentPacketHaveNoAuthority()throws Exception {assertNull(PrepareResourceIdentity.from(null));assertNull(PrepareResourceIdentity.from(new Object()));for(String s:new String[]{"","../other","a/b",".."})assertNull(PrepareResourceIdentity.from(packet(s,32)));assertNull(PrepareResourceIdentity.from(packet("face",0)));Object p=packet("face",32);set(p,"f",5);assertNull(PrepareResourceIdentity.from(p));}
 @Test public void wrongVariantOrBodyNeverAssociates()throws Exception {Object p=packet("face",32);set(p,"c",5);assertNull(PrepareResourceIdentity.from(p));p=packet("face",32);set(p,"d",new Object());assertNull(PrepareResourceIdentity.from(p));}
}
