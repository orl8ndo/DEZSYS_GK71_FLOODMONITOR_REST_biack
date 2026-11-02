package com.example.floodmonitor.controller;

import com.example.floodmonitor.model.Station;
import com.example.floodmonitor.service.SimulationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public List<Station> getStations() {
        return simulationService.getAllStations();
    }

    @GetMapping("/stations/{id}")
    public ResponseEntity<Station> getStationById(@PathVariable String id) {
        return simulationService.getStationById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    // TODO
    @GetMapping("/stations/{id}/measurements/latest")
    public ResponseEntity<Station> getStationByIdLatestMeasurement(@PathVariable String id) {
        return simulationService.getStationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // TODO
    @GetMapping("/stations/{id}/measurements")
    public ResponseEntity<List<Station>> getStationByIdHistoricalData(@PathVariable String id) {
        return simulationService.getStationHistoricalData(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // TODO
    @GetMapping("/alerts")
    public ResponseEntity<Integer> getStationAlerts() {
        return null;
    }
    @GetMapping("/stations/count")
    public ResponseEntity<Integer> getStationsCount() {
        return ResponseEntity.ok(simulationService.getStationsCount());
    }
    @PostMapping("/stations")
    public ResponseEntity<Station> createStation(@RequestBody Station station) {
        simulationService.addStation(station);
        return ResponseEntity.ok(station);
    }
}