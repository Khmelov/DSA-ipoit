#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../../../../.."
pkg=by.it.group510971.stryhelski
src=src/by/it/group510971/stryhelski
out=build/stryhelski
cp="$out:src:init.jar"

if [[ -z "${JAVA_HOME:-}" ]]; then
    for home in /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home /usr/local/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home; do
        if [[ -x "$home/bin/javac" ]]; then JAVA_HOME=$home; break; fi
    done
fi
if [[ -n "${JAVA_HOME:-}" ]]; then export PATH="$JAVA_HOME/bin:$PATH"; fi
if [[ "$(javac -version 2>&1)" != "javac 21"* ]]; then
    echo "Нужен JDK 21. Проверьте JAVA_HOME и инструкции в $src/README.md" >&2
    exit 1
fi

mkdir -p "$out"
javac --release 21 -encoding UTF-8 -cp init.jar -d "$out" "$src"/lesson*/*.java
case "${1:-test}" in
    build) echo "Готово. Классы в $out" ;;
    test)
        tests=()
        for file in "$src"/lesson*/*Test*.java; do
            name=${file#"$src"/}
            if [[ -n "${2:-}" && ${name%%/*} != "$2" ]]; then continue; fi
            name=${name%.java}
            tests+=("$pkg.${name//\//.}")
        done
        if [[ ${#tests[@]} == 0 ]]; then echo "Урок не найден. Пример: test lesson09" >&2; exit 1; fi
        java -cp "$cp" org.junit.runner.JUnitCore "${tests[@]}"
        ;;
    *) java -cp "$cp" "$pkg.$1" ;;
esac
