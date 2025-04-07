Including sample output for each `ArrayList` method in Java for better understanding:

| **Method**                            | **Description**                                                                 | **Example**                                                                                                 | **Output**                                           |
|---------------------------------------|---------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|------------------------------------------------------|
| **`add(E e)`**                        | Adds an element to the end of the list.                                           | `ArrayList<String> list = new ArrayList<>();`<br>`list.add("Apple");`                                        | `list = [Apple]`                                    |
| **`add(int index, E element)`**       | Inserts an element at the specified index.                                        | `list.add(1, "Banana");`  // Inserts "Banana" at index 1                                                     | `list = [Apple, Banana]`                            |
| **`addAll(Collection<? extends E> c)`** | Appends all elements from the collection to the list.                            | `ArrayList<String> list2 = new ArrayList<>(List.of("Orange", "Grapes"));`<br>`list.addAll(list2);`           | `list = [Apple, Banana, Orange, Grapes]`            |
| **`remove(Object o)`**                | Removes the first occurrence of the specified element.                          | `list.remove("Apple");`  // Removes "Apple" from the list                                                     | `list = [Banana, Orange, Grapes]`                   |
| **`remove(int index)`**               | Removes the element at the specified index.                                      | `list.remove(0);`  // Removes the element at index 0 (first element)                                          | `list = [Orange, Grapes]`                           |
| **`get(int index)`**                  | Returns the element at the specified index.                                      | `String item = list.get(0);`  // Gets the element at index 0                                                 | `item = "Orange"`                                   |
| **`set(int index, E element)`**       | Replaces the element at the specified index with the given element.              | `list.set(0, "Pineapple");`  // Replaces the element at index 0 with "Pineapple"                            | `list = [Pineapple, Grapes]`                        |
| **`size()`**                          | Returns the number of elements in the list.                                      | `int size = list.size();`  // Returns the size of the list                                                   | `size = 2`                                          |
| **`isEmpty()`**                       | Returns `true` if the list is empty.                                             | `boolean isEmpty = list.isEmpty();`  // Checks if the list is empty                                           | `isEmpty = false`                                   |
| **`indexOf(Object o)`**               | Returns the index of the first occurrence of the specified element.              | `int index = list.indexOf("Grapes");`  // Returns the index of "Grapes" (if it exists)                      | `index = 1`                                         |
| **`lastIndexOf(Object o)`**           | Returns the index of the last occurrence of the specified element.               | `list.add("Pineapple");`<br>`int lastIndex = list.lastIndexOf("Pineapple");`                                | `lastIndex = 2`                                     |
| **`contains(Object o)`**              | Returns `true` if the list contains the specified element.                       | `boolean contains = list.contains("Pineapple");`  // Checks if "Pineapple" is in the list                     | `contains = true`                                   |
| **`subList(int fromIndex, int toIndex)`** | Returns a view of the portion of the list between the specified indices.       | `List<String> sublist = list.subList(0, 2);`  // Returns a sublist from index 0 to 2                         | `sublist = [Pineapple, Grapes]`                     |
| **`clear()`**                         | Removes all elements from the list.                                              | `list.clear();`  // Clears all elements in the list                                                           | `list = []`                                         |
| **`sort(Comparator<? super E> c)`**    | Sorts the list according to the order specified by the comparator.               | `list.addAll(List.of("Banana", "Orange", "Apple"));`<br>`list.sort(Comparator.naturalOrder());`              | `list = [Apple, Banana, Orange]`                    |
| **`toArray()`**                       | Returns an array containing all the elements in the list.                        | `Object[] array = list.toArray();`  // Converts the list to an array                                        | `array = [Apple, Banana, Orange]`                   |
| **`toArray(T[] a)`**                  | Returns an array containing all elements, the runtime type of the array is specified. | `String[] array = list.toArray(new String[0]);`  // Converts list to a String array                           | `array = [Apple, Banana, Orange]`                   |
| **`ensureCapacity(int minCapacity)`** | Increases the list's capacity to at least the specified minimum capacity.        | `list.ensureCapacity(100);`  // Ensures the list has at least capacity for 100 elements                     | (No output, but internal capacity adjusted)         |
| **`forEach(Consumer<? super E> action)`** | Performs the given action for each element.                                    | `list.forEach(e -> System.out.println(e));`  // Prints each element in the list                              | `Apple`<br>`Banana`<br>`Orange`                     |
| **`trimToSize()`**                    | Trims the capacity of the list to the current size.                             | `list.trimToSize();`  // Adjusts the list's capacity to its current size                                      | (No output, but internal capacity adjusted)         |
| **`iterator()`**                      | Returns an iterator over the elements in the list.                              | `Iterator<String> iterator = list.iterator();`<br>`while(iterator.hasNext()) { System.out.println(iterator.next()); }` | `Apple`<br>`Banana`<br>`Orange`                     |

### Detailed Example Execution:

Let's walk through some methods with actual output:

1. **`add()` Method:**
   ```java
   ArrayList<String> list = new ArrayList<>();
   list.add("Apple");
   System.out.println(list); // Output: [Apple]
   list.add("Banana");
   System.out.println(list); // Output: [Apple, Banana]
   ```

2. **`remove()` Method:**
   ```java
   list.remove("Apple");
   System.out.println(list); // Output: [Banana]
   ```

3. **`get()` Method:**
   ```java
   String item = list.get(0);
   System.out.println(item); // Output: Banana
   ```

4. **`forEach()` Method:**
   ```java
   list.add("Orange");
   list.forEach(e -> System.out.println(e));
   // Output:
   // Banana
   // Orange
   ```

5. **`clear()` Method:**
   ```java
   list.clear();
   System.out.println(list); // Output: []
   ```

By running the above examples, you can observe how each method behaves in practice with the corresponding output.