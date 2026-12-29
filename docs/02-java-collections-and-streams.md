# 02 · Collections, generics, lambdas and streams

Your older note [Collection Framework](../src/test/java/javaDoc/allCommonMethodsForPractice/Collection%20Framework.md) explains each class in detail.
This note is the quick "which one do I use?" version, plus the modern Java 8+ style.

---

## 1. Pick the right collection

```
Need key → value?            → Map    (HashMap, LinkedHashMap, TreeMap)
No duplicates?               → Set    (HashSet, LinkedHashSet, TreeSet)
Ordered list, duplicates ok? → List   (ArrayList, LinkedList)
```

| Class | Order | Duplicates | null | Typical automation use |
|---|---|---|---|---|
| ArrayList | insertion | yes | yes | product names from a page |
| LinkedList | insertion | yes | yes | lots of add/remove at the ends |
| HashSet | none | no | one | unique links on a page |
| LinkedHashSet | insertion | no | one | unique values, keep page order |
| TreeSet | sorted | no | no | check values are sorted |
| HashMap | none | keys no | one key | test data row: column → value |
| LinkedHashMap | insertion | keys no | one key | keep column order |
| TreeMap | sorted keys | keys no | no | sorted report |

```java
List<String> names = new ArrayList<>();
names.add("Backpack"); names.add("Bike Light");
names.get(0); names.size(); names.contains("Backpack"); names.remove("Bike Light");

Set<String> unique = new HashSet<>(List.of("a", "b", "a"));   // [a, b]

Map<String, String> row = new HashMap<>();
row.put("username", "standard_user");
row.get("username");
row.getOrDefault("city", "Pune");
for (Map.Entry<String, String> e : row.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

**Character counting** (one of your LogicalPrograms, written the modern way):
```java
Map<Character, Integer> count = new HashMap<>();
for (char c : "automation".toCharArray()) {
    count.merge(c, 1, Integer::sum);      // add 1, or start at 1
}
// {a=2, u=1, t=2, o=2, m=1, i=1, n=1}
```

---

## 2. Generics: type safety

```java
List list = new ArrayList();          // raw type ❌: anything goes, you have to cast
list.add("a"); list.add(5);
String s = (String) list.get(1);      // ClassCastException at runtime!

List<String> safe = new ArrayList<>(); // ✅ compiler stops wrong types
```

Write your own generic method:
```java
public static <T> T firstOrNull(List<T> list) {
    return list.isEmpty() ? null : list.get(0);
}
String n = firstOrNull(List.of("x", "y"));
Integer i = firstOrNull(List.of(1, 2));
```

Selenium uses generics all the time: `wait.until(ExpectedCondition<T>)` returns `WebElement`, `Boolean`, `List<WebElement>`, and so on.

---

## 3. Lambdas & method references

A **lambda** is a short way to write a function: `(parameters) -> expression`.

```java
// old anonymous class
Comparator<String> byLength = new Comparator<String>() {
    public int compare(String a, String b) { return a.length() - b.length(); }
};
// lambda
Comparator<String> byLength2 = (a, b) -> a.length() - b.length();
// method reference
names.forEach(System.out::println);
```

Lambdas in Selenium:
```java
wait.until(d -> d.findElement(By.id("result")).isDisplayed());
```

---

## 4. Stream API: process lists in one readable line

```
source  →  intermediate ops (filter, map, sorted, distinct)  →  terminal op (collect, count, forEach)
```

```java
List<WebElement> items = driver.findElements(By.className("inventory_item_name"));

// all names
List<String> names = items.stream().map(WebElement::getText).collect(Collectors.toList());

// names containing "Sauce", upper-case, sorted
List<String> sauce = names.stream()
        .filter(n -> n.contains("Sauce"))
        .map(String::toUpperCase)
        .sorted()
        .toList();                         // Java 16+

// prices "$29.99" → 29.99, then the total
double total = priceElements.stream()
        .map(e -> e.getText().replace("$", ""))
        .mapToDouble(Double::parseDouble)
        .sum();

// is any link broken-looking?
boolean anyEmpty = links.stream().anyMatch(l -> l.getAttribute("href") == null);

// count, max, distinct
long count = names.stream().filter(n -> n.startsWith("S")).count();
Optional<Double> max = prices.stream().max(Double::compare);
List<String> unique = names.stream().distinct().toList();

// group by first letter
Map<Character, List<String>> byLetter =
        names.stream().collect(Collectors.groupingBy(n -> n.charAt(0)));
```

Real example in this repo: `ProductsPage.getProductPrices()`.

**Is a list sorted?** (used in `ProductSteps`)
```java
List<Double> sorted = new ArrayList<>(actual);
Collections.sort(sorted);              // or sorted.sort(null)
Assert.assertEquals(actual, sorted);
// descending: sorted.sort(Comparator.reverseOrder());
```

---

## 5. Optional: avoid NullPointerException

```java
Optional<WebElement> badge = driver.findElements(By.className("shopping_cart_badge"))
                                   .stream().findFirst();
int count = badge.map(e -> Integer.parseInt(e.getText())).orElse(0);
```

---

## 6. Iterating: 4 ways

```java
for (int i = 0; i < list.size(); i++) { list.get(i); }   // need the index
for (String s : list) { }                               // simple read
Iterator<String> it = list.iterator();                  // remove while looping
while (it.hasNext()) { if (it.next().isEmpty()) it.remove(); }
list.forEach(s -> System.out.println(s));               // lambda
```
⚠️ Calling `list.remove()` inside a for-each loop throws `ConcurrentModificationException`. Use an `Iterator` or `removeIf` instead:
```java
list.removeIf(String::isEmpty);
```

---

## ✍️ Practice
1. From `List.of("apple","banana","avocado","cherry")`, get the words starting with "a", in upper case.
2. Given `List<Integer>`, find the second-highest number using streams.
3. Count word frequency in a paragraph with `Collectors.groupingBy(w -> w, Collectors.counting())`.
4. On saucedemo, collect all product prices and assert that every one is greater than 0.
