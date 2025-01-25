Theoretical explanation of the **OOP concepts in Java** with simple, real-world examples and tables for clarity.

---

### 1. **Class and Object**

- **Class**: A class is like a blueprint or template that defines the structure and behavior of objects. It describes the properties (attributes) and methods (behaviors) that the objects created from the class will have.

- **Object**: An object is an instance of a class. When a class is defined, no memory is allocated until an object of that class is created. An object represents a real-world entity that the class is designed to model.

**Example**:  
Imagine a **Car** class:
- The **Car** class is like a blueprint: it defines properties like color, model, and methods like `start()` and `drive()`.
- An **Object** of the **Car** class would be a specific car, such as a red Tesla.

| **Class**           | **Object**         |
|---------------------|--------------------|
| Car (blueprint)     | MyCar (instance)   |
| Defines properties like `color`, `model`, `year`, etc. | Specific values like `color = red`, `model = Tesla` |

---

### 2. **Encapsulation**

- **Encapsulation** is the principle of hiding the internal state of an object and providing controlled access to it. It is done by making fields private and exposing public methods to get or set their values.

**Example**:  
Think of a **BankAccount** class:
- You don't directly access the balance. Instead, you use methods like `deposit()` and `withdraw()` to interact with the balance. This hides the internal workings (like how the balance is updated) from the outside world.

| **Property**    | **Access Control**        | **Methods**             |
|-----------------|---------------------------|-------------------------|
| `balance` (private) | Can't directly access it | `deposit()`, `withdraw()` (public methods) |

---

### 3. **Inheritance**

- **Inheritance** allows one class to inherit properties and behaviors (fields and methods) from another class. This enables **reusability** and **extension** of functionality. A class that inherits is called a **child class**, and the class it inherits from is called a **parent class**.

**Example**:  
Imagine a **Vehicle** class:
- **Vehicle** is the parent class with basic properties like `speed` and methods like `start()`.
- **Car** and **Bike** are subclasses (child classes) that inherit from **Vehicle** and can have additional properties like `fuelType` (for Car) or `handlebars` (for Bike).

| **Parent Class** | **Child Class**  |
|------------------|------------------|
| Vehicle          | Car, Bike        |
| Defines general properties like `speed`, `start()` | Inherits general properties, and may add new ones (e.g., `fuelType`, `handlebars`) |

---

### 4. **Polymorphism**

- **Polymorphism** means "many forms." It allows one entity (like a method or an object) to take on different forms. It is of two types:
    1. **Method Overloading**: Same method name but different parameters.
    2. **Method Overriding**: A subclass provides its specific implementation of a method already defined in the parent class.

**Example**:
- **Method Overloading**: You could have multiple `add()` methods in a class, one that adds two integers and another that adds two doubles.
- **Method Overriding**: A parent class **Animal** has a `sound()` method. The child class **Dog** overrides this method to provide its own implementation of `sound()`, like barking.

| **Type**                  | **Description**                                                  | **Example**                         |
|---------------------------|------------------------------------------------------------------|-------------------------------------|
| Method Overloading        | Multiple methods with the same name but different parameters.    | `add(int a, int b)` and `add(double a, double b)` |
| Method Overriding         | A child class provides its own version of a method defined in the parent class. | `Dog` overriding `sound()` method of `Animal` |

---

### 5. **Abstraction**

- **Abstraction** is the concept of hiding the implementation details and exposing only the relevant information to the user. In Java, abstraction is achieved through **abstract classes** and **interfaces**.
    - **Abstract Class**: A class that cannot be instantiated but can be inherited. It may contain abstract methods (without body) and concrete methods (with body).
    - **Interface**: A contract that defines a set of methods that a class must implement. Interfaces cannot have method bodies.

**Example**:
- An **Abstract Class** could be a **Shape** class with an abstract method `draw()`. The child classes **Circle** and **Rectangle** will implement the `draw()` method in their own way.
- An **Interface** could be a **Drivable** interface, which requires methods like `startEngine()` and `stopEngine()`. Any class that implements this interface must provide implementations for these methods.

| **Concept**       | **Explanation**                                             | **Example**                         |
|-------------------|-------------------------------------------------------------|-------------------------------------|
| Abstract Class    | Can contain abstract methods (without body) and concrete methods (with body). | **Shape** class with abstract `draw()` method |
| Interface         | A contract that defines a set of methods a class must implement. | **Drivable** interface with methods like `startEngine()` |

---

### 6. **Composition vs Inheritance**

- **Composition** and **Inheritance** both model relationships between classes, but they differ in how they represent the "real-world" relationships:
    - **Inheritance** models an "is-a" relationship (e.g., a **Dog** is a type of **Animal**).
    - **Composition** models a "has-a" relationship (e.g., a **Car** has an **Engine**).

**Example**:
- **Inheritance**: A **Car** class inherits from a **Vehicle** class.
- **Composition**: A **Car** class **has** an **Engine**. The car doesn’t “inherit” from the engine, but it uses it as a component.

| **Concept**        | **Explanation**                                             | **Example**                         |
|--------------------|-------------------------------------------------------------|-------------------------------------|
| Inheritance        | Represents an "is-a" relationship.                         | **Car** inherits from **Vehicle**. |
| Composition        | Represents a "has-a" relationship.                         | **Car** has an **Engine**.         |

---

### Summary of OOP Concepts:

| **OOP Concept**     | **Definition**                                                                                                      | **Real-world Example**                    |
|---------------------|----------------------------------------------------------------------------------------------------------------------|------------------------------------------|
| **Class**           | A blueprint for creating objects, defining properties and methods.                                                   | A **Car** class defines what properties and behaviors a car has. |
| **Object**          | An instance of a class containing actual data.                                                                       | A **Car** object like `car1`, which has specific values like `color = red`. |
| **Encapsulation**   | Hiding the internal state of an object and providing access through methods.                                          | A **BankAccount** class hides the balance and provides methods to `deposit()` and `withdraw()`. |
| **Inheritance**     | A mechanism where one class acquires properties and behaviors of another class.                                       | **Dog** inherits from **Animal** to get basic animal behaviors like `eat()` and `sleep()`. |
| **Polymorphism**    | The ability to take many forms, allowing methods to behave differently based on the object they are acting upon.       | **Dog** class overrides `sound()` to bark, while **Cat** class overrides it to meow. |
| **Abstraction**     | Hiding implementation details and exposing only the necessary functionalities.                                       | A **Shape** class defines `draw()` but does not specify how the drawing happens—this is defined by subclasses like **Circle** or **Rectangle**. |
| **Composition**     | A design principle where one object "has-a" reference to another, rather than inheriting from it.                     | A **Car** has an **Engine**, and the car can use the engine’s functionality. |

---

These OOP principles help in organizing and structuring code in a way that is modular, reusable, and easier to maintain. They allow for a high level of abstraction, making it easier to represent real-world problems.