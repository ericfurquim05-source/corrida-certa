package org.json;
/** Compile-only checked-exception adapter; NEVER include in APK. Android provides org.json. */
public class JSONException extends RuntimeException {public JSONException(String s){super(s);}public JSONException(String s,Throwable t){super(s,t);}public JSONException(Throwable t){super(t);}}
