# Быстрый старт: Внешние главы (50+ глав)

## Что изменилось

Плагин теперь **не хранит** главы внутри себя.  
Все главы берутся из **отдельных библиотек** (JAR-файлов).

Это позволяет спокойно иметь 50, 100, 200 глав.

## Основные файлы

- `api/Chapter.java` — интерфейс одной главы
- `api/ChapterProvider.java` — интерфейс библиотеки глав
- `core/ChapterRegistry.java` — реестр, который находит все главы
- `PrologCommand.java` — новые команды `/prolog chapters ...`

## Как добавить свои главы (50 штук)

1. Создай **отдельный проект** (Maven/Gradle)
2. Добавь зависимость на основной плагин (scope=provided)
3. Реализуй `ChapterProvider`
4. В своём `onEnable()` сделай:

```java
getServer().getServicesManager().register(
    ChapterProvider.class,
    new My50ChaptersProvider(),
    this,
    ServicePriority.Normal
);
```

5. Положи готовый JAR в папку `plugins/` вместе с `ValkrisProlog.jar`

## Полезные команды

```bash
/prolog chapters list                 # все загруженные главы
/prolog chapters start ch05           # запустить главу
/prolog chapters start ch12 Player1
/prolog chapters stop
/prolog chapters info ch07
```

## Для 50 глав рекомендуется

- Делать по 10-20 глав в одном JAR (сезон / пакет)
- Использовать `getDependencies()` для порядка
- Хранить прогресс в MySQL
- Выносить общую логику в сервисы внутри библиотеки

Подробная инструкция — в файле `EXTERNAL_CHAPTERS.md`
