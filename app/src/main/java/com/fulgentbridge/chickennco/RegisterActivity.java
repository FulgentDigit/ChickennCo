package com.fulgentbridge.chickennco;

import android.app.*;import android.os.*;import android.view.*;import android.widget.*;import org.json.*;

public class RegisterActivity extends Activity {
 EditText name,email,phone,password;
 public void onCreate(Bundle b){super.onCreate(b);LinearLayout l=layout();title(l,"Create Chicken & Co account");name=field(l,"Full name");email=field(l,"Email");email.setInputType(33);phone=field(l,"Phone number");phone.setInputType(3);password=field(l,"Password (minimum 8 characters)");password.setInputType(129);button(l,"CREATE ACCOUNT",this::register);}
 LinearLayout layout(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(30,35,30,30);l.setBackgroundColor(0xfff8f4ef);setContentView(l);return l;}
 void title(LinearLayout l,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(24);t.setTextColor(0xff650d24);l.addView(t);}
 EditText field(LinearLayout l,String h){EditText e=new EditText(this);e.setHint(h);l.addView(e);return e;}
 void button(LinearLayout l,String s,Runnable r){Button b=new Button(this);b.setText(s);l.addView(b);b.setOnClickListener(v->r.run());}
 void register(){try{JSONObject j=new JSONObject();j.put("full_name",name.getText().toString().trim());j.put("email",email.getText().toString().trim());j.put("phone",phone.getText().toString().trim());j.put("password",password.getText().toString());new Thread(()->{try{JSONObject r=ApiClient.request(this,"register.php","POST",j,false);String token=r.optString("token");ApiClient.saveAuth(this,token,r.optJSONObject("customer"));runOnUiThread(()->{Toast.makeText(this,"Account created",Toast.LENGTH_LONG).show();finish();});}catch(Exception e){runOnUiThread(()->Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show());}}).start();}catch(Exception e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();}}
}
