# Heroes Algorithms

Heroes — пошаговая тактическая игра, в которой две армии сражаются на клеточном поле.

## Боевые механики

- **Состав армии.** Подбор юнитов для противника с учётом бюджета, силы атаки и здоровья.
- **Ход боя.** Очерёдность действий, атаки и завершение раунда.
- **Выбор цели.** Определение юнитов, открытых для атаки.
- **Маршрут к цели.** Поиск кратчайшего пути в обход занятых клеток с возможностью ходить по диагонали.

## Сборка

Для сборки нужен JDK 17 или новее. Выполните команды из корня репозитория в терминале macOS или Linux.

```sh
mkdir -p out/classes
javac --release 17 -encoding UTF-8 \
  -cp libs/heroes_task_lib-1.0-SNAPSHOT.jar \
  -d out/classes src/main/java/com/heroes_task/programs/*.java
jar --create --file out/heroes-algorithms.jar -C out/classes .
```

Готовый файл появится в `out/heroes-algorithms.jar`.

## Запуск в игре

Для запуска нужен клиент `Heroes Battle-1.0.0.jar` с папками `assets` и `jars`. Храните его отдельно от репозитория в каталоге без кириллицы в пути.

Чтобы проверить новую сборку, сохраните исходный `obf.jar` за пределами папки `jars`, а собранный `heroes-algorithms.jar` скопируйте на его место под именем `obf.jar`. Запускайте игру из каталога клиента.

На macOS

```sh
java -XstartOnFirstThread -jar "Heroes Battle-1.0.0.jar"
```

На Windows и Linux

```sh
java -jar "Heroes Battle-1.0.0.jar"
```
