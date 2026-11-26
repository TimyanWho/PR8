# RoomLibraryLab — Практическая работа, вариант 1

Android-проект на Kotlin с Room. По методичке «консоль» реализована через Logcat с тегом `ROOM_LAB`.

## Открытие

Откройте в Android Studio корневую папку `RoomLibraryLab` (в ней находится `settings.gradle.kts`). Используется Android Gradle Plugin 9.4.0, Gradle 9.6.0, встроенный Kotlin в AGP, JDK 17, compileSdk 37, Room 2.8.5 и KSP 2.3.12.

В проект включены `gradlew` и `gradlew.bat`. Это небольшие bootstrap-скрипты, которые при первом запуске скачивают Gradle 9.6.0 в пользовательскую папку Gradle и запускают его. Поэтому при первом Gradle Sync требуется интернет.

## Запуск

1. Дождитесь Gradle Sync.
2. Запустите приложение на эмуляторе или устройстве.
3. Откройте Database Inspector и сделайте скриншот пустых таблиц `authors` и `books`.
4. Нажмите «Запустить сценарий».
5. В Logcat выберите фильтр `ROOM_LAB`.
6. Обновите Database Inspector и сделайте скриншот таблиц после выполнения команд.

Кнопка «Очистить базу данных» сбрасывает содержимое таблиц и автоинкрементные ID.

## Команды

`add author|Имя|Страна`

`add book|authorId|Название|Год|Страницы|PAPER/EBOOK/AUDIO`

`addmany authors|Имя,Страна;Имя,Страна`

`addmany books|authorId,Название,Год,Страницы,Формат;...`

`update author|id|Имя|Страна`

`update book|id|authorId|Название|Год|Страницы|Формат`

`delete author|id`

`delete book|id`

`list`, `list authors`, `list books`, `find authorId year`, `stat`, `join`, `seed1000 authorId`.

## Примечание

Первая сборка требует доступа к интернету для загрузки Gradle, Android Gradle Plugin, KSP, Room и других зависимостей. Для экспорта Room-схем используется `app/schemas`.
