package com.samaitech.picasso.Activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.samaitech.picasso.R;

public class SplashActivity extends AppCompatActivity  {

    private BroadcastReceiver mNetworkReceiver;
    FirebaseDatabase firebaseDatabase;
    String version_code = "1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        getSupportActionBar().hide();

        firebaseDatabase = FirebaseDatabase.getInstance();

        Thread thread = new Thread(){

            @Override
            public void run() {
                super.run();
                try {
                    sleep(1000);
                }
                catch (Exception e){
                    e.getStackTrace();
                }
                finally {
                    mNetworkReceiver = new BroadcastReceiver() {
                        @Override
                        public void onReceive(Context context, Intent intent) {
                            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                            boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();
                            if (isConnected) {
                                // start main activity
//                    Intent i = new Intent(SplashActivity.this, LanguageMain.class);
//                    startActivity(i);
//                    finish();

                                firebaseDatabase.getReference().child("version_code")
                                        .addValueEventListener(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                                if (snapshot.exists()) {

                                                    if (version_code.equals(snapshot.getValue() + "")) {

                                                        Intent i = new Intent(SplashActivity.this, LanguageMain.class);
                                                        startActivity(i);
                                                        finish();


                                                    } else {
                                                        Intent intent1 = new Intent(SplashActivity.this, UpdateActivity.class);
                                                        startActivity(intent1);
                                                        finish();
                                                    }

                                                }

                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError error) {
                                                Toast.makeText(SplashActivity.this, "You don't have internet data", Toast.LENGTH_SHORT).show();

                                            }
                                        });

                            } else {
                                // stay at splash activity and check for internet
                                // you can show a toast message or a dialog box to inform the user
                                Toast.makeText(context, "No internet connection", Toast.LENGTH_LONG).show();
                            }
                        }
                    };
                    registerReceiver(mNetworkReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
                }
            }

        }; thread.start();

    }


    @Override
    protected void onDestroy() {

        unregisterReceiver(mNetworkReceiver);
        super.onDestroy();
    }
}