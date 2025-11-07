package aplikasicekcuaca;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 *
 * @author azril
 */
public class WeatherService {
    private static final String API_KEY = "9c33575d20eb4b00846cd272a25f56ab";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather?q=";
    public Map<String, String> getWeatherData(String lokasi) {
        Map<String, String> weatherData = new HashMap<>();

        String urlString = BASE_URL + lokasi + "&appid=" + API_KEY + "&units=metric";
        
        String jsonString = "";
        HttpURLConnection conn = null;
        BufferedReader rd = null;

        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            if (conn.getResponseCode() == 200) {
                rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = rd.readLine()) != null) {
                    result.append(line);
                }
                jsonString = result.toString();
            } else {
                weatherData.put("error", "Kota tidak ditemukan atau API Key salah.");
                return weatherData;
            }
        } catch (IOException e) {
            e.printStackTrace();
            weatherData.put("error", "Gagal terhubung ke server cuaca.");
            return weatherData;
        } finally {
            if (rd != null) {
                try { rd.close(); } catch (IOException e) { e.printStackTrace(); }
            }
            if (conn != null) {
                conn.disconnect();
            }
        }

        if (jsonString.isEmpty()) {
            weatherData.put("error", "Data kosong diterima dari server.");
            return weatherData;
        }

        try {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(jsonString);

            String namaKota = (String) jsonObject.get("name");

            JSONObject main = (JSONObject) jsonObject.get("main");
            String suhu = String.valueOf(main.get("temp"));

            JSONArray weatherArray = (JSONArray) jsonObject.get("weather");
            JSONObject weather = (JSONObject) weatherArray.get(0);
            String kondisi = (String) weather.get("description");            
            String iconCode = (String) weather.get("main"); 

            weatherData.put("kota", namaKota);
            weatherData.put("suhu", suhu);
            weatherData.put("kondisi", kondisi);
            weatherData.put("icon", iconCode);

        } catch (ParseException e) {
            e.printStackTrace();
            weatherData.put("error", "Gagal mem-parsing data (JSON tidak valid).");
        } catch (Exception e) {
            e.printStackTrace();
            weatherData.put("error", "Struktur data JSON tidak terduga.");
        }

        return weatherData;
    }
}
