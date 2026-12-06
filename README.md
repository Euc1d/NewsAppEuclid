[README (1).md](https://github.com/user-attachments/files/35952126/README.1.md)
# NewsAppEuclid

**Нативный Android-агрегатор новостей с реактивным локальным хранилищем, настраиваемой фоновой синхронизацией и подписками на произвольные темы.**

Приложение разработано на Kotlin и Jetpack Compose. Основной акцент — не только интерфейс, но и инженерная составляющая новостной ленты: хранение данных, синхронизация, устранение дубликатов, фоновые задачи, системные разрешения и отделение бизнес-логики от деталей Android Framework.

![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2F%20UDF-24292F?style=flat-square)

[Скриншоты](#скриншоты) · [Инженерные решения](#инженерные-решения) · [Архитектура](#архитектура) · [Фоновая синхронизация](#фоновая-синхронизация) · [Стек](#технологический-стек) · [Запуск](#запуск-проекта)

## Скриншоты
<img width="591" height="1280" alt="image" src="https://github.com/user-attachments/assets/a09d4b73-e1c8-4beb-9d5d-e19ccd62c54c" />
<img width="591" height="1280" alt="image" src="https://github.com/user-attachments/assets/627ef3e0-1943-4c91-9fc7-a1650dc9281d" />
<img width="376" height="812" alt="image" src="https://github.com/user-attachments/assets/b51c0cc9-ca48-4b07-8742-69aa6248c987" />
<img width="351" height="803" alt="image" src="https://github.com/user-attachments/assets/71d881c0-11d7-4818-a856-5925c6e7cc55" />


| Персональная лента | Настройки | Фоновое уведомление | Системный канал уведомлений |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/feed.png" width="185" alt="Подписки на темы и персональная лента" /> | <img src="docs/screenshots/settings.png" width="185" alt="Язык, интервал обновления, уведомления и Wi-Fi" /> | <img src="docs/screenshots/notification.png" width="185" alt="Уведомление о новых статьях" /> | <img src="docs/screenshots/notification-channel.png" width="185" alt="Канал New Articles в системных настройках Android" /> |
| Фильтрация по темам, просмотр и отправка статей | Управление частотой обновления и сетью | Уведомление о новых публикациях | Нативное управление уведомлениями средствами Android |

На скриншотах — работающее приложение, фоновое уведомление и зарегистрированный системный канал Android.

## Инженерные решения

| Задача | Реализация |
| --- | --- |
| Сохранить доступ к новостям без интернета | Лента на базе Room: UI наблюдает за локальными данными, а не отображает HTTP-ответы напрямую. |
| Одна статья может относиться к нескольким подпискам | Составной первичный ключ (`url`, `topic`), обработка конфликтов при вставке и дедупликация на уровне доменных моделей. |
| При удалении подписки не должны оставаться связанные с ней записи | Внешний ключ с каскадным удалением и индекс по теме подписки. |
| Изменение настроек не должно порождать дубли фоновых задач | Реактивное наблюдение за конфигурацией и уникальная периодическая задача WorkManager. |
| Фоновые операции должны учитывать ресурсы устройства | Ограничения по сети, опциональное обновление через нетарифицируемую сеть и проверка уровня заряда батареи. |
| Повторные жесты обновления и ошибки не должны оставлять UI в состоянии загрузки | Защита от повторного запуска, сброс состояния через `try/finally` и корректное пробрасывание отмены корутин. |
| Уведомления требуют большего, чем переключатель в настройках | Runtime-разрешение Android 13+, переход в системные настройки, сверка разрешений при возвращении в приложение и уведомления только после добавления новых записей. |

## Функциональность

- Подписки на произвольные темы по ключевым словам вместо фиксированного набора категорий.
- Объединение и фильтрация подписок в общей ленте с сортировкой по дате публикации.
- Доступ к ранее загруженным метаданным статей без интернета.
- Ручное обновление с собственным Pull-to-Refresh и автоматическая фоновая синхронизация.
- Выбор языка поиска: английский, русский, французский или немецкий.
- Семь интервалов синхронизации — от 15 минут до 24 часов; ограничение обновлений нетарифицируемой сетью.
- Уведомления при появлении новых статей.
- Открытие оригинальной публикации, отправка ссылки через Android Intents, очистка статей выбранных тем.
- Material 3, системная тёмная тема, динамические цвета Android 12+, Edge-to-Edge и нативный Splash Screen.

## Архитектура

Проект реализован в **одном Gradle-модуле с разделением на пакеты по принципам Clean Architecture**. В Presentation используется однонаправленный поток данных (UDF) с MVI-подобным управлением состоянием и командами. Presentation зависит от Use Cases, а контракты репозиториев отделяют бизнес-логику от конкретных источников данных.

```mermaid
flowchart TD
    UI[Compose-экраны] -->|Команды| VM[ViewModels]
    VM -->|StateFlow| UI
    VM --> UC[Domain Use Cases]
    W[RefreshDataWorker] --> UC
    UC --> NR[Контракт NewsRepository]
    UC --> SR[Контракт SettingsRepository]
    NR --> NRI[NewsRepositoryImpl]
    SR --> SRI[SettingsRepositoryImpl]
    NRI --> API[Retrofit / NewsAPI]
    NRI --> DB[(Room)]
    NRI --> WM[WorkManager]
    SRI --> DS[(Preferences DataStore)]
    WM --> W
```

| Слой | Ответственность |
| --- | --- |
| `presentation` | Compose-экраны, ViewModels, состояние экрана, sealed-команды, навигация, тема и координация запуска приложения. |
| `domain` | Модели статей и настроек, контракты репозиториев, Use Cases и преобразование конфигурации. |
| `data` | Retrofit-сервис и DTO, Room-модели и DAO, реализации репозиториев, мапперы, фоновый Worker и работа с уведомлениями. |

### Реактивное управление состоянием

Экран подписок использует приватный `MutableStateFlow` и предоставляет состояние только для чтения. Действия пользователя представлены sealed-командами: изменение подписок, выбор тем, обновление ленты и очистка кеша.

Поток статей формируется на основе выбранных тем:

```text
Выбранные темы → distinctUntilChanged → flatMapLatest → Room Flow → UI state
```

`distinctUntilChanged` предотвращает повторный запуск наблюдения при изменении несвязанных частей состояния. `flatMapLatest` переключает наблюдение на актуальный запрос к базе при изменении фильтра. При обновлении списка подписок сохраняется предыдущий выбор тем, а новые темы выбираются по умолчанию.

Бизнес-операции выполняются в `viewModelScope`. При ручном обновлении состояние загрузки сбрасывается в `finally`, в том числе при возникновении исключения.

**Исходный код:** [SubscriptionsViewModel](app/src/main/java/com/example/newsappeuclid/presentation/screens/subscription/SubscriptionsViewModel.kt) · [SettingsViewModel](app/src/main/java/com/example/newsappeuclid/presentation/screens/settngs/SettingsViewModel.kt)

## Локальное хранение и целостность данных

Room выступает источником данных для отображаемых статей и подписок. Retrofit загружает данные из сети, мапперы преобразуют их в модели базы, а DAO предоставляет реактивные запросы. Сетевые ответы не обновляют экран в обход базы данных.

```mermaid
flowchart LR
    API[NewsAPI] --> DTO[Сетевой DTO]
    DTO --> MAP[Маппер]
    MAP --> DB[(Room)]
    DB --> FLOW[Реактивный запрос]
    FLOW --> DOMAIN[Доменные модели]
    DOMAIN --> STATE[Состояние ViewModel]
    STATE --> UI[Compose-лента]
```

### Реляционная модель

```mermaid
erDiagram
    SUBSCRIPTION ||--o{ ARTICLES : contains
    SUBSCRIPTION {
        string topic PK
    }
    ARTICLES {
        string url PK
        string topic PK, FK
        string title
        string description
        string imageUrl
        string sourceName
        long publishedAt
    }
```

- **Составной первичный ключ.** Статья уникальна в рамках конкретной темы, а не всей базы. Это позволяет одной публикации относиться к нескольким подпискам.
- **Обработка конфликтов при вставке.** `OnConflictStrategy.IGNORE` предотвращает повторную вставку пары «статья — тема». Возвращаемые идентификаторы позволяют отличить новые записи от проигнорированных конфликтов.
- **Дедупликация между темами.** Одинаковые доменные модели объединяются с помощью `distinct()` после преобразования данных из базы.
- **Ссылочная целостность.** `ON DELETE CASCADE` удаляет связанные записи при удалении подписки, не затрагивая принадлежность статьи к другим темам.
- **Индексирование и фильтрация.** Поле `topic` индексируется; DAO фильтрует выбранные темы и сортирует статьи по времени публикации.

При ошибке сетевого запроса репозиторий логирует исключение и возвращает пустой результат, не заменяя уже сохранённый кеш. `CancellationException` пробрасывается дальше, чтобы сохранить корректную кооперативную отмену корутин.

Офлайн-доступ распространяется на сохранённые метаданные статей. Открытие полных публикаций и загрузка некешированных изображений требуют подключения к интернету.

**Исходный код:** [ArticleDbModel](app/src/main/java/com/example/newsappeuclid/data/local/ArticleDbModel.kt) · [NewsDao](app/src/main/java/com/example/newsappeuclid/data/local/NewsDao.kt) · [NewsMapper](app/src/main/java/com/example/newsappeuclid/data/mapper/NewsMapper.kt) · [NewsRepositoryImpl](app/src/main/java/com/example/newsappeuclid/data/repository/NewsRepositoryImpl.kt)

## Фоновая синхронизация

Фоновые обновления выполняются через Android WorkManager независимо от экрана новостей. `NewsApp` предоставляет собственную конфигурацию WorkManager с `HiltWorkerFactory`, а менеджер запуска начинает наблюдение за настройками синхронизации при старте приложения.

```mermaid
flowchart TD
    A[Запуск приложения] --> B[Наблюдение за DataStore]
    B --> C[Преобразование в RefreshConfig]
    C --> D[distinctUntilChanged]
    D --> E[Уникальная периодическая задача]
    E --> F{Условия сети и батареи выполнены?}
    F -->|Да| G[RefreshDataWorker]
    G --> H[Загрузка статей по подпискам]
    H --> I[Вставка новых записей в Room]
    I --> J{Есть новые записи и включены уведомления?}
    J -->|Да| K[Уведомление пользователя]
    J -->|Нет| L[Завершение задачи]
    K --> L
```

| Решение | Реализация |
| --- | --- |
| Единственная периодическая задача | `enqueueUniquePeriodicWork` с фиксированным именем задачи. |
| Применение новых настроек | `CANCEL_AND_REENQUEUE` заменяет существующее расписание. |
| Игнорирование несвязанных изменений | `RefreshConfig` содержит язык, интервал и сетевые настройки; `distinctUntilChanged()` отфильтровывает эквивалентные конфигурации. |
| Экономия мобильного трафика | `NetworkType.UNMETERED` при включённом режиме Wi-Fi-only, иначе `CONNECTED`. |
| Учёт состояния батареи | `setRequiresBatteryNotLow(true)`. |
| Повторное использование бизнес-логики | `CoroutineWorker` получает Use Cases и помощник для уведомлений через Hilt Assisted Injection. |
| Предотвращение лишних уведомлений | Уведомление отправляется только при добавлении хотя бы одной новой статьи по подпискам и при включённых уведомлениях. |

Периодическое выполнение работает по принципу best effort: фактическое время запуска определяется Android с учётом системного планировщика и заданных ограничений. Выбранный интервал не является точным таймером.

**Исходный код:** [NewsApp](app/src/main/java/com/example/newsappeuclid/NewsApp.kt) · [AppStartUpManager](app/src/main/java/com/example/newsappeuclid/presentation/startup/AppStartUpManager.kt) · [StartRefreshDataUseCase](app/src/main/java/com/example/newsappeuclid/domain/usecases/subsctiption/StartRefreshDataUseCase.kt) · [RefreshDataWorker](app/src/main/java/com/example/newsappeuclid/data/background/RefreshDataWorker.kt)

## Работа с Android SDK и UX

| Область | Реализация |
| --- | --- |
| Совместимость уведомлений | Notification Channels на API 26+, runtime-разрешение на API 33+ и неизменяемый `PendingIntent`. |
| Восстановление разрешений | При отказе в разрешении показывается Snackbar с переходом в системные настройки. Состояние уведомлений сверяется при возвращении приложения в состояние Resume. |
| Хранение настроек | Preferences DataStore с типизированными ключами, значениями по умолчанию, реактивным чтением и транзакционным обновлением. |
| Собственный Pull-to-Refresh | Анимация вращения стрелки, масштабирование через spring-анимацию, индикация загрузки и тактильный отклик при достижении порога обновления. |
| Отрисовка ленты | Lazy-списки, ключи элементов на основе URL, асинхронная загрузка изображений через Coil, ограничение высоты изображений и обработка переполнения текста. |
| Нативные интеграции | `ACTION_VIEW` для открытия статей, `ACTION_SEND` для отправки ссылок, Splash Screen и Edge-to-Edge. |
| Единый визуальный стиль | Material 3, системная тёмная тема, динамические цвета Android 12+, строковые ресурсы для подписей и описаний элементов интерфейса. |

**Исходный код:** [SettingsScreen](app/src/main/java/com/example/newsappeuclid/presentation/screens/settngs/SettingsScreen.kt) · [NotificationsHelper](app/src/main/java/com/example/newsappeuclid/data/background/NotificationsHelper.kt) · [SubscriptionsScreen](app/src/main/java/com/example/newsappeuclid/presentation/screens/subscription/SubscriptionsScreen.kt) · [SettingsRepositoryImpl](app/src/main/java/com/example/newsappeuclid/data/repository/SettingsRepositoryImpl.kt)

## Технологический стек

| Область | Технологии |
| --- | --- |
| Язык и асинхронность | Kotlin 2.3.20, Coroutines, Flow, StateFlow |
| UI и навигация | Jetpack Compose BOM 2026.02.00, Material 3, Navigation Compose |
| Dependency Injection | Dagger Hilt 2.59.2, интеграция Hilt с WorkManager, KSP |
| Сеть | Retrofit 3.0.0, Kotlinx Serialization, NewsAPI |
| Хранение данных | Room 2.8.4, Preferences DataStore 1.2.1 |
| Фоновые задачи | WorkManager 2.12.0 |
| Изображения | Coil 3.4.0, сетевой транспорт OkHttp |
| Сборка | Gradle Kotlin DSL, Version Catalog, AGP 9.0.1, Java 21 |
| Android | minSdk 24 · compileSdk 36 · targetSdk 36 |

Версии указаны на основе [Version Catalog](gradle/libs.versions.toml) и [конфигурации сборки приложения](app/build.gradle.kts).

## Структура проекта

```text
app/src/main/java/com/example/newsappeuclid/
├── NewsApp.kt
├── data/
│   ├── background/       # Worker и уведомления
│   ├── local/            # Room-модели и DAO
│   ├── mapper/           # Преобразования DTO / DB / Domain
│   ├── remote/           # NewsAPI-сервис и DTO
│   └── repository/       # Реализации репозиториев
├── domain/
│   ├── entity/           # Статьи, настройки, конфигурация обновления
│   ├── mapper/           # Преобразование конфигурации
│   ├── repository/       # Контракты репозиториев
│   └── usecases/         # Операции с подписками и настройками
└── presentation/
    ├── MainActivity.kt
    ├── navigation/
    ├── screens/          # Подписки и настройки
    ├── startup/          # Запуск синхронизации
    ├── ui/               # Тема и UI-ресурсы
    └── utils/
```

## Запуск проекта

**Требования:** Android Studio с поддержкой AGP 9.0.1, JDK 21, Android SDK 36 и ключ [NewsAPI](https://newsapi.org/).

1. Клонировать репозиторий:

   ```bash
   git clone https://github.com/Euc1d/NewsAppEuclid.git
   cd NewsAppEuclid
   ```

2. Создать файл `keystore.properties` в корне проекта (рядом с `settings.gradle.kts`):

   ```properties
   NEWS_API_KEY="YOUR_API_KEY"
   ```

   Кавычки необходимо сохранить: Gradle передаёт значение в строковое поле `BuildConfig`. Файл с настройками исключён через `.gitignore`.

3. Открыть проект в Android Studio, выполнить Gradle Sync и запустить приложение на эмуляторе или физическом устройстве с Android 7.0 (API 24) или новее.

   Для сборки debug APK также можно использовать:

   ```bash
   ./gradlew assembleDebug
   ```

   На Windows: `gradlew.bat assembleDebug`.

Приложение обращается к NewsAPI напрямую из Android-клиента. Для коммерческого распространения необходимо учитывать условия API-тарифа и использовать серверный прокси, если ключ должен оставаться конфиденциальным: `BuildConfig` не обеспечивает секретность ключа в APK.

## Состояние проекта

Проект для Android-портфолио, демонстрирующий инженерные подходы, применимые в production-разработке. В текущей реализации основной акцент сделан на локальном потоке данных, настраиваемой синхронизации и интеграции с Android SDK. Дальнейшие направления развития — явные состояния сетевых ошибок, политики повторных попыток и backoff, автоматизированные регрессионные тесты и управление ключами для релизной сборки.

---

**Danial Kaltay** · Android Developer · [GitHub](https://github.com/Euc1d)
