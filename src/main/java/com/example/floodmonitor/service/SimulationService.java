package com.example.floodmonitor.service;

import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.Status;
import com.example.floodmonitor.model.WarningLevel;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@Service
public class SimulationService {

    private static final String[] STATION_NAMES = {
        "Station Vienna", "Station Linz", "Station Salzburg",
        "Station Graz", "Station Innsbruck"
    };

    private final Random random = new Random();

    private final List<Station> stations = generateStations();
    private final Map<String, Deque<Station>> stationHistory = initializeStationHistory();

    private static final int MAX_HISTORY_PER_STATION = 1000;

    private Map<String, Deque<Station>> initializeStationHistory() {
        Map<String, Deque<Station>> history = new HashMap<>();
        for (Station station : stations) {
            Deque<Station> measurements = new ArrayDeque<>();
            measurements.addLast(copyStation(station));
            history.put(station.getId(), measurements);
        }
        return history;
    }

    private Station copyStation(Station station) {
        return new Station(
                station.getId(),
                station.getStationName(),
                station.getTimestamp(),
                station.getWaterLevel(),
                station.getWaterTemperature(),
                station.getUnit(),
                station.getWaterflow(),
                station.getDischarge(),
                station.getBatteryLevel(),
                station.getPrecipitation(),
                station.getStatus(),
                station.getWarningLevel()
        );
    }

    private void recordMeasurement(Station station) {
        Deque<Station> measurements = stationHistory.computeIfAbsent(
                station.getId(), key -> new ArrayDeque<>()
        );
        synchronized (measurements) {
            measurements.addLast(copyStation(station));
            if (measurements.size() > MAX_HISTORY_PER_STATION) {
                measurements.removeFirst();
            }
        }
    }

    public List<Station> generateStations() {
        List<Station> stations = new ArrayList<>();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        for (int i = 0; i < STATION_NAMES.length; i++) {
            Station station = new Station();

            station.setId(String.valueOf(i + 1));
            station.setStationName(STATION_NAMES[i]);
            station.setTimestamp(timestamp);

            station.setWaterLevel(
                    Math.round((0.5 + random.nextDouble() * 4.5) * 100.0) / 100.0
            );

            station.setWaterTemperature(
                    Math.round((4.0 + random.nextDouble() * 16.0) * 10.0) / 10.0
            );

            station.setUnit("m");

            station.setWaterflow(
                    Math.round(random.nextDouble() * 10.0 * 100.0) / 100.0
            );

            station.setDischarge(
                    Math.round(random.nextDouble() * 5.0 * 100.0) / 100.0
            );

            station.setBatteryLevel(
                    Math.round((70.0 + random.nextDouble() * 30.0) * 10.0) / 10.0
            );

            station.setPrecipitation(
                    Math.round(random.nextDouble() * 20.0 * 10.0) / 10.0
            );

            station.setStatus(Status.ACTIVE);

            station.setWarningLevel(WarningLevel.NORMAL);

            stations.add(station);
        }

        return stations;
    }

    @Scheduled(fixedRate = 500)
    public List<Station> simulateStations() {
        for (Station station : stations) {

            // Deaktivierte oder ausgefallene Stationen überspringen
            if (station.getStatus() == Status.INACTIVE ||
                    station.getStatus() == Status.FAILED) {
                continue;
            }

            // Zeitstempel aktualisieren
            station.setTimestamp(
                    LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            );

            // Akkustand zwischen 0 und 100 halten
            double batteryLevel = station.getBatteryLevel() - 0.1;
            batteryLevel = Math.max(0, Math.min(100, batteryLevel));
            station.setBatteryLevel(batteryLevel);

            // 5. Bei niedrigem Akkustand eventuell Wartung erforderlich
            if (batteryLevel < 10) {
                station.setStatus(Status.MAINTENANCE);
                continue;
            }

            // Wasserstand abhängig vom Niederschlag verändern
            double waterLevel = station.getWaterLevel();

            // Kleine, kontinuierliche Schwankungen
            waterLevel += (random.nextDouble() * 2 - 1) * 0.01;

            // Starker Niederschlag erhöht den Wasserstand tendenziell
            if (station.getPrecipitation() > 10) {
                waterLevel += 0.05;
            }

            // Wasserstand darf nicht negativ sein
            waterLevel = Math.max(0, waterLevel);
            station.setWaterLevel(waterLevel);

            // Höherer Wasserstand bedeutet höhere Durchflussmenge
            station.setWaterflow(waterLevel * 2);

            // Wassertemperatur leicht verändern
            double temperature = station.getWaterTemperature();
            temperature += (random.nextDouble() * 2 - 1) * 0.01;
            station.setWaterTemperature(temperature);

            recordMeasurement(station);
        }

        return stations;
    }

    public List<Station> addStation(Station station) {
        if (station != null) {
            stations.add(station);
            Deque<Station> measurements = new ArrayDeque<>();
            measurements.addLast(copyStation(station));
            stationHistory.put(station.getId(), measurements);
        };
        return stations;
    }

    public Optional<Station> getStationById(String id) {
        return stations.stream()
            .filter(s -> s.getId().equals(id))
            .findFirst();
    }

    public Optional<List<Station>> getStationHistoricalData(String id) {
        if (getStationById(id).isEmpty()) {
            return Optional.empty();
        }

        Deque<Station> measurements = stationHistory.get(id);
        synchronized (measurements) {
            return Optional.of(
                    measurements.stream()
                            .map(this::copyStation)
                            .toList()
            );
        }
    }
    public Integer getStationsCount() {
        return STATION_NAMES.length;
    }
    public List<Station> getAllStations() {
        return stations;
    }
    public void updateWarningLevel(Station station) {
        WarningLevel warningLevel = WarningLevel.NORMAL;

        if (station.getWaterLevel() >= 4.5 ||
                station.getBatteryLevel() < 10 ||
                station.getWaterflow() >= 8) {

            warningLevel = WarningLevel.CRITICAL;

        } else if (station.getWaterLevel() >= 3.5 ||
                station.getBatteryLevel() < 20 ||
                station.getWaterflow() >= 5) {

            warningLevel = WarningLevel.WARNING;
        }

        station.setWarningLevel(warningLevel);
    }
}