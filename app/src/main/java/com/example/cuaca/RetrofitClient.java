package com.example.cuaca;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static Retrofit retrofit;

    public static BmkgApiService getService() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api.bmkg.go.id/")
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit.create(BmkgApiService.class);
    }
}
