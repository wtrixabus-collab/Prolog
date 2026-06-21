# ✅ Самое надёжное решение проблемы Maven (ProtocolLib)

## Проблема
ProtocolLib и Citizens **очень плохо** лежат в публичных Maven-репозиториях. 
Даже версии 5.1.0 и 2.0.30 часто не находятся.

## Лучшее решение прямо сейчас (уже применено)

Я полностью изменил `pom.xml` на использование **локальных jar** из папки `libs/`.

### Текущий pom.xml (уже исправлен)

```xml
<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.1-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>

    <!-- ЛОКАЛЬНЫЕ JAR (самый надёжный способ) -->
    <dependency>
        <groupId>net.citizensnpcs</groupId>
        <artifactId>citizens-main</artifactId>
        <version>LOCAL</version>
        <scope>system</scope>
        <systemPath>${project.basedir}/libs/Citizens.jar</systemPath>
    </dependency>

    <dependency>
        <groupId>com.comphenix.protocol</groupId>
        <artifactId>ProtocolLib</artifactId>
        <version>LOCAL</version>
        <scope>system</scope>
        <systemPath>${project.basedir}/libs/ProtocolLib.jar</systemPath>
    </dependency>
</dependencies>
```

---

## Что нужно сделать сейчас (3 шага)

### Шаг 1: Убедись, что файлы есть

В твоём проекте должны лежать:
- `libs/Citizens.jar`
- `libs/ProtocolLib.jar`

(Они уже есть в воркспейсе)

### Шаг 2: Полностью очисти кэш Maven

Выполни **одну** из команд:

**Через терминал (рекомендуется):**

```bash
mvn clean

# Полная очистка кэша ProtocolLib
rm -rf ~/.m2/repository/com/comphenix
rm -rf ~/.m2/repository/net/citizensnpcs

# Сборка
mvn clean package
```

**В IntelliJ IDEA:**

1. **File → Invalidate Caches / Restart** → **Invalidate and Restart**
2. После перезапуска:
   - Правой кнопкой по проекту в панели **Maven** (справа) → **Reload project**
3. Затем `Maven Lifecycle` → `clean` → `package`

### Шаг 3: Собери проект

```bash
mvn clean package
```

Или в IntelliJ:
- Правой кнопкой по `pom.xml` → **Run Maven** → **package**

---

## Почему это решение лучше всех остальных

| Способ                    | Надёжность | Скорость | Рекомендация |
|---------------------------|------------|----------|--------------|
| Публичные репозитории     | Очень низкая | Медленно | Не работает  |
| Версия 5.1.0 / 5.2.0      | Низкая     | -        | Часто падает |
| **Локальные jar (system)**| **Максимальная** | Быстро | **Лучший выбор** |
| maven-install-plugin      | Средняя    | Сложно   | Сложно настраивать |

---

## Важное замечание

После сборки плагин будет работать **только** если на сервере установлены:
- `ProtocolLib`
- `Citizens`

Это нормально для всех Minecraft-плагинов, которые используют эти библиотеки.

---

Удачи со сборкой! После выполнения шагов выше проект должен собраться без ошибок.
