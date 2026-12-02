# Лабораторна робота №2
**Технології розробки на платформі Java**  
КПІ ім. Ігоря Сікорського

## Автор
- **Студент:** Семчук Тарас  
- **Група:** ІО-43  
- **Номер залікової книжки:** 4315  

## Розрахунок варіанта
```
V = N mod 3 = 4315 mod 3 = 1
```

**Варіант V=1 — Менеджер історії дій з обмеженням ємності**

## Опис проєкту
Реалізовано клас `ActionHistoryManager`, який керує історією дій користувача з обмеженою ємністю.

- Внутрішня структура: `java.util.Deque` (`LinkedList`)
- Нові дії додаються на початок (найновіша позиція)
- При перевищенні `maxCapacity` автоматично видаляється найстаріша дія
- Підтримується LIFO-поведінка через `undo()`
- Повернений список історії є незалежним знімком (модифікація списку не змінює внутрішній стан)

Пакет: `ua.kpi.comsys.collections`

## Структура проєкту
```
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/
│   ├── libs.versions.toml          # Version Catalog (JUnit 5)
│   └── wrapper/
├── src/
│   ├── main/java/ua/kpi/comsys/collections/
│   │   └── ActionHistoryManager.java
│   └── test/java/ua/kpi/comsys/collections/
│       └── ActionHistoryManagerTest.java
└── README.md
```

## Вимоги до середовища
- JDK 17+ (перевірено на JDK 17 та JDK 25)
- Gradle Wrapper (вже входить у проєкт)

## Запуск тестів

**Linux / macOS:**
```bash
./gradlew test
./gradlew build
```

**Windows (PowerShell):**
```powershell
.\gradlew test
.\gradlew build
```

Якщо потрібно вказати JAVA_HOME (приклад для Temurin 25):
```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew test
```

## Покриття тестами
Юніт-тести (JUnit 5, 24 тести) покривають:
- Конструктор (валідна / невалідна ємність)
- `performAction` (додавання, перевищення ємності, null / blank)
- `undo` / `peekRecentAction` (нормальна робота + порожня історія)
- `getHistory` (порядок newest→oldest, незалежність знімка)
- `getHistorySize` та `clear`
- Інтеграційні сценарії (повний життєвий цикл, ємність = 1)
