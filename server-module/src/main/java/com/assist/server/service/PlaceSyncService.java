package com.assist.server.service;

import com.assist.server.model.City;
import com.assist.server.model.Place;
import com.assist.server.model.PlaceType;
import com.assist.server.model.dto.osm.OsmElement;
import com.assist.server.model.dto.osm.OsmResponse;
import com.assist.server.repo.CityRepository;
import com.assist.server.repo.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PlaceSyncService {

    private final PlaceRepository placeRepository;
    private final CityRepository cityRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    //Місто -> Область(OSM)
    private static final Map<String, String> CITY_TO_REGION = new HashMap<>();
    static {
        CITY_TO_REGION.put("Ужгород", "Закарпатська область");
        CITY_TO_REGION.put("Луцьк", "Волинська область");
        CITY_TO_REGION.put("Дніпро", "Дніпропетровська область");
        CITY_TO_REGION.put("Кропивницький", "Кіровоградська область");
        CITY_TO_REGION.put("Запоріжжя", "Запорізька область");
        CITY_TO_REGION.put("Одеса", "Одеська область");
        CITY_TO_REGION.put("Харків", "Харківська область");
        CITY_TO_REGION.put("Херсон", "Херсонська область");
        CITY_TO_REGION.put("Миколаїв", "Миколаївська область");
        CITY_TO_REGION.put("Полтава", "Полтавська область");
        CITY_TO_REGION.put("Чернігів", "Чернігівська область");
        CITY_TO_REGION.put("Суми", "Сумська область");
        CITY_TO_REGION.put("Житомир", "Житомирська область");
        CITY_TO_REGION.put("Вінниця", "Вінницька область");
        CITY_TO_REGION.put("Черкаси", "Черкаська область");
        CITY_TO_REGION.put("Хмельницький", "Хмельницька область");
        CITY_TO_REGION.put("Тернопіль", "Тернопільська область");
        CITY_TO_REGION.put("Рівне", "Рівненська область");
        CITY_TO_REGION.put("Чернівці", "Чернівецька область");
        CITY_TO_REGION.put("Івано-Франківськ", "Івано-Франківська область");
        CITY_TO_REGION.put("Львів", "Львівська область");
        CITY_TO_REGION.put("Київ", "Київська область");
    }

    @Transactional
    public int syncAllPlaces() {
        System.out.println(">>>ПОЧАТОК СИНХРОНІЗАЦІЇ ОБ'ЄКТІВ...");
        LocalDateTime syncTime = LocalDateTime.now();
        List<City> cities = cityRepository.findAll();
        int totalSaved = 0;

        for (City city : cities) {
            Set<String> searchAreas = new HashSet<>();

            if (CITY_TO_REGION.containsKey(city.getName())) {
                searchAreas.add(CITY_TO_REGION.get(city.getName()));
            }

            if ("Київ".equalsIgnoreCase(city.getName())) {
                searchAreas.add("Київ");
            }

            System.out.println("Обробка міста: " + city.getName() + " -> шукаємо в: " + searchAreas);

            for (String area : searchAreas) {
                totalSaved += fetchAndSave(city, area, PlaceType.SHELTER, syncTime);
                totalSaved += fetchAndSave(city, area, PlaceType.PHARMACY, syncTime);
                totalSaved += fetchAndSave(city, area, PlaceType.HOSPITAL, syncTime);

                try { Thread.sleep(2000); } catch (InterruptedException e) {}
            }

            placeRepository.deleteByCityAndLastSyncedBefore(city, syncTime);
        }

        System.out.println(">>>СИНХРОНІЗАЦІЯ ЗАВЕРШЕНА. Всього оновлено: " + totalSaved);
        return totalSaved;
    }

    private int fetchAndSave(City city, String areaName, PlaceType type, LocalDateTime syncTime) {
        String filterQuery = getOverpassFilter(type);
        if (filterQuery.isEmpty()) return 0;

        // Формуємо запит до Overpass API
        // area[name="..."][admin_level="4"] - це пошук області
        String query = String.format(
                "[out:json][timeout:90];" +
                        "area[\"name\"=\"%s\"][\"admin_level\"=\"4\"]->.searchArea;" +
                        "%s" +
                        "out center;",
                areaName, filterQuery
        );

        try {
            URI uri = UriComponentsBuilder.fromUriString("https://overpass-api.de/api/interpreter")
                    .queryParam("data", query)
                    .build()
                    .encode()
                    .toUri();

            OsmResponse response = restTemplate.getForObject(uri, OsmResponse.class);

            if (response != null && response.getElements() != null) {
                int count = 0;
                for (OsmElement el : response.getElements()) {

                    if (isJunk(el, type)) continue;

                    Place p = placeRepository.findByOsmId(el.getId()).orElse(new Place());
                    p.setOsmId(el.getId());
                    p.setCity(city);
                    p.setType(type);
                    p.setLastSynced(syncTime);
                    p.setLat(el.getActualLat());
                    p.setLng(el.getActualLon());

                    String nameUk = el.getTags().get("name:uk");
                    String name = el.getTags().get("name");
                    p.setName((nameUk != null) ? nameUk : (name != null ? name : getDefaultName(type)));

                    String street = el.getTags().getOrDefault("addr:street", el.getTags().get("addr:street:uk"));
                    String house = el.getTags().get("addr:housenumber");
                    if (street != null && house != null) {
                        p.setAddress(street + ", " + house);
                    } else {
                        p.setAddress("Адреса на мапі");
                    }

                    placeRepository.save(p);
                    count++;
                }
                System.out.println("   + " + count + " об'єктів (" + type + ") з " + areaName);
                return count;
            }
        } catch (Exception e) {
            System.err.println("!!! Помилка завантаження (" + areaName + " - " + type + "): " + e.getMessage());
        }
        return 0;
    }

    //ФІЛЬТРИ ЗАПИТІВ
    private String getOverpassFilter(PlaceType type) {
        return switch (type) {
            case SHELTER -> """
                (
                  node["amenity"="shelter"]["shelter_type"!~"public_transport|picnic_shelter|bicycle_parking|gazebo|lean_to"](area.searchArea);
                  way["amenity"="shelter"]["shelter_type"!~"public_transport|picnic_shelter|bicycle_parking|gazebo|lean_to"](area.searchArea);
                  rel["amenity"="shelter"]["shelter_type"!~"public_transport|picnic_shelter|bicycle_parking|gazebo|lean_to"](area.searchArea);
                  
                  node["building"~"bunker|bomb_shelter"](area.searchArea);
                  way["building"~"bunker|bomb_shelter"](area.searchArea);
                );
                """;
            case HOSPITAL -> """
                (
                  node["amenity"~"hospital|clinic"]["healthcare"!="veterinary"]["veterinary"!="yes"](area.searchArea);
                  way["amenity"~"hospital|clinic"]["healthcare"!="veterinary"]["veterinary"!="yes"](area.searchArea);
                  rel["amenity"~"hospital|clinic"]["healthcare"!="veterinary"]["veterinary"!="yes"](area.searchArea);
                );
                """;
            case PHARMACY -> """
                (
                  node["amenity"="pharmacy"]["healthcare"!="veterinary"](area.searchArea);
                  way["amenity"="pharmacy"]["healthcare"!="veterinary"](area.searchArea);
                  rel["amenity"="pharmacy"]["healthcare"!="veterinary"](area.searchArea);
                );
                """;
            default -> "";
        };
    }

    private boolean isJunk(OsmElement el, PlaceType type) {
        Map<String, String> tags = el.getTags();
        if (tags == null) return true;

        String name = (tags.getOrDefault("name", "") + " " + tags.getOrDefault("name:uk", "")).toLowerCase();

        if (type == PlaceType.PHARMACY || type == PlaceType.HOSPITAL) {
            if (tags.containsKey("veterinary")) return true;
            if ("veterinary".equals(tags.get("healthcare"))) return true;
            if (name.contains("вет") || name.contains("зоо") || name.contains("тварин")) return true;
        }

        if (type == PlaceType.SHELTER) {
            String access = tags.get("access");
            return "private".equals(access) || "no".equals(access);
        }

        return false;
    }

    private String getDefaultName(PlaceType type) {
        return switch (type) {
            case SHELTER -> "Укриття";
            case PHARMACY -> "Аптека";
            case HOSPITAL -> "Медичний заклад";
            default -> "Об'єкт";
        };
    }
}
