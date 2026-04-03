package com.samaitech.picasso.ChatClient;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OpenAiResponse {
    @SerializedName("created")
    public long created;
    @SerializedName("data")
    public List<Data> data;

    public OpenAiResponse(long created, List<Data> data) {
        this.created = created;
        this.data = data;
    }


    public class Data {
        @SerializedName("url")
        private String url;

        public String getUrl() {
            return url;
        }

    }
}
