package API;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.util.*;

public class HourlyAPI {
    private static final String ACCU_API_KEY = System.getenv("ACCUWEATHER_API_KEY") != null
            ? System.getenv("ACCUWEATHER_API_KEY")
            : "VOrjsNcASF02kG1tzKE3pA72QVSloW1d";
    private static final String OWM_API_KEY = "fc980b8bd67eeeaafa2ed2bc4af6251f";

    public static List<Map<String, String>> getHourlyWeather(String cityName) throws Exception {
        try {
            String locationKey = getLocationKey(cityName);
            return fetchHourlyForecast(locationKey);
        } catch (Exception accuEx) {
            System.err.println("AccuWeather hourly failed for '" + cityName + "' (" + accuEx.getMessage() + "); falling back to OpenWeatherMap 3-hour forecast.");
            return getHourlyFromOpenWeather(cityName);
        }
    }

    public static List<Map<String, String>> getHourlyWeatherByCoords(double lat, double lon) throws Exception {
        try {
            String locationKey = getLocationKeyByCoords(lat, lon);
            return fetchHourlyForecast(locationKey);
        } catch (Exception accuEx) {
            System.err.println("AccuWeather hourly failed for coords (" + lat + "," + lon + ") (" + accuEx.getMessage() + "); falling back to OpenWeatherMap 3-hour forecast.");
            return getHourlyFromOpenWeatherByCoords(lat, lon);
        }
    }

    // Fallback: OpenWeatherMap 5-day / 3-hour forecast (next 12 entries = 36 hours)
    private static List<Map<String, String>> getHourlyFromOpenWeather(String cityName) throws Exception {
        String apiUrl = "https://api.openweathermap.org/data/2.5/forecast?q="
                + URLEncoder.encode(cityName, "UTF-8")
                + "&appid=" + OWM_API_KEY + "&units=metric&cnt=12";
        return fetchOwmHourly(apiUrl);
    }

    private static List<Map<String, String>> getHourlyFromOpenWeatherByCoords(double lat, double lon) throws Exception {
        String apiUrl = "https://api.openweathermap.org/data/2.5/forecast?lat=" + lat
                + "&lon=" + lon + "&appid=" + OWM_API_KEY + "&units=metric&cnt=12";
        return fetchOwmHourly(apiUrl);
    }

    private static List<Map<String, String>> fetchOwmHourly(String apiUrl) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (conn.getResponseCode() != 200) {
            handleApiError(conn, "OpenWeatherMap Hourly Fallback API");
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
        }

        JSONObject root = new JSONObject(content.toString());
        JSONArray list = root.getJSONArray("list");
        List<Map<String, String>> hourlyData = new ArrayList<>();

        for (int i = 0; i < list.length(); i++) {
            JSONObject obj = list.getJSONObject(i);
            JSONObject main = obj.getJSONObject("main");
            JSONObject weather = obj.getJSONArray("weather").getJSONObject(0);

            String dtTxt = obj.getString("dt_txt"); // yyyy-MM-dd HH:mm:ss
            String hour = dtTxt.substring(11, 16);
            String owmIcon = weather.getString("icon");
            int popPercent = (int) Math.round(obj.optDouble("pop", 0.0) * 100);

            Map<String, String> hourInfo = new HashMap<>();
            hourInfo.put("time", hour);
            hourInfo.put("icon", owmIcon);
            hourInfo.put("iconUrl", "https://openweathermap.org/img/wn/" + owmIcon + "@2x.png");
            hourInfo.put("iconPhrase", weather.getString("description"));
            hourInfo.put("temp", String.format("%.0f", main.getDouble("temp")));
            hourInfo.put("precip", String.valueOf(popPercent));

            hourlyData.add(hourInfo);
        }

        return hourlyData;
    }

    // Fetch hourly forecast given an AccuWeather location key
    private static List<Map<String, String>> fetchHourlyForecast(String locationKey) throws Exception {
        String apiUrl = "https://dataservice.accuweather.com/forecasts/v1/hourly/12hour/" +
                locationKey + "?apikey=" + ACCU_API_KEY + "&metric=true";

        HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (conn.getResponseCode() != 200) {
            handleApiError(conn, "Forecast API");
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
        }

        JSONArray jsonArray = new JSONArray(content.toString());
        List<Map<String, String>> hourlyData = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            Map<String, String> hourInfo = new HashMap<>();

            String dateTime = obj.getString("DateTime");
            String hour = dateTime.substring(11, 16);
            int iconNum = obj.getInt("WeatherIcon");
            String paddedIcon = (iconNum < 10 ? "0" : "") + iconNum;

            hourInfo.put("time", hour);
            hourInfo.put("icon", String.valueOf(iconNum));
            hourInfo.put("iconUrl", "https://developer.accuweather.com/sites/default/files/" + paddedIcon + "-s.png");
            hourInfo.put("iconPhrase", obj.getString("IconPhrase"));
            hourInfo.put("temp", String.format("%.0f", obj.getJSONObject("Temperature").getDouble("Value")));
            hourInfo.put("precip", String.valueOf(obj.getInt("PrecipitationProbability")));

            hourlyData.add(hourInfo);
        }

        return hourlyData;
    }

    private static String getLocationKey(String cityName) throws Exception {
        String encodedCity = URLEncoder.encode(cityName, "UTF-8");
        String searchUrl = "https://dataservice.accuweather.com/locations/v1/cities/search?q=" +
                encodedCity + "&apikey=" + ACCU_API_KEY;

        HttpURLConnection conn = (HttpURLConnection) new URL(searchUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (conn.getResponseCode() != 200) {
            handleApiError(conn, "Location Search API");
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
        }

        JSONArray results = new JSONArray(content.toString());
        if (results.length() == 0) {
            throw new Exception("No location found for: '" + cityName + "'");
        }
        return results.getJSONObject(0).getString("Key");
    }

    private static String getLocationKeyByCoords(double lat, double lon) throws Exception {
        String searchUrl = "https://dataservice.accuweather.com/locations/v1/cities/geoposition/search" +
                "?apikey=" + ACCU_API_KEY + "&q=" + lat + "," + lon;

        HttpURLConnection conn = (HttpURLConnection) new URL(searchUrl).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (conn.getResponseCode() != 200) {
            handleApiError(conn, "Geoposition API");
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
        }

        JSONObject result = new JSONObject(content.toString());
        return result.getString("Key");
    }

    private static void handleApiError(HttpURLConnection conn, String apiName) throws IOException {
        StringBuilder errorMsg = new StringBuilder();
        InputStream errStream = conn.getErrorStream();
        if (errStream != null) {
            try (BufferedReader err = new BufferedReader(new InputStreamReader(errStream))) {
                String line;
                while ((line = err.readLine()) != null) {
                    errorMsg.append(line);
                }
            }
        }
        throw new IOException(apiName + " Error (" + conn.getResponseCode() + "): " + conn.getResponseMessage() + " | " + errorMsg.toString());
    }
}
