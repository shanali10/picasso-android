package com.samaitech.picasso.ChatClient;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OpenAiApi {

    @POST("/v1/images/generations")
    Call<OpenAiResponse> completeText(@Body RequestBody request);
}
