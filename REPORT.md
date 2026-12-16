# Assignment 1: Classes and Objects — черновик отчёта

> Перед сдачей: изложить объяснения своими словами, заполнить личные данные, добавить изображения и экспортировать в PDF или DOCX. Этот Markdown не является готовым файлом для Moodle.

## 1. Данные студента

- ФИО: Skakov Magzhan
- Группа: IT-2612
- Barcode / Student ID: 260759
- GitHub: https://github.com/vcffff/Assignment_OOP

Перед сдачей проверить, что ссылка открывается без входа и содержит окончательную версию.

## 2. Классы и UML

`Student` хранит имя, размер сумки и ссылку на занятый шкафчик. `Locker` проверяет размещение и освобождает шкафчик. `LockerRoom` хранит массив шкафчиков, выбирает минимальный подходящий и строит отчёт. `Main` читает команды и выводит результаты. `Errors` создаёт исключения с общим префиксом. `LockerTests` проверяет поведение модели.

Все поля приватные. Используются массивы, а не коллекции. Внешних библиотек нет.

Вставить изображение диаграммы из `UML.puml`: **[UML]**.

Обозначения: `+` — public, `-` — private, `~` — доступ внутри пакета. Методы `assignLocker` и `releaseLocker` используются для согласования связи студента и шкафчика. `final` у массива означает неизменяемую ссылку, а не запрет изменения элементов.

## 3. Task 1: Lockers

Ввод:

```text
6
10 20 20 30 50 80
```

Ожидается шесть свободных шкафчиков с номерами 1–6 и указанными размерами.

Неверный ввод:

```text
3
10 0 30
```

Результат: `Error: a locker size must be 1-100`. Программа продолжает работу. Если до этого уже была комната, она сохраняется.

Скриншот: **[TASK 1]**.

## 4. Task 2: Put and take

В новом запуске:

```text
6
10 20 20 30 50 80
put Aliya 15
put Dias 25
put Timur 90
put Aliya 5
put Erlan 120
take Aliya
take Bob
status
```

Ожидаемые действия: Aliya получает №2, Dias — №4. Timur получает отказ: нет подходящего свободного шкафчика. Повторное размещение Aliya и размер сумки 120 отклоняются. После `take Aliya` №2 свободен. `take Bob` печатает ошибку. В конце занят только шкафчик №4 с сумкой Dias 25 л.

Скриншот: **[TASK 2]**.

## 5. Task 3: Find and report

В новом запуске:

```text
6
10 20 20 30 50 80
put Aliya 15
put Dias 25
put Erlan 18
where Dias
where Bob
report
```

`where Dias` возвращает номер 4. Поиск Bob даёт ошибку.

Итог отчёта:

```text
Occupied lockers: 3 of 6
Free volume: 140
Occupied volume: 70 (bags 58, empty 12)
```

Расчёт: занятые шкафчики 20 + 30 + 20 = 70 л; сумки 15 + 25 + 18 = 58 л; остатки 5 + 5 + 2 = 12 л; свободные шкафчики 10 + 50 + 80 = 140 л.

Контроль: 70 = 58 + 12; 140 + 70 = 210. Пустое место в занятом шкафчике не доступно другому студенту и не включается в Free volume.

Скриншот: **[TASK 3]**.

### Ответ на вопрос Task 3

Для последовательного размещения без промежуточных освобождений отказа, который можно устранить перестановкой предыдущих сумок, быть не может.

Пусть алгоритм выбрал минимальный подходящий свободный шкафчик A. В другом успешном распределении текущая сумка могла бы лежать в шкафчике B. Тогда A не больше B. Если A свободен, текущую сумку можно перенести из B в A. Если A занимает другая сумка, её можно перенести в B: она помещалась в A, значит, поместится и в не меньший B. Текущая сумка займёт A, и все останутся размещены.

Повторяя такой обмен для каждого студента, любое успешное распределение можно согласовать с выбором алгоритма. Следовательно, если алгоритм не нашёл шкафчик, другого распределения для всех уже поступивших сумок нет.

Иллюстрация: шкафчики 20 и 30 л, сумки 15 и 25 л. Алгоритм размещает 15 в 20, а 25 в 30. Больший шкафчик сохраняется для большой сумки. Эта иллюстрация дополняет, но не заменяет общее объяснение выше.

## 6. Task 4: Your own day

Личный barcode: **[ЗАПОЛНИТЬ]**.

| Студент | Цифра d | Сумка (d + 1) × 5 л |
|---|---|---|
| S1 | [d1] | [вычислить] |
| S2 | [d2] | [вычислить] |
| S3 | [d3] | [вычислить] |
| S4 | [d4] | [вычислить] |
| S5 | [d5] | [вычислить] |
| S6 | [d6] | [вычислить] |

Выполнить `day` со своим barcode, например `day 230789` — только если это действительно твой ID. Начальный ноль сохраняется.

Сценарий начинает с отдельной пустой комнаты, размещает S1–S6, освобождает шкафчики S2 и S5, затем размещает S7 с 40 л и S8 с 15 л. Возможные отказы печатаются как Error:, сценарий не останавливается.

Проверенный пример из PDF для 230789:

```text
Occupied lockers: 5 of 6
Free volume: 30
Occupied volume: 180 (bags 115, empty 65)
```

Этот пример не заменяет личный запуск.

Полный вывод и скриншот личного сценария: **[TASK 4 — ЗАПОЛНИТЬ]**.

## 7. Task 5: Tests

Запуск: `java -cp out LockerTests` или команда `run-tests`. Каждый тест выводит ожидаемый и фактический результат. Проверены 31 автоматическая проверка: 31 PASS, 0 FAIL.

Ниже результаты всех 31 проверок. T1–T10 используют одну комнату 10, 20, 20, 30, 50, 80; T8 создаёт отдельную комнату. T11–T13 используют новую комнату 1, 100. T18–T25 используют студента Changing и два отдельных шкафчика 20 и 30 л. T26–T28 используют новую комнату из Task 1. T29–T31 используют новую комнату вместимостью 2, где уже добавлен шкафчик 10 л.

| № | Тип | Input / действие | Expected | Actual | Result |
|---|---|---|---|---|---|
| 1 | Normal | put Aliya 15 | Aliya -> locker 2 (20l) | Aliya -> locker 2 (20l) | PASS |
| 2 | Edge: exact fit | put Dana 20 | Dana -> locker 3 (20l) | Dana -> locker 3 (20l) | PASS |
| 3 | Нет подходящего | put Timur 90 | Error: no free locker for Timur | Error: no free locker for Timur | PASS |
| 4 | Повторная выдача | put Aliya 5 | Error: Aliya already has a locker | Error: Aliya already has a locker | PASS |
| 5 | Invalid | put Erlan 120 | Error: a bag must have 1-100l | Error: a bag must have 1-100l | PASS |
| 6 | Invalid | put Marat 0 | Error: a bag must have 1-100l | Error: a bag must have 1-100l | PASS |
| 7 | Invalid action | take Bob | Error: Bob has no locker | Error: Bob has no locker | PASS |
| 8 | Invalid size | new LockerRoom(1).addLocker(0) | Error: a locker size must be 1-100 | Error: a locker size must be 1-100 | PASS |
| 9 | Normal | take Aliya | Aliya took the bag from locker 2 | Aliya took the bag from locker 2 | PASS |
| 10 | Повторное использование | put Bob 20 | Bob -> locker 2 (20l) | Bob -> locker 2 (20l) | PASS |
| 11 | Minimum | put Min 1 | Min -> locker 1 (1l) | Min -> locker 1 (1l) | PASS |
| 12 | Maximum | put Max 100 | Max -> locker 2 (100l) | Max -> locker 2 (100l) | PASS |
| 13 | Full room | addLocker(10) | Error: locker room is full | Error: locker room is full | PASS |
| 14 | Invalid capacity | new LockerRoom(0) | Error: locker room capacity must be greater than 0 | Error: locker room capacity must be greater than 0 | PASS |
| 15 | Huge capacity | new LockerRoom(Integer.MAX_VALUE) | Error: locker room capacity must not exceed 10000 | Error: locker room capacity must not exceed 10000 | PASS |
| 16 | Invalid name | new Student("  ", 10) | Error: student name must not be empty | Error: student name must not be empty | PASS |
| 17 | Null | room.put(null) | Error: student must not be null | Error: student must not be null | PASS |
| 18 | Invalid change | Сумка 10 л в шкафчике 20 л; setBagSize(100) | Error: bag size exceeds the assigned locker size | Error: bag size exceeds the assigned locker size | PASS |
| 19 | State preservation | getEmptySpace() после T18 | 10 | 10 | PASS |
| 20 | Duplicate ownership | Того же Changing поместить во второй шкафчик | Error: Changing already has a locker | Error: Changing already has a locker | PASS |
| 21 | State preservation | second.isFree() после T20 | true | true | PASS |
| 22 | Reassignment | Забрать Changing, изменить сумку на 30 л, поместить во второй шкафчик; getEmptySpace() | 0 | 0 | PASS |
| 23 | Valid change | setBagSize(15); second.getEmptySpace() | 15 | 15 | PASS |
| 24 | Occupied locker | second.put(new Student("Other", 1)) | Error: locker 2 is already occupied | Error: locker 2 is already occupied | PASS |
| 25 | Free locker | first.take() после освобождения | Error: locker 1 is already free | Error: locker 1 is already free | PASS |
| 26 | Report | Полный сценарий Task 3 | Все 9 строк отчёта; итоги 3/6, 140, 70, 58, 12 | Все 9 строк совпали; итоги 3/6, 140, 70, 58, 12 | PASS |
| 27 | Find | findLockerNumber("Dias") | 4 | 4 | PASS |
| 28 | Missing student | findLockerNumber("Bob") | Error: Bob has no locker | Error: Bob has no locker | PASS |
| 29 | Invalid add | retry.addLocker(-50) | Error: a locker size must be 1-100 | Error: a locker size must be 1-100 | PASS |
| 30 | State preservation | retry.getCount() после T29 | 1 | 1 | PASS |
| 31 | Number preservation | retry.addLocker(20).getNumber() | 2 | 2 | PASS |

Для T26 сравнивается полная строка отчёта, а не только итоговые числа. Для каждого теста консоль также показывает полный Expected и Actual.

Скриншоты вывода: **[TASK 5]**. При необходимости приложить полный вывод всех 31 проверок.

### Дополнительные ручные сценарии

Проверка сохранения комнаты и обработки команд:

```text
2
10 20
put Bob 15
3
10 0 30
where Bob
status extra
report extra
run-tests extra
put Ann abc
put Ann 999999999999999999999
where Bob
```

Ожидается: ошибка размера 0; оба поиска Bob возвращают №2. Лишние аргументы и нечисловые/слишком длинные числа дают Error:, программа продолжает работу.

Проверка огромной вместимости в отдельном запуске:

```text
2147483647
10
day 230789
```

Ожидается `Error: locker room capacity must not exceed 10000`, после чего сценарий дня выполняется. Предел 10000 — защитное ограничение реализации, в исходном PDF конкретный максимум вместимости не задан.

После исправлений дополнительно выполнены восемь консольных сценариев: сохранение комнаты после неверного размера, огромная вместимость с продолжением работы, сохранение комнаты после нулевой вместимости, лишние аргументы и неверные числа, примеры Tasks 2 и 3, Task 4 с barcode 999999, команда run-tests. Все восемь прошли; для 230789 подтверждён итог 180 (bags 115, empty 65).

## 8. AI usage

Использовался OpenCode с моделью OpenAI для объяснения Java, рефакторинга команд, выделения общего создания ошибок, аудита требований, исправления edge cases, подготовки тестов и черновиков документации.

**[Своими словами описать реальное использование. Не писать None. Перед защитой изучить окончательный код.]**

## 9. Перед отправкой

- [ ] Заполнены ФИО, группа и barcode.
- [ ] GitHub доступен без авторизации и содержит текущие исходники, включая core/Errors.java и LockerTests.java.
- [ ] UML вставлена изображением и совпадает с кодом.
- [ ] Есть скриншоты Tasks 1–3 и Task 5.
- [ ] Есть ответ на вопрос Task 3.
- [ ] Есть полный личный Task 4.
- [ ] AI usage заполнен честно.
- [ ] Отчёт изложен своими словами и экспортирован в PDF/DOCX.
- [ ] Финальная сборка и тесты проходят.
- [ ] Коммит/пуш сделаны до дедлайна; отчёт загружен в Moodle вовремя.
