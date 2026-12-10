# Otázky na přednášku: specifikace

Fáze 1 (návrh). Vzniklo v plan mode z promptu na stránce cvičení 11, pak ručně zkráceno.

## Problém

Na přednášce se málokdo zeptá nahlas. Otázky, které napadnou víc lidí, zapadnou.

## Uživatelé

- **Student na přednášce**: z mobilu nebo notebooku pošle otázku (i anonymně) a hlasuje pro otázky ostatních.
- **Přednášející**: na konci kapitoly otevře stránku a odpoví na nejhlasovanější otázky.

## Vize: platforma pro interakci na přednášce

Produkt roste po cvičeních:

| Cvičení | Co přibude |
|---|---|
| 11 | MVP: one-pager, otázky a hlasování, nasazení na Railway |
| 12 | testy, prostředí dev / test / prod (Railway), databáze PostgreSQL na Supabase, merge request a code review |
| 13 | AI přes API: seskupí stejné otázky, shrne je přednášejícímu, navrhne odpověď z materiálů přednášky, odfiltruje nevhodné |

## User stories (MVP, cvičení 11)

1. Jako student chci vidět seznam otázek seřazený podle počtu hlasů, abych viděl, co zajímá ostatní.
2. Jako student chci položit otázku (text povinný, max. 300 znaků; jméno nepovinné), aby ji viděl přednášející.
3. Jako student chci dát otázce hlas, aby se dostala nahoru.

Mimo MVP (další issues): přednášející označí otázku jako zodpovězenou, místnosti pro jednotlivé přednášky, přihlášení, PostgreSQL na Supabase místo databáze v paměti (cvičení 12), AI funkce (cvičení 13).

## Cvičení 12: tři úkoly pro tým (GitHub issues)

1. Přednášející označí otázku jako zodpovězenou: `POST /api/questions/{id}/answered` → `200`, neexistující `404`; zodpovězené jsou na konci seznamu. Nový sloupec = nová migrace `V2__...`.
2. Řazení: `GET /api/questions?sort=votes|newest`, výchozí `votes`, jiná hodnota `400`; přepínač na stránce.
3. Počítadlo znaků pod polem otázky a nejkratší délka 5 znaků (`400`, chyba se ukáže na stránce).

## Datový model

`Question`: `id` (Long), `text` (String, 1–300 znaků), `author` (String, nepovinné, výchozí „anonym“), `votes` (int, začíná na 0), `createdAt` (Instant).

## REST API

| Metoda | Cesta | Tělo | Odpověď |
|---|---|---|---|
| GET | `/api/questions` | – | `200`, pole otázek, nejvíc hlasů první, při shodě novější první |
| POST | `/api/questions` | `{"text": "...", "author": "..."}` | `201` + hlavička `Location` a uložená otázka; prázdný nebo dlouhý text `400` (problem+json) |
| POST | `/api/questions/{id}/vote` | – | `200` a otázka s novým počtem hlasů; neexistující `id` `404` |

## Technické rozhodnutí

- Spring Boot 4, Java 21, Gradle (Kotlin DSL), balíček `cz.cvut.fit.tjv.otazky`.
- Databáze H2 v paměti: na MVP stačí, po restartu se data smažou (vědomé rozhodnutí, PostgreSQL je další krok).
- Frontend: one-pager (design z claude.ai), jedna statická stránka `src/main/resources/static/index.html` s `fetch`, bez buildu (žádný Node).
- Nasazení: Railway z GitHub repozitáře, `Dockerfile`, port z proměnné `PORT`.
