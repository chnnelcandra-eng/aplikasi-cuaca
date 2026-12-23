package com.example.cuaca;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String ADM4 = "35.78.03.1003";

    private TextView tvWilayah;
    private RecyclerView rv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvWilayah = findViewById(R.id.tvWilayah);
        rv = findViewById(R.id.rvCuaca);

        rv.setLayoutManager(new LinearLayoutManager(this));

        loadCuaca();
    }

    private void loadCuaca() {

        RetrofitClient.getService()
                .getCuaca(ADM4)
                .enqueue(new Callback<WeatherResponse>() {

                    @Override
                    public void onResponse(
                            Call<WeatherResponse> call,
                            Response<WeatherResponse> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().data != null
                                && !response.body().data.isEmpty()) {

                            WeatherResponse weather = response.body();

                            WeatherResponse.Lokasi lokasi = weather.lokasi;

                            tvWilayah.setText(
                                    lokasi.desa + ", "
                                            + lokasi.kecamatan + ", "
                                            + lokasi.kotkab
                            );

                            List<WeatherResponse.Cuaca> semua =
                                    new ArrayList<>();

                            for (List<WeatherResponse.Cuaca> hari
                                    : weather.data.get(0).cuaca) {

                                semua.addAll(hari);
                            }

                            rv.setAdapter(
                                    new CuacaAdapter(
                                            MainActivity.this,
                                            semua
                                    )
                            );

                        } else {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Gagal memuat data: HTTP "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<WeatherResponse> call,
                            Throwable t) {

                        Toast.makeText(
                                MainActivity.this,
                                "Error koneksi: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
