package com.contacts.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 天气控制器
 * 代理 wttr.in 免费天气API，通过经纬度获取真实天气数据
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeatherController.class);

    /** wttr.in 坐标格式: lat,lon */
    private static final String WEATHER_API_URL = "https://wttr.in/%s,%s?format=j1";

    /** Nominatim 逆地理编码（OpenStreetMap，免费无需Key） */
    private static final String GEOCODE_API_URL =
        "https://nominatim.openstreetmap.org/reverse?lat=%s&lon=%s&format=json&accept-language=zh";

    /**
     * 根据经纬度获取实际地址名称
     */
    @GetMapping("/location")
    public String getLocation(@RequestParam double lat, @RequestParam double lon) {
        try {
            String apiUrl = String.format(GEOCODE_API_URL, lat, lon);
            LOGGER.info("逆地理编码请求, lat: {}, lon: {}", lat, lon);

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "ContactsApp/1.0");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                LOGGER.error("逆地理编码返回错误, code: {}", responseCode);
                return "{\"name\":\"\"}";
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            // 解析 Nominatim 响应，提取简洁地址名
            String raw = response.toString();
            String name = parseLocationName(raw);
            LOGGER.info("逆地理编码成功, name: {}", name);
            return "{\"name\":\"" + name + "\"}";
        } catch (Exception e) {
            LOGGER.error("逆地理编码异常", e);
            return "{\"name\":\"\"}";
        }
    }

    /** 从 Nominatim JSON 中提取省市/城市名 */
    private String parseLocationName(String json) {
        try {
            // 简单字符串解析，避免引入JSON库
            String city = extractJsonString(json, "city");
            String province = extractJsonString(json, "province");
            String state = extractJsonString(json, "state");
            String town = extractJsonString(json, "town");
            String village = extractJsonString(json, "village");

            // 优先用 city/town/village，加上 province/state
            String locality = "";
            if (!city.isEmpty()) locality = city;
            else if (!town.isEmpty()) locality = town;
            else if (!village.isEmpty()) locality = village;

            String region = !province.isEmpty() ? province : state;
            if (!locality.isEmpty() && !region.isEmpty() && !locality.equals(region)) {
                return locality + "，" + region;
            }
            return !locality.isEmpty() ? locality : region;
        } catch (Exception e) {
            return "";
        }
    }

    private String extractJsonString(String json, String key) {
        String searchKey = "\"" + key + "\":\"";
        int start = json.indexOf(searchKey);
        if (start == -1) return "";
        start += searchKey.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "";
        return json.substring(start, end);
    }

    /**
     * 根据经纬度获取3天天气预报
     * @param lat 纬度
     * @param lon 经度
     */
    @GetMapping("/forecast")
    public String getForecast(@RequestParam double lat, @RequestParam double lon) {
        try {
            String apiUrl = String.format(WEATHER_API_URL, lat, lon);
            LOGGER.info("请求天气数据, lat: {}, lon: {}", lat, lon);

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                LOGGER.error("天气API返回错误, code: {}", responseCode);
                return "{\"error\":\"天气服务暂不可用\"}";
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            conn.disconnect();

            LOGGER.info("天气数据获取成功, lat: {}, lon: {}", lat, lon);
            return response.toString();
        } catch (Exception e) {
            LOGGER.error("获取天气数据异常, lat: {}, lon: {}", lat, lon, e);
            return "{\"error\":\"天气服务暂不可用: " + e.getMessage() + "\"}";
        }
    }
}
