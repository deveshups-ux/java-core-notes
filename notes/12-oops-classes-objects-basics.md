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

### Traditional / Procedural Approach (e.g., C) Ki 4 Exact Problems (Class PDF!):
1. **Too many independent variables:** Ek student ke liye `name`, `age`, `rollNo`, `college` alag-alag banane padte hain!
2. **Hard to pass to functions:** `print(name, age, rollNo, college)` — har function ko saare 4 variables alag pass karne padte hain!
3. **Repetition for every new entity:** Naye student ke liye `name2`, `age2`, `rollNo2`, `college2` naye set banane padte hain!
4. **No authority over data:** Data aur functions alag hone se koi bhi kahin se bhi data corrupt kar sakta tha (**Zero Security / Tight Coupling**).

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

* **Physical Objects:** `Student`, `Animal`, `Chair` (jinhe chhoo sakte hain).
* **Digital / Non-Physical Objects (Backend/Spring Boot mein sabse zyada!):** `BankAccount`, `Location` (`lat`, `long`), `Order`, `PaymentTransaction`, `UserSession` — dikhte nahi hain, par real business entities hain!

### Naming Conventions:
* **Class:** `PascalCase` — capital letter se start (`Student`, `Human`, `Chair`, `BankAccount`)
* **Variables (primitive & reference) & Methods:** `camelCase` (`firstName`, `lastName`, `firstNameOfStudent`, `markAttendance()`)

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
* **Compile Time (`static` — `javac`):** Syntax, Data Types, aur Reference variable types check hote hain. Abhi koi object RAM mein nahi bana!
* **Run Time (`dynamic` — `java`):** JVM `main()` chalati hai aur **`new`** keyword milne par **Heap mein dynamically asli objects** bante hain!

---

## 4. Coding Class & Objects + Understanding the `Main` Class (Exact Class PDF Example!)

```java
// 1. Blueprint (User-defined Data Type)
class Student {
    // Characteristics / Data (State)
    String name;
    int age;
    int rollNo;
    String college;

    // Behaviour (Method)
    void markAttendance() {
        System.out.println(name + " marked present (" + college + ")");
    }
}

// 2. Main Class (Program Entry Point)
public class Main {
    public static void main(String[] args) {
        Student s1 = new Student();   // Object 1 (e.g., Heap addr 1001)
        s1.name = "Aditya";
        s1.age = 28;
        s1.rollNo = 101;
        s1.college = "IIT Guwahati";

        Student s2 = new Student();   // Object 2 (Bilkul alag Heap memory!)
        s2.name = "Rohit";
        s2.age = 28;
        s2.rollNo = 102;
        s2.college = "IIT Guwahati";

        s1.markAttendance(); // Aditya marked present (IIT Guwahati)
        s2.markAttendance(); // Rohit marked present (IIT Guwahati)
    }
}
```
* **`Main` class kya karti hai?** Ye sirf execution start karne ka **Entry Point** hai (`public static void main`), jo doosri classes ke objects bana kar unhe chalati hai!
* **File Rule:** Ek `.java` file mein multiple classes likh sakte hain (`Car` aur `Main`), par **`public class` sirf ek** ho sakti hai — aur file ka naam exact usi par (`Main.java`) hona chahiye!

---

## 5. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** File ke andar `public class` rules aur uninitialized local reference variables ko rok deta hai.
* **Runtime Trap:** `null` object access aur reference aliasing (`c2 = c1`) runtime par crash ya silent data corruption laate hain.

### ⚠️ Trap 1: `Car c1;` Likhne Se Object Ban Jaata Hai? (Gatekeeper / Runtime Trap)
* **Kya hota hai:** `Car c1;` sirf Stack par ek **khali remote control** banata hai — Heap mein koi `Car` object allocate nahi hota!
* **Nateeja:** Local variable ho to Gatekeeper `might not have been initialized` error dega; agar `c1 = null;` hai to Gatekeeper pass kar dega aur runtime par `c1.brand` access karne par **`NullPointerException`** crash aayega!
```java
Car c1 = null;
// c1.brand = "Honda"; // ❌ Runtime Crash: NullPointerException!
Car c2 = new Car();    // ✅ 'new' Heap par asli object banata hai
```
* **Fix:** Object use karne se pehle hamesha `new ClassName()` se instantiate karo.

### ⚠️ Trap 2: `Car c2 = c1;` — Naya Object Nahi Banta! (Runtime Aliasing Trap)
* **Kya hota hai:** `Car c2 = c1;` likhne par Heap mein naya object nahi banta — sirf `c1` ka **Heap address** `c2` mein copy hota hai (1 TV ke 2 remotes!).
* **Nateeja:** `c2.speed = 200;` karne par `c1.speed` bhi silently **`200`** ho jaata hai!
```java
Car c2 = c1; // ❌ Same Heap object shared!
c2.speed = 200;
System.out.println(c1.speed); // Output: 200 !!
```
* **Fix:** Alag object chahiye to **`new Car()`** dobara chalao (ya Copy Constructor likho).

### ⚠️ Trap 3: Instance Variable vs Local Variable Default Value (Gatekeeper Trap)
* **Kya hota hai:** `new Car()` chalne par Heap object ke **Instance Variables** ko Java automatically defaults (`0`, `false`, `null`) deti hai, lekin Stack par bane **Local Variables** ko nahi!
* **Nateeja:** `Car` ka `c1.speed` bina value diye `0` print karta hai, jabki `main()` ke andar `int x; println(x);` par Gatekeeper compile error de deta hai.
* **Fix:** Method ke andar har local variable ko use se pehle explicit value do.

### ⚠️ Trap 4: Ek Hi `.java` File Mein Do `public class` Likhna (Gatekeeper Trap)
* **Kya hota hai:** Java rule ke hisaab se ek source file mein max ek top-level `public class` ho sakti hai aur file ka naam usi par hona chahiye.
* **Nateeja:** Gatekeeper compile error dega (`class Car is public, should be declared in a file named Car.java`).
* **Fix:** File mein sirf `Main` ko `public class` rakho (baaki `class Car` bina `public` ke), ya best practice: har class ko apni alag `.java` file mein rakho!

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
