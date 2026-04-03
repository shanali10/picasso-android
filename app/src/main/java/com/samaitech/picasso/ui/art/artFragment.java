package com.samaitech.picasso.ui.art;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.samaitech.picasso.Activities.PremiumActivity;
import com.samaitech.picasso.ChatClient.OpenAiApi;
import com.samaitech.picasso.ChatClient.OpenAiResponse;
import com.samaitech.picasso.ChatClient.RequestBody;
import com.samaitech.picasso.R;
import com.samaitech.picasso.databinding.FragmentArtBinding;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class artFragment extends Fragment {

    private FragmentArtBinding binding;
    FirebaseDatabase firebaseDatabase;
    FirebaseAuth firebaseAuth;
    FirebaseStorage firebaseStorage;
    FirebaseUser firebaseUser;

    ImageView generatedImage;

    ProgressDialog progressDialog;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    int credits;


    private static final String baseUrl = "https://api.openai.com";
    private static String API_KEY = "";

    URL url;
    BitmapDrawable bitmapDrawable;
    Bitmap bitmap;

    String responseUrl;
    String artTitle;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        SlideshowViewModel slideshowViewModel =
                new ViewModelProvider(this).get(SlideshowViewModel.class);

        binding = FragmentArtBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        sharedPreferences = requireContext().getSharedPreferences("items", MODE_PRIVATE);
        editor = sharedPreferences.edit();
        credits = sharedPreferences.getInt("credits", 0);

        responseUrl = sharedPreferences.getString("responseUrl", "abcfasldjlkjfd");
        artTitle = sharedPreferences.getString("artTitle", "Your art prompt will show here...");

        Picasso.get()
                .load(responseUrl)
                .placeholder(R.drawable.no_photos)
                .into(binding.artImage);
        binding.promptTextView.setText(artTitle);

        binding.totalArtsText.setText("Remaining Credits: " + credits);


        firebaseDatabase = FirebaseDatabase.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseStorage = FirebaseStorage.getInstance();
        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        progressDialog = new ProgressDialog(getContext());
        progressDialog.setTitle("Generating Image");
        progressDialog.setMessage("Please wait a while...");
        progressDialog.setCancelable(false);

        firebaseDatabase.getReference().child("api_key")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String key = snapshot.getValue() + "";
                            API_KEY = key;
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

        binding.createArtBtn.setOnClickListener(v -> {
            String userPrompt = binding.myArtsEditText.getText().toString();

            if (userPrompt.equals("")) {
                binding.myArtsEditText.setError("Please write something");
            } else {
                if (credits <= 0) {
                    Toast.makeText(getContext(), "You don't have enough credits\n Buy some credits", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(getContext(), PremiumActivity.class);
                    startActivity(intent);
                } else {
                    progressDialog.show();
                    dalleClient();

                }
            }

        });

        binding.buyCredits.setOnClickListener(v ->{
            Intent intent = new Intent(getContext(), PremiumActivity.class);
            startActivity(intent);
        });


        binding.downloadImg.setOnClickListener(v -> {
            ImageView imageView = binding.artImage;
            if (binding.promptTextView.getText().toString().equals("Your art prompt will show here...")){
                Toast.makeText(getContext(), "You haven't created any art yet", Toast.LENGTH_SHORT).show();
            } else {
                if (!imageView.getDrawable().getConstantState().equals(ContextCompat.getDrawable(getContext(), R.drawable.loader2).getConstantState())) {
                    Toast.makeText(getContext(), "Downloading...", Toast.LENGTH_SHORT).show();
                    downloadImage();
                } else {
                    Toast.makeText(getContext(), "Image is not available to download", Toast.LENGTH_SHORT).show();
                }
            }

        });

        return root;
    }

    private void dalleClient() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(
                        new Interceptor() {
                            @Override
                            public okhttp3.Response intercept(Chain chain) throws IOException {
                                Request newRequest = chain.request().newBuilder()
                                        .addHeader("Authorization", "Bearer " + API_KEY)
                                        .build();
                                return chain.proceed(newRequest);
                            }
                        })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();


        RequestBody requestBody = new RequestBody(binding.myArtsEditText.getText().toString(), "512x512");

        OpenAiApi openAiApi = retrofit.create(OpenAiApi.class);
        Call<OpenAiResponse> call = openAiApi.completeText(requestBody);
        call.enqueue(new Callback<OpenAiResponse>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<OpenAiResponse> call, Response<OpenAiResponse> response) {
                if (response.isSuccessful()) {
                    //get the response and set it to the textview
                    OpenAiResponse openAiResponse = response.body();
                    assert openAiResponse != null;
                    responseUrl = openAiResponse.data.get(0).getUrl();
                    artTitle = binding.myArtsEditText.getText().toString();

                    editor.putString("responseUrl", responseUrl);
                    editor.putString("artTitle", artTitle);
                    editor.apply();

                    Picasso.get()
                            .load(responseUrl)
                            .placeholder(R.drawable.no_photos)
                            .into(binding.artImage);
                    binding.promptTextView.setText(artTitle);

                    binding.artConstraint.setVisibility(View.VISIBLE);

                    progressDialog.dismiss();
                    Toast.makeText(getContext(), "Art Generated Successfully", Toast.LENGTH_SHORT).show();
                    binding.myArtsEditText.setText("");

                    credits -= 2;
                    editor.putInt("credits", credits);
                    editor.apply();
                    binding.totalArtsText.setText("Remaining Credits: " + credits);

                }
            }

            @Override
            public void onFailure(Call<OpenAiResponse> call, Throwable t) {
                // Show the error message in the TextView
//                respnseText.setText(t.getMessage());
            }
        });

    }

    private void downloadImage() {

        Thread thread = new Thread() {
            @Override
            public synchronized void start() {
                super.start();

                try {
                    sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        thread.start();

        bitmapDrawable = (BitmapDrawable) binding.artImage.getDrawable();
//        bitmapDrawable.getBitmap();
        bitmap = bitmapDrawable.getBitmap();

        FileOutputStream fileOutputStream = null;

        File path = Environment.getExternalStorageDirectory();
        File directory = new File(path.getAbsolutePath() + "/Download");
        directory.mkdir();

        long milliSec = System.currentTimeMillis();
        String fileName = String.format("picasso_art_" + milliSec + ".png");
        File outFile = new File(directory, fileName);

        Toast.makeText(getContext(), "Image downloaded successfully", Toast.LENGTH_SHORT).show();


        try {
            fileOutputStream = new FileOutputStream(outFile);
            if (bitmap != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
            }
            fileOutputStream.flush();
            fileOutputStream.close();

            Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            intent.setData(Uri.fromFile(outFile));
            getContext().sendBroadcast(intent);

        } catch (IOException e) {
            e.getStackTrace();
        }

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}