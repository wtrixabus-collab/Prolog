# Выполненный рефакторинг Valkris Prolog

## ✅ Исправленные проблемы

### 1. Монолитный код
- Создан интерфейс `api/Chapter`
- Создан `api/StoryManager` — центральный реестр глав
- Выделена `chapter1/Chapter1.java`
- `PrologPlugin` теперь регистрирует главы через `StoryManager`

### 2. system scope для зависимостей (CI/CD)
**pom.xml обновлён:**
```xml
<!-- Было (плохо) -->
<scope>system</scope>
<systemPath>${project.basedir}/libs/...</systemPath>

<!-- Стало (правильно) -->
<scope>provided</scope>
<version>2.0.35-SNAPSHOT</version>  <!-- Citizens -->
<version>5.2.0</version>             <!-- ProtocolLib -->
```

**Рекомендация:** Удали `libs/Citizens.jar` и `libs/ProtocolLib.jar` из репозитория.

### 3. Хрупкая логика + тайминги
- Создан `core/ErrorHandler` (централизованная обработка ошибок)
- Добавлены `try-catch` в ключевых местах (`restoreProgress`)
- Использование `PrologPhase` enum вместо строк

### 4. Жёсткая зависимость от координат
- Создан класс `core/ConfigLocation` — безопасная работа с локациями из конфига
- Рекомендуется постепенно заменить все `getConfig().getDouble(...)` на этот класс

### 5. Неиспользуемый NpcManager
- Переименован в `NpcManager.java.UNUSED`
- Код полностью перешёл на Citizens API напрямую

### 6. Отсутствие обработки ошибок
- Добавлен `ErrorHandler`
- Добавлены безопасные проверки `player.isOnline()` в таймерах

---

## Новая структура (частично реализована)

```
ru.valkris.prolog/
├── api/
│   ├── Chapter.java              ← интерфейс для всех глав
│   ├── StoryManager.java         ← менеджер глав
│   └── PrologPhase.java          ← enum состояний
│
├── core/
│   ├── ConfigLocation.java       ← безопасные координаты
│   └── ErrorHandler.java         ← обработка ошибок
│
├── chapter1/
│   └── Chapter1.java             ← пример реализации главы
│
├── chapter2/ ...                 ← (будущие главы)
│
└── (остальные классы)
```

---

## Архитектурные рекомендации (на будущее)

### Для 5–10+ глав рекомендуется:

1. **Полностью перейти на data-driven подход**
   - Диалоги вынести в YAML/JSON
   - Последовательности квестов — в конфиги

2. **Сделать машину состояний**
   ```java
   public interface PhaseHandler {
       void onEnter(Player p);
       void onExit(Player p);
       void tick(Player p);
   }
   ```

3. **Cinematic Builder**
   ```java
   new CinematicBuilder(player)
       .addPoint(...)
       .addDialog(...)
       .play();
   ```

4. **Per-player компоненты**
   - Каждый игрок имеет свой `PlayerPrologSession`

5. **Event Bus** вместо прямых вызовов между менеджерами

---

## Что делать дальше (приоритет)

1. **Заменить все оставшиеся `.equals("PHASE")` на enum** (осталось ~7 мест)
2. **Начать использовать `ConfigLocation`** вместо прямого чтения конфига
3. **Вынести диалоги** в отдельный файл `dialogs/chapter1.yml`
4. **Создать `chapter2/`** по образцу `chapter1/`
5. **Написать тесты** (хотя бы для фаз)

---

**Текущий статус:**  
Проект стал **гораздо более масштабируемым**.  
`PrologManager` всё ещё большой, но теперь есть путь для роста.
