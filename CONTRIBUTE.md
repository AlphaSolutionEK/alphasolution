# Bidrag til Smart Project Planner

Denne fil er til dig, der er ny i teamet og gerne vil bidrage til koden.
Læs først [README.md](README.md), så du kan få projektet til at køre på din egen computer.

---

## 1. Branches

| Branch | Formål |
|---|---|
| `main` | Den færdige version. Push hertil deployer automatisk til Azure. **Arbejd aldrig direkte på `main`.** |
| `development` | Her samles alt nyt arbejde, før det kommer på `main`. |
| `feature/...` | Din egen branch til én user story eller én opgave. |

Navngiv din branch efter det, du laver, fx:

```
feature/us4-opret-opgave
fix/dato-validering
```

---

## 2. Sådan arbejder du

1. **Hent det nyeste fra `development`:**
   ```bash
   git switch development
   git pull
   ```
2. **Lav din egen branch:**
   ```bash
   git switch -c feature/us4-opret-opgave
   ```
3. **Lav små commits** undervejs, én for hver lille ændring:
   ```bash
   git add <filer>
   git commit -m "US 4: Formular til at oprette opgave"
   ```
4. **Push din branch** til GitHub:
   ```bash
   git push -u origin feature/us4-opret-opgave
   ```
5. **Lav en pull request** på GitHub med `base: development`. Skriv kort, hvad du har lavet, og hvilken user story det hører til.
6. **En anden i teamet kigger koden igennem** og merger den. Du merger ikke din egen pull request.
7. Når den er merget, så hent den nyeste `development` igen (trin 1), før du starter på noget nyt.

> Bygger din branch oven på en anden branch, der ikke er merget endnu, så skriv det i pull requesten,
> så de bliver merget i den rigtige rækkefølge.

---

## 3. Commit-beskeder

- Skriv på dansk og start med user storyen, hvis der er en: `US 15: Skift status på opgaver`
- Første linje er en kort overskrift. Forklar evt. **hvorfor** i linjerne under.
- Ét commit = én ændring. Bland ikke flere ting sammen.

---

## 4. Kodens opbygning

Koden er delt i lag. Hvert lag har sit eget ansvar:

```
Browser → Controller → Service → Repository → MySQL
                ↓
          Thymeleaf-side (templates/)
```

| Lag | Pakke | Ansvar | Må ikke |
|---|---|---|---|
| Controller | `controller` | Modtage forespørgsler, kalde Service og vælge en side | Indeholde SQL eller beregninger |
| Service | `service` | Validering, forretningsregler og beregninger | Indeholde SQL |
| Repository | `repository` | SQL mod databasen med `JdbcTemplate` | Indeholde forretningslogik |
| Model | `model` | Data-klasser og små beregninger på egne data | Kende til databasen |

**Eksempel – ny funktion:** Skal du lave en ny side, laver du typisk én metode i en Controller, evt. én
metode i en Service og én HTML-fil i `templates/`. Se fx `ProjectController` og `project-form.html`.

---

## 5. Kodestil

- **Skriv simpel kode**, som alle i teamet kan forklare. Brug fx en almindelig `for`-løkke frem for streams.
- Navne på klasser, metoder og variabler skrives på **engelsk** (`getTotalHours`), kommentarer og tekster på siden på **dansk**.
- Skriv en kort kommentar over metoder, der ikke er selvforklarende, og angiv user storyen (`// US 10: ...`).
- **Fejl:** En Service kaster `IllegalArgumentException` med en dansk besked. Controlleren fanger den og
  viser beskeden på formularen med `class="error"`.
- **Design:** Brug klasserne i `static/css/style.css` frem for `style="..."` direkte i HTML'en.
- **Menu:** Nye sider henter menuen med `<div th:replace="~{fragments/header :: header}"></div>`.
- **Adgang:** Sider der kun er for projektledere og administratorer, styres i `config/LoginInterceptor`.
  Skjul knapper for almindelige medarbejdere med `th:if="${session.employee.manager}"`.

---

## 6. Database

- Ændrer du databasens opbygning, så ret **både** `schema.sql` og `data.sql`, og ret model-klassen og repository'et.
- Fortæl teamet om ændringen. Alle skal køre scripts'ene igen, og det sletter deres lokale data.
- Adgangskoder til databaser må **aldrig** skrives i koden. Brug miljøvariabler (se README).

---

## 7. Tests

- Kør alle tests, før du laver en pull request:
  ```bash
  ./mvnw test
  ```
- Laver du en ny beregning, så skriv en unit test til den i `src/test/java`.
  Navngiv testen med et test-ID og en dansk beskrivelse, fx `@DisplayName("TC-07: 30 timer på 5 dage giver 6 timer pr. dag")`.
- GitHub Actions kører testene automatisk ved pull requests og push til `main`. Merg ikke kode, hvor testene fejler.
