#!/usr/bin/env bash
# Stop-хук KEEP_THEM: код изменён, а docs нет -> один раз просит обновить спецификацию.
# Только читает git. Ничего не коммитит.
input=$(cat)
# Повторная остановка после напоминания: пропускаем, чтобы не зациклиться.
if echo "$input" | grep -q '"stop_hook_active"[[:space:]]*:[[:space:]]*true'; then
  exit 0
fi
cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
status=$(git status --porcelain 2>/dev/null) || exit 0
code=$(echo "$status" | cut -c4- | grep -E '^(app/src/|app/build\.gradle|build\.gradle|settings\.gradle|gradle/)' )
[ -z "$code" ] && exit 0
docs=$(echo "$status" | cut -c4- | grep -E '^(docs/|CLAUDE\.md)')
[ -n "$docs" ] && exit 0
{
  echo "Код изменён, а docs/ нет. Запусти /sync-docs и обнови карточки модулей."
  echo "Если docs не нужно менять, напиши в ответе: «docs не затронуты, потому что …»."
  echo "Изменённые файлы:"
  echo "$code" | head -20
} >&2
exit 2
