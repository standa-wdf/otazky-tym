---
name: task
description: Postup týmu pro GitHub issue od zadání po pull request do dev. Použij jako /task <číslo>.
---
Úkol: issue číslo $ARGUMENTS.

1. `gh issue view` a `SPEC.md`. Chybí akceptační kritérium? Zeptej se, nehádej.
2. Ukaž plán a počkej na schválení.
3. `git fetch`, pak větev `feature/<číslo>-<krátký-popis>` z `origin/dev`.
4. Kód a testy, jen v rozsahu issue.
5. `./gradlew spotlessApply test`. Dokud neprojde, nepokračuj.
6. Spusť subagenta `code-reviewer` a nálezy ukaž člověku. Oprav jen ty, které uzná.
7. Commit `[#<číslo>] Co a proč`, `git push -u origin <větev>`.
8. `gh pr create --base dev` podle šablony, v popisu `Closes #<číslo>`.
9. PR neschvaluj ani nemerguj. To udělá kolega.
