# Drone Boxes Dispatch Service

A REST API service for managing drone boxes used for dispatching/delivering small items to remote locations. Built with Java 17 and Spring Boot 3.

---

## Table of Contents
- [Assumptions](#assumptions)
- [Design Decisions](#design-decisions)
- [API Endpoints](#api-endpoints)
- [Requirements](#requirements)
- [Build & Run](#build--run)
- [Running Tests](#running-tests)
- [Preloaded Data](#preloaded-data)
- [Example Requests](#example-requests)

---

## Assumptions

1. **Box availability for loading** means the box is in `IDLE` or `LOADING` state AND has battery >= 25%.
2. **Items are persistent per box** — once loaded, items remain until the box changes to a non-loadable state.
3. **Duplicate txref** values are rejected at creation time.
4. **Weight validation** checks both per-request incoming weight and cumulative current load.
5. **Battery level** is stored as an integer percentage (0–100).
6. A box in `LOADING` state can continue receiving items as long as weight/battery constraints are met.

---

## Design Decisions

- **H2 in-memory database** used for portability — no external DB setup required.
- **Layered architecture**: Controller → Service → Repository, with DTOs separating API contracts from JPA entities.
- **Global exception handler** returns consistent JSON error responses.
- **Preloaded seed data** inserted via `CommandLineRunner` on startup.
- **Validation** handled declaratively via Bean Validation (`@Valid`, `@Pattern`, etc.).

---

## API Endpoints

| Method | Path                      | Description                              |
|--------|---------------------------|------------------------------------------|
| POST   | `/api/boxes`              | Register a new drone box                 |
| GET    | `/api/boxes`              | List all boxes                           |
| POST   | `/api/boxes/{id}/load`    | Load items into a box                    |
| GET    | `/api/boxes/{id}/items`   | Get items loaded in a specific box       |
| GET    | `/api/boxes/available`    | List boxes available for loading         |
| GET    | `/api/boxes/{id}/battery` | Check battery level for a specific box   |

---

## Requirements

- **Java 17+**
- **Maven 3.8+**

To verify:
```bash
java -version
mvn -version
```

---

## Build & Run

### 1. Clone / navigate to the project directory
```bash
cd drone-boxes
```

### 2. Build the project
```bash
mvn clean package -DskipTests
```

### 3. Run the application
```bash
mvn spring-boot:run
```
Or run the JAR directly:
```bash
java -jar target/boxes-1.0.0.jar
```

The server starts on **http://localhost:8080**

### 4. Access H2 Console (optional, for DB inspection)
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:boxesdb`
- Username: `sa` | Password: *(empty)*

---

## Running Tests

```bash
mvn test
```

To run with verbose output:
```bash
mvn test -Dsurefire.useFile=false
```

---

## Preloaded Data

The following boxes are seeded on startup:

| txref           | Weight Limit | Battery | State      | Notes                        |
|-----------------|-------------|---------|------------|------------------------------|
| BOX_ALPHA_001   | 500gr        | 90%     | IDLE       | Available for loading        |
| BOX_BETA_002    | 300gr        | 20%     | IDLE       | Low battery — NOT available  |
| BOX_GAMMA_003   | 450gr        | 75%     | LOADING    | Has 2 items preloaded        |
| BOX_DELTA_004   | 500gr        | 100%    | DELIVERING | In transit — not loadable    |

BOX_GAMMA_003 is preloaded with:
- `medicine_pack_A` — 120gr, code: `MED_A_001`
- `supply-kit-B` — 80gr, code: `SUPPLY_B_002`

---

## Example Requests

### Create a box
```bash
curl -X POST http://localhost:8080/api/boxes \
  -H "Content-Type: application/json" \
  -d '{
    "txref": "BOX_NEW_005",
    "weightLimit": 400,
    "batteryCapacity": 85
  }'
```

### Load items into a box
```bash
curl -X POST http://localhost:8080/api/boxes/1/load \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      { "name": "vaccine-kit", "weight": 150.0, "code": "VAC_KIT_001" },
      { "name": "bandage_roll", "weight": 50.0,  "code": "BAND_001" }
    ]
  }'
```

### Check items loaded in box 3
```bash
curl http://localhost:8080/api/boxes/3/items
```

### Check available boxes for loading
```bash
curl http://localhost:8080/api/boxes/available
```

### Check battery level for box 1
```bash
curl http://localhost:8080/api/boxes/1/battery
```

### List all boxes
```bash
curl http://localhost:8080/api/boxes
```

---

## Business Rules Enforced

- A box **cannot be loaded** if its battery is below **25%**
- A box **cannot be loaded** if it is not in `IDLE` or `LOADING` state
- Items **cannot exceed** the box's weight limit (cumulative)
- Box `txref` must be **unique** and max **20 characters**
- Item `name`: letters, numbers, `-` and `_` only
- Item `code`: uppercase letters, numbers and `_` only
