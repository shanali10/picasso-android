package com.samaitech.picasso.ChatClient;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RequestBody {

    @SerializedName("prompt")
    public final String prompt;
    @SerializedName("size")
    public final String size;


    public RequestBody(String prompt, String size) {
        this.prompt = prompt;
        this.size = size;
    }
}
