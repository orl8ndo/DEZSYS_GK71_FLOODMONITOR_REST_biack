# Flood Monitor REST API

Spring-Boot-REST-API zur Simulation von Hochwassermessstationen. Die API unterstützt JSON und XML, Stations- und Historienabfragen, Filter, Warnstufen und strukturierte Fehlerantworten.

## Schnellstart

```bash
./gradlew bootRun
```

API: `http://localhost:8080/api/v1`

Swagger-UI: `http://localhost:8080/swagger-ui/index.html`  
OpenAPI-Spezifikation: `http://localhost:8080/v3/api-docs`

Tests: `./gradlew test`

## Dokumentation

Die Entwicklungsdokumentation mit Architektur, Datenmodell, Simulationsregeln, Endpunkten, Fehlercodes, Testanleitung und JSON/XML-Beispielen steht in [`docs/ENTWICKLUNG.md`](docs/ENTWICKLUNG.md).
