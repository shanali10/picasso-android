package com.samaitech.picasso.Activities;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.MutableLiveData;

import com.aemerse.iap.DataWrappers;
import com.aemerse.iap.IapConnector;
import com.aemerse.iap.PurchaseServiceListener;
import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.samaitech.picasso.databinding.ActivityPremiumBinding;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class PremiumActivity extends AppCompatActivity {

    ActivityPremiumBinding binding;

    BillingProcessor bp;
    MutableLiveData<Boolean> isBillingClientConnected  = new MutableLiveData<>();
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    int credits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPremiumBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getSupportActionBar().hide();

        sharedPreferences = getApplicationContext().getSharedPreferences("items", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        credits = sharedPreferences.getInt("credits", 0);

        isBillingClientConnected.setValue(false);
        List<String> nonConsumablesList = Collections.singletonList("lifetime");
        List<String> consumablesList = Arrays.asList("picasso_50", "picasso_100", "picasso_500", "picasso_1000");
        List<String> subsList = Collections.singletonList("subscription");

        IapConnector iapConnector = new IapConnector(
                this,
                nonConsumablesList,
                consumablesList,
                subsList,
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAuyI7qHIPQ7lU+8ZWD62buGW8esLD4YxvVcLcZSA/pFZQXiQfZOx2q+Ps1k1WwtHWgSrjGsytAQNv9BK3Rk9nRvTVY/2WTd4R8Aed4m+Y8bgyvnGsSdRtHMgEMPf1a4Ms6XOkjohnMxI1u6kbMGHMTR1JZ7Zd37KFs1VTm0IcPllk7OncAOxJvA9T4w10hs3EgkflZ7Qqrsxt/bLBfEy1CO6jL4xNElnpJaogZfejnTfgrruWEhhX2ikOlsoN+Z/Gie9BWPLZka/+AyIWOGDIZ6FEDenxKDEXfwvLu0Urf8d5DxtSb6LWs3CO+4V2Njwnphfix52sg/UabLC0bhDzDQIDAQAB",
        true
        );

        iapConnector.addBillingClientConnectionListener((status, billingResponseCode) -> {
            Log.d("KSA", "This is the status: "+status+" and response code is: "+billingResponseCode);
            isBillingClientConnected.setValue(status);
        });

        iapConnector.addPurchaseListener(new PurchaseServiceListener() {
            public void onPricesUpdated(@NotNull Map iapKeyPrices) {

            }

            public void onProductPurchased(@NonNull DataWrappers.PurchaseInfo purchaseInfo) {
                if (purchaseInfo.getSku().equals("picasso_50")) {
                    credits+=50;
                    editor.putInt("credits", credits);
                    editor.apply();
                    Toast.makeText(PremiumActivity.this, "50 credits added to your account", Toast.LENGTH_SHORT).show();

                } else if (purchaseInfo.getSku().equals("picasso_100")) {
                    credits+=100;
                    editor.putInt("credits", credits);
                    editor.apply();
                    Toast.makeText(PremiumActivity.this, "100 credits added to your account", Toast.LENGTH_SHORT).show();

                } else if (purchaseInfo.getSku().equals("picasso_500")) {
                    credits+=500;
                    editor.putInt("credits", credits);
                    editor.apply();
                    Toast.makeText(PremiumActivity.this, "500 credits added to your account", Toast.LENGTH_SHORT).show();

                } else if (purchaseInfo.getSku().equals("picasso_1000")) {
                    credits+=1000;
                    editor.putInt("credits", credits);
                    editor.apply();
                    Toast.makeText(PremiumActivity.this, "1000 credits added to your account", Toast.LENGTH_SHORT).show();
                }
            }

            public void onProductRestored(@NonNull DataWrappers.PurchaseInfo purchaseInfo) {

            }
        });

        binding.fiftyBuyBtn.setOnClickListener(v ->{
            iapConnector.purchase(PremiumActivity.this, "picasso_50");
        });
        binding.hundredBuyBtn.setOnClickListener(v ->{
            iapConnector.purchase(PremiumActivity.this, "picasso_100");
        });
        binding.fiveBuyBtn.setOnClickListener(v ->{
            iapConnector.purchase(PremiumActivity.this, "picasso_500");
        });
        binding.thousandBuyBtn.setOnClickListener(v ->{
            iapConnector.purchase(PremiumActivity.this, "picasso_1000");
        });
    }
}