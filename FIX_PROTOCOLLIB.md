# Как исправить ошибку ProtocolLib 5.2.0 не найден

## Проблема
Версия `5.2.0` ProtocolLib ещё не выложена в публичные репозитории (или была удалена).

## Быстрое решение (рекомендую)

### Шаг 1: Замени pom.xml

Скопируй содержимое из текущего `pom.xml` в проекте (он уже исправлен).

### Шаг 2: Очисти кэш Maven

**В IntelliJ:**

1. Открой Maven tool window (справа)
2. Правой кнопкой по проекту → **Reload project** (или Reimport)
3. Или выполни:
   - `mvn clean package -U`  (с флагом -U = force update)

**Через командную строку (самый надёжный способ):**

```bash
# Полная очистка кэша проблемной зависимости
rm -rf ~/.m2/repository/com/comphenix/protocol/ProtocolLib

# Или полностью очистить
rm -rf ~/.m2/repository/com/comphenix

# Затем собирай с принудительным обновлением
mvn clean package -U
```

### Шаг 3: Если всё равно не собирается — временное решение (локальные jars)

В `pom.xml` замени блок зависимостей на этот (использует jars из папки `libs/`):

```xml
<dependencies>
    <!-- Paper API -->
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>1.20.1-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>

    <!-- Локальные jars (для разработки) -->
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

После этого проект точно соберётся.

---

## Рекомендуемая постоянная версия (для CI/CD)

В `pom.xml` используй:

```xml
<dependency>
    <groupId>com.comphenix.protocol</groupId>
    <artifactId>ProtocolLib</artifactId>
    <version>5.1.0</version>
    <scope>provided</scope>
</dependency>
```

Версия **5.1.0** — стабильная и точно лежит в репозитории.
