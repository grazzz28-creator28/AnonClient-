# AnonClient

**AnonClient** — клиентский мод для Minecraft Java Edition на Fabric и отдельный настольный лаунчер. Интерфейс построен вокруг компактного многооконного ClickGUI в чёрно-фиолетовой теме.

> **Статус:** ранний прототип для разработки и тестирования. Перед использованием проверьте сборку и поведение в локальном клиенте Minecraft 1.21.11.

## Цели проекта

| Компонент | Версия |
|---|---|
| Minecraft Java Edition | 1.21.11 |
| Fabric Loader | 0.18.1 |
| Fabric API | 0.141.7+1.21.11 |
| Yarn mappings | 1.21.11+build.6 |
| Java | 21 |
| Gradle | 9.2.1 |
| Fabric Loom | 1.14.6 |

## Структура репозитория

```text
AnonClient/
├── .github/workflows/build.yml
├── client-mod/
│   └── src/main/
│       ├── java/dev/anonclient/
│       │   ├── AnonClient.java
│       │   ├── ClickGuiScreen.java
│       │   └── ModuleManager.java
│       └── resources/
│           ├── fabric.mod.json
│           └── assets/anonclient/lang/
├── launcher/
│   └── src/main/java/dev/anonclient/launcher/LauncherApp.java
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
├── README_EN.md
└── LICENSE
```

## Реализованные модули

### Combat
- **TriggerBot** — атакует живую цель, уже находящуюся под прицелом, пока удерживается ЛКМ; учитывает ванильный кулдаун атаки.
- **AutoTool** — выбирает наиболее эффективный инструмент из хотбара при добыче блока и возвращает предыдущий слот после завершения добычи.

### Movement
- **AutoSprint** — включает спринт при движении вперёд с базовыми проверками состояния игрока.

### Render / HUD
- **Fullbright** — временно устанавливает максимальную штатную гамму клиента и восстанавливает прежнее значение после выключения или выхода из мира.
- **Coordinates** — координаты XYZ.
- **FPS Counter** — текущий FPS.
- **Potion Status** — активные эффекты и оставшееся время.
- **Armor HUD** — иконки надетой брони.
- **Totem Counter** — количество тотемов в инвентаре.
- **Active Modules** — список включённых модулей.
- **Target HUD** — имя и здоровье сущности под прицелом.
- **Speedometer** — горизонтальная скорость игрока.
- **Inventory HUD** — иконки предметов хотбара.

### Player / Misc
- **AutoRespawn** — запрашивает возрождение, когда игрок мёртв и открыт экран смерти.
- **Zoom** — плавно приближает изображение при удержании назначенной клавиши.

ClickGUI использует многооконную компоновку по мотивам предоставленного референса. Блоки с внешними списками персонала, расписаниями событий и сетевым чатом не реализованы как серверные сервисы: интерфейс не выдумывает удалённые данные.

## Сборка

Требуется **JDK 21** и подключение к интернету для первой загрузки Gradle и зависимостей. В репозитории есть bootstrap-скрипты `gradlew`, `gradlew.bat` и `gradlew.ps1`: они загружают Gradle 9.2.1 в пользовательский кэш и проверяют SHA-256 дистрибутива.

### Windows

```bat
gradlew.bat build
```

### Linux / macOS

```bash
chmod +x gradlew
./gradlew build
```

Корневая задача `build` собирает и Fabric-мод, и лаунчер. Отдельные сборки:

```bash
./gradlew :client-mod:build
./gradlew :launcher:build
```

Запуск лаунчера в режиме разработки:

```bash
./gradlew :launcher:run
```

### Результаты сборки

- Fabric-мод: `client-mod/build/libs/anonclient-0.3.1.jar`
- Desktop Launcher: `launcher/build/libs/launcher-0.3.1.jar`

GitHub Actions автоматически собирает оба проекта при push и pull request в `main` или `master` и сохраняет JAR-файлы как workflow artifacts.

## Установка мода

1. Установите Minecraft Java Edition 1.21.11.
2. Установите Fabric Loader 0.18.1 для этой версии Minecraft.
3. Установите Fabric API `0.141.7+1.21.11` в тот же профиль.
4. Соберите проект командами выше.
5. Скопируйте `client-mod/build/libs/anonclient-0.3.1.jar` в папку `mods` нужного профиля Minecraft.
6. Запустите профиль Fabric через официальный Minecraft Launcher.

Настольный лаунчер AnonClient также умеет скопировать выбранный JAR в стандартную папку `.minecraft/mods`. Он не заменяет официальный лаунчер и не обрабатывает авторизацию Microsoft.

## Клавиши по умолчанию

| Клавиша | Действие |
|---|---|
| Right Shift | Открыть / закрыть ClickGUI |
| F6 | Переключить Fullbright |
| F7 | Переключить AutoSprint |
| F8 | Переключить AutoTool |
| F9 | Переключить TriggerBot |
| C (удерживать) | Zoom после включения модуля в ClickGUI |

Состояния модулей сохраняются в `config/anonclient/modules.properties` внутри каталога игры.

## Как загрузить проект на GitHub

1. Распакуйте архив проекта.
2. Создайте на GitHub пустой репозиторий с названием `AnonClient`.
3. Откройте терминал в распакованной папке `AnonClient` и выполните:

```bash
git init
git add .
git commit -m "Initial AnonClient source"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/AnonClient.git
git push -u origin main
```

Замените `YOUR-USERNAME` на свой логин GitHub. Альтернативный вариант — загрузить распакованные файлы через **Add file → Upload files** на странице репозитория.

## Ограничения прототипа

- Это начальный исходный проект, а не прошедший полное QA готовый релиз. Проверяйте его на Minecraft 1.21.11 перед распространением.
- Не все модули имеют полноценную панель индивидуальных настроек; часть параметров пока фиксирована в исходном коде.
- Внешние интеграции (staff detection, события, удалённый чат и прочие серверные сервисы) не входят в проект.
- В проект не включены обход античита, подмена пакетов и серверные эксплойты.
- Desktop Launcher не скачивает Minecraft, не авторизует аккаунты и не обходит официальный вход.

## Лицензия

MIT. См. [LICENSE](LICENSE).
