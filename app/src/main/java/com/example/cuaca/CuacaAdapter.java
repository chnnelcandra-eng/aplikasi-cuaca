package com.example.cuaca;

import android.content.Context;
import android.graphics.Picture;
import android.graphics.drawable.PictureDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.caverock.androidsvg.SVG;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CuacaAdapter extends RecyclerView.Adapter<CuacaAdapter.VH> {

    private final List<WeatherResponse.Cuaca> list;
    private final Context ctx;

    private static final ExecutorService executor =
            Executors.newFixedThreadPool(4);

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public CuacaAdapter(Context ctx, List<WeatherResponse.Cuaca> list) {
        this.ctx = ctx;
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(ctx)
                .inflate(R.layout.item_cuaca, parent, false);

        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {

        WeatherResponse.Cuaca c = list.get(position);

        holder.tvWaktu.setText(c.local_datetime);
        holder.tvDesc.setText(c.weather_desc);
        holder.tvSuhu.setText(c.t + "°C");
        holder.tvHu.setText("Lembap " + c.hu + "%");

        if (c.image == null || c.image.trim().isEmpty()) {
            holder.img.setImageDrawable(null);
            holder.img.setTag(null);
            return;
        }

        String url = c.image.trim().replace(" ", "%20");

        holder.img.setTag(url);
        holder.img.setImageDrawable(null);

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                URL imageUrl = new URL(url);

                connection = (HttpURLConnection)
                        imageUrl.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestMethod("GET");

                connection.connect();

                if (connection.getResponseCode() == 200) {

                    try (InputStream input =
                                 connection.getInputStream()) {

                        SVG svg = SVG.getFromInputStream(input);

                        Picture picture = svg.renderToPicture();

                        PictureDrawable drawable =
                                new PictureDrawable(picture);

                        mainHandler.post(() -> {

                            if (url.equals(holder.img.getTag())) {
                                holder.img.setImageDrawable(drawable);
                            }
                        });
                    }

                } else {
                    Log.e("CUACA_IMAGE",
                            "HTTP Error: " + connection.getResponseCode());
                }

            } catch (Exception e) {

                Log.e("CUACA_IMAGE",
                        "Gagal memuat SVG: " + url, e);

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView tvWaktu, tvDesc, tvSuhu, tvHu;
        ImageView img;

        VH(@NonNull View view) {
            super(view);

            tvWaktu = view.findViewById(R.id.tvWaktu);
            tvDesc = view.findViewById(R.id.tvDesc);
            tvSuhu = view.findViewById(R.id.tvSuhu);
            tvHu = view.findViewById(R.id.tvHu);
            img = view.findViewById(R.id.imgCuaca);
        }
    }
}
