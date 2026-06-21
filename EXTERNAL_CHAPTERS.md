# Valkris Prolog — Внешние библиотеки глав (для 50+ глав)

## Концепция

Основной плагин **не содержит** конкретных глав.  
Все главы поставляются отдельными JAR-файлами (библиотеками).

Это позволяет:
- Иметь **50, 100, 200+ глав**
- Обновлять главы независимо от основного плагина
- Делать разные сезоны / DLC / пакеты
- Легко добавлять/удалять контент без пересборки ядра

---

## Как это работает

1. Создаёшь **отдельный Maven/Gradle проект** (библиотеку глав).
2. Реализуешь интерфейс `ChapterProvider`.
3. Регистрируешь провайдер через Bukkit Services API.
4. Кладишь готовый JAR в папку `plugins/` вместе с основным плагином.

Основной плагин (`ValkrisProlog`) автоматически находит все такие библиотеки при запуске.

---

## Шаг 1: Создай отдельный проект библиотеки глав

Структура проекта:

```
valkris-chapters-season1/
├── pom.xml
└── src/main/java/
    └── ru/valkris/chapters/season1/
        ├── Season1Provider.java
        └── chapters/
            ├── Chapter01.java
            ├── Chapter02.java
            └── ...
```

---

## Шаг 2: pom.xml внешней библиотеки (пример)

```xml
<project>
    <groupId>ru.valkris.chapters</groupId>
    <artifactId>valkris-chapters-season1</artifactId>
    <version>1.0.0</version>

    <dependencies>
        <!-- Зависимость от API основного плагина -->
        <dependency>
            <groupId>ru.valkris</groupId>
            <artifactId>ValkrisProlog</artifactId>
            <version>1.0.0</version>
            <scope>provided</scope>
        </dependency>

        <dependency>
            <groupId>io.papermc.paper</groupId>
            <artifactId>paper-api</artifactId>
            <version>1.20.1-R0.1-SNAPSHOT</version>
            <scope>provided</scope>
        </dependency>
    </dependencies>
</project>
```

> **Важно**: Основной плагин должен быть в локальном репозитории или опубликован в maven.

---

## Шаг 3: Реализация ChapterProvider (самое важное)

```java
package ru.valkris.chapters.season1;

import org.bukkit.plugin.java.JavaPlugin;
import ru.valkris.prolog.api.Chapter;
import ru.valkris.prolog.api.ChapterProvider;

import java.util.Arrays;
import java.util.List;

public class Season1Provider implements ChapterProvider {

    @Override
    public String getProviderId() {
        return "valkris-season-1";
    }

    @Override
    public String getVersion() {
        return "1.2.0";
    }

    @Override
    public List<Chapter> getChapters() {
        return Arrays.asList(
            new Chapter01(),
            new Chapter02(),
            new Chapter03(),
            // ... до 50 глав
            new Chapter50()
        );
    }

    @Override
    public void onRegister() {
        System.out.println("[Season1] Главы сезона 1 загружены!");
    }
}
```

---

## Шаг 4: Регистрация провайдера (plugin.yml + onEnable)

В **внешней библиотеке** создай `plugin.yml`:

```yaml
name: ValkrisChaptersSeason1
version: 1.0.0
main: ru.valkris.chapters.season1.Season1Plugin
api-version: 1.20
depend: [ValkrisProlog]
```

И класс плагина:

```java
package ru.valkris.chapters.season1;

import org.bukkit.plugin.java.JavaPlugin;
import ru.valkris.prolog.api.ChapterProvider;

public class Season1Plugin extends JavaPlugin {

    @Override
    public void onEnable() {
        ChapterProvider provider = new Season1Provider();

        // Регистрируем провайдер в Bukkit Services
        getServer().getServicesManager().register(
            ChapterProvider.class,
            provider,
            this,
            org.bukkit.plugin.ServicePriority.Normal
        );

        getLogger().info("Зарегистрировано " + provider.getChapters().size() + " глав сезона 1");
    }
}
```

---

## Шаг 5: Реализация одной главы (пример)

```java
package ru.valkris.chapters.season1.chapters;

import org.bukkit.entity.Player;
import ru.valkris.prolog.api.Chapter;
import ru.valkris.prolog.api.PrologPhase;

import java.util.List;
import java.util.UUID;

public class Chapter01 implements Chapter {

    @Override
    public String getId() { return "ch01"; }

    @Override
    public String getDisplayName() { return "Глава 1: Пробуждение"; }

    @Override
    public int getOrder() { return 1; }

    @Override
    public String getCategory() { return "season1"; }

    @Override
    public List<String> getDependencies() { return List.of(); }

    @Override
    public void start(Player player) {
        // Здесь твоя логика запуска главы
        player.sendMessage("§aЗапущена Глава 1");
        // Можно вызывать твой PrologManager, диалоги и т.д.
    }

    @Override
    public void stop(Player player) { /* ... */ }

    @Override
    public void reset(Player player) { /* ... */ }

    @Override
    public PrologPhase getCurrentPhase(UUID uuid) { return PrologPhase.NONE; }

    @Override
    public boolean isPlayerInChapter(UUID uuid) { return false; }
}
```

---

## Как использовать главы в основном плагине

После запуска сервера команды:

```
/prolog chapters list
/prolog chapters start <id> [игрок]
/prolog chapters stop [игрок]
```

---

## Преимущества этой архитектуры

- **Масштабируемость**: легко 50–200 глав
- **Модульность**: разные сезоны = разные JAR
- **Независимые обновления**
- **Горячая загрузка** (теоретически)
- Чистое разделение ядра и контента

---

## Рекомендации для 50 глав

1. Делай главы **лёгкими** (не кидай всю логику в одну главу).
2. Выноси общую логику (диалоги, квесты, камера) в **отдельные сервисы** внутри библиотеки.
3. Используй `getDependencies()` для порядка прохождения.
4. Храни прогресс в отдельной БД (MySQL / SQLite).
5. Делай категории: `season1`, `season2`, `events`, `side-quests`.

Хочешь — я могу создать **полноценный шаблон** внешней библиотеки с 3–5 примерами глав.
