# Отчёт по лабораторной работе № 5 «Шаблоны проектирования на готовом коде»

**Выполнил:** Кардаш Данила Павлович, группа ГИ-41, вариант 4 (10-й по списку).
**Репозиторий:** <https://github.com/Dan-Di-Git/stations-patterns>
**Ветка:** `lab5-kardash`
**Предметная область:** станции Гомельского отделения Белорусской железной дороги.

**Вариант 4:**
* шаблоны для диаграммы классов: **Factory** и **Observer**;
* класс для правки: **StationDescriber** (замена цепочки `if` на `Map<StationType, ...>`);
* что добавить: тип станции **BORDER** — «пограничная станция, таможенный контроль».

---

## 1. Поиск шаблонов проектирования

### 1.1. Singleton («Одиночка»)

* **Классы:** `Config`.
* **Фрагмент кода:**
  ```java
  private static Config instance;
  public static Config getInstance() {
      if (instance == null) instance = new Config();
      return instance;
  }
  ```
* **Признак, по которому узнали:** конструктор класса объявлен `private Config()`, экземпляр хранится в статическом поле `instance`, а доступ к единственному объекту предоставляет статический метод `getInstance()`.
* **Зачем нужен здесь:** настройки отделения (`divisionName`) должны быть общими для всей программы, поэтому экземпляр `Config` создаётся один раз и переиспользуется. Тест `ConfigTest.configIsSingle()` проверяет, что `getInstance()` возвращает один и тот же объект.

### 1.2. Factory («Фабрика»)

* **Классы:** `StationFactory`, `StationType`, `Station`.
* **Фрагмент кода:**
  ```java
  case PASSENGER: return new Station(name, type, 4);
  case FREIGHT:   return new Station(name, type, 8);
  case SORTING:   return new Station(name, type, 20);
  case BORDER:    return new Station(name, type, 6);
  default: throw new IllegalArgumentException("Неизвестный тип: " + type);
  ```
* **Признак, по которому узнали:** статический метод `StationFactory.create(StationType type, String name)` по значению перечисления выбирает, какой объект `Station` построить, и скрывает параметры создания.
* **Зачем нужен здесь:** вызывающий код передаёт только тип и название станции и не знает, сколько путей и какие поля должны быть у станции каждого типа. Правила создания собраны в одном методе `create`, а не разбросаны по всему проекту.

### 1.3. Observer («Наблюдатель»)

* **Классы:** `StationRegistry` (издатель), `StationListener` (подписчик-интерфейс), `Station`, а также лямбда-подписчики в `Main` и `PatternsTest`.
* **Фрагмент кода:**
  ```java
  public void subscribe(StationListener listener) { listeners.add(listener); }
  // в add(Station station):
  for (StationListener listener : listeners) {
      listener.stationAdded(station);
  }
  ```
* **Признак, по которому узнали:** в `StationRegistry` есть список подписчиков `listeners`, метод `subscribe()` для регистрации и цикл оповещения всех подписчиков в `add()` после добавления станции.
* **Зачем нужен здесь:** реестр станций не зависит от того, кто именно реагирует на появление станции. Новый слушатель подключается через `subscribe()` и получает событие `stationAdded(station)`, например для вывода сообщения «Новая станция: …» или записи в журнал.

### 1.4. Strategy («Стратегия»)

* **Классы:** `TariffStrategy` (интерфейс), `StandardTariff`, `DiscountTariff` (реализации), `TariffCalculator` (контекст).
* **Фрагмент кода:**
  ```java
  public interface TariffStrategy {
      double cost(int wagons);
  }
  // TariffCalculator:
  public double calculate(int wagons) { return strategy.cost(wagons); }
  ```
* **Признак, по которому узнали:** интерфейс с одним методом `cost(int)` имеет несколько реализаций (`StandardTariff` — обычная ставка, `DiscountTariff` — скидка 20 % при партии больше 10 вагонов), а `TariffCalculator` хранит ссылку на стратегию и может заменить её через `setStrategy()`.
* **Зачем нужен здесь:** способ расчёта стоимости вынесен в отдельные взаимозаменяемые классы. Чтобы выбрать другой тариф, не нужно переписывать калькулятор или добавлять ветвление `if`: достаточно передать в `TariffCalculator` другую реализацию `TariffStrategy`. Тест `PatternsTest.strategyChangesCost()` демонстрирует замену тарифа и изменение результата со 150.0 на 120.0.

---

## 2. Диаграмма классов (Factory и Observer)

Диаграмма построена в Draw.io (и продублирована исходником Mermaid) и сохранена в папке `docs`:

* исходник Draw.io: [`docs/class-diagram.drawio`](docs/class-diagram.drawio);
* исходник Mermaid: [`docs/class-diagram.mmd`](docs/class-diagram.mmd);
* отрендеренная диаграмма: [`docs/class-diagram.svg`](docs/class-diagram.svg).

![Диаграмма классов Factory и Observer](docs/class-diagram.svg)

**Подписи ролей:**

| Шаблон | Класс / интерфейс | Роль |
|---|---|---|
| Factory | `StationFactory` | Фабрика (Создатель) — метод `create()` выбирает параметры продукта |
| Factory | `Station` | Продукт (Product) — объект, который возвращает фабрика |
| Factory | `StationType` | Тип продукта (`PASSENGER`, `FREIGHT`, `SORTING`, `BORDER`) |
| Observer | `StationRegistry` | Издатель (Subject) — хранит станции и список подписчиков, рассылает уведомления |
| Observer | `StationListener` | Подписчик (Observer) — интерфейс с методом `stationAdded(Station)` |
| Observer | `Station` | Данные, которые передаются подписчикам при уведомлении |

Связи на диаграмме: `StationFactory` зависит от `StationType` и создаёт `Station`; `StationRegistry` агрегирует список `Station` и список `StationListener` (подписчиков), а подписчик получает объект `Station` в методе `stationAdded`. На диаграмме отражён и новый тип `BORDER`, добавленный при расширении программы.

---

## 3. Улучшение кода: замена цепочки `if` в `StationDescriber`

**Было** — длинная цепочка `if / else if` по типу станции, в которой каждый новый тип требовал правки существующего метода:

```java
if (station.getType() == StationType.PASSENGER) {
    return station.getName() + ": пассажирская станция, посадка и высадка";
} else if (station.getType() == StationType.FREIGHT) {
    ...
```

**Стало** — набор описаний в `EnumMap<StationType, String>`, который заполняется в конструкторе, а метод `describe()` только выбирает описание по типу:

```java
private final Map<StationType, String> descriptions = new EnumMap<>(StationType.class);

public StationDescriber() {
    descriptions.put(StationType.PASSENGER, "пассажирская станция, посадка и высадка");
    descriptions.put(StationType.FREIGHT, "грузовая станция, погрузка и выгрузка");
    descriptions.put(StationType.SORTING, "сортировочная станция, формирование составов");
    descriptions.put(StationType.BORDER, "пограничная станция, таможенный контроль");
}

public String describe(Station station) {
    if (station == null) throw new IllegalArgumentException("Станция не задана");
    String description = descriptions.get(station.getType());
    if (description == null) throw new IllegalArgumentException("Неизвестный тип: " + station.getType());
    return station.getName() + ": " + description;
}
```

Выбор `EnumMap` обусловлен тем, что ключом является перечисление `StationType`: `EnumMap` компактнее обычной `HashMap` и не допускает ключей других типов. Сообщения и формат результата `describe()` совпадают с исходными, поэтому существующие тесты `StationDescriberTest` (пассажирская, грузовая, сортировочная станции) остались без изменений и проходят.

---

## 4. Расширение программы: новый тип `BORDER`

Добавлен новый элемент варианта — тип станции **BORDER** с описанием «пограничная станция, таможенный контроль»:

1. В перечисление `StationType` добавлена константа `BORDER` (существующие `PASSENGER`, `FREIGHT`, `SORTING` не изменялись).
2. В `StationFactory.create()` добавлена ветка `case BORDER: return new Station(name, type, 6);` — пограничная станция получает 6 путей.
3. В `StationDescriber` добавлена запись `descriptions.put(StationType.BORDER, "пограничная станция, таможенный контроль")`.
4. В `Main` добавлена демонстрационная станция `StationFactory.create(StationType.BORDER, "Брузги")`.
5. В `StationDescriberTest` добавлен один тест для нового элемента:

```java
@Test
void border() {
    Station station = StationFactory.create(StationType.BORDER, "Брузги");
    assertEquals("Брузги: пограничная станция, таможенный контроль",
            new StationDescriber().describe(station));
}
```

Код существующих форматов отчёта (`ReportPrinter`: `text`, `csv`, `html`) и существующих типов станций не изменялся; новое поведение локализовано в добавленных элементах.

---

## 5. Тесты и запуск программы

Команда `mvn test` после изменений:

```text
[INFO] Running by.bch.stations.ConfigTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in by.bch.stations.ConfigTest
[INFO] Running by.bch.stations.PatternsTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- in by.bch.stations.PatternsTest
[INFO] Running by.bch.stations.ReportPrinterTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in by.bch.stations.ReportPrinterTest
[INFO] Running by.bch.stations.StationDescriberTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in by.bch.stations.StationDescriberTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Итог: **12 тестов, 0 ошибок и сбоев** (было 11 тестов до расширения, добавлен 1 тест `border()`).

Вывод программы `by.bch.stations.Main`:

```text
Гомельское отделение Белорусской железной дороги
Новая станция: Гомель-Сортировочный
Новая станция: Гомель-Пассажирский
Новая станция: Речица
Новая станция: Брузги
Гомель-Сортировочный - 20 путей
Гомель-Пассажирский - 4 путей
Речица - 8 путей
Брузги - 6 путей
Гомель-Сортировочный: сортировочная станция, формирование составов
Стоимость: 120.0
```

---

## 6. Вывод

Замена цепочки `if` в `StationDescriber` на `Map<StationType, String>` отделила выбор описания от логики формирования строки: метод `describe()` больше не перечисляет все типы станций, а просто берёт готовое описание по ключу. Добавление нового типа `BORDER` потребовало лишь новой записи в карте и ветки фабрики, не затронув существующие описания и тесты. Шаблон Factory скрывает от вызывающего кода параметры создания станции, а Observer позволяет подписчикам независимо узнавать о появлении станций в реестре. По сравнению с длинной цепочкой `if` шаблоны снижают связанность кода, упрощают расширение и делают поведение предсказуемым для тестирования.

---

## 7. Ответы на контрольные вопросы

1. **Что такое шаблон проектирования и зачем он нужен?**

   Шаблон проектирования — это типовое, многократно проверенное решение часто встречающейся задачи проектирования программ: описание того, из каких классов состоит решение и как они взаимодействуют. Он даёт команде общий язык («здесь применён Strategy»), ускоряет понимание чужого кода и снижает число ошибок, хотя не является готовым кодом.

2. **По каким признакам в коде узнают Singleton? Чем он может быть неудобен?**

   Признаки: закрытый конструктор, статическое поле для единственного экземпляра и статический метод `getInstance()`. Неудобства: глобальное изменяемое состояние и скрытые зависимости классов от синглтона, сложность подмены в тестах, необходимость синхронизации при многопоточном доступе (в нашем `Config` её нет), а также возможное нарушение принципа единственной ответственности.

3. **Какую задачу решает Factory? Что в `StationFactory` скрыто от вызывающего кода?**

   Factory создаёт объекты нужного вида, скрывая детали их конструирования. В `StationFactory` от вызывающего кода скрыты выбор количества путей для каждого типа станции и само создание объекта `new Station(...)`: вызывающий передаёт только `StationType` и название, а вся логика выбора находится в методе `create()`.

4. **Кто в проекте является издателем, а кто подписчиком в шаблоне Observer?**

   Издатель (Subject) — `StationRegistry`: он хранит список подписчиков, предоставляет `subscribe()` и при вызове `add()` оповещает всех. Подписчик (Observer) — класс, реализующий интерфейс `StationListener` (в `Main` и тестах это лямбды); он получает уведомление в методе `stationAdded(Station)`.

5. **Чем Strategy лучше длинной цепочки `if`? Что нужно сделать, чтобы добавить новый тариф?**

   Strategy выносит каждый вариант поведения в отдельный класс, поэтому новый вариант не требует правки уже работающей цепочки условий и не создаёт риск сломать существующие ветки; выбор стратегии можно менять во время работы через `setStrategy()` или таблицу. Чтобы добавить новый тариф, достаточно создать новый класс, реализующий `TariffStrategy`, и передать его в `TariffCalculator` (существующие тарифы и калькулятор менять не нужно).

6. **Почему при замене цепочки `if` тесты остаются прежними? Для чего нужны тесты при изменении кода?**

   Замена цепочки `if` на `Map` не меняет наблюдаемое поведение `StationDescriber`: для тех же типов станций возвращаются те же строки, поэтому существующие тесты должны остаться зелёными. Тесты являются страховкой от регрессий при рефакторинге: они фиксируют контракт поведения и позволяют убедиться, что внутренняя перестройка кода не изменила результат. Для нового типа `BORDER` добавляется отдельный тест, фиксирующий новое поведение.
