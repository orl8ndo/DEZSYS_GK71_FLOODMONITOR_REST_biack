package com.example.floodmonitor.service;

import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.Status;
import com.example.floodmonitor.model.WarningLevel;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

    private static final String[] STATION_RIVERS = {
        "Donau", "Donau", "Salzach", "Mur", "Inn"
    };

    private final Random random = new Random();
    @Value("${simulation.enabled:true}")
    private boolean simulationEnabled;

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
        Station copy = new Station(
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
        copy.setRiver(station.getRiver());
        return copy;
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
            station.setRiver(STATION_RIVERS[i]);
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

            updateWarningLevel(station);

            stations.add(station);
        }

        return stations;
    }

    @Scheduled(fixedRate = 1000)
    public List<Station> simulateStations() {
        if (!simulationEnabled) {
            return stations;
        }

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
                updateWarningLevel(station);
                recordMeasurement(station);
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

            updateWarningLevel(station);
            recordMeasurement(station);
        }

        return stations;
    }

    public List<Station> addStation(Station station) {
        if (station == null || station.getId() == null || station.getId().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Station and station ID are required");
        }
        if (getStationById(station.getId()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Station " + station.getId() + " already exists");
        }

        updateWarningLevel(station);
        stations.add(station);
        Deque<Station> measurements = new ArrayDeque<>();
        measurements.addLast(copyStation(station));
        stationHistory.put(station.getId(), measurements);
        return stations;
    }

    public Optional<Station> getStationById(String id) {
        return stations.stream()
            .filter(s -> s.getId().equals(id))
            .findFirst();
    }

    public Optional<List<Station>> getStationHistoricalData(String id) {
        return getStationHistoricalData(id, null, null, null);
    }

    public Optional<List<Station>> getStationHistoricalData(
            String id, String from, String to, Integer limit) {
        if (getStationById(id).isEmpty()) {
            return Optional.empty();
        }

        LocalDateTime fromTime = parseFilterTime(from);
        LocalDateTime toTime = parseFilterTime(to);
        if (fromTime != null && toTime != null && fromTime.isAfter(toTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be before or equal to 'to'");
        }
        if (limit != null && (limit < 1 || limit > MAX_HISTORY_PER_STATION)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "'limit' must be between 1 and " + MAX_HISTORY_PER_STATION
            );
        }

        Deque<Station> measurements = stationHistory.get(id);
        synchronized (measurements) {
            List<Station> matchingMeasurements = measurements.stream()
                    .filter(measurement -> {
                        LocalDateTime timestamp = parseFilterTime(measurement.getTimestamp());
                        return (fromTime == null || !timestamp.isBefore(fromTime))
                                && (toTime == null || !timestamp.isAfter(toTime));
                    })
                    .map(this::copyStation)
                    .toList();

            if (limit != null && matchingMeasurements.size() > limit) {
                matchingMeasurements = matchingMeasurements.subList(
                        matchingMeasurements.size() - limit, matchingMeasurements.size());
            }
            return Optional.of(matchingMeasurements);
        }
    }

    private LocalDateTime parseFilterTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .toLocalDateTime();
        } catch (DateTimeParseException offsetDateTimeException) {
            try {
                return LocalDateTime.parse(value, DateTimeFormatter.ISO_DATE_TIME);
            } catch (DateTimeParseException localDateTimeException) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Date-time filters must be ISO-8601 date-times",
                        localDateTimeException
                );
            }
        }
    }
    public Integer getStationsCount() {
        return STATION_NAMES.length;
    }

    public int getStationAlertsCount() {
        return (int) stations.stream()
                .filter(station -> station.getWarningLevel() == WarningLevel.WARNING
                        || station.getWarningLevel() == WarningLevel.CRITICAL)
                .count();
    }

    public List<Station> getAllStations() {
        return stations;
    }

    public List<Station> getStations(String river, Boolean isActive, WarningLevel warningLevel) {
        return stations.stream()
                .filter(station -> river == null || river.isBlank()
                        || (station.getRiver() != null && station.getRiver().equalsIgnoreCase(river)))
                .filter(station -> isActive == null
                        || (station.getStatus() == Status.ACTIVE) == isActive)
                .filter(station -> warningLevel == null || station.getWarningLevel() == warningLevel)
                .toList();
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