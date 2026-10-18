# Схема архитектуры (этап 4, MVVM)

```mermaid
flowchart TB
    subgraph UI["View (ui)"]
        A["MainActivity / TaskDetailActivity / DebugActivity<br/>только показывают данные и передают действия пользователя"]
    end
    subgraph VM["ViewModel (ui)"]
        B["TaskViewModel<br/>tasks: LiveData&lt;List&lt;Task&gt;&gt;<br/>addTask() / updateTask() / deleteTask()"]
    end
    subgraph REPO["Model: Repository (data)"]
        C["TaskRepository<br/>единая точка доступа к данным"]
    end
    subgraph DB["Model: Room (data)"]
        D["TaskDao"]
        E[("SQLite<br/>task_calendar.db")]
    end

    A -- "1. вызывает методы<br/>(addTask, updateTask…)" --> B
    B -- "2. запросы через viewModelScope" --> C
    C --> D
    D --> E
    E -. "3. Flow: сообщает об изменении таблицы" .-> D
    D -. Flow .-> C
    C -. Flow .-> B
    B -. "4. LiveData → observe()" .-> A
```

**Правило слоёв:** каждый слой знает только о слое ниже. Activity не знает про Repository и Room, ViewModel не знает про DAO и View.

**Поток данных:**
- Вниз (команды): пользователь нажал → Activity → ViewModel → Repository → DAO → база.
- Вверх (данные): база изменилась → Room присылает новый список через `Flow` → `asLiveData()` → `observe()` в Activity → `adapter.submitList()`.

| Слой | Классы | Отвечает за |
|---|---|---|
| View | `MainActivity`, `TaskDetailActivity`, `DebugActivity`, `TaskAdapter` | Отображение, обработка нажатий |
| ViewModel | `TaskViewModel` | Состояние экрана, логика, переживает поворот |
| Repository | `TaskRepository` | Доступ к данным, скрывает детали хранения |
| Room | `TaskDao`, `AppDatabase`, `Task` | Хранение в SQLite |
