# Smart Project Planner

Smart Project Planner er en webapplikation til **projektkalkulation og -planlægning**, udviklet til Alpha Solutions
som eksamensprojekt på 1. år af datamatikeruddannelsen på EK.

Med systemet kan en projektleder opdele et projekt i **delprojekter, opgaver og delopgaver**, estimere timer,
tildele medarbejdere og se, hvor mange timer der skal arbejdes pr. dag for at nå deadline.

**Kørende applikation:** _(alphasolutionplanner-577458c0-gee5cebmb6fugmcc.denmarkeast-01.azurewebsites.net)_

---

## Funktioner

| Område | Hvad man kan |
|---|---|
| Projekter | Oprette, redigere og slette projekter, delprojekter, opgaver og delopgaver (US 1–7) |
| Tid | Estimere timer, se samlet tidsforbrug og dagligt timebehov til deadline (US 8–10) |
| Medarbejdere | Oprette medarbejdere med kompetencer, tildele dem opgaver og se deres belastning (US 11–13, 20) |
| Overblik | Dashboard med projektstatus, opdatering af status og markering af forsinkede opgaver (US 14, 15, 17) |
| Tidslinje | Visualisering af projektforløbet som et Gantt-diagram (US 16) |
| Login | Log ind med roller: administrator, projektleder og medarbejder (US 18–19) |
| Økonomi | Beregning af projektets omkostninger og en projektrapport, der kan printes som PDF (US 21–22) |

---

## Softwaremæssige forudsætninger

| Software | Version |
|---|---|
| Java (JDK) | 21 (projektet er også testet med JDK 25) |
| Spring Boot | 4.2.1 (Spring Framework 7.1.1) |
| Thymeleaf | 3.1.7 |
| MySQL Server | 8.0 (udviklet på 8.0.46) |
| MySQL Connector/J | 26.10.0 |
| Maven | 3.10.1 (følger med som Maven Wrapper `mvnw`) |
| JUnit | 6.1.3 |
| IntelliJ IDEA | 2026.1.2 (anbefalet, men ikke et krav) |
| MySQL Workbench | 8.0.47 (anbefalet, men ikke et krav) |

Databasen tilgås med **JDBC** (`JdbcTemplate`). Der bruges ikke JPA/Hibernate.

---

## Kom i gang lokalt

### 1. Hent koden

```bash
git clone https://github.com/AlphaSolutionEK/alphasolution.git
cd alphasolution
```

### 2. Opret databasen

Kør de to SQL-scripts fra `src/main/resources` i MySQL, i denne rækkefølge:

1. `schema.sql` – opretter de 8 tabeller
2. `data.sql` – indsætter testdata (2 projekter, 4 medarbejdere m.m.)

Databasen skal hedde `smartprojectplanner`. Opret den først, hvis den ikke findes:

```sql
CREATE DATABASE IF NOT EXISTS smartprojectplanner;
USE smartprojectplanner;
```

> **Bemærk:** `schema.sql` sletter og genopretter alle tabeller. Data, du selv har oprettet, forsvinder.

### 3. Sæt miljøvariabler

Applikationen bruger **Spring Boot profiles**. Lokalt bruges profilen `dev`, som forbinder til MySQL på
`localhost:3306` med brugeren `root`. Adgangskoden står **ikke** i koden, men i en miljøvariabel:

```
SPRING_PROFILES_ACTIVE=dev
DEV_DB_PASSWORD=<din lokale MySQL-adgangskode>
```

I IntelliJ: **Run → Edit Configurations… → Environment variables**.

### 4. Start applikationen

Kør `SmartprojectplannerApplication` i IntelliJ, eller fra en terminal:

```bash
./mvnw spring-boot:run
```

Åbn derefter **http://localhost:8080**.

### 5. Log ind

Testdataene indeholder disse brugere. Adgangskoden er `1234` for alle:

| E-mail | Rolle | Må |
|---|---|---|
| maria@example.com | Administrator | Alt |
| thomas@example.com | Projektleder | Alt |
| sara@example.com | Medarbejder | Se projekter, se egne opgaver og opdatere status |

---

## Tests

```bash
./mvnw test
```

Der er 22 tests (JUnit), som tester beregningerne: samlet tid, dagligt timebehov, projektstatus,
forsinkelser, tidslinje og omkostninger. Testene kræver ikke en database.

---

## Profiler og deployment

| Profil | Bruges til | Database |
|---|---|---|
| `dev` | Udvikling på egen computer | Lokal MySQL (`DEV_DB_PASSWORD`) |
| `prod` | Den kørende applikation på Azure | Azure MySQL (`PROD_DB_URL`, `PROD_DB_USERNAME` og `PROD_DB_PASSWORD`) |

GitHub Actions bygger og tester projektet ved push og pull requests til `main`, og ved push til `main` deployes det til Azure App Service
(se `.github/workflows`).

---

## Projektstruktur

```
src/main/java/ek/alphasolution/smartprojectplanner/
├── config/       Login-tjek (LoginInterceptor) og opsætning (WebConfig)
├── controller/   Modtager forespørgsler fra browseren og vælger en side
├── service/      Forretningslogik og beregninger
├── repository/   SQL mod databasen med JdbcTemplate
└── model/        Klasserne Project, SubProject, Task, SubTask, Employee m.fl.

src/main/resources/
├── templates/    Thymeleaf-sider (HTML)
├── static/css/   style.css
├── schema.sql    Databasens tabeller
└── data.sql      Testdata
```

Se [CONTRIBUTE.md](CONTRIBUTE.md), hvis du vil bidrage til koden.

---

## Kendte begrænsninger

- Adgangskoder gemmes i klartekst i databasen. I en videreudvikling bør de gemmes som hash, fx med BCrypt.
- En medarbejders kapacitet regnes ens på alle arbejdsdage. Ferie og helligdage tages ikke med.
