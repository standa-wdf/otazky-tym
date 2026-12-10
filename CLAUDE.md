# Otázky na přednášku

Spring Boot 4 (Java 21, Gradle Kotlin DSL), balíček `cz.cvut.fit.tjv.otazky`. Zadání je v `SPEC.md`, vzhled v `design/mockup.html`. Na repozitáři pracuje víc lidí a víc agentů najednou.

## Příkazy

- `./gradlew test` testy
- `./gradlew spotlessApply` opraví formátování, `./gradlew spotlessCheck` ho zkontroluje (běží v CI)
- `./gradlew bootRun` aplikace na http://localhost:8080 (databáze H2 v paměti)

## Větve a prostředí

- `feature/<číslo>-<popis>` → `dev` → `test` → `prod`, vždy jen pull requestem.
- Do `dev`, `test` a `prod` se nikdy necommituje ani nepushuje přímo.
- Pull request schvaluje a merguje člověk, ne agent.

## Pravidla

- Commit s číslem issue: `[#3] Hlasování pro otázku`. Jeden pull request = jedno issue, nic navíc.
- Hotovo = `./gradlew spotlessCheck test` prošel.
- Ke každému endpointu MockMvc test, chyby jako `application/problem+json`.
- Když test padá, oprav kód. Test měň jen s vysvětlením, proč byl špatně.
- Schéma databáze se mění jen novou Flyway migrací v `db/migration`. Hotovou migraci neupravuj.
- Hesla, klíče a adresy serverů nepatří do kódu: jen proměnné prostředí.
- Frontend je jediný soubor `src/main/resources/static/index.html` bez buildu a bez knihoven.
- Než začneš psát kód, ukaž plán. Neměň `SPEC.md` bez ptaní.
