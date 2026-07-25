---
name: ensure4j
description: Guidelines and best practices for parameter validation, guard clauses, and defensive programming in Java using the Ensure4j library.
---

# Ensure4j Agent Skill

Ensure4j is a lightweight, zero-dependency Java 17+ library implementing the precondition pattern. It enables defensive
programming, fail-fast boundary validation, and fluent parameter checks.

## Core Principles

1. **Defensive Validation (Fail Fast):** Validate all method arguments and constructor invariants at entry points before
   executing core logic.
2. **Fluent Return:** Validation methods return the validated argument (when applicable), enabling direct assignment or
   chaining:

   ```java
   this.name = Ensure.notBlank(name, "Name must not be blank");
   this.age = Ensure.positiveWithZero(age, "Age cannot be negative");
   ```

3. **Three Overload Variants:** Every validation method supports three overloaded forms:
    - **Default message:** `Ensure.notNull(obj)` &rarr; throws `EnsureException` with a standard message.
    - **Custom message:** `Ensure.notNull(obj, "obj must not be null")` &rarr; throws `EnsureException` with the
      provided message.
    - **Custom exception supplier:** `Ensure.notNull(obj, () -> new IllegalArgumentException("obj required"))` &rarr;
      throws the supplied exception.

---

## Dependency Setup

### Maven

```xml
<dependency>
    <groupId>io.github.mangila</groupId>
    <artifactId>ensure4j</artifactId>
    <version>4.0.10</version>
</dependency>
```

### Gradle (Kotlin)

```kotlin
implementation("io.github.mangila:ensure4j:4.0.10")
```

### Import

```java
import io.github.mangila.ensure4j.Ensure;
import io.github.mangila.ensure4j.EnsureException;
```

---

## API Reference by Category

### 1. Null Checks

- `Ensure.notNull(T object, ...)` &rarr; Returns `object`. Fails if `object` is `null`.
- `Ensure.isNull(T object, ...)` &rarr; Returns `void`. Fails if `object` is not `null`.

### 2. Boolean Checks

- `Ensure.isTrue(boolean expression, ...)` &rarr; Returns `void`. Fails if `expression` is `false`.
- `Ensure.isFalse(boolean expression, ...)` &rarr; Returns `void`. Fails if `expression` is `true`.

### 3. Object & Identity Checks

- `Ensure.equal(T a, Object b, ...)` &rarr; Returns `a`. Fails if `!Objects.equals(a, b)`.
- `Ensure.notEqual(T a, Object b, ...)` &rarr; Returns `a`. Fails if `Objects.equals(a, b)`.
- `Ensure.deepEqual(T a, Object b, ...)` &rarr; Returns `a`. Fails if `!Objects.deepEquals(a, b)`.
- `Ensure.notDeepEqual(T a, Object b, ...)` &rarr; Returns `a`. Fails if `Objects.deepEquals(a, b)`.
- `Ensure.same(T a, Object b, ...)` &rarr; Returns `a`. Fails if `a != b` (reference equality).
- `Ensure.notSame(T a, Object b, ...)` &rarr; Returns `a`. Fails if `a == b`.
- `Ensure.typeOf(Object object, Class<T> clazz, ...)` &rarr; Returns `(T) object`. Fails if `object == null` or not an
  instance of `clazz`.

### 4. String Checks

- `Ensure.notBlank(String string, ...)` &rarr; Returns `string`. Fails if `null` or whitespace-only.
- `Ensure.notEmpty(String string, ...)` &rarr; Returns `string`. Fails if `null` or `length() == 0`.
- `Ensure.startsWith(String string, String prefix, ...)` &rarr; Returns `string`. Fails if `null` or does not start with
  `prefix`.
- `Ensure.endsWith(String string, String suffix, ...)` &rarr; Returns `string`. Fails if `null` or does not end with
  `suffix`.
- `Ensure.matchesRegex(String string, String regex, ...)` &rarr; Returns `string`. Fails if `null` or does not match
  regex.
- `Ensure.matchesRegex(String string, Pattern pattern, ...)` &rarr; Returns `string`. Fails if `null` or does not match
  pattern.
- `Ensure.lengthAtLeast(String string, int minLength, ...)` &rarr; Returns `string`. Fails if `length() < minLength`.
- `Ensure.lengthAtMost(String string, int maxLength, ...)` &rarr; Returns `string`. Fails if `length() > maxLength`.

### 5. Number Checks

*(Supports `int`, `long`, `double`, `float`, `short`, `byte`)*

- `Ensure.positive(val, ...)` &rarr; Fails if `val <= 0`.
- `Ensure.positiveWithZero(val, ...)` &rarr; Fails if `val < 0`.
- `Ensure.negative(val, ...)` &rarr; Fails if `val >= 0`.
- `Ensure.negativeWithZero(val, ...)` &rarr; Fails if `val > 0`.
- `Ensure.greaterThan(val, min, ...)` &rarr; Fails if `val <= min`.
- `Ensure.greaterThanOrEqual(val, min, ...)` &rarr; Fails if `val < min`.
- `Ensure.lessThan(val, max, ...)` &rarr; Fails if `val >= max`.
- `Ensure.lessThanOrEqual(val, max, ...)` &rarr; Fails if `val > max`.
- `Ensure.inRange(val, min, max, ...)` &rarr; Fails if `val < min || val > max`.
- `Ensure.notInRange(val, min, max, ...)` &rarr; Fails if `val >= min && val <= max`.
- `Ensure.min(val, min, ...)` &rarr; Enforces `val >= min`.
- `Ensure.max(val, max, ...)` &rarr; Enforces `val <= max`.

### 6. Collection Checks

- `Ensure.notEmpty(Collection<E> collection, ...)` &rarr; Returns `collection`. Fails if `null` or empty.
- `Ensure.containsElement(Collection<E> collection, Object element, ...)` &rarr; Returns `collection`. Fails if
  `element` is not in collection.

### 7. Map Checks

- `Ensure.notEmpty(Map<K, V> map, ...)` &rarr; Returns `map`. Fails if `null` or empty.
- `Ensure.containsKey(Map<K, V> map, Object key, ...)` &rarr; Returns `map`. Fails if `key` not present.
- `Ensure.containsValue(Map<K, V> map, Object value, ...)` &rarr; Returns `map`. Fails if `value` not present.

### 8. Array Checks

*(Supports `Object[]` and primitive arrays: `int[]`, `long[]`, `double[]`, `float[]`, `short[]`, `byte[]`, `boolean[]`,
`char[]`)*

- `Ensure.notEmpty(array, ...)` &rarr; Returns `array`. Fails if `null` or length == 0.
- `Ensure.equal(array1, array2, ...)` &rarr; Returns `array1`. Fails if arrays are not equal.
- `Ensure.deepEqual(array1, array2, ...)` &rarr; Returns `array1`. Fails if arrays are not deeply equal.

### 9. Pattern Checks

- `Ensure.matchesAlphanumeric(String string, ...)` &rarr; Returns `string`. Fails if `string` contains
  non-alphanumeric/non-space characters.
- `Ensure.matchesEmail(String string, ...)` &rarr; Returns `string`. Fails if `string` is not a valid email address.

### 10. Date & Time Checks

- `Ensure.future(Instant instant, Instant boundary, ...)` &rarr; Returns `instant`. Fails if
  `!instant.isAfter(boundary)`.
- `Ensure.pastOrPresent(Instant instant, Instant boundary, ...)` &rarr; Returns `instant`. Fails if
  `instant.isAfter(boundary)`.

---

## Common Patterns

### Constructor Validation & Field Assignment

```java
public final class UserProfile {
    private final String username;
    private final String email;
    private final int age;

    public UserProfile(String username, String email, int age) {
        this.username = Ensure.notBlank(username, "Username must not be blank");
        this.email = Ensure.matchesEmail(email, "Invalid email address");
        this.age = Ensure.inRange(age, 18, 120, "Age must be between 18 and 120");
    }
}
```

### Method Guard Clauses with Custom Domain Exceptions

```java
public void transferFunds(Account source, Account target, BigDecimal amount) {
    Ensure.notNull(source, () -> new InvalidAccountException("Source account is required"));
    Ensure.notNull(target, () -> new InvalidAccountException("Target account is required"));
    Ensure.notEqual(source.getId(), target.getId(), () -> new InvalidAccountException("Cannot transfer to same account"));
    Ensure.isTrue(source.hasSufficientBalance(amount), () -> new InsufficientFundsException("Insufficient funds"));

    source.debit(amount);
    target.credit(amount);
}
```

### Functional Pipelines and Streams

```java
public List<String> sanitizeTags(List<String> rawTags) {
    Ensure.notEmpty(rawTags, "Tags collection cannot be empty");
    return rawTags.stream()
            .map(Ensure::notBlank)
            .map(Ensure::matchesAlphanumeric)
            .map(tag -> Ensure.lengthAtMost(tag, 20))
            .toList();
}
```

---

## Agent Guidelines & Best Practices

- **Prefer `notBlank` over `notEmpty` for text:** Strings like usernames, IDs, and messages should rarely consist of
  whitespace only.
- **Fail Fast:** Place all precondition validations at the very beginning of constructors and public methods.
- **Provide Contextual Exception Messages:** When building public APIs or domain models, supply meaningful exception
  messages or domain-specific exceptions using the supplier overloads.
- **Return Value Assignment:** Take advantage of Ensure4j's fluent return values to reduce boilerplate and avoid
  temporary variables.
