# Otázky na přednášku (BI-TJV, cvičení 12)

Startovní projekt: prototyp z cvičení 11 připravený na práci v týmu.

## Spuštění

```bash
./gradlew test                      # testy
./gradlew spotlessCheck             # formátování (opraví ./gradlew spotlessApply)
./gradlew bootRun                   # http://localhost:8080, H2 v paměti
```

## Založení týmového repozitáře (jeden člen týmu)

```bash
bash scripts/nastav-repo.sh otazky-tym login-kolegy-1 login-kolegy-2
```

## Větve a prostředí

```text
feature/3-pocitadlo --PR--> dev --PR--> test --PR--> prod
```

| Větev | Prostředí na Railway | `SPRING_PROFILES_ACTIVE` | Databáze (Supabase) | Kdo merguje |
|---|---|---|---|---|
| `dev` | dev | `dev` | projekt `otazky-nonprod`, schéma `dev`, ukázková data | autor po schválení |
| `test` | test | `test` | projekt `otazky-nonprod`, schéma `test`, ukázková data | tester |
| `prod` | production | `prod` | projekt `otazky-prod`, bez ukázkových dat | člověk na pokyn testera |

Proměnné v každém prostředí na Railway:

```text
SPRING_PROFILES_ACTIVE=dev
DB_URL=jdbc:postgresql://aws-<n>-<region>.pooler.supabase.com:5432/postgres?sslmode=require
DB_USER=postgres.<ref projektu>
DB_PASSWORD=<heslo databáze>
```

Použijte *Session pooler* (tlačítko *Connect* v Supabase). Přímé spojení běží jen přes IPv6.

## Co je kde

| Soubor | K čemu |
|---|---|
| `CLAUDE.md` | pravidla projektu pro všechny agenty |
| `.claude/settings.json` | co agent smí a nesmí |
| `.claude/skills/task/` | `/task 3`: od issue po pull request |
| `.claude/agents/code-reviewer.md` | subagent na review |
| `.github/workflows/ci.yml` | lint, testy a pořadí dev → test → prod |
| `.github/workflows/ai-review.yml` | AI review v PR (vypnuté, návod uvnitř) |
| `cviceni/trenink-review.patch` | pull request na trénování review. **Nečtěte předem.** |
| `src/main/resources/db/` | migrace a ukázková data |
