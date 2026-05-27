# CoursesApplication

Тестовое Android-приложение — каталог курсов с авторизацией, избранным и сортировкой.

---

## Стек технологий

| Категория | Технология |
|---|---|
| Язык | Kotlin |
| UI | Jetpack Compose |
| Архитектура | Multi-module Clean Architecture |
| DI | Dagger 2 + KSP |
| База данных | Room |
| Сеть | Retrofit + OkHttp |
| Сериализация | kotlinx.serialization |
| Навигация | Navigation3 + nav3router |
| Асинхронность | Kotlin Coroutines + Flow |
| Изображения | Coil |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 36 |

---

## Почему Jetpack Compose

На Google I/O 2026 Google официально объявил View-систему устаревшей: Jetpack Compose — единственный рекомендуемый путь для нового Android UI.

Для конкретно этой задачи Compose выигрывает у XML по нескольким пунктам:

**Динамический список с разными состояниями.** Каталог курсов требует трёх состояний экрана (Loading / Error / Success) и списка с реактивным обновлением иконки избранного. На XML это три отдельных layout + `RecyclerView` + `DiffUtil` + ручное переключение `visibility`. В Compose — один `when (uiState)` и `LazyColumn` с `key`, который сам анимирует изменения.

**Переиспользование UI.** Карточка курса (`CourseCard`) используется на двух экранах. В XML это либо `<include>`, либо дублирование кода. В Compose — просто вызов `internal fun CourseCard(...)` из любого места.

**Нижняя навигация с разным активным табом.** `BottomNavBar` принимает `selectedTab: BottomNavTab` и вся логика подсветки — внутри. На XML пришлось бы вручную управлять состоянием `BottomNavigationView` в каждом фрагменте.

**Архитектурная чистота.** Compose-экран — это функция, которая принимает состояние и возвращает UI. ViewModel не держит ссылку на View, нет риска утечек памяти через ViewBinding, не нужен `onDestroyView` для очистки.

---

## Архитектура

Проект построен на **мультимодульной Clean Architecture** с разделением feature-модулей на `api` и `impl`.

### Подход к многомодульности

Ключевое правило: **фичи не зависят от других фичей напрямую.** Зависимость между фичами возможна только через `api`-модуль — он содержит domain-слой (модели, интерфейсы репозиториев и use case) и Route-объекты для навигации. Реализация (`impl`) скрыта за этим контрактом.

Это даёт несколько преимуществ:
- фичи можно разрабатывать и тестировать независимо
- замена реализации не ломает другие модули
- Dagger-компонент каждой фичи собирается изолированно, зависимости передаются явно через `@Component.Builder`

```
:feature:catalog:impl  ──зависит от──▶  :feature:catalog:api   (контракт)
:feature:auth:impl     ──зависит от──▶  :feature:auth:api       (контракт)
:app  ──зависит от──▶  оба api + оба impl  (точка сборки DI-графа)
```

`impl`-модули **никогда не зависят друг от друга** — только от `api`-модулей и `core`.

### Граф модулей

```
:app
 ├── :feature:auth:api
 ├── :feature:auth:impl
 ├── :feature:catalog:api
 ├── :feature:catalog:impl
 ├── :core:di
 ├── :core:network       ← depends on :core:di, :core:json
 ├── :core:database      ← depends on :core:di
 ├── :core:navigation
 ├── :core:json
 ├── :core:design-system
 ├── :core:common
 └── :core:utils
```

### Экраны — только UI, логика — только во ViewModel

Экраны (Composable-функции) не содержат бизнес-логики. Их единственная ответственность — отобразить `UiState` и транслировать действия пользователя в события через `viewModel::reduce`.

Вся логика инкапсулирована во ViewModel и делегируется use case-ам:

```
AuthScreen ──событие──▶ AuthViewModel.reduce()
                              └── LoginClicked ──▶ LoginUseCase()
                              └── VkLoginClicked ──▶ GetVkAuthUrlUseCase()
```

Use case — это делегат с единственным методом `invoke()`. ViewModel не знает о деталях реализации: откуда берутся данные (сеть, БД, кэш) — это ответственность репозитория внутри use case.

### UDF-паттерн (Unidirectional Data Flow)

Каждый экран следует единому паттерну:

```
ViewModel
  uiState: StateFlow<XyzUiState>   ← sealed class: Loading | Success | Error
  reduce(event: XyzUIStateEvent)   ← sealed interface с вариантами событий
```

Экран читает `uiState` через `collectAsState()` и отправляет события через `viewModel::reduce`. Поток данных однонаправленный: событие → ViewModel → новое состояние → рекомпозиция.

---

## Модули

### `:core:di`
Корневой core-модуль. Содержит Dagger-квалификаторы (`@BaseUrl`, `@CallTimeout`, `@DispatcherIO` и др.), `MultiBindingFactory` для ViewModel multibindings, константы сети и dispatchers.

### `:core:network`
Предоставляет `Retrofit` через `CoreNetworkComponent`. Содержит кастомный `Converter.Factory`, который игнорирует Content-Type при десериализации (необходимо для совместимости с хостингом на Google Drive).

### `:core:database`
Room-база данных `CoursesDatabase` с `FavoriteCourseDao`. Реализует **soft-delete** — удаление записей через проставление `deleted_at`, а не физическое удаление.

### `:core:navigation`
Интерфейс `Route` (`NavKey` + `@Serializable`) и `CoreNavigationComponent`, предоставляющий `Router<Route>` из `nav3router`.

### `:feature:auth`
Экран авторизации: поля email/пароль, кнопка входа, вход через VK и OK. Кнопки «Регистрация» и «Забыл пароль» визуально заблокированы (alpha = 0.38f).

### `:feature:catalog`
Три экрана, объединённых нижней навигационной панелью:
- **Каталог** — список курсов из API, поиск по названию/описанию, сортировка по дате публикации
- **Избранное** — реактивный список избранных курсов, empty-state при пустом списке
- **Аккаунт** — заглушка «В разработке»

---

## Функциональность

### Экран авторизации
- Валидация формы: кнопка «Войти» активна только при заполненных email и пароле
- Вход через социальные сети (VK, OK) — открывает соответствующие URL
- Кнопки «Регистрация» и «Забыл пароль» отображаются, но неактивны

### Каталог курсов
- Загрузка курсов с удалённого сервера при старте
- Поиск в реальном времени по названию и описанию курса
- Сортировка по дате публикации (по убыванию), повторный клик снимает сортировку
- Добавление/удаление курса из избранного

### Экран «Избранное»
- Реактивное отображение: изменение избранного на любом экране мгновенно отражается без перезагрузки
- Empty-state при отсутствии избранных курсов

---

## Ключевые архитектурные решения

### Room как источник истины для `hasLike`

API возвращает поле `hasLike`, однако его значение полностью игнорируется. При загрузке курсов флаг `hasLike` перезаписывается на основе наличия активной записи в таблице `favorite_products`. Это исключает рассинхронизацию между сервером и локальным состоянием.

### Реактивность через Room Flow

`FavoriteCourseDao.observeActiveFavoriteCourseIds()` возвращает `Flow<List<Long>>` — Room автоматически переиспускает новое значение при каждой записи в таблицу. Репозиторий загружает данные API один раз, а затем через `emitAll` подписывается на этот Flow:

```kotlin
flow {
    val dtoCourses = catalogService.loadCourses().courses
    emitAll(
        favoriteCourseDao.observeActiveFavoriteCourseIds()
            .map { favoriteIds ->
                Result.Success(dtoCourses.map { dto ->
                    dto.toCourse().copy(hasLike = dto.id.toLong() in favoriteIds.toSet())
                })
            }
    )
}
```

После `toggleFavoriteCourse()` оба экрана (Каталог и Избранное) обновляются автоматически без явного перезапроса данных.

### Soft-delete в Room

Избранное хранится с поддержкой soft-delete (`deleted_at IS NULL` для активных записей). Это позволяет в будущем реализовать историю или синхронизацию с сервером без потери данных.

---