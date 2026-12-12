# To-Do Mogg

## Запуск

Открыть папку ToDoMock в Android Studio, выбрать устройство или эмулятор и запустить конфигурацию `app`. Для сборки нужен Android SDK 37. Поставляемый APK поддерживает Android 7.0 и новее.

Сборка из корня проекта на macOS и Linux:

```bash
bash ./gradlew assembleDebug
```

APK находится в `app/build/outputs/apk/debug/`. Приложение хранит задачи на устройстве и работает без подключения к сети.

## Структура

- `MainActivity.kt` — список, фильтры и добавление задач.
- `DetailActivity.kt` — карточка, редактирование и удаление.
- `TaskStore.kt` — сохранение задач в SharedPreferences.
- `Appearance.kt`, `SettingsActivity.kt` — темы и цвет акцента.
- `StatsActivity.kt` — статистика выполнения.
- `app/src/main/res/layout/` — разметка экранов.
- `app/src/main/res/values/` и `values-night/` — палитры оформления.
