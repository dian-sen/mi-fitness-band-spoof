package android.content;
import android.net.Uri; import android.database.Cursor; import java.io.*; import java.util.*;
/** Explicit provider edge: persisted bytes, pending-state observation and faults are independent. */
public class ContentResolver {
 public final Map<String,byte[]> rows=new HashMap<>(); public final List<String> events=new ArrayList<>();
 public final Map<String,ContentValues> metadata=new HashMap<>();
 public int transientInserts, insertAttempts;
 public String mode="ok"; public boolean closed; public int reads,updates,publishedQueries; public java.util.concurrent.CountDownLatch entered,release;
 private Cursor cursor(final long value,final int count){return new Cursor(){int position=-1;public boolean moveToFirst(){position=0;return count>0;}public boolean moveToNext(){position++;return position<count;}public long getLong(int n){return value;}public void close(){}};}
 public Cursor query(Uri uri,String[] projection,String selection,String[] args,String order){
  if(args==null){
   publishedQueries++;events.add("pending-read");
   if(mode.equals("publish-query-null"))return null;
   ContentValues value=metadata.get(uri.value);
   int count=value==null||mode.equals("publish-query-empty")?0:mode.equals("publish-query-multiple")?2:1;
   return cursor(value==null?-1:((Number)value.get("pending")).longValue(),count);
  }
  long id=-1;for(String key:rows.keySet()){ContentValues m=metadata.get(key);if(m!=null&&args[0].equals(m.get("name"))&&args[1].equals(m.get("path"))&&Integer.valueOf(0).equals(m.get("pending"))){id=Long.parseLong(key.substring(key.lastIndexOf('/')+1));break;}}
  return cursor(id,id<0?0:1);
 }
 public Uri insert(Uri uri,ContentValues values){insertAttempts++;if(insertAttempts<=transientInserts||mode.equals("insert-null"))return null;Uri result=new Uri(uri.value+"/"+(rows.size()+1));metadata.put(result.value,values);rows.put(result.value,new byte[0]);events.add("insert-pending");return result;}
 public OutputStream openOutputStream(Uri uri,String flags)throws IOException {closed=false;if(mode.equals("output-null"))return null;return new ByteArrayOutputStream(){public void close()throws IOException{super.close();if(mode.equals("close-fail"))throw new IOException("close failed");byte[] b=toByteArray();if(mode.equals("corrupt-read")&&b.length>0)b[0]^=1;rows.put(uri.value,b);closed=true;events.add("closed");}};}
 public InputStream openInputStream(Uri uri)throws IOException {
  reads++;events.add("read");if(!closed&&events.contains("insert-pending"))throw new IOException("read before close");
  if(entered!=null){entered.countDown();try{release.await();}catch(InterruptedException x){throw new IOException(x);}}
  if(mode.equals("read-null"))return null;if(mode.equals("read-fail"))throw new IOException("read failed");byte[] data=rows.get(uri.value);return data==null?null:new ByteArrayInputStream(data);
 }
 public int update(Uri uri,ContentValues values,String a,String[] b){
  updates++;events.add("published");if(mode.equals("update-zero"))return 0;if(mode.equals("update-multiple"))return 2;
  if(!mode.equals("publish-pending"))metadata.get(uri.value).putAll(values);
  if(mode.equals("post-publish-corrupt")){byte[] bytes=rows.get(uri.value);if(bytes.length>0)bytes[0]^=1;}
  return 1;
 }
 public int delete(Uri uri,String a,String[] b){rows.remove(uri.value);metadata.remove(uri.value);events.add("discard-created");return 1;}
}
