# 01 · Core Java essentials for automation

You already practised variables, loops, if/switch, constructors and inheritance in the **Java** repo.
This note covers the parts that were missing but are used every day in test frameworks.

---

## 1. String, StringBuilder, StringBuffer

**String is immutable**: once created, it can never change. Every "change" creates a new object.

```java
String s = "selenium";
s.toUpperCase();          // creates "SELENIUM" but s is still "selenium"
s = s.toUpperCase();      // now s points to the new object
```

| | String | StringBuilder | StringBuffer |
|---|---|---|---|
| Changeable? | No | Yes | Yes |
| Thread-safe? | Yes (immutable) | No | Yes (synchronized) |
| Speed | slow when you modify it in loops | fastest | slower than Builder |

```java
StringBuilder sb = new StringBuilder("abc");
sb.append("def").reverse();          // "fedcba", same object
System.out.println(sb);
```

### String methods you will use in tests
```java
String msg = "  Epic sadface: Username is required  ";
msg.trim();                       // remove spaces at both ends
msg.contains("Username");         // true
msg.equals("x");                  // compares content (use this!)
msg.equalsIgnoreCase("X");
msg.startsWith("  Epic");
msg.replace("$", "");             // "$29.99" -> "29.99"
msg.split(":");                   // ["  Epic sadface", " Username is required  "]
msg.substring(2, 6);              // "Epic"
msg.indexOf("sad");               // position or -1
String.valueOf(10);               // int -> "10"
Integer.parseInt("10");           // "10" -> 10
Double.parseDouble("29.99");
String.join(", ", List.of("a","b"));   // "a, b"
"Total: %d items".formatted(3);         // Java 15+
```

### `==` vs `equals()`
```java
String a = "hi";
String b = new String("hi");
a == b;        // false → compares memory address
a.equals(b);   // true  → compares content
```
**Rule:** always use `equals()` for strings.

---

## 2. Arrays

```java
int[] nums = {5, 2, 9};
String[] names = new String[3];       // default values: null
int[][] grid = {{1,2},{3,4}};         // 2D, like a web table

nums.length;                          // property, not method
Arrays.sort(nums);                    // [2, 5, 9]
Arrays.toString(nums);                // "[2, 5, 9]"
Arrays.asList("a","b");               // array → fixed-size List
```
Arrays have a fixed size. When you need a list that grows, use `ArrayList` (note 02).

---

## 3. Wrapper classes & autoboxing

Collections can only hold objects, not primitives. Every primitive type has a wrapper class:

| primitive | wrapper |
|---|---|
| int | Integer |
| double | Double |
| boolean | Boolean |
| char | Character |

```java
List<Integer> list = new ArrayList<>();
list.add(5);          // autoboxing: int 5 → Integer.valueOf(5)
int x = list.get(0);  // unboxing
```

---

## 4. `static`, `final`, `this`, `super`

```java
public class Config {
    public static final String BROWSER = "chrome"; // constant: one copy, cannot change
    static int counter = 0;                        // shared by ALL objects
    int id;                                        // each object has its own

    Config(int id) { this.id = id; }               // this = current object
}
```
- **static method**: call it without an object, e.g. `ConfigReader.get("baseUrl")`
- **final variable**: its value can't change · **final method**: can't be overridden · **final class**: can't be extended (e.g. `String`)
- **super**: calls the parent. In this repo, `LoginPage` calls `super(driver)` to run the `BasePage` constructor.

---

## 5. Abstract class vs Interface

```java
// Interface = a contract: WHAT to do
public interface Browser {
    void open(String url);
    default void log(String m) { System.out.println(m); }  // Java 8 default method
}

// Abstract class = partial implementation: shares code + forces children to fill gaps
public abstract class BasePage {
    protected WebDriver driver;
    protected void click(WebElement e) { e.click(); }   // shared code
    public abstract boolean isLoaded();                  // every page MUST implement
}

public class LoginPage extends BasePage {
    public boolean isLoaded() { return driver.getTitle().contains("Swag"); }
}
```

| | Abstract class | Interface |
|---|---|---|
| Keyword | `extends` (only ONE) | `implements` (MANY) |
| Constructor | yes | no |
| Variables | any | only `public static final` constants |
| Use when | children share code/state | unrelated classes share a capability |

**Selenium example:** `WebDriver` is an interface, and `ChromeDriver` is a class that implements it. That's why we write
`WebDriver driver = new ChromeDriver();` (upcasting). The same code then works with any browser.

---

## 6. Exception handling

```
Throwable
 ├── Error               (JVM problems – don't catch: OutOfMemoryError)
 └── Exception
      ├── Checked        (compiler forces you to handle: IOException, FileNotFoundException)
      └── RuntimeException = Unchecked (NullPointerException, ArrayIndexOutOfBounds,
                                        NoSuchElementException, TimeoutException …)
```

```java
try {
    FileInputStream f = new FileInputStream("data.xlsx");   // may throw IOException
} catch (FileNotFoundException e) {        // most specific first
    System.out.println("File missing: " + e.getMessage());
} catch (IOException e) {
    throw new RuntimeException("Cannot read file", e);       // wrap and keep the cause!
} finally {
    System.out.println("always runs – close resources here");
}
```

**try-with-resources** closes the file for you (used in `ConfigReader`):
```java
try (InputStream in = new FileInputStream("config.properties")) {
    props.load(in);
}   // in.close() is called automatically
```

**throw vs throws**
```java
void open() throws IOException { ... }              // throws = warns callers
if (driver == null) throw new IllegalStateException("Driver not started");  // throw = actually throw
```

**Custom exception** (see `FileOperations.SheetNotFoundException`):
```java
public class SheetNotFoundException extends RuntimeException {
    public SheetNotFoundException(String msg) { super(msg); }
}
```

❌ **Bad:** `catch (Exception e) { throw new Exception(); }` throws away the real reason. This was bug #4 in note 00.

---

## 7. Enums

A fixed set of named constants. Safer than raw strings.

```java
public enum BrowserType { CHROME, FIREFOX, EDGE }

BrowserType b = BrowserType.valueOf("chrome".toUpperCase());
switch (b) {
    case CHROME:  driver = new ChromeDriver();  break;
    case FIREFOX: driver = new FirefoxDriver(); break;
    default:      throw new IllegalArgumentException("Unsupported: " + b);
}
```

---

## 8. Method overloading vs overriding

```java
// Overloading: same name, different parameters, SAME class (compile time)
void click(WebElement e) {}
void click(By locator) {}

// Overriding: same signature in CHILD class (runtime)
class Animal { void sound() { System.out.println("..."); } }
class Dog extends Animal { @Override void sound() { System.out.println("Woof"); } }
```
Selenium examples: `findElement(By)` vs `findElements(By)`, `WebDriverWait` constructors (overloading); `scenarios()` in `SauceDemoRunner` (overriding).

---

## 9. Access modifiers recap

| Modifier | Same class | Same package | Subclass | Everywhere |
|---|:-:|:-:|:-:|:-:|
| private | ✅ | ❌ | ❌ | ❌ |
| default | ✅ | ✅ | ❌ | ❌ |
| protected | ✅ | ✅ | ✅ | ❌ |
| public | ✅ | ✅ | ✅ | ✅ |

In page objects, keep **locators private** and **actions public**. That's encapsulation.

---

## ✍️ Practice
1. Write `String reverseWords("I love Java")` → `"Java love I"` using `split` + `StringBuilder`.
2. Create an enum `Env { QA, STAGE, PROD }` with a field `url`, and print each URL.
3. Write a method that reads a file and wraps `IOException` into your own `TestDataException`.
