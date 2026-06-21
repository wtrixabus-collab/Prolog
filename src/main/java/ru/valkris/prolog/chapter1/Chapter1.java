package ru.valkris.prolog.chapter1;

import org.bukkit.entity.Player;
import ru.valkris.prolog.PrologPlugin;
import ru.valkris.prolog.api.Chapter;
import ru.valkris.prolog.api.PrologPhase;

import java.util.UUID;

/**
 * Глава 1: Пробуждение
 * Пример реализации интерфейса Chapter.
 * 
 * В будущем все главы будут реализовывать этот интерфейс.
 */
public class Chapter1 implements Chapter {

    private final PrologPlugin plugin;

    public Chapter1(PrologPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return "chapter1";
    }

    @Override
    public String getDisplayName() {
        return "Глава 1: Пробуждение";
    }

    @Override
    public void start(Player player) {
        plugin.getPrologManager().startProlog(player);
    }

    @Override
    public void stop(Player player) {
        plugin.getPrologManager().resetProlog(player.getUniqueId());
    }

    @Override
    public void reset(Player player) {
        plugin.getPrologManager().resetPlayer(player);
    }

    @Override
    public PrologPhase getCurrentPhase(UUID uuid) {
        return plugin.getProgressManager().getPhase(uuid);
    }

    @Override
    public boolean isPlayerInChapter(UUID uuid) {
        return plugin.getPrologManager().isInProlog(uuid);
    }
}
