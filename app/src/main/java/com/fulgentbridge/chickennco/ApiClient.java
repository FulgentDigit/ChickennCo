package com.fulgentbridge.chickennco;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public final class ApiClient {
    public static final String BASE_URL = "https://uhd.com.ng/chickennco/api/";
    private static final String PREFS = "chickennco_auth";
    private ApiClient() {}

    public static String token(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("token", "");
    }
    public static void saveAuth(Context c, String token, JSONObject customer) {
        SharedPreferences.Editor e=c.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit();
        e.putString("token",token);
        if(customer!=null) e.putString("customer",customer.toString());
        e.apply();
    }
    public static void logout(Context c) {
        c.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().clear().apply();
    }
    public static JSONObject request(Context context, String endpoint, String method, JSONObject body, boolean auth) throws Exception {
        HttpURLConnection conn=(HttpURLConnection)new URL(BASE_URL+endpoint).openConnection();
        conn.setRequestMethod(method); conn.setConnectTimeout(15000); conn.setReadTimeout(20000);
        conn.setRequestProperty("Accept","application/json");
        if(body!=null){conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json; charset=UTF-8");}
        if(auth && !token(context).isEmpty()) conn.setRequestProperty("Authorization","Bearer "+token(context));
        if(body!=null){try(OutputStream os=conn.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}}
        int code=conn.getResponseCode();
        InputStream is=code>=200&&code<400?conn.getInputStream():conn.getErrorStream();
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        if(is!=null){byte[] b=new byte[4096];int n;while((n=is.read(b))!=-1)out.write(b,0,n);is.close();}
        conn.disconnect();
        JSONObject result=new JSONObject(out.toString("UTF-8"));
        if(code<200||code>=300 || !result.optBoolean("success", result.optBoolean("ok",false)))
            throw new Exception(result.optString("message",result.optString("error","Request failed ("+code+")")));
        return result;
    }
    public static JSONObject object(String key,String value) throws Exception { JSONObject o=new JSONObject();o.put(key,value);return o; }
}
