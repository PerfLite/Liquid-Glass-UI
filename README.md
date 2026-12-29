<div align="center">

<img src="assets/banner.svg" alt="Liquid Glass UI" width="100%">

<p>
  <a href="#english">🇬🇧 English</a> ·
  <a href="#русский">🇷🇺 Русский</a>
</p>

<p>
  <img src="https://img.shields.io/github/license/PerfLite/Liquid-Glass-UI?style=flat-square" alt="license">
  <img src="https://img.shields.io/github/languages/top/PerfLite/Liquid-Glass-UI?style=flat-square" alt="language">
  <img src="https://img.shields.io/github/v/release/PerfLite/Liquid-Glass-UI?style=flat-square&color=38bdf8" alt="release">
</p>

<p>
  <a href="https://modrinth.com/mod/liquid-glass-ui"><img src="https://img.shields.io/modrinth/dt/liquid-glass-ui?logo=modrinth&style=flat-square&color=00AF5C&label=downloads" alt="Modrinth downloads"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/liquid-glass-ui"><img src="https://img.shields.io/curseforge/dt/1916747?logo=curseforge&style=flat-square&color=F16436&label=downloads" alt="CurseForge downloads"></a>
</p>

<p>
  <a href="https://modrinth.com/mod/liquid-glass-ui"><img src="https://img.shields.io/badge/Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white" alt="Modrinth"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/liquid-glass-ui"><img src="https://img.shields.io/badge/CurseForge-F16436?style=for-the-badge&logo=curseforge&logoColor=white" alt="CurseForge"></a>
  <a href="https://github.com/PerfLite/Liquid-Glass-UI/releases/latest"><img src="https://img.shields.io/badge/GitHub%20Releases-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub Releases"></a>
</p>

</div>

## ⬇️ Download / Скачать

| File / Файл | Description / Описание | Link / Ссылка |
|---|---|---|
| `Liquid Glass UI-1.0.jar` | Liquid Glass UI mod for Minecraft `1.21.1` (NeoForge) · Мод Liquid Glass UI для Minecraft `1.21.1` (NeoForge) | <a href="https://modrinth.com/mod/liquid-glass-ui"><img src="https://img.shields.io/badge/Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a> <a href="https://www.curseforge.com/minecraft/mc-mods/liquid-glass-ui"><img src="https://img.shields.io/badge/CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> |

## 📸 Screenshots / Скриншоты

<div align="center">
  <img src="docs/screenshots/crafting.png" alt="Crafting Table & Recipe Book" width="49%">
  <img src="docs/screenshots/creative.png" alt="Creative Menu" width="49%">
  <br>
  <img src="docs/screenshots/inventory.png" alt="Inventory & Recipe Book" width="49%">
  <img src="docs/screenshots/chest.png" alt="Large Chest" width="49%">
  <br>
  <img src="docs/screenshots/settings.png" alt="Liquid Glass UI Settings" width="49%">
</div>

---

## English

Client-side frosted **Liquid Glass UI** overhaul for Minecraft `1.21.1` (NeoForge), powered by **LDLib2** and Minecraft's native blur shader (`shaders/post/blur.json`) with custom SDF rounded masks.

### Features

- **Frosted Glass Containers (all 17 screens):**
  - Inventory, Chests, Crafting Table, Furnace / Smoker / Blast Furnace (with smooth SDF flame & progress ring), Brewing Stand (with SDF bubbles), Anvil, Enchanting Table, Smithing Table, Cartography Table, Grindstone, Stonecutter, Loom, Beacon, Crafter, Horse Inventory, and Villager Trading.
- **Creative Menu & Recipe Book:**
  - Seamlessly docked rounded category tabs, glass search box, slim rounded scrollbar, and matching glass slots.
- **HUD & Popups:**
  - Rounded frosted hotbar with concentric corners and smooth selected slot highlight.
  - Styled status effect cards (both inventory and HUD), tooltips, `F3+F4` gamemode switcher, and advancement/recipe unlock toasts.
  - Automatically hides the hotbar and survival status bars behind menu screens so buttons stay clean.
- **Vanilla Menus (GUI Scale & Mod Compatible):**
  - Preserves vanilla layouts for `TitleScreen`, `PauseScreen`, `OptionsScreen`, Realms, and mod lists while applying frosted glass buttons, sliders, edit boxes, and scrollbars.
  - Difficulty lock icon with clean vector padlock art.
- **In-Game Configuration (`Liquid Glass UI...`):**
  - Accessible from **Options → Liquid Glass UI...** or the NeoForge Mods list (**Config**).
  - Switch between 2 slot styles: **Etched** and **Adaptive**.
  - Live blur radius slider (`0..20`, default `10`; `0` disables blur for crystal-clear transparent glass).
  - Saved to `config/customui-client.json`.
- **Localization (10 languages):**
  - `EN`, `RU`, `UK`, `DE`, `FR`, `ES`, `PT-BR`, `ZH-CN`, `JA`, `KO`.

### Requirements

| Dependency | Version |
|---|---|
| Minecraft | `1.21.1` |
| NeoForge | `21.1.216+` |
| LDLib2 (`LowDragLib2`) | `2.2.53+` (required) — [Modrinth](https://modrinth.com/mod/ldlib) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ldlib) · [GitHub](https://github.com/Low-Drag-MC/LDLib-MultiLoader) |

### Build

```bash
./gradlew build
```

---

## Русский

Клиентский мод **Liquid Glass UI** для Minecraft `1.21.1` (NeoForge) — переработка интерфейса в стиле матового «жидкого стекла» на базе **LDLib2**, ванильного шейдера размытия (`shaders/post/blur.json`) и кастомных SDF-масок.

### Возможности

- **Все 17 экранов контейнеров в матовом стекле:**
  - Инвентарь, сундуки, верстак, печь / коптильня / плавильня (со сглаженным SDF-огнём и кольцом прогресса), зельеварка (с SDF-пузырьками), наковальня, стол зачарования, кузнечный стол, стол картографа, точило, камнерез, ткацкий станок, маяк, сборщик, инвентарь лошади и торговля с жителями.
- **Креатив и книга рецептов:**
  - Состыкованные скруглённые вкладки, стеклянный поиск, тонкий скроллбар и единый стиль слотов.
- **HUD и уведомления:**
  - Скруглённый хотбар с концентричными углами и плавным выделением активного слота.
  - Стеклянные карточки эффектов (в инвентаре и на экране), тултипы, переключатель режимов (`F3+F4`), тосты достижений и открытых рецептов.
  - Автоматическое скрытие хотбара и полос выживания за открытыми меню.
- **Ванильные меню (совместимость с GUI Scale и модами):**
  - Сохраняет ванильную вёрстку главного меню, паузы, настроек, Realms и списка модов, стилизуя кнопки, ползунки, поля ввода и скроллбары.
  - Векторная иконка замка сложности.
- **Настройки прямо в игре (`Liquid Glass UI...`):**
  - Доступны из **Настройки → Liquid Glass UI...** и через кнопку **Настройки** в списке модов NeoForge.
  - 2 стиля слотов: **Гравировка (`Etched`)** и **Адаптивные (`Adaptive`)**.
  - Живой ползунок размытия (`0..20`, по умолчанию `10`; при `0` — прозрачное стекло без блюра).
  - Сохраняется в `config/customui-client.json`.
- **Локализация (10 языков):**
  - `EN`, `RU`, `UK`, `DE`, `FR`, `ES`, `PT-BR`, `ZH-CN`, `JA`, `KO`.

### Требования

| Зависимость | Версия |
|---|---|
| Minecraft | `1.21.1` |
| NeoForge | `21.1.216+` |
| LDLib2 (`LowDragLib2`) | `2.2.53+` (обязательно) — [Modrinth](https://modrinth.com/mod/ldlib) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ldlib) · [GitHub](https://github.com/Low-Drag-MC/LDLib-MultiLoader) |

### Сборка

```bash
./gradlew build
```

## License / Лицензия

MIT
