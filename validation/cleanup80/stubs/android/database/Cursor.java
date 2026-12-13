package android.database; public interface Cursor extends java.io.Closeable { boolean moveToFirst(); boolean moveToNext(); long getLong(int n); void close(); }
