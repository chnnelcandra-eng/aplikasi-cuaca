package com.example.cuaca;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface BmkgApiService {

    @GET("publik/prakiraan-cuaca")
    Call<WeatherResponse> getCuaca(
            @Query("adm4") String adm4
    );
}
