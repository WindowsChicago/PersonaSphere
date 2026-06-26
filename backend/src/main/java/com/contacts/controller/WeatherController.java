package com.contacts.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 天气控制器 — 高德开放平台天气API
 * 官方链路：IP定位获取城市编码 → 天气查询
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private static final Logger LOGGER = LoggerFactory.getLogger(WeatherController.class);

    @Value("${amap.key}")
    private String amapKey;

    private static final String AMAP_IP_URL = "https://restapi.amap.com/v3/ip";
    private static final String AMAP_WEATHER_URL = "https://restapi.amap.com/v3/weather/weatherInfo";
    private static final String AMAP_INPUT_TIPS_URL = "https://restapi.amap.com/v3/assistant/inputtips";

    // ──────────── 通用 HTTP GET（含错误响应体）────────────
    private String httpGet(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "ContactsApp/1.0");

        int code = conn.getResponseCode();
        // 读取响应（成功或错误流）
        java.io.InputStream stream = (code >= 200 && code < 300)
                ? conn.getInputStream() : conn.getErrorStream();
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        conn.disconnect();

        if (code != 200) {
            throw new RuntimeException("HTTP " + code + ": " + sb.toString());
        }
        return sb.toString();
    }

    // ──────────── JSON 工具 ────────────
    private String extractStr(String json, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.indexOf(k);
        if (s == -1) return "";
        s += k.length();
        int e = json.indexOf("\"", s);
        if (e == -1) return "";
        return json.substring(s, e);
    }

    /** 从指定位置开始提取字段值（用于多次提取同一JSON块） */
    private String extractStrFrom(String json, int fromIndex, String key) {
        String k = "\"" + key + "\":\"";
        int s = json.indexOf(k, fromIndex);
        if (s == -1) return "";
        s += k.length();
        int e = json.indexOf("\"", s);
        if (e == -1) return "";
        return json.substring(s, e);
    }

    // ──────────── IP定位 → 城市名 + adcode ────────────
    private String[] ipLocation() {
        try {
            String url = AMAP_IP_URL + "?key=" + amapKey;
            LOGGER.info("高德IP定位请求: {}", url);
            String resp = httpGet(url);

            if (resp.contains("\"status\":\"0\"")) {
                String info = extractStr(resp, "info");
                String infocode = extractStr(resp, "infocode");
                LOGGER.error("高德IP定位失败: info={}, infocode={}", info, infocode);
                return new String[]{"", ""};
            }

            String province = extractStr(resp, "province");
            String city = extractStr(resp, "city");
            String adcode = extractStr(resp, "adcode");

            String cityName = (!city.isEmpty() && !city.equals("[]")) ? city : province;
            LOGGER.info("IP定位成功: city={}, adcode={}", cityName, adcode);
            return new String[]{cityName, adcode};
        } catch (Exception e) {
            LOGGER.error("IP定位异常: {}", e.getMessage());
            return new String[]{"", ""};
        }
    }

    // ──────────── 获取城市名称 ────────────
    @GetMapping("/location")
    public String getLocation() {
        String[] result = ipLocation();
        return "{\"name\":\"" + escapeJson(result[0]) + "\"}";
    }

    // ──────────── 城市搜索（高德输入提示）────────────
    @GetMapping("/searchCity")
    public String searchCity(@RequestParam String keywords) {
        try {
            String url = AMAP_INPUT_TIPS_URL + "?key=" + amapKey
                    + "&keywords=" + java.net.URLEncoder.encode(keywords, "UTF-8")
                    + "&type=02";  // 02=城市
            LOGGER.info("高德城市搜索: keywords={}", keywords);
            String resp = httpGet(url);
            if (resp.contains("\"status\":\"0\"")) {
                LOGGER.error("高德城市搜索失败");
                return "{\"tips\":[]}";
            }
            // 只提取 name、district、adcode 字段
            StringBuilder json = new StringBuilder();
            json.append("{\"tips\":[");
            int pos = 0;
            int count = 0;
            while ((pos = resp.indexOf("\"name\":\"", pos)) != -1 && count < 10) {
                String name = extractStrFrom(resp, pos, "name");
                String district = extractStrFrom(resp, pos, "district");
                String adcode = extractStrFrom(resp, pos, "adcode");
                if (!name.isEmpty() && !adcode.isEmpty()) {
                    if (count > 0) json.append(",");
                    json.append("{\"name\":\"").append(escapeJson(name)).append("\",");
                    json.append("\"district\":\"").append(escapeJson(district)).append("\",");
                    json.append("\"adcode\":\"").append(escapeJson(adcode)).append("\"}");
                    count++;
                }
                pos = resp.indexOf("}", pos) + 1;
            }
            json.append("]}");
            return json.toString();
        } catch (Exception e) {
            LOGGER.error("城市搜索异常: {}", e.getMessage());
            return "{\"tips\":[]}";
        }
    }

    // ──────────── 获取天气预报 ────────────
    @GetMapping("/forecast")
    public String getForecast(@RequestParam(required = false) String city) {
        try {
            String ipCityName = "";   // IP定位原始名称（可能是区/县）
            String adcode;

            if (city != null && !city.isEmpty()) {
                // 使用用户指定的城市编码
                adcode = city;
                LOGGER.info("使用指定城市 adcode={}", adcode);
            } else {
                // IP定位获取 adcode + 城市名
                String[] geo = ipLocation();
                ipCityName = geo[0];
                adcode = geo[1];
            }

            if (adcode.isEmpty()) {
                LOGGER.error("IP定位获取adcode失败");
                return "{\"error\":\"无法定位当前城市，请检查API Key是否已开通IP定位服务\"}";
            }

            // 2. 调用天气 API
            String resp = tryWeatherApi(adcode);
            if (resp == null) {
                return "{\"error\":\"天气服务暂不可用\"}";
            }

            // 3. 解析 forecasts[0].casts[]
            int forecastsStart = resp.indexOf("\"forecasts\"");
            if (forecastsStart == -1) {
                LOGGER.error("天气响应无forecasts: {}", resp.substring(0, Math.min(300, resp.length())));
                return "{\"error\":\"天气数据解析失败\"}";
            }
            String cityFromApi = extractStr(resp.substring(0, Math.min(resp.length(), 300)), "city");
            // 显示名：天气API返回的市级名为准，IP定位名保留给前端拼接
            String displayCity = (!cityFromApi.isEmpty()) ? cityFromApi : ipCityName;

            int castsStart = resp.indexOf("\"casts\"", forecastsStart);
            if (castsStart == -1) {
                return "{\"error\":\"无预报数据\"}";
            }

            // 4. 构建简化 JSON（ipCity 仅自动定位时有值，供前端显示完整地址）
            StringBuilder json = new StringBuilder();
            json.append("{\"city\":\"").append(escapeJson(displayCity))
                .append("\",\"ipCity\":\"").append(escapeJson(ipCityName)).append("\",\"forecast\":[");

            int pos = castsStart;
            int count = 0;
            while ((pos = resp.indexOf("\"date\":\"", pos)) != -1 && count < 4) {
                pos += 8;
                int dateEnd = resp.indexOf("\"", pos);
                String date = resp.substring(pos, dateEnd);

                String dayWeather = extractBlockStr(resp, dateEnd, "dayweather");
                String nightWeather = extractBlockStr(resp, dateEnd, "nightweather");
                String dayTemp = extractBlockStr(resp, dateEnd, "daytemp");
                String nightTemp = extractBlockStr(resp, dateEnd, "nighttemp");
                String dayWind = extractBlockStr(resp, dateEnd, "daywind");
                String nightWind = extractBlockStr(resp, dateEnd, "nightwind");
                String dayPower = extractBlockStr(resp, dateEnd, "daypower");
                String nightPower = extractBlockStr(resp, dateEnd, "nightpower");
                String week = extractBlockStr(resp, dateEnd, "week");

                if (count > 0) json.append(",");
                json.append("{");
                json.append("\"date\":\"").append(date).append("\",");
                json.append("\"week\":\"").append(week).append("\",");
                json.append("\"dayDesc\":\"").append(dayWeather).append("\",");
                json.append("\"nightDesc\":\"").append(nightWeather).append("\",");
                json.append("\"dayTemp\":").append(dayTemp.isEmpty() ? "0" : dayTemp).append(",");
                json.append("\"nightTemp\":").append(nightTemp.isEmpty() ? "0" : nightTemp).append(",");
                json.append("\"dayWind\":\"").append(dayWind).append("\",");
                json.append("\"nightWind\":\"").append(nightWind).append("\",");
                json.append("\"dayPower\":\"").append(dayPower).append("\",");
                json.append("\"nightPower\":\"").append(nightPower).append("\"");
                json.append("}");

                count++;
            }
            json.append("]}");
            LOGGER.info("天气获取成功, city: {}, ipCity: {}, days: {}", displayCity, ipCityName, count);
            return json.toString();

        } catch (Exception e) {
            LOGGER.error("获取天气异常", e);
            return "{\"error\":\"天气服务暂不可用\"}";
        }
    }

    private String tryWeatherApi(String adcode) {
        try {
            String url = AMAP_WEATHER_URL + "?key=" + amapKey
                    + "&city=" + adcode
                    + "&extensions=all";
            LOGGER.info("高德天气请求: {}", url);
            String resp = httpGet(url);
            if (resp.contains("\"status\":\"0\"")) {
                String info = extractStr(resp, "info");
                LOGGER.error("高德天气API失败: info={}", info);
                return null;
            }
            return resp;
        } catch (Exception e) {
            LOGGER.error("高德天气API异常: {}", e.getMessage());
            return null;
        }
    }

    private String extractBlockStr(String json, int fromIndex, String key) {
        String search = "\"" + key + "\":\"";
        int s = json.indexOf(search, fromIndex);
        if (s == -1) {
            search = "\"" + key + "\":";
            s = json.indexOf(search, fromIndex);
            if (s == -1) return "";
            s += search.length();
            int e = json.indexOf(",", s);
            if (e == -1) e = json.indexOf("}", s);
            if (e == -1) return "";
            return json.substring(s, e).trim().replace("\"", "");
        }
        s += search.length();
        int e = json.indexOf("\"", s);
        if (e == -1) return "";
        return json.substring(s, e);
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
