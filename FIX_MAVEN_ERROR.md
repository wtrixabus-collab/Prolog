# ✅ Исправление ошибки "ProtocolLib 5.2.0 not found"

## Причина ошибки
Версия `ProtocolLib 5.2.0` **ещё не выложена** в публичные репозитории (или была удалена).

## Решение 1 — Лучшее (рекомендую)

Замени версию в `pom.xml` на **5.1.0** (стабильная и точно существует).

### Что нужно сделать:

Открой свой `pom.xml` и замени блок зависимостей на этот:

```xml
<dependencies>
    <!-- Paper API -->
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.1-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>

    <!-- Citizens -->
    <dependency>
        <groupId>net.citizensnpcs</groupId>
        <artifactId>citizens-main</artifactId>
        <version>2.0.30-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>

    <!-- ProtocolLib — СТАБИЛЬНАЯ ВЕРСИЯ -->
    <dependency>
        <groupId>com.comphenix.protocol</groupId>
        <artifactId>ProtocolLib</artifactId>
        <version>5.1.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

### После замены выполни:

**В IntelliJ:**
1. Правой кнопкой по проекту в Maven панели → **Reload project**
2. Или `Maven → Reload All Maven Projects`

**В терминале (самое надёжное):**

```bash
# 1. Удали кэш проблемной зависимости
rm -rf ~/.m2/repository/com/comphenix/protocol/ProtocolLib

# 2. Собери с принудительным обновлением
mvn clean package -U
```

---

## Решение 2 — Быстрое (если надо прямо сейчас)

Используй **локальные jar** из папки `libs/` (у тебя они уже есть).

Замени зависимости на это:

```xml
<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.1-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>

    <!-- Локальные jar (только для разработки) -->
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

## Полная команда очистки (если ничего не помогает)

```bash
# Полная очистка
mvn clean
rm -rf ~/.m2/repository/com/comphenix
rm -rf ~/.m2/repository/net/citizensnpcs

# Сборка с обновлением
mvn clean package -U
```

После этого проект должен собраться.
