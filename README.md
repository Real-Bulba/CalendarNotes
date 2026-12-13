# CalendarNotes

Курсовая работа по Java, тема № 12. В календаре можно выбрать дату, добавить заметку, удалить одну запись или очистить день. Праздники и выходные в России проверяются через [isDayOff](https://www.isdayoff.ru/).

## Запуск

Распакуйте проект и откройте терминал в папке с этим файлом. Нужна Java 16 или 17 (x64). JavaFX уже есть в JAR.

```
java -version
java -jar release/CalendarNotes.jar
```

Если первая команда показывает `1.8`, запущена Java 8. Выберите [Java 17](https://adoptium.net/temurin/releases/?version=17) и откройте терминал заново.

Заметки хранятся в файле `CalendarNotes/notes.tsv` в домашней папке пользователя. Без интернета с ними тоже можно работать.

## Сборка и тесты

В PowerShell с JDK 17 выполните `.\gradlew.bat clean test jar javadoc`. В Linux используйте `./gradlew clean test jar javadoc`.

Готовый JAR появится в `build/libs`. Копии [документации](docs/javadoc/index.html) и [результатов тестов](docs/tests/index.html) можно открыть в браузере из распакованного проекта.
