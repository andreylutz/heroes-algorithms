#!/bin/sh
set -eu

case "$*" in
  "") prepare_only=false ;;
  --prepare-only) prepare_only=true ;;
  *) printf 'Usage: %s [--prepare-only]\n' "$0" >&2; exit 2 ;;
esac

project_dir=$(cd "$(dirname "$0")" && pwd)
game_dir="$project_dir/game"
build_jar="$project_dir/out/heroes-algorithms.jar"

if [ ! -f "$game_dir/Heroes Battle-1.0.0.jar" ] || [ ! -d "$game_dir/assets" ]; then
  printf 'Распакуйте клиент Heroes Battle-1.0.0.jar с папками assets и jars в %s\n' "$game_dir" >&2
  exit 1
fi

mkdir -p "$project_dir/out"
(
  classes_dir=$(mktemp -d "$project_dir/out/classes.XXXXXX")
  trap 'rm -rf "$classes_dir"' 0
  javac --release 17 -encoding UTF-8 \
    -cp "$project_dir/libs/heroes_task_lib-1.0-SNAPSHOT.jar" \
    -d "$classes_dir" "$project_dir"/src/main/java/com/heroes_task/programs/*.java
  jar --create --file "$build_jar" -C "$classes_dir" .
)

mkdir -p "$game_dir/jars"
if [ -f "$game_dir/jars/obf.jar" ] && [ ! -f "$game_dir/obf.original.jar" ]; then
  cp -p "$game_dir/jars/obf.jar" "$game_dir/obf.original.jar"
fi
cp "$build_jar" "$game_dir/jars/obf.jar"

if [ "$prepare_only" = true ]; then
  printf 'Собрано: %s\nПодключено: %s\n' "$build_jar" "$game_dir/jars/obf.jar"
  exit 0
fi

cd "$game_dir"
case "$(uname -s)" in
  Darwin) exec java -XstartOnFirstThread -jar "Heroes Battle-1.0.0.jar" ;;
  *) exec java -jar "Heroes Battle-1.0.0.jar" ;;
esac
