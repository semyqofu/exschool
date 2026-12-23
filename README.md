# Exschool

Лёгкий Android-клиент для электронного дневника **Моя школа** (`gosuslugi.ru/school`) в дизайне **Material 3 Expressive** на **Kotlin + Jetpack Compose**.

## Возможности

- **Material 3 Expressive UI**: `MaterialExpressiveTheme`, пружинная физика (`MotionScheme.expressive()`), динамические цвета **Material You** (Android 12+), светлая/тёмная/системная тема и плавающая капсульная панель навигации (`ExpressiveFloatingNavBar`).
- **Расписание уроков**: свайп между днями (`HorizontalPager`), выбор недели и даты, карточка урока с подробностями (учитель, кабинет, тема, оценки и домашнее задание).
- **Домашние задания**: отметка выполнения с морфингом формы карточки, дедупликация повторяющегося текста заданий, кнопка быстрого копирования, вложения и пустое состояние для свободных дней.
- **Оценки**: сортировка по предметам, по дате и итоговые оценки (связанная `ButtonGroup` / `ToggleButton` в M3E), корректный расчёт среднего балла с учётом весов (`×1.5`, `×2`, `×3`).
- **Посещаемость**: раздел в **Настройках** с общей сводкой, группировкой пропусков по неделям и дням, временем уроков, причиной пропуска и бейджами `УП` / `Н`.
- **Авторизация и безопасность**: вход через встроенный `WebView` Госуслуг, локальное хранение сессии с шифрованием **Android Keystore (AES-256-GCM)**, фоновое обновление cookie при `401/403` и кэширование данных дневника.
- **Тактильный отклик**: централизованная вибрация (`AppHaptics`) на панели навигации, кнопках, карточках и свайпах с переключателем в **Настройках**.
- **Адаптивная иконка**: оранжевая форма *cookie* с голубым учебником и `<monochrome>`-слоем для **Themed Icons** (Android 13+).

## Сборка

Требования: JDK 17+ (или Android Studio JBR), Android SDK (`compileSdk 37.1`, `minSdk 24`).

```bash
# Unit-тесты
./gradlew testDebugUnitTest

# Debug APK
./gradlew assembleDebug

# Release APK (R8 + сжатие ресурсов; для подписи задайте переменные окружения)
ANDROID_KEYSTORE_PATH=/path/to/keystore.jks \
ANDROID_KEYSTORE_PASSWORD=... \
ANDROID_KEY_ALIAS=... \
ANDROID_KEY_PASSWORD=... \
./gradlew assembleRelease
```

## Стек

- Kotlin `2.4.21`, Jetpack Compose, Material 3 Expressive (`compose-bom:2026.11.01`)
- Retrofit `3.0.0`, Gson `2.15.0`, OkHttp `5.5.1`, Kotlin Coroutines `1.11.0`
- Android Keystore AES-256-GCM (`SessionStore`), JUnit `4.13.2`
- Package: `com.semyqofu.exschool`
- Version: `1.0.0`
