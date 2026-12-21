# Календарь задач

Семестровый проект по дисциплине «Мобильные приложения». Приложение на Kotlin для Android 8.0 и выше. Задачи хранятся на устройстве. Сервер, учётная запись и подключение к интернету для работы не нужны.

## Интерфейс

| Календарь | Редактор | Тёмная тема |
| --- | --- | --- |
| <img src="screenshots/calendar.png" width="240" alt="Календарь и прогресс дня"> | <img src="screenshots/editor.png" width="240" alt="Детали задачи"> | <img src="screenshots/dark.png" width="240" alt="Тёмный календарь"> |

[Все задачи](screenshots/all.png) · [Фильтры](screenshots/filters.png) · [Настройки](screenshots/prefs.png) · [Уведомление](screenshots/notification.png) · [Компактный экран](screenshots/compact.png) · [Поворот](screenshots/horizontal.png)

Снимки сделаны на эмуляторе с демонстрационными задачами. У новой установки база пустая.

## Как пользоваться

1. Выберите день. Подчёркивание означает, что на дату уже есть задачи. Рамка выделяет сегодня, заливка выделяет выбранный день.
2. Нажмите «+», введите название, при необходимости добавьте описание, категорию, приоритет и время. Время задаёт напоминание. Без времени задача считается просроченной только со следующего дня.
3. Нажмите карточку для редактирования. Флажок меняет статус в обе стороны. Свайп влево или вправо открывает подтверждение удаления.
4. Для поиска по всем датам перейдите в «Все задачи». Поиск по заголовку работает без учёта регистра. Фильтры по категории и статусу сочетаются с сортировкой по дате, алфавиту или выполнению. Статистика показывает весь период до фильтрации.
5. В настройках выберите оформление и при необходимости сохраните копию в JSON. Файл содержит открытый текст. Импорт добавляет новые записи и пропускает полные совпадения без учёта id. За один раз можно импортировать до 5000 строк задач и до 24 млн символов.

### Напоминания

Разрешите уведомления при первом запуске. Для точных сигналов откройте «Настройки» и выберите «Настройки напоминаний». Без специального доступа сигнал может прийти позднее. Отказ в уведомлениях сохраняет доступ к списку. Завершение и удаление задачи отменяют её сигнал. После принудительной остановки откройте приложение, чтобы заново зарегистрировать будущие сроки.

Документация Android о [сигналах AlarmManager](https://developer.android.com/develop/background-work/services/alarms/schedule) и [разрешениях на уведомления](https://developer.android.com/develop/ui/views/notifications/notification-permission).

## Установка и сборка

[Скачать подписанный APK версии 1.0.0](https://github.com/tsuruyuk1/TaskCalendar/releases/download/v1.0.0/TaskCalendar-v1.0.0.apk)

Установка через Android SDK Platform Tools выполняется командой `adb install -r TaskCalendar-v1.0.0.apk`. Если уже установлена сборка с другой подписью, экспортируйте данные перед сменой варианта приложения.

Для разработки откройте корневую папку с `settings.gradle.kts` в Android Studio. Выберите Gradle JDK 21, установите Android SDK Platform 34 и Build Tools 34.0.0. Дождитесь Gradle Sync, выберите модуль app и устройство API 26 или новее, затем нажмите Run. Первая сборка загружает зависимости.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

В Windows используйте gradlew.bat. Отладочный APK появится в `app/build/outputs/apk/debug/app-debug.apk`. Команда `./gradlew assembleRelease` готовит неподписанный релиз. Для его подписи нужен собственный ключ, в Git ключи не входят.

## История проекта

Первые четыре версии доступны по тегам [stage-1](https://github.com/tsuruyuk1/TaskCalendar/tree/stage-1), [stage-2](https://github.com/tsuruyuk1/TaskCalendar/tree/stage-2), [stage-3](https://github.com/tsuruyuk1/TaskCalendar/tree/stage-3) и [stage-4](https://github.com/tsuruyuk1/TaskCalendar/tree/stage-4). К четвёртому этапу относятся [отчёт](docs/report_stage4.md) и [схема архитектуры](docs/architecture_scheme.md).

Итоговая версия использует идентификатор `ru.chernyavskiy.taskcalendar`. Она устанавливается отдельно от ранней версии `ru.university.taskcalendar`. Задачи из ранней версии автоматически не переносятся.

## Реализация по этапам

| Этап | Результат |
| --- | --- |
| 1 | Android Gradle Plugin 8.5.2, Wrapper 8.7, Kotlin 2.0.21, XML и ресурсы |
| 2 | RecyclerView, MaterialCardView, ViewBinding и переход через Intent |
| 3 | Room 2.6.1, KSP, TaskDao и тест операций с записями |
| 4 | MVVM, корутины, Flow, StateFlow и SavedStateHandle |
| 5 | Единый редактор, проверка названия, диалоги даты и времени, свайп |
| 6 | Календарь на GridLayout, выбор дня и группировка по датам |
| 7 | AlarmManager, BroadcastReceiver, канал уведомлений |
| 8 | Material 3, три темы, поиск, сортировка, статистика и JSON |

### Архитектура

```mermaid
flowchart TD
    UI[MainActivity и AddEditTaskActivity] --> VM[TaskViewModel]
    VM --> Repo[TaskRepository]
    Repo --> DAO[TaskDao]
    DAO --> DB[(Room и SQLite)]
    DB -->|Изменения| DAO
    DAO -->|Flow| Repo
    Repo -->|Flow| VM
    VM -->|StateFlow| UI
    Repo --> R[Reminders]
    R --> A[AlarmManager]
    A --> B[ReminderReceiver]
    B -->|Проверка срока| Repo
    B --> N[Уведомление]
```

### Таблица tasks

```mermaid
erDiagram
    tasks {
        INTEGER id PK
        TEXT title
        TEXT description
        TEXT date
        TEXT time
        INTEGER isDone
        INTEGER category
        INTEGER priority
    }
```

Дата хранится в формате yyyy-MM-dd, время в HH:mm или пустой строкой. Коды категорий от 0 до 3 соответствуют личным делам, учёбе, работе и здоровью. Приоритеты от 0 до 2 идут от низкого к высокому.

### Структура

- `app/src/main/java/ru/chernyavskiy/taskcalendar/` содержит экраны, адаптер, логику фильтров, модель, хранилище, резервное копирование и напоминания.
- `app/src/main/res/` содержит XML, темы, палитры и векторные ресурсы.
- `app/src/main/AndroidManifest.xml` объявляет точки входа, разрешения и приёмник.
- `app/src/test/` содержит FiltersTest, а `app/src/androidTest/` содержит RoomTest и ScreenTest.

## Проверки

Семь тестов JVM проверяют поиск, статус, три варианта сортировки, просрочку и отсутствие ненужных сигналов. На Pixel 6 с Android 14 прошли три теста Android для Room, JSON и сценария интерфейса с пересозданием экрана. Проверены две конфигурации одного эмулятора, 1080 × 2400 и 900 × 1600, альбомная ориентация, обе палитры и фоновое уведомление. На физическом устройстве и API 26 запуск не проверялся.
