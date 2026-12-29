# AGENTS.md

## Обзор проекта

Мод для Minecraft (NeoForge 1.21.1, Java 21) — **Liquid Glass UI** (`MOD_ID = "customui"`). Полная переработка пользовательского интерфейса Minecraft на базе `LDLib2` (`2.2.53`): матовое стекло на базе ванильного `shaders/post/blur.json` + SDF-маски, настраиваемый радиус размытия (`0..20`), 2 стиля слотов (`ETCHED` / `ADAPTIVE`), кастомный хотбар, все 17 экранов контейнеров, креатив, книга рецептов, достижения, HUD-эффекты, переключатель режимов (`F3+F4`) и стеклянные виджеты во всех ванильных меню (с сохранением совместимости с GUI Scale и кнопками других модов).

## Сборка и запуск

- Сборка: `./gradlew build` (Windows: `gradlew.bat build`, требуется JDK 21)
- Быстрая проверка компиляции: `./gradlew compileJava --no-daemon`
- Клиент: `./gradlew runClient`

## Правила работы с репозиторием

- Не изменять сгенерированные и служебные каталоги `.gradle/`, `.idea/`, `.kiro/`, `build/`, `run/`, `runs/`.
- `LDLib2-1.21/` — локальные исходники LDLib2 для справки (только чтение; в сборке используется `run/mods/ldlib2-neoforge-1.21.1-2.2.53-all.jar`).
- Без хардкода магических чисел в размерах и позициях UI — выносить в именованные константы.
- Все `SDFRectTexture` для миксинов хранить в ленивом `ui/GlassTextures.java` (не в `static final` внутри миксинов, чтобы не вызывать раннюю инициализацию LDLib2 при старте с KubeJS и др.).
- Комментарии и Javadoc в исходном коде писать только на английском языке.

## Карта файлов

### Корень проекта

- `build.gradle`, `settings.gradle`, `gradle.properties` — конфигурация Gradle, NeoGradle (`userdev`), зависимость `LDLib2 2.2.53` из `run/mods` и параметры мода.
- `gradlew`, `gradlew.bat`, `gradle/` — обёртка Gradle.
- `LDLib2-1.21/` — справочный репозиторий исходного кода LDLib2 (не компилируется).

### Исходный код (`src/main/java/com/CustomUI/`)

- `CustomUIMod.java` — точка входа NeoForge (`MOD_ID = "customui"`), регистрация `IConfigScreenFactory` (на клиенте), команды `/customui panel` и `PlayerUIMenuType`.
- `CustomUIConfig.java` — клиентский JSON-конфиг (`config/customui-client.json`): стиль слотов (`ETCHED` / `ADAPTIVE`) и сила размытия (`blurRadius` `0..20`).
- `ClientSetup.java` — регистрация клиентских шейдеров (`customui:liquid_glass`, `customui:furnace_fx`) и `IConfigScreenFactory` для списка модов.
- `ClientEvents.java` — перехват `RenderGuiLayerEvent.Pre` (скрытие прицела в экранах, замена хотбара), `ScreenEvent.Render.Pre` (захват блюра в игровых меню), `ScreenEvent.Init.Post` (кнопка `Liquid Glass UI...` в `OptionsScreen`), `ScreenEvent.RenderInventoryMobEffects` и `ScreenEvent.Opening` (замена контейнерных экранов).

#### Миксины (`mixin/`)
- `mixin/CustomContainerScreenMixin.java` — скруглённая подсветка слотов при перетаскивании ПКМ/ЛКМ и подсветка наведения в креативе.
- `mixin/CustomBeaconButtonMixin.java` — стеклянные кнопки эффектов и `✓`/`×` в маяке.
- `mixin/CustomBeaconSpriteButtonMixin.java` — центрирование спрайта `cancel` (`×`) в кнопке маяка.
- `mixin/CustomCreativeScreenMixin.java` — матовая стеклянная панель креатива, пристыкованные вкладки категорий, поиск, скроллбар, слот удаления и 3D-превью игрока.
- `mixin/CustomButtonMixin.java` — стеклянные кнопки `AbstractButton` во всех экранах из `CustomUITheme.isGlassWidgetScreen`.
- `mixin/CustomSliderMixin.java` — стеклянные слайдеры `AbstractSliderButton` со скруглённым ползунком.
- `mixin/CustomSelectionListMixin.java` — тонкий скруглённый скроллбар и стеклянное выделение строк в `AbstractSelectionList`.
- `mixin/CustomEditBoxMixin.java` — стеклянные поля ввода `EditBox` (порт LAN, поиск модов, игровые правила и др.).
- `mixin/CustomLockButtonMixin.java` — стеклянная кнопка замка сложности с векторной иконкой (`LockIconButton`).
- `mixin/CustomEffectsMixin.java` — стеклянные карточки активных эффектов в инвентаре и креативе.
- `mixin/CustomHudEffectsMixin.java` — скруглённые карточки HUD-эффектов справа сверху.
- `mixin/CustomTooltipMixin.java` — матовое стекло с блюром для всех тултипов (`TooltipRenderUtil.renderTooltipBackground`).
- `mixin/CustomRecipeBookMixin.java` — матовое стекло панели книги рецептов и скруглённое поле поиска.
- `mixin/CustomRecipeTabButtonMixin.java` — стеклянные левые вкладки книги рецептов со стыковкой к панели и масштабированием двойных иконок.
- `mixin/CustomRecipeSlotMixin.java` — скруглённые стеклянные слоты рецептов в книге (доступные/недоступные).
- `mixin/CustomStateButtonMixin.java` — стеклянная кнопка фильтра (верстак/печь) и стрелки `<`/`>` в книге рецептов.
- `mixin/CustomImageButtonMixin.java` — стеклянная кнопка открытия книги рецептов (`Items.KNOWLEDGE_BOOK`).
- `mixin/CustomGhostRecipeMixin.java` — скруглённая красная подсветка недостающих ингредиентов и результата в сетке крафта.
- `mixin/CustomOverlayRecipeMixin.java` — матовое стекло всплывающего окна вариантов рецепта (`OverlayRecipeComponent`).
- `mixin/CustomOverlayRecipeButtonMixin.java` — скруглённые стеклянные ячейки внутри окна вариантов рецепта.
- `mixin/CustomCrafterScreenMixin.java` — скрывает дублирующую ванильную стрелку редстоуна в сборщике (`CrafterScreen.renderRedstone`).
- `mixin/CustomAdvancementsScreenMixin.java` — матовое стекло и захват блюра для экрана достижений (`AdvancementsScreen`).
- `mixin/CustomAdvancementTabMixin.java` — стеклянные состыкованные вкладки достижений (`AdvancementTabType`).
- `mixin/CustomAdvancementTabContentsMixin.java` — отключение непрозрачных ванильных тайлов фона внутри окна достижений.
- `mixin/CustomAdvancementWidgetMixin.java` — цельная стеклянная карточка наведения достижения (`AdvancementWidget.drawHover`).
- `mixin/CustomGameModeSwitcherMixin.java` — матовое стекло панели переключателя режимов (`F3+F4`).
- `mixin/CustomGameModeSlotMixin.java` — скруглённые ячейки и подсветка выбранного режима в `F3+F4`.
- `mixin/CustomMenuPanoramaBlurMixin.java` — захват блюра сразу после `Screen.renderPanorama()` для меню без загруженного мира.
- `mixin/CustomTitleScreenBlurMixin.java` — захват блюра сразу после `TitleScreen.renderPanorama()` для главного меню.

#### Тема, рендер, настройки и HUD (`ui/`)
- `ui/CustomUITheme.java` — общие константы, текстуры темы, переключение стилей слотов и списки экранов `isGlassMenuScreen` / `isGlassWidgetScreen`.
- `ui/GlassTextures.java` — ленивый контейнер всех `SDFRectTexture` для миксинов (защита от раннего `<clinit>` LDLib2).
- `ui/LiquidGlassRenderer.java` — рендерер матового стекла на базе ванильного `PostChain` (`minecraft:shaders/post/blur.json`) + `TextureTarget` и SDF-маски (с поддержкой `blurRadius = 0`).
- `ui/CustomHotbarRenderer.java` — кастомный хотбар с концентричными углами, плавным индикатором выбранного слота и условным слотом второй руки.
- `ui/CustomConfigScreen.java` — экран настроек **Liquid Glass UI** (стиль слотов + живой ползунок размытия `0..20`).
- `ui/ControlPanelUI.java` — тестовая панель управления `PlayerUIHolder` (команда `/customui panel`).

#### Экраны контейнеров (`ui/`)
- `ui/CustomInventoryScreen.java`, `ui/CustomChestScreen.java`, `ui/CustomCraftingScreen.java`, `ui/CustomFurnaceScreen.java` (печь/коптильня/плавильня с SDF-огнём и кольцом прогресса), `ui/CustomGenericContainerScreen.java` (шалкер, раздатчик, выбрасыватель, воронка), `ui/CustomAnvilScreen.java`, `ui/CustomEnchantmentScreen.java`, `ui/CustomBrewingScreen.java` (вертикальный поток + 8 SDF-пузырьков), `ui/CustomSmithingScreen.java`, `ui/CustomCartographyScreen.java`, `ui/CustomGrindstoneScreen.java`, `ui/CustomStonecutterScreen.java`, `ui/CustomLoomScreen.java`, `ui/CustomBeaconScreen.java`, `ui/CustomCrafterScreen.java`, `ui/CustomHorseInventoryScreen.java`, `ui/CustomMerchantScreen.java`.

### Ресурсы (`src/main/resources/`)

- `src/main/resources/META-INF/neoforge.mods.toml` — метаданные мода NeoForge (`displayName = "Liquid Glass UI"`).
- `src/main/resources/customui.mixins.json` — конфигурация 29 клиентских миксинов.
- `src/main/resources/assets/customui/lang/` — локализация для 10 языков (`en_us`, `ru_ru`, `uk_ua`, `de_de`, `fr_fr`, `es_es`, `pt_br`, `zh_cn`, `ja_jp`, `ko_kr`).
- `src/main/resources/assets/customui/shaders/core/liquid_glass.{json,vsh,fsh}` — SDF-шейдер скруглённой маски матового стекла поверх ванильного блюра.
- `src/main/resources/assets/customui/shaders/core/furnace_fx.{json,fsh}` — SDF-шейдер сглаженного пламени, кругового кольца прогресса и пузырьков зельеварки.
