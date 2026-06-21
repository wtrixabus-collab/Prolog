package ru.valkris.prolog.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import ru.valkris.prolog.PrologPlugin;
import ru.valkris.prolog.api.Chapter;
import ru.valkris.prolog.api.ChapterProvider;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ================================================
 * ГЛАВНЫЙ РЕЕСТР ГЛАВ ДЛЯ 50+ ГЛАВ ИЗ ВНЕШНИХ БИБЛИОТЕК
 * ================================================
 *
 * Как это работает:
 * - Основной плагин (этот) ничего не знает про конкретные главы.
 * - Главы поставляются отдельными JAR-файлами (библиотеками).
 * - Каждая библиотека регистрирует себя через Bukkit Services API.
 * - Этот реестр автоматически находит все библиотеки при запуске.
 *
 * Преимущества:
 * - Можно иметь 50, 100, 200 глав
 * - Главы можно обновлять независимо от основного плагина
 * - Разные сезоны / пакеты глав = разные JAR
 * - Легко добавлять/удалять контент
 */
public class ChapterRegistry {

    private final PrologPlugin plugin;

    // Все загруженные главы
    private final Map<String, Chapter> chaptersById = new LinkedHashMap<>();

    // Провайдеры (внешние библиотеки)
    private final Map<String, ChapterProvider> providers = new HashMap<>();

    // Текущая активная глава у игрока
    private final Map<UUID, String> playerCurrentChapter = new HashMap<>();

    // Завершённые главы (в будущем будет БД)
    private final Map<UUID, Set<String>> completedChapters = new HashMap<>();

    public ChapterRegistry(PrologPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Загружает ВСЕ главы из всех доступных источников.
     * Вызывается один раз при включении плагина.
     */
    public void loadAllChapters() {
        chaptersById.clear();
        providers.clear();

        plugin.getLogger().info("§6[ChapterRegistry] Начинаем загрузку глав...");

        // 1. Ищем внешние библиотеки через Bukkit Services
        loadFromExternalLibraries();

        // 2. Здесь можно вручную зарегистрировать встроенные главы (если нужно)
        // registerChapter(new ru.valkris.prolog.chapter1.Chapter1(plugin));

        plugin.getLogger().info("§a[ChapterRegistry] Успешно загружено глав: §f" + chaptersById.size());
        plugin.getLogger().info("§a[ChapterRegistry] Провайдеров библиотек: §f" + providers.size());

        // Выводим список
        getChaptersSorted().forEach(ch -> {
            String deps = ch.getDependencies().isEmpty() ? "" : " §7(зависит от: " + String.join(", ", ch.getDependencies()) + ")";
            plugin.getLogger().info("  §7• §f" + ch.getId() + " §8— §7" + ch.getDisplayName() + deps);
        });
    }

    private void loadFromExternalLibraries() {
        Collection<RegisteredServiceProvider<ChapterProvider>> registrations =
                Bukkit.getServicesManager().getRegistrations(ChapterProvider.class);

        if (registrations.isEmpty()) {
            plugin.getLogger().warning("§e[ChapterRegistry] Не найдено ни одной внешней библиотеки глав!");
            plugin.getLogger().warning("§e[ChapterRegistry] Создайте отдельный JAR с реализацией ChapterProvider и положите его в plugins/");
            return;
        }

        for (RegisteredServiceProvider<ChapterProvider> reg : registrations) {
            try {
                ChapterProvider provider = reg.getProvider();
                registerProviderInternal(provider);
            } catch (Exception e) {
                plugin.getLogger().severe("Ошибка загрузки провайдера глав: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void registerProviderInternal(ChapterProvider provider) {
        if (providers.containsKey(provider.getProviderId())) {
            plugin.getLogger().warning("Провайдер уже загружен: " + provider.getProviderId());
            return;
        }

        providers.put(provider.getProviderId(), provider);

        try {
            provider.onRegister();
        } catch (Exception ignored) {}

        List<Chapter> provided = provider.getChapters();
        int added = 0;

        for (Chapter chapter : provided) {
            if (chaptersById.containsKey(chapter.getId())) {
                plugin.getLogger().warning("Дубликат главы: " + chapter.getId() + " — пропуск");
                continue;
            }
            chaptersById.put(chapter.getId(), chapter);
            added++;
        }

        plugin.getLogger().info("§a  + Провайдер: §f" + provider.getProviderId() +
                " §7v" + provider.getVersion() + " §a→ §f" + added + " глав");
    }

    // ==================== Публичные методы регистрации ====================

    /** Регистрация внешнего провайдера (могут вызывать другие плагины) */
    public void registerProvider(ChapterProvider provider) {
        registerProviderInternal(provider);
    }

    /** Регистрация одной встроенной главы */
    public void registerChapter(Chapter chapter) {
        if (chaptersById.containsKey(chapter.getId())) {
            plugin.getLogger().warning("Глава " + chapter.getId() + " уже существует");
            return;
        }
        chaptersById.put(chapter.getId(), chapter);
    }

    // ==================== Получение глав ====================

    public Chapter getChapter(String id) {
        return chaptersById.get(id);
    }

    public Collection<Chapter> getAllChapters() {
        return chaptersById.values();
    }

    public List<Chapter> getChaptersSorted() {
        return chaptersById.values().stream()
                .sorted(Comparator.comparingInt(Chapter::getOrder))
                .collect(Collectors.toList());
    }

    public List<Chapter> getChaptersByCategory(String category) {
        return chaptersById.values().stream()
                .filter(c -> category.equalsIgnoreCase(c.getCategory()))
                .sorted(Comparator.comparingInt(Chapter::getOrder))
                .collect(Collectors.toList());
    }

    public int getTotalChapters() {
        return chaptersById.size();
    }

    public Map<String, ChapterProvider> getProviders() {
        return Collections.unmodifiableMap(providers);
    }

    // ==================== Работа с игроками ====================

    public void startChapter(Player player, String chapterId) {
        Chapter chapter = chaptersById.get(chapterId);
        if (chapter == null) {
            player.sendMessage("§cГлава §e" + chapterId + " §cне существует.");
            return;
        }

        UUID uuid = player.getUniqueId();

        if (!canStartChapter(uuid, chapter)) {
            List<String> missing = chapter.getDependencies().stream()
                    .filter(dep -> !isChapterCompleted(uuid, dep))
                    .collect(Collectors.toList());
            player.sendMessage("§cНужно сначала пройти: §e" + String.join(", ", missing));
            return;
        }

        // Останавливаем предыдущую главу
        stopCurrentChapter(player);

        playerCurrentChapter.put(uuid, chapterId);

        try {
            chapter.start(player);
            player.sendMessage("§aЗапущена глава: §f" + chapter.getDisplayName());
        } catch (Exception e) {
            plugin.getLogger().severe("Критическая ошибка при запуске главы " + chapterId);
            e.printStackTrace();
            player.sendMessage("§cПроизошла ошибка при запуске главы.");
        }
    }

    public void stopCurrentChapter(Player player) {
        UUID uuid = player.getUniqueId();
        String currentId = playerCurrentChapter.remove(uuid);
        if (currentId != null) {
            Chapter chapter = chaptersById.get(currentId);
            if (chapter != null) {
                try {
                    chapter.stop(player);
                } catch (Exception e) {
                    plugin.getLogger().warning("Ошибка при остановке главы " + currentId);
                }
            }
        }
    }

    public String getCurrentChapterId(UUID uuid) {
        return playerCurrentChapter.get(uuid);
    }

    public Chapter getCurrentChapter(UUID uuid) {
        String id = playerCurrentChapter.get(uuid);
        return id != null ? chaptersById.get(id) : null;
    }

    public boolean canStartChapter(UUID uuid, Chapter chapter) {
        for (String depId : chapter.getDependencies()) {
            if (!isChapterCompleted(uuid, depId)) {
                return false;
            }
        }
        return true;
    }

    public boolean isChapterCompleted(UUID uuid, String chapterId) {
        return completedChapters.getOrDefault(uuid, Collections.emptySet()).contains(chapterId);
    }

    public void markChapterCompleted(UUID uuid, String chapterId) {
        completedChapters.computeIfAbsent(uuid, k -> new HashSet<>()).add(chapterId);
    }

    public void loadPlayerProgress(UUID uuid) {
        // TODO: Загрузка из базы данных / файла
    }

    public void savePlayerProgress(UUID uuid) {
        // TODO: Сохранение в БД
    }

    /**
     * Полное очищение прогресса игрока (для админов)
     */
    public void resetPlayer(UUID uuid) {
        playerCurrentChapter.remove(uuid);
        completedChapters.remove(uuid);
    }
}
