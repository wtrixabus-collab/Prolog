package ru.valkris.prolog.api;

import org.bukkit.entity.Player;
import java.util.*;

/**
 * Центральный менеджер всех глав.
 * Позволяет легко добавлять новые главы без монолита.
 */
public class StoryManager {

    private final Map<String, Chapter> chapters = new HashMap<>();
    private final Map<UUID, String> playerCurrentChapter = new HashMap<>();

    public void registerChapter(Chapter chapter) {
        chapters.put(chapter.getId(), chapter);
    }

    public Chapter getChapter(String id) {
        return chapters.get(id);
    }

    public void startChapter(Player player, String chapterId) {
        Chapter chapter = chapters.get(chapterId);
        if (chapter == null) {
            player.sendMessage("§cГлава не найдена: " + chapterId);
            return;
        }
        
        // Останавливаем предыдущую главу
        String current = playerCurrentChapter.get(player.getUniqueId());
        if (current != null) {
            Chapter prev = chapters.get(current);
            if (prev != null) prev.stop(player);
        }

        playerCurrentChapter.put(player.getUniqueId(), chapterId);
        chapter.start(player);
    }

    public void stopCurrentChapter(Player player) {
        String current = playerCurrentChapter.remove(player.getUniqueId());
        if (current != null) {
            Chapter chapter = chapters.get(current);
            if (chapter != null) chapter.stop(player);
        }
    }

    public String getCurrentChapterId(UUID uuid) {
        return playerCurrentChapter.get(uuid);
    }

    public Chapter getCurrentChapter(UUID uuid) {
        String id = playerCurrentChapter.get(uuid);
        return id != null ? chapters.get(id) : null;
    }
}
