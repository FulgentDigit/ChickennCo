package com.fulgentbridge.chickennco;

import android.app.*;
import android.os.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import org.json.*;

public class LoginActivity extends Activity {
    EditText identity,password;
    @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=layout(); title(l,"Sign in to Chicken & Co");
        identity=field(l,"Email or phone");password=field(l,"Password");password.setInputType(129);
        button(l,"SIGN IN",()->login());button(l,"Create account",()->startActivity(new Intent(this,RegisterActivity.class)));
    }
    LinearLayout layout(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(32,40,32,32);l.setBackgroundColor(0xfff8f4ef);setContentView(l);return l;}
    void title(LinearLayout l,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(25);t.setTextColor(0xff650d24);t.setPadding(0,0,0,24);l.addView(t);}
    EditText field(LinearLayout l,String hint){EditText e=new EditText(this);e.setHint(hint);l.addView(e);return e;}
    void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
    void login(){String id=identity.getText().toString().trim(),pw=password.getText().toString();if(id.isEmpty()||pw.isEmpty()){toast("Enter your email/phone and password");return;}
        new Thread(()->{try{JSONObject body=new JSONObject();body.put("email",id);body.put("phone",id);body.put("password",pw);JSONObject res=ApiClient.request(this,"login.php","POST",body,false);String token=res.optString("token");if(token.isEmpty())throw new Exception("Login response did not include token");ApiClient.saveAuth(this,token,res.optJSONObject("customer"));runOnUiThread(()->{toast("Signed in");finish();});}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}}).start();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
