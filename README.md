# Аптека · Приёмка поставки

[![Android](https://github.com/Kearchik/pharmacy-checklist/actions/workflows/android.yml/badge.svg)](https://github.com/Kearchik/pharmacy-checklist/actions/workflows/android.yml)

Учебное приложение на Kotlin и Jetpack Compose. Модуль 3, задания 1–8.

В поставке АП-024 накладная уже сверена. Откройте «Осмотреть упаковки», вернитесь к списку и нажмите на флажок. Прогресс изменится с 1/3 на 2/3. В каталоге можно уточнить, как учитывать товар, а в счётчике — добавить упаковку или отменить последнее нажатие.

## Запуск

Откройте корневую папку в Android Studio. Используйте JDK 17 или 21, Android SDK 36 и Gradle 8.14. Выберите модуль `app` и эмулятор с API 26 или новее. Для первой синхронизации нужен интернет.

При наличии Gradle 8.14 выполните из корня проекта:

```sh
gradle assembleDebug testDebugUnitTest
gradle connectedDebugAndroidTest
```

Первая команда собирает APK и выполняет проверки на JVM. Вторая запускает тесты на подключённом устройстве. Для создания локальных скриптов запуска есть команда `gradle wrapper --gradle-version 8.14`.

## Где искать задания

| № | Содержание | Исходники |
|---|---|---|
| 1 | Девять карточек товаров в LazyColumn | [Catalog.kt](app/src/main/java/com/example/todolist/presentation/ui/screen/Catalog.kt) |
| 2 | Палитра, формы и Rubik | [Оформление](app/src/main/java/com/example/todolist/ui/theme) · [Лицензия](OFL.txt) |
| 3 | Шесть событий в Logcat с тегом PharmacyLife | [MainActivity.kt](app/src/main/java/com/example/todolist/MainActivity.kt) |
| 4 | Подсчёт упаковок при пересоздании экрана | [CounterViewModel.kt](app/src/main/java/com/example/todolist/presentation/viewmodel/CounterViewModel.kt) |
| 5 | Переходы между списком, заданием, справкой и инструментами | [PharmacyNav.kt](app/src/main/java/com/example/todolist/navigation/PharmacyNav.kt) |
| 6 | Отдельный экран или две панели в зависимости от ширины | [Delivery.kt](app/src/main/java/com/example/todolist/presentation/ui/screen/Delivery.kt) |
| 7 | Чтение [трёх задач](app/src/main/assets/tasks.json) и изменение статуса | [Data](app/src/main/java/com/example/todolist/data) · [Domain](app/src/main/java/com/example/todolist/domain) · [Presentation](app/src/main/java/com/example/todolist/presentation) |
| 8 | Пять модульных и шесть интерфейсных тестов | [JUnit](app/src/test/java/com/example/todolist/DeliveryTest.kt) · [Compose](app/src/androidTest/java/com/example/todolist/PharmacyUiTest.kt) |

## Проверка на эмуляторе

[GitHub Actions](https://github.com/Kearchik/pharmacy-checklist/actions) запускает проверки на Android 14 (API 34). В разделе Artifacts откройте Pharmacy. В каталоге `captures` находятся PNG, журнал жизненного цикла и протокол AndroidJUnitRunner. Для повторения этой процедуры на отдельном тестовом эмуляторе соберите `gradle assembleDebug assembleDebugAndroidTest` и выполните `bash capture.sh` с доступным в PATH adb.

Отметки приёмки хранятся в памяти. При новом запуске процесса список загружается из JSON. Количество упаковок хранится в SavedStateHandle и не сбрасывается при повороте экрана.
