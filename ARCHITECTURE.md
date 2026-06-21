# Valkris Prolog — Архитектурные рекомендации

## Текущие проблемы (Глава 1)

- `PrologManager.java` = **1348 строк** (монолит)
- Сильная связность (всё в одном классе)
- Хрупкая логика с таймингами и локальными пакетами
- Нет чёткого разделения глав
- Система состояний размазана по нескольким менеджерам

## Рекомендуемая архитектура для нескольких глав

### 1. Общая модель

```
┌─────────────────────────────────────────────────────────────┐
│                     StoryManager (ядро)                     │
│  - регистрирует главы                                      │
│  - управляет активной главой игрока                        │
│  - хранит глобальный прогресс                              │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐      ┌──────────────┐      ┌──────────────┐
│  Chapter1    │      │  Chapter2    │      │  Chapter3    │
│  (Пролог)    │      │  (Глава 2)   │      │  ...         │
└──────────────┘      └──────────────┘      └──────────────┘
        │                     │                     │
   ┌────┴────┐           ┌────┴────┐           ┌────┴────┐
   ▼         ▼           ▼         ▼           ▼         ▼
Prolog   Explore     QuestA   QuestB      ...
Manager  Manager
```

### 2. Предлагаемая структура пакетов

```
ru.valkris.prolog/
├── ValkrisProlog.java                 # Главный плагин
│
├── api/
│   ├── Chapter.java                   # Интерфейс главы
│   ├── StoryManager.java
│   └── PlayerProgress.java
│
├── core/
│   ├── PacketManager.java             # ProtocolLib утилиты (общий)
│   ├── CameraUtil.java                # Кинематограф (общий)
│   ├── DialogManager.java             # Диалоги + typewriter
│   ├── ProgressManager.java           # Сохранение (глобальное)
│   ├── MenuManager.java
│   └── ConfigManager.java
│
├── chapter1/
│   ├── Chapter1.java                  # Реализация главы
│   ├── state/
│   │   └── PrologPhase.java           # Enum фаз
│   ├── PrologManager.java             # (уменьшенный)
│   ├── ExploreManager.java
│   ├── CrystalManager.java
│   └── commands/
│       └── Chapter1Commands.java
│
├── chapter2/
│   └── ...
│
├── util/
│   └── LocationUtil.java
│
└── config/
    └── ChapterConfig.java
```

### 3. Интерфейс Chapter (рекомендуется)

```java
public interface Chapter {
    String getId();
    String getName();
    void start(Player player);
    void stop(Player player);
    void reset(Player player);
    String getCurrentPhase(UUID uuid);
    boolean isPlayerInChapter(UUID uuid);
}
```

### 4. Дополнительные улучшения

- **Состояние через enum** вместо строк (`PrologPhase.START`, `PrologPhase.GO_TO_ELDER` и т.д.)
- **Event-driven** вместо огромного количества `BukkitRunnable`
- **Per-player компоненты** (каждый игрок имеет свой набор объектов)
- **Data-driven конфиги** глав (JSON/YAML для диалогов, последовательностей)
- **Cinematic DSL** или builder вместо хардкода точек
- Отдельный **CinematicPlayer** класс

### 5. План рефакторинга (по приоритету)

1. **Вынести общие утилиты** в `core/`
2. **Создать `Chapter` интерфейс** и `StoryManager`
3. **Вынести фазы** в отдельный enum + машина состояний
4. **Разбить PrologManager**:
   - `WakeUpHandler`
   - `PotionHandler`
   - `DialogSequenceHandler`
   - `CinematicHandler`
5. **Сделать координаты более устойчивыми** (LocationStore + валидация)
6. **Добавить обработку ошибок** и graceful degradation
7. Перейти на **data-driven** диалоги (отдельные файлы)

---

**Вывод:**
Для 5–10 глав текущий подход не масштабируется.  
Нужна **модульная** архитектура с чётким разделением на главы + общее ядро.
