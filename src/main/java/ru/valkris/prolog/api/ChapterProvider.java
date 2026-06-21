package ru.valkris.prolog.api;

import java.util.List;

/**
 * Интерфейс для внешних библиотек глав.
 * 
 * Любая внешняя библиотека (отдельный JAR) может реализовать этот интерфейс
 * и предоставить список глав.
 * 
 * Плагин будет автоматически находить все реализации через Bukkit Services.
 */
public interface ChapterProvider {

    /**
     * Возвращает уникальный ID провайдера (например "valkris-chapters-core", "valkris-season-1")
     */
    String getProviderId();

    /**
     * Возвращает версию библиотеки глав.
     */
    String getVersion();

    /**
     * Возвращает все главы, которые предоставляет эта библиотека.
     * Вызывается один раз при загрузке.
     */
    List<Chapter> getChapters();

    /**
     * Опционально: вызывается когда провайдер регистрируется.
     */
    default void onRegister() {}

    /**
     * Опционально: вызывается когда провайдер выгружается.
     */
    default void onUnregister() {}
}
