# Hibernate Practice. Создание связей многие-ко-многим

## Описание

Практическая работа по **Hibernate ORM** и сложному маппингу реляционной БД Skillbox.

**Цель** — научиться:
- создавать `@Entity` с **составными первичными ключами** (`@EmbeddedId`)
- настраивать **связи многие-ко-многим** через промежуточные таблицы
- выполнять **Native SQL** запросы в Hibernate
- мапить **Enum** и денормализованные данные

**Задача**: из денормализованной таблицы `purchaselist(student_name, course_name)` создать нормализованную `linkedpurchaselist(student_id, course_id)` для заполнения связей.

**База данных**: `practice_db` (таблицы: `courses`, `students`, `teachers`, `purchaselist`, `subscriptions`, `linkedpurchaselist`).

---

## Модели JPA/Hibernate

### Основные сущности

| Сущность | PK | Связи |
|----------|----|-------|
| **Course** | `id` | `@ManyToOne Teacher` |
| **Student** | `id` | - |
| **Teacher** | `id` | `@OneToMany Course` |

### Составные ключи (`@EmbeddedId`)

| Сущность | Composite PK | Назначение |
|----------|--------------|------------|
| **Subscription** | `studentId + courseId` | Многие-ко-многим |
| **PurchaseList** | `studentName + courseName` | Денормализованные покупки |
| **LinkedPurchaseList** | `studentId + courseId` | Нормализованные ID |

**Пример маппинга** (`Subscription`):
```java
@Entity
@Table(name = "subscriptions")
@Data
public class Subscription {
    @EmbeddedId
    private SubscriptionKey id;  // studentId + courseId
    
    @ManyToOne @MapsId("studentId") @JoinColumn("student_id")
    private Student student;
    
    @ManyToOne @MapsId("courseId") @JoinColumn("course_id")  
    private Course course;
}
```

---

## Логика работы программы

### Шаг 1: Исходные данные
**Таблица `purchaselist`** (денормализованная):

| student_name | course_name | price | subscription_date |
|--------------|-------------|-------|-------------------|
| Амбражевич Порфирий | Веб-разработчик c 0 до PRO | 189600 | 2018-01-02 |


### Шаг 2: Native SQL запрос (Main)
```sql
INSERT INTO linkedpurchaselist(student_id, course_id) 
SELECT s.id, c.id 
FROM purchaselist pl
JOIN courses c ON c.name = pl.course_name 
JOIN students s ON s.name = pl.student_name;
```

**Результат**: `linkedpurchaselist(student_id=2, course_id=1)`

### Шаг 3: Hibernate маппинг
`linkedpurchaselist` → `Subscription` (через `@EmbeddedId`)

---

## Как запустить (полная последовательность)

### 1. Развернуть основную БД
```bash
mysql -u root -p < src/main/resources/sql/sql_dump.sql
```
**Создаст**: `practice_db` с 6 таблицами и тестовыми данными.

### 2. Применить корректировки БД
```bash
mysql -u root practice_db < src/main/resources/sql/dump_wfk.sql
```
**Добавит/исправит**: недостающие данные, индексы, constraints.

### 3. Сборка и запуск
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="ru.skillbox.service.DatabaseService"
```

### 4. Проверка результата
```sql
-- Количество созданных связей
SELECT COUNT(*) FROM linkedpurchaselist;  -- ~300 записей

-- Пример связи
SELECT * FROM linkedpurchaselist 
WHERE student_id = 2 AND course_id = 1;
```

**Ожидаемый вывод**:
```text
Добавлено записей в linkedpurchaselist: 312
Hibernate: insert into linkedpurchaselist ...
```

## Ожидаемый результат после запуска

```sql
mysql> SELECT COUNT(*) FROM linkedpurchaselist;
+----------+
| COUNT(*) |
+----------+
|      312 |
+----------+

mysql> SELECT s.name, c.name FROM linkedpurchaselist lpl
JOIN students s ON s.id = lpl.student_id
JOIN courses c ON c.id = lpl.course_id LIMIT 5;
+------------------+-----------------------------+
| name             | name                        |
+------------------+-----------------------------+
| Фуриков Эрнст    | Мобильный разработчик с нуля|
| Амбражевич Порфирий | Веб-разработчик c 0 до PRO |
| Носов Макар      | Мобильный разработчик с нуля|
...
+------------------+-----------------------------+
```