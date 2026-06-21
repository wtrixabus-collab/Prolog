package ru.valkris.prolog.examples;

import org.bukkit.plugin.java.JavaPlugin;
import ru.valkris.prolog.api.Chapter;
import ru.valkris.prolog.api.ChapterProvider;

import java.util.Arrays;
import java.util.List;

/**
 * ПРИМЕР внешнего провайдера глав.
 * 
 * Этот код должен быть в ОТДЕЛЬНОМ проекте (отдельном JAR).
 * 
 * Как использовать:
 * 1. Создай новый проект Maven
 * 2. Скопируй этот класс
 * 3. Реализуй свои Chapter
 * 4. Зарегистрируй в onEnable() через Bukkit Services
 */
public class ExampleExternalProvider implements ChapterProvider {

    @Override
    public String getProviderId() {
        return "valkris-example-season1";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public List<Chapter> getChapters() {
        // Здесь возвращаешь все свои главы
        return Arrays.asList(
            // new Chapter01(),
            // new Chapter02(),
            // ...
        );
    }

    @Override
    public void onRegister() {
        System.out.println("[Valkris] Example provider зарегистрирован!");
    }
}

/**
 * Пример как регистрировать во внешнем плагине:
 * 
 * public class MyChaptersPlugin extends JavaPlugin {
 *     @Override
 *     public void onEnable() {
 *         getServer().getServicesManager().register(
 *             ChapterProvider.class,
 *             new ExampleExternalProvider(),
 *             this,
 *             org.bukkit.plugin.ServicePriority.Normal
 *         );
 *     }
 * }
 */
