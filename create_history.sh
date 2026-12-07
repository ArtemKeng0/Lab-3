#!/usr/bin/env bash
# Creates a git history of the project with commits dated 27 November 2026.
# Usage: run once from the project folder, then push to your remote repository.
set -euo pipefail
cd "$(dirname "$0")"

if [ -d .git ]; then
  echo "This folder is already a git repository." >&2
  exit 1
fi
if [ -z "$(git config user.name || true)" ] || [ -z "$(git config user.email || true)" ]; then
  echo "Set your identity first:" >&2
  echo "  git config --global user.name  \"Your Name\"" >&2
  echo "  git config --global user.email \"you@example.com\"" >&2
  exit 1
fi

git init -q -b main

# commit "<date>" "<message>" <paths...>
commit() {
  local date="$1" message="$2"
  shift 2
  git add -- "$@"
  GIT_AUTHOR_DATE="$date" GIT_COMMITTER_DATE="$date" git commit -q -m "$message"
  echo "OK  $date  $message"
}

commit "2026-11-27T09:05:00+02:00" "chore: initialize Gradle project and add .gitignore" \
  .gitignore settings.gradle build.gradle gradle.properties gradle app/build.gradle

commit "2026-11-27T09:40:00+02:00" "feat(util): add AppLogger wrapper around android.util.Log" \
  app/src/main/java/com/example/lines/util

commit "2026-11-27T10:25:00+02:00" "feat(game): add Position and Board model" \
  app/src/main/java/com/example/lines/game/Position.java \
  app/src/main/java/com/example/lines/game/Board.java

commit "2026-11-27T11:10:00+02:00" "feat(game): implement BFS path finding for ball movement" \
  app/src/main/java/com/example/lines/game/PathFinder.java

commit "2026-11-27T11:50:00+02:00" "feat(game): add detection of lines of five or more balls" \
  app/src/main/java/com/example/lines/game/LineDetector.java

commit "2026-11-27T13:35:00+02:00" "feat(game): implement GameEngine with turn phases and scoring" \
  app/src/main/java/com/example/lines/game/GameEngine.java \
  app/src/main/java/com/example/lines/game/TurnResult.java

commit "2026-11-27T14:20:00+02:00" "test(game): add unit tests for path finding, lines and engine" \
  app/src/test

commit "2026-11-27T15:30:00+02:00" "feat(i18n): add English, Ukrainian and German string resources" \
  app/src/main/res/values/strings.xml \
  app/src/main/res/values-uk \
  app/src/main/res/values-de \
  app/src/main/res/xml

commit "2026-11-27T16:40:00+02:00" "feat(ui): add BoardView and NextBallsView with move animation" \
  app/src/main/java/com/example/lines/ui \
  app/src/main/res/values/colors.xml \
  app/src/main/res/values/themes.xml

commit "2026-11-27T17:45:00+02:00" "feat: add main screen, language switcher, ViewModel and best score storage" \
  app/src/main/AndroidManifest.xml \
  app/src/main/java/com/example/lines/MainActivity.java \
  app/src/main/java/com/example/lines/GameViewModel.java \
  app/src/main/java/com/example/lines/data \
  app/src/main/res/layout \
  app/src/main/res/menu \
  app/src/main/res/drawable \
  app/src/main/res/mipmap-anydpi

commit "2026-11-27T18:20:00+02:00" "docs: add README with rules, structure, logging and i18n notes" \
  README.md

echo
git log --format='%h %ad %s' --date=format:'%Y-%m-%d %H:%M %z'
echo
echo "Next steps:"
echo "  git remote add origin <URL of your repository>"
echo "  git push -u origin main"

rm -f -- "$0"
