package com.example.floodmonitor.controller;

import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.model.WarningLevel;
import com.example.floodmonitor.service.SimulationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping(value="/api/v1",produces = {
        "application/json",
        "application/xml"
})
public class StationController {

    private final SimulationService simulationService;

    public StationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping("/stations")
    public List<Station> getStations(
            @RequestParam(required = false) String river,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) WarningLevel warningLevel) {
        return simulationService.getStations(river, isActive, warningLevel);
    }

    @GetMapping("/stations/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable String id) {
        return simulationService.getStationById(id)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Station " + id + " was not found"));
    }
    // TODO
    @GetMapping("/stations/{id}/measurements/latest")
    public ResponseEntity<Station> getStationByIdLatestMeasurement(@PathVariable String id) {
        return simulationService.getStationHistoricalData(id, null, null, 1)
                .filter(measurements -> !measurements.isEmpty())
                .map(measurements -> measurements.get(0))
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Station " + id + " was not found"));
    }
    @GetMapping("/stations/{id}/measurements")
    public ResponseEntity<List<Station>> getStationByIdHistoricalData(
            @PathVariable String id,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) Integer limit) {
        return simulationService.getStationHistoricalData(id, from, to, limit)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Station " + id + " was not found"));
    }
    @GetMapping("/alerts")
    public ResponseEntity<Integer> getStationAlerts() {
        return ResponseEntity.ok(simulationService.getStationAlertsCount());
    }
    @GetMapping("/stations/count")
    public ResponseEntity<Integer> getStationsCount() {
        return ResponseEntity.ok(simulationService.getStationsCount());
    }
    @PostMapping("/stations")
    public ResponseEntity<Station> createStation(@RequestBody Station station) {
        simulationService.addStation(station);
        return ResponseEntity.status(HttpStatus.CREATED).body(station);
    }
}