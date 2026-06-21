package ru.valkris.prolog.api;

import org.bukkit.entity.Player;
import java.util.List;
import java.util.UUID;

/**
 * Интерфейс одной главы.
 * 
 * Для 50+ глав рекомендуется делать главы максимально лёгкими.
 * Вся тяжёлая логика должна быть внутри главы или в отдельных сервисах.
 */
public interface Chapter {

    /** Уникальный идентификатор главы (например "ch1", "season1_chapter_07") */
    String getId();

    /** Человекочитаемое название */
    String getDisplayName();

    /** Порядковый номер (для сортировки) */
    default int getOrder() { return 0; }

    /** Категория / сезон (удобно при большом количестве глав) */
    default String getCategory() { return "main"; }

    /**
     * ID глав, которые должны быть завершены перед этой.
     * Пустой список = нет зависимостей.
     */
    default List<String> getDependencies() { return List.of(); }

    /** Запуск главы для игрока */
    void start(Player player);

    /** Остановка главы (при выходе / смене главы) */
    void stop(Player player);

    /** Полный сброс прогресса главы у игрока */
    void reset(Player player);

    /** Текущая фаза игрока внутри этой главы */
    PrologPhase getCurrentPhase(UUID uuid);

    /** Находится ли игрок сейчас внутри этой главы */
    boolean isPlayerInChapter(UUID uuid);

    /** Завершена ли глава игроком */
    default boolean isCompleted(UUID uuid) {
        return getCurrentPhase(uuid) == PrologPhase.COMPLETED;
    }
}
