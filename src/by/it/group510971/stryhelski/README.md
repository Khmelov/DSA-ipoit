# Запуск Java из терминала на macOS

Команды ниже выполняются из корня проекта в zsh. На этом Mac путь такой.

```sh
cd ~/projects/AiSD/DSA-ipoit
run=src/by/it/group510971/stryhelski/run.sh
```

Переменную `run` задавайте заново после открытия терминала.

## 1. Проверить Java

```sh
java -version
javac -version
```

Нужен **JDK 21**. Команда `java` запускает программу, а `javac` компилирует исходники.
Если обе команды показывают версию 21, переходите к запуску.
JUnit и учебный класс `HomeWork` уже есть в корневом `init.jar`. Maven, Gradle и IDE для этих команд не нужны.

Если видите `Unable to locate a Java Runtime` или другую версию, установите JDK через Homebrew.

```sh
brew install openjdk@21
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
```

Чтобы обычные команды `java` и `javac` работали и в новых окнах терминала, добавьте обе строки `export` в конец `~/.zshrc` один раз. При пустом `JAVA_HOME` скрипт сам ищет JDK 21 в стандартных каталогах Homebrew.

## 2. Запустить решение

Скрипт каждый раз компилирует только пакет `stryhelski`. В аргументе укажите папку урока и имя класса через точку без расширения `.java`.

```sh
bash "$run" lesson01.FiboA
bash "$run" lesson03.A_Huffman
bash "$run" lesson04.B_MergeSort
```

Последняя команда выводит `2 2 3 9 9`. Уроки 01–08 берут примеры из `main` или соседних файлов `.txt`. Чтобы поменять данные, редактируйте свою копию в папке урока.

Уроки 13 и 14 читают из терминала. Можно сразу передать ввод через конвейер.

```sh
printf '%s\n' '0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1' | bash "$run" lesson13.GraphA
printf '%s\n' 'a+b' 'b+c' 'end' | bash "$run" lesson14.SitesB
printf '5\n' | bash "$run" lesson14.StatesHanoiTowerC
```

Ожидаемые ответы по порядку — `0 1 2 3`, `3` и `1 4 8 18`. При ручном вводе для `SitesB` завершите список отдельной строкой `end`.

Сканеры урока 15 читают весь каталог `src`. Их вывод зависит от набора файлов.

```sh
bash "$run" lesson15.SourceScannerC
```

## 3. Проверить решения

У структур данных в уроках 09–12 нет `main`. Запускайте их через JUnit.

```sh
bash "$run" test lesson09
bash "$run" test
```

Первая команда проверяет один урок, вторая — все 15. При успехе последняя строка полного прогона содержит `OK (45 tests)`. Для сохранения длинного вывода выполните `bash "$run" test > /tmp/stryhelski-tests.log 2>&1` и затем `tail -30 /tmp/stryhelski-tests.log`.

Предупреждение компилятора `unchecked or unsafe operations` связано с приведением типов в тестах уроков 09–12. В этих уроках реализованы обязательные методы из заданий. Часть дополнительных операций интерфейсов, например `subList` и `entrySet`, не поддерживается.

В уроке 13 добавлены примеры графов. В уроке 14 размеры групп точек и сайтов выводятся по убыванию согласно проверке JUnit. В уроке 15 тест C создаёт файлы во временной папке, поскольку в этом репозитории после решения нет двух близких реализаций FiboA. Сами сканеры работают только на чтение.

## 4. Собрать и запустить вручную

Эти команды позволяют выполнить несколько запусков после одной компиляции. После изменения исходников повторите команду `javac`.

```sh
mkdir -p build/stryhelski
javac --release 21 -encoding UTF-8 -cp init.jar -d build/stryhelski src/by/it/group510971/stryhelski/lesson*/*.java
classes=build/stryhelski:src:init.jar
java -cp "$classes" by.it.group510971.stryhelski.lesson04.B_MergeSort
java -cp "$classes" org.junit.runner.JUnitCore by.it.group510971.stryhelski.lesson04.Lesson04Test
```

В `-cp` указаны скомпилированные классы, каталог `src` с входными файлами и библиотека тестов. Если программа не находит данные, проверьте, что в текущем каталоге есть `src` и `init.jar`.
