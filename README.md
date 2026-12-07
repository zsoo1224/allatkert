# Vadon – állatkerti nyilvántartó rendszer

Spring Boot REST API + React (Vite) frontend egy állatkert állatainak, fajainak, kifutóinak,
etetéseinek és állatorvosi bejegyzéseinek nyilvántartására, JWT alapú hitelesítéssel és
szerepkör alapú jogosultságkezeléssel (RBAC).

## Indítás

**1. Backend** (Java 25+, Maven – IntelliJ-ben a `pom.xml` Maven projektként betöltve)

- Futtasd az `AllatkertApplication` osztályt (IntelliJ: zöld ▶ gomb a `main` metódus mellett)
- A szerver a `http://localhost:9090` címen indul, és minden indításkor tesztadatokkal tölti fel a memóriában lévő H2 adatbázist.

**2. Frontend** (Node.js 20+)

```
cd frontend
npm install
npm run dev
```

Utána nyisd meg: **http://localhost:5173**

A Vite dev szerver a `/api` és `/auth` kéréseket továbbítja a backendnek (lásd `vite.config.js`).

## Bemutató fiókok

| Felhasználónév | Jelszó      | Szerepkör   | Megjegyzés                                  |
|----------------|-------------|-------------|---------------------------------------------|
| `admin`        | `admin123`  | ADMIN       | mindenhez hozzáfér, felhasználókat kezel    |
| `drvarga`      | `orvos123`  | ALLATORVOS  | egészségügyi bejegyzéseket rögzít           |
| `bence`        | `gondozo123`| GONDOZO     | Szavanna, Oroszlánsziklák, Elefántház       |
| `eszter`       | `gondozo123`| GONDOZO     | Tigrisvölgy, Bambuszerdő, Hegyi kifutó      |
| `lili`         | `gondozo123`| GONDOZO     | Pingvinpart, Madagaszkár-sziget, Szavanna   |

## Adatbázis (11 tábla)

| Tábla                    | Leírás                                              | Kapcsolat                         |
|--------------------------|-----------------------------------------------------|-----------------------------------|
| `FELHASZNALO`            | munkatársak (BCrypt hashelt jelszóval)              |                                   |
| `JOGOSULTSAG`            | szerepkörök: ADMIN, ALLATORVOS, GONDOZO             |                                   |
| `FELHASZNALO_JOG`        | felhasználó ↔ jogosultság                           | N:M kapcsolótábla                 |
| `FAJ`                    | fajok, IUCN státusz, táplálkozás                    |                                   |
| `KIFUTO`                 | kifutók zónával, kapacitással                       |                                   |
| `GONDOZO_BEOSZTAS`       | kifutó ↔ gondozó (ki felel melyik kifutóért)        | N:M kapcsolótábla                 |
| `ALLAT`                  | az állatok                                          | N:1 → FAJ, N:1 → KIFUTO           |
| `CIMKE`                  | színes címkék (pl. „Veszélyes”, „Tenyészprogram”)   |                                   |
| `ALLAT_CIMKE`            | állat ↔ címke                                       | N:M kapcsolótábla                 |
| `ETETES`                 | etetési napló                                       | N:1 → ALLAT, N:1 → FELHASZNALO    |
| `EGESZSEGUGYI_BEJEGYZES` | állatorvosi napló                                   | N:1 → ALLAT, N:1 → FELHASZNALO    |

A H2 konzol: http://localhost:9090/h2 (JDBC URL: `jdbc:h2:mem:allatkert`, felhasználó: `sa`, jelszó üres)

## Biztonság

- **Hitelesítés:** `POST /auth/bejelentkezes` → JWT token (HMAC-SHA aláírás, 120 perc lejárat). Minden további kérés az `Authorization: Bearer <token>` fejléccel megy.
- **Jelszavak:** BCrypt hash, a jelszó soha nem kerül vissza a kliensre.
- **Nincs nyilvános regisztráció:** felhasználót csak admin hozhat létre, így senki nem adhat magának jogosultságot.
- **Szerepkör alapú jogosultság (RBAC)** a controllerekben `@PreAuthorize` annotációkkal:

| Művelet                                   | ADMIN | ALLATORVOS | GONDOZO                         |
|-------------------------------------------|:-----:|:----------:|:-------------------------------:|
| Állatok, fajok, kifutók, címkék olvasása  | ✓     | ✓          | ✓                               |
| Állatok, fajok, kifutók, címkék módosítása| ✓     | –          | –                               |
| Etetés rögzítése                          | ✓     | –          | ✓ *csak a saját kifutóiban*      |
| Etetés módosítása / törlése               | ✓     | –          | ✓ *csak amit ő rögzített*        |
| Egészségügyi bejegyzés rögzítése          | ✓     | ✓          | –                               |
| Egészségügyi bejegyzés módosítása / törlése| ✓    | ✓ *csak a sajátját* | –                       |
| Felhasználók kezelése                     | ✓     | –          | –                               |

- **Tulajdonjog-alapú ellenőrzés:** a „csak a saját kifutó / csak a saját bejegyzés” szabályokat a service réteg ellenőrzi (`EtetesServiceImpl`, `BejegyzesServiceImpl`) – a frontend csak elrejti a gombokat, a valódi védelem a backendben van.
- **Validáció:** Bean Validation (`@NotBlank`, `@Size`, `@Email`, `@PastOrPresent`…) + üzleti szabályok (pl. megtelt kifutóba nem vehető fel állat, használatban lévő faj nem törölhető).
- **Egységes hibaválaszok:** RFC 7807 `ProblemDetail` formátum (`ApiExceptionHandler`).

## API dokumentáció

Swagger UI: http://localhost:9090/swagger-ui.html

## Szerkezet

```
src/main/java/hu/unideb/inf/allatkert/
├── conf/           SecurityConfig, JwtFilter, AdatFeltolto (tesztadatok)
├── controller/     REST végpontok (+ error/ApiExceptionHandler)
├── data/entity/    JPA entitások
├── data/repository Spring Data JPA repositoryk
└── service/        üzleti logika, DTO-k (record), MapStruct mapperek, kivételek
frontend/src/
├── pages/          oldalak (Áttekintés, Állatok, Fajok, Kifutók, Etetések, Egészségügy, Címkék, Felhasználók)
├── components/     újrahasznosítható elemek (Modal, UrlapModal, ikonok…)
└── api.js          fetch + JWT kezelés
```
