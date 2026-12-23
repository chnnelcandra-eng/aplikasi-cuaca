
package com.example.cuaca;

import java.util.List;

public class WeatherResponse {

    public Lokasi lokasi;
    public List<Data> data;

    public static class Lokasi {
        public String desa;
        public String kecamatan;
        public String kotkab;
        public String provinsi;
    }

    public static class Data {
        public List<List<Cuaca>> cuaca;
    }

    public static class Cuaca {
        public String local_datetime;
        public String weather_desc;
        public String image;

        public int t;
        public int hu;
    }
}
