#!/usr/bin/env bash
# Spouští jen JEDEN člen týmu, jednou, v Git Bash (Windows) nebo terminálu:
#   bash scripts/nastav-repo.sh otazky-tym login-kolegy-1 login-kolegy-2
# Založí veřejný repozitář s větvemi dev (výchozí), test a prod, ochranu větví, 3 issues a pozve kolegy.
set -euo pipefail

if [ $# -lt 1 ]; then
  echo "Použití: bash scripts/nastav-repo.sh <název-repozitáře> [login-kolegy...]" >&2
  exit 1
fi
NAZEV=$1
shift
cd "$(dirname "$0")/.."

[ -e .git ] && { echo "Tady už git repozitář je. Rozbalte ZIP do nové složky." >&2; exit 1; }
gh auth status >/dev/null
# Bez oprávnění "workflow" GitHub odmítne push souborů v .github/workflows.
if ! gh auth status 2>&1 | grep -q "'workflow'"; then
  echo "Chybí oprávnění workflow. Spusťte a pak skript zopakujte:" >&2
  echo "  gh auth refresh -h github.com -s workflow" >&2
  exit 1
fi

git init -q -b dev
git add .
git update-index --chmod=+x gradlew
git commit -q -m "Startovní projekt cvičení 12"
# Prázdný repozitář po nedokončeném pokusu se použije znovu.
if [ "$(gh repo view "$NAZEV" --json isEmpty --jq .isEmpty 2>/dev/null)" = true ]; then
  gh auth setup-git
  git remote add origin "$(gh repo view "$NAZEV" --json url --jq .url).git"
  git push -u origin dev
else
  gh repo create "$NAZEV" --public --source . --push
fi
git push origin dev:test dev:prod

REPO=$(gh repo view --json nameWithOwner --jq .nameWithOwner)

# Jen merge commit: dev, test a prod pak mají společnou historii a povýšení nedělá konflikty.
gh api -X PATCH "repos/$REPO" -f default_branch=dev \
  -F allow_merge_commit=true -F allow_squash_merge=false -F allow_rebase_merge=false \
  -F delete_branch_on_merge=false >/dev/null

for vetev in dev test prod; do
  gh api -X PUT "repos/$REPO/branches/$vetev/protection" --input - >/dev/null <<'JSON'
{
  "required_status_checks": { "strict": false, "contexts": ["poradi", "build"] },
  "required_pull_request_reviews": { "required_approving_review_count": 1 },
  "enforce_admins": true,
  "restrictions": null
}
JSON
  echo "Větev $vetev je chráněná."
done

gh issue create --title "Přednášející označí otázku jako zodpovězenou" --body \
"POST /api/questions/{id}/answered → 200, neexistující 404. Zodpovězené jsou v seznamu na konci a šedé.
Nová migrace V2. MockMvc testy."
gh issue create --title "Řazení: nejhlasovanější nebo nejnovější" --body \
"GET /api/questions?sort=votes|newest, výchozí votes, jiná hodnota 400. Přepínač na stránce. MockMvc testy."
gh issue create --title "Počítadlo znaků a nejkratší otázka" --body \
"Pod polem otázky počítadlo (např. 42/300). Otázka kratší než 5 znaků → 400 problem+json,
chyba se ukáže na stránce. MockMvc testy."

for kolega in "$@"; do
  gh api -X PUT "repos/$REPO/collaborators/$kolega" -f permission=push >/dev/null
  echo "Pozvánka pro $kolega odeslána."
done

echo
echo "Hotovo: https://github.com/$REPO"
echo "Kolegové přijmou pozvánku na https://github.com/$REPO/invitations a naklonují: gh repo clone $REPO"
