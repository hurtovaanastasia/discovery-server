package com.example.weather.controller;

import com.example.weather.cache.WeatherCache;
import com.example.weather.model.Main;
import com.example.weather.model.Root;
import org.hibernate.cache.spi.entry.CacheEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
public class WeatherController {

    @Autowired
    private RestTemplate restTemplate;
    @Value("${appid}")
    private String appId;
    @Value("${url.weather}")
    private String urlWeather;
    @Autowired
    private WeatherCache weatherCache;

    @GetMapping("/weather")
    public Map<String, Object> getWeather(@RequestParam String lat, @RequestParam String lon) {
        String cacheKey = lat + "-" + lon;

        String request = String.format("%s?lat=%s&lon=%s&units=metric&appid=%s",
                urlWeather, lat, lon, appId);

        try {
            Root weatherData = restTemplate.getForObject(request, Root.class);
            Main mainData = weatherData != null ? weatherData.getMain() : null;

            Map<String, Object> response = new HashMap<>();
            if (mainData != null) {
                response.put("temp", mainData.getTemp());
                response.put("feels_like", mainData.getFeels_like());
                response.put("temp_min", mainData.getTemp_min());
                response.put("temp_max", mainData.getTemp_max());
                response.put("pressure", mainData.getPressure());
                response.put("humidity", mainData.getHumidity());
                response.put("sea_level", mainData.getSea_level());
                response.put("grnd_level", mainData.getGrnd_level());
            }


            return response;

        } catch (Exception e) {
            return new HashMap<>();
        }
    }
}
