package com.example.floodmonitor.model;

public class Station {
    private String id;
    private String stationName;
    private String river;
    private String timestamp;
    private double waterLevel;
    private double waterTemperature;
    private String unit;
    private double waterflow;
    private double discharge;
    private double batteryLevel;
    private double precipitation; //Niederschlag
    private Status status;
    private WarningLevel warningLevel;

    public Station() {}

    public Station(String id, String stationName, String timestamp, double waterLevel, double waterTemperature, String unit, double waterflow, double discharge, double batteryLevel, double precipitation,Status status, WarningLevel warningLevel) {
        this.id = id;
        this.stationName = stationName;
        this.timestamp = timestamp;
        this.waterLevel = waterLevel;
        this.waterTemperature = waterTemperature;
        this.unit = unit;
        this.waterflow = waterflow;
        this.discharge = discharge;
        this.batteryLevel = batteryLevel;
        this.precipitation = precipitation;
        this.status = status;
        this.warningLevel = warningLevel;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }
    public String getRiver() { return river; }
    public void setRiver(String river) { this.river = river; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public double getWaterLevel() { return waterLevel; }
    public void setWaterLevel(double waterLevel) { this.waterLevel = waterLevel; }
    public double getWaterTemperature() { return waterTemperature; }
    public void setWaterTemperature(double waterTemperature) { this.waterTemperature = waterTemperature; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public double getWaterflow() { return waterflow; }
    public void setWaterflow(double waterflow) { this.waterflow = waterflow; }
    public double getDischarge() { return discharge; }
    public void setDischarge(double discharge) { this.discharge = discharge; }
    public double getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(double batteryLevel) { this.batteryLevel = batteryLevel; }
    public double getPrecipitation() { return precipitation; }
    public void setPrecipitation(double precipitation) { this.precipitation = precipitation; }
    public void setStatus(Status status) { this.status = status; }
    public Status getStatus() { return status; }
    public WarningLevel getWarningLevel() { return warningLevel; }
    public void setWarningLevel(WarningLevel warningLevel) { this.warningLevel = warningLevel; }
}
