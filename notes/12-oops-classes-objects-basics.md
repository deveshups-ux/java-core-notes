# 12. Introduction to OOPs: Classes, Objects & Runtime Memory

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Yahan se asli **OOPs (Object-Oriented Programming)** start hota hai — Traditional programming mein kya kami thi, **Class (Blueprint)** vs **Object (Real Instance)**, **`new`** keyword se Heap allocation, aur **`Main` class** ka role.  
> **Tumhe kya karna hai:** Apne mind mein ek `Car` ya `BankAccount` class bana kar uske 2 alag objects (`c1`, `c2`) create karke run karo — aage ke saare topics (Constructors, `this`, Inheritance, Spring Boot Beans) isi par tikenge!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Procedural vs OOP:** Procedural (C) mein data aur functions alag hone se security/scaling problem hoti thi; OOP mein **Data (State)** + **Functions (Behaviour)** ek **Object** ke andar band rehte hain.
* **Class vs Object:**
  * **Class:** Blueprint / **User-Defined Data Type** (actual object memory nahi leta). Naming: `PascalCase`.
  * **Object:** Real runtime instance (Heap mein space leta hai). Physical (`Car`) + Non-Physical (`Order`, `BankAccount`).
* **`Car c1 = new Car();` (3 Steps):** `Car c1` (Stack ref at Compile-Time) $\rightarrow$ `new` (Heap allocation at Run-Time with default `0`/`null`/`false`) $\rightarrow$ `Car()` (Constructor init + address assigned to `c1`).
* **Compile-Time vs Run-Time:** `javac` syntax/types check karta hai; actual objects `java` run hone par **`new`** se Heap mein bante hain.
* **`Main` Class & File Rule:** `Main` entry point hai (`main()`). Ek `.java` file mein multiple classes ho sakti hain, par **`public class` max 1** (exact same file name).
* **Top 4 Traps:**
  * `Car c1;` se object nahi banta (`new Car()` zaroori, warna **`NullPointerException`**!).
  * `Car c2 = c1;` copy nahi banata — dono **same Heap object** ko control karte hain!
  * Instance vars ko Heap par default values milti hain; local vars ko nahi miltin.

---

## 1. Traditional (Procedural) vs Object-Oriented Programming (OOP)

### Traditional / Procedural Approach (e.g., C) Mein Problem Kya Thi?
* Pura code **functions aur global data** mein bikhra rehta tha.
* Data aur uspar kaam karne wale functions alag-alag hote the $\rightarrow$ koi bhi function kisi bhi global data ko galti se badal sakta tha (**Zero Security / Tight Coupling**).
* Bada software (jaise Banking ya E-commerce) manage karna mushkil ho jaata tha.

### OOPs Approach (Java):
Real duniya ko code mein **Objects** ki tarah model karo — jahan **Data (State)** aur **Functions (Behaviour)** ek hi capsule (**Object**) ke andar band rehte hain!

---

## 2. Class vs Object (Blueprint vs Real Thing)

| Concept | Real-World Analogy | Programming Meaning | Memory (RAM) |
| :--- | :--- | :--- | :--- |
| **Class** | Ghar ka Naksha (Blueprint) / Car Design | **User-Defined Data Type** (sirf template/structure batata hai) | Actual object memory **nahi** leta (sirf blueprint metadata Method Area mein load hota hai) |
| **Object** | Asli bana hua Ghar / Asli Car (`BMW`, `Audi`) | Class ka **real instance**, jiski apni values hoti hain | **Heap Memory** mein real space leta hai jab `new` chalta hai |

### Har Object Ke 2 Parts:
1. **Characteristics / State (Instance Variables):** Object ke paas kya data hai? (e.g., `Car` $\rightarrow$ `brand`, `speed`).
2. **Behaviours (Methods):** Object kya kaam kar sakta hai? (e.g., `Car` $\rightarrow$ `drive()`, `brake()`).

* **Physical Objects:** `Car`, `Student`, `Phone` (jinhe chhoo sakte hain).
* **Non-Physical Objects (Backend/Spring Boot mein sabse zyada!):** `BankAccount`, `Order`, `PaymentTransaction`, `UserSession` — dikhte nahi hain, par real business entities hain!

### Naming Conventions:
* **Class:** `PascalCase` (`BankAccount`, `UserOrder`)
* **Variables & Methods:** `camelCase` (`accountBalance`, `withdrawMoney()`)

---

## 3. Creating Objects (`new` Keyword) & Compile-Time vs Run-Time

```java
Car c1 = new Car();
```
Is ek line mein **3 steps** hote hain:
1. **`Car c1` (Declaration — Compile Time):** Compiler check karta hai ki `Car` naam ki class exist karti hai ya nahi. Stack par `c1` naam ka reference variable reserve hota hai.
2. **`new` (Instantiation — Run Time):** Program chalte waqt JVM **Heap Memory** mein ek naya `Car` object banati hai (saare instance variables ko default values: `0`, `false`, `null` milti hain).
3. **`Car()` (Constructor Call):** Object ko initialize karta hai aur uska **Heap Memory Address** `c1` (Stack) mein daal deta hai!

```text
       STACK                             HEAP
  ┌─────────────┐              ┌───────────────────────────┐
  │ c1 = 0x4A10 │ ───────────▶ │ Car Object                │
  └─────────────┘              │  brand = null -> "Honda"  │
                               │  speed = 0    -> 80       │
                               │  drive()                  │
                               └───────────────────────────┘
```

### Compile Time vs Run Time (Quick Clarity):
* **Compile Time (`javac`):** Syntax, Data Types, aur Reference variable types check hote hain. Abhi koi object RAM mein nahi bana!
* **Run Time (`java`):** JVM `main()` chalati hai aur **`new`** keyword milne par **Heap mein asli objects** bante hain!

---

## 4. Coding Class & Objects + Understanding the `Main` Class

```java
// 1. Blueprint (User-defined Data Type)
class Car {
    // Characteristics (State)
    String brand;
    int speed;

    // Behaviour (Method)
    void drive() {
        System.out.println(brand + " is driving at " + speed + " km/h");
    }
}

// 2. Main Class (Program Entry Point)
public class Main {
    public static void main(String[] args) {
        Car c1 = new Car();   // Object 1
        c1.brand = "Honda";
        c1.speed = 80;

        Car c2 = new Car();   // Object 2 (Bilkul alag Heap memory!)
        c2.brand = "BMW";
        c2.speed = 140;

        c1.drive(); // Honda is driving at 80 km/h
        c2.drive(); // BMW is driving at 140 km/h
    }
}
```
* **`Main` class kya karti hai?** Ye sirf execution start karne ka **Entry Point** hai (`public static void main`), jo doosri classes ke objects bana kar unhe chalati hai!
* **File Rule:** Ek `.java` file mein multiple classes likh sakte hain (`Car` aur `Main`), par **`public class` sirf ek** ho sakti hai — aur file ka naam exact usi par (`Main.java`) hona chahiye!

---

## 5. Developer Kahan Confuse Hote Hain? (Common Mistakes & Traps)

### ⚠️ Trap 1: `Car c1;` Likhne Se Object Ban Jaata Hai?
* **Mistake:**
  ```java
  Car c1;
  c1.brand = "Honda"; // ❌ Compile Error (ya NullPointerException agar c1 = null ho!)
  ```
* **Reality / Solution:** `Car c1;` sirf ek **khali remote control** hai (koi TV nahi hai!). Jab tak **`new Car()`** nahi likhoge, Heap mein koi object nahi banega!

### ⚠️ Trap 2: `Car c2 = c1;` — Naya Object Nahi Banta!
* **Mistake:**
  ```java
  Car c2 = c1;      // ❌ Copy nahi bana! Dono ek hi Heap object ko point kar rahe hain!
  c2.speed = 200;
  System.out.println(c1.speed); // Output: 200 !!
  ```
* **Reality / Solution:** Ek TV ke 2 remotes! Ek se channel (value) badloge to doosre ko bhi wahi dikhega. Naya object chahiye to **`new Car()`** dobara chalao!

### ⚠️ Trap 3: Instance Variable vs Local Variable Default Value
* **Confusion:** `Car` class ke andar `int speed;` bina value diye `0` print karta hai, par `main()` ke andar `int x;` error kyun deta hai?
* **Reality / Solution:** Jab `new Car()` chalta hai, to Heap par object ke **Instance Variables** ko Java automatically default values (`0`, `false`, `null`) deti hai. Lekin Stack par bane **Local Variables** ko default value nahi milti!

### ⚠️ Trap 4: Ek Hi `.java` File Mein Do `public class` Likhna
* **Mistake:** `public class Car { ... }` aur `public class Main { ... }` ek hi file mein likhna.
* **Result:** Compile Error! Ek `.java` file mein maximum **ek `public class`** allowed hai (baaki classes bina `public` ke likho, jaise `class Car`, ya alag `Car.java` file mein rakho — real projects mein har class ki apni file hoti hai!).

---

## 6. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is the difference between a Class and an Object in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"A **Class** is a logical blueprint or user-defined data type that defines the properties (state) and methods (behaviour) an object will have—it does not allocate object memory itself. An **Object** is a real runtime instance of a class created using the `new` keyword, which gets its own memory allocation on the **Heap**."*

---

### Q2. Why did OOP replace Procedural Programming for large applications?
* **Interviewer ko aise answer dena hai:**  
  > *"In procedural programming, data and functions are separated, making global data vulnerable to accidental modification and hard to scale. OOP bundles data and methods together into objects, enabling **Encapsulation (data security), Modularity, Reusability, and easier maintenance** for large enterprise systems."*

---

### Q3. What happens in memory when you execute `Car c = new Car();`?
* **Interviewer ko aise answer dena hai:**  
  > *"First, the reference variable `c` is created on the **Stack**. Then at runtime, the `new` keyword allocates memory for the `Car` object on the **Heap** and initializes its instance fields to default values. Finally, the constructor `Car()` runs and the Heap memory reference is assigned to `c` on the Stack."*

---

### Q4. Can a single `.java` file have multiple classes, and can more than one be `public`?
* **Interviewer ko aise answer dena hai:**  
  > *"Yes, a single `.java` file can contain multiple classes, and compiling it generates a separate `.class` file for each class. However, **at most one top-level class can be `public`**, and the source file name must exactly match that `public` class's name."*

---

### Q5. What is the difference between Compile-Time and Run-Time in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"**Compile-Time** is when `javac` checks syntax, type compatibility, and method signatures to produce `.class` bytecode. **Run-Time** is when the JVM executes that bytecode, dynamically allocating objects on the Heap with `new`, calling methods on the Stack, and managing memory with the Garbage Collector."*
