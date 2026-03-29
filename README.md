# RecipeBook

## Автор
Сингаевский Дмитрий Дмитриевич  
Б9123-09.03.02прс

## О проекте
Приложение для поиска рецептов блюд и сохранения избранных рецептов.

Стек проекта:
- Compose
- Navigation Compose
- ViewModel + mutableStateOf
- Coroutines + viewModelScope
- Retrofit
- Room
- Hilt

Используемое API: [Spoonacular API](https://spoonacular.com/food-api/docs)

Основные эндпоинты:
- `GET /recipes/complexSearch?query=` — поиск блюд по названию
- `GET /recipes/{id}/information` — получение ингредиентов блюда по id
- `GET /recipes/{id}/analyzedInstructions` — получение шагов приготовления по id

Доступ к API по ключу — можно получить после регистрации на https://spoonacular.com/food-api/console.
В файле `api/ApiKey.kt` прописать полученный ключ.

## Что сделано в ДЗ 4
- Реализовано 3 экрана: поиск, детали рецепта, избранное.
- Подключена Navigation Compose с переходом на экран `Detail/{id}`.
- Реализованы UI-состояния Loading / Error + Retry / Empty / Success.
- Подключён Hilt для DI.
- Подключён Room для избранных рецептов.
- При добавлении в избранное рецепт сохраняется в Room, избранное переживает перезапуск приложения.

Как проверить:
1. Запустить приложение.
2. Найти рецепт в поиске (например «pasta»).
3. Нажать сердечко — рецепт добавится в избранное.
4. Закрыть приложение.
5. Открыть заново — избранное на месте.

## Что сделано в ДЗ 5

Сделано:
- `15` юнит-тестов
- `5` интеграционных тестов

### Юнит-тесты
Покрытые сценарии:
- корректное начальное состояние ViewModel
- пустой поисковый запрос
- успешный поиск рецептов
- пустой результат поиска с отдельным empty-state
- ошибка при поиске
- успешная загрузка деталей рецепта
- ошибка при загрузке рецепта
- retry после ошибки — проверка что retry инициирует новый запрос (счётчик вызовов API), проверка последовательности состояний Error → Loading → Success
- очистка выбранного рецепта
- добавление и удаление из избранного (toggle)
- корректное преобразование `MealSearchResult → Meal`
- корректное преобразование `RecipeInformationResponse → Recipe` с ингредиентами и инструкциями
- корректная обработка пустых ингредиентов и инструкций

### Интеграционные тесты
Покрытые сценарии:
- `FavouriteRepository + Room`: добавление рецепта в избранное и чтение через repository
- `FavouriteRepository + Room`: повторная вставка не создаёт дубликат (upsert через repository)
- `FavouriteRepository + Room`: добавление и удаление, проверка через repository
- `FavouriteRepository + Room`: удаление всех, проверка пустого списка
- `UI + ViewModel + Navigation`: поиск → клик по рецепту → навигация на Detail → загрузка рецепта через реальный ViewModel с fake API, проверка отображения ингредиентов
- `UI + ViewModel + Retry`: ошибка загрузки через реальный ViewModel → нажатие «Повторить» → retry() инициирует реальный новый запрос к API (счётчик вызовов) → успешное отображение рецепта

### Flow / StateFlow
Проверяются полные последовательности эмиссий (каждая проверяется по отдельности):
- `[] → [A] → [A, B] → [B]` (добавление, добавление, удаление — проверка каждой эмиссии)
- `[] → [A] → [A']` (обновление без дубля — проверка каждой эмиссии, а не только последней)

Проверяемое нетривиальное потоковое поведение:
- полная последовательность эмиссий при добавлении и удалении из избранного
- повторное добавление одного и того же рецепта не создаёт дубликат в потоке (проверяется вся цепочка эмиссий)
- retry действительно инициирует новую попытку запроса (доказывается через счётчик вызовов FakeApi и последовательность состояний)

## Проверка
Локально выполнено:
- `testDebugUnitTest` — проходит
- `connectedDebugAndroidTest` — проходит на эмуляторе

## Скриншоты

<img width="824" height="839" alt="image" src="https://github.com/user-attachments/assets/0190651a-6826-4b9f-a9b0-a9cfbac792e4" />

### Поиск

<table> <tr> <td width="50%"> <img width="421" height="938" alt="image" src="https://github.com/user-attachments/assets/6e5b6de7-ce95-4880-aafb-00d74ca379bb" /></td> 
  <td width="50%"> <img width="417" height="932" alt="image" src="https://github.com/user-attachments/assets/45355da9-958c-4f30-86ca-1dc866e85245"/></td>
</tr>
</table>
<img width="405" height="900" alt="image" src="https://github.com/user-attachments/assets/6be61dcd-77df-4b66-a30b-939f6db57459" />

### Просмотр рецепта блюда
<table> <tr> <td width="50%"> <img width="421" height="938" alt="image" src="https://github.com/user-attachments/assets/f3bacb7a-eaf8-453b-b891-709ab20d3cb8"/></td> 
  <td width="50%"> <img width="417" height="932" alt="image" src="https://github.com/user-attachments/assets/a0f57f4e-41f0-4dfd-ad58-33b551da7c7d"/></td>
</tr>
</table>

### Список избранных рецептов
<table> <tr> <td width="50%"> <img width="421" height="938" alt="image" src="https://github.com/user-attachments/assets/b57def97-1a53-4a52-8ab8-3d1b53c67181"/></td> 
  <td width="50%"> <img width="417" height="932" alt="image" src="https://github.com/user-attachments/assets/798343c3-2531-4cf3-8196-b10a9f1f1acd"/></td>
</tr>
</table>
