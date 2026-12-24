# 17. Abstraction, Abstract Classes, Interfaces & Polymorphism

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class ke saath OOPs ke chaaro pillars poore hote hain! Yahan **Abstraction** (Low-level vs High-level, **Abstract Classes**, **Interfaces**, Abstraction vs Encapsulation) aur **Polymorphism** (Static/Overloading vs Dynamic/Overriding, plus **`static` & `final` methods** ka behavior) cover hua hai.  
> **Tumhe kya karna hai:** **Abstract Class vs Interface**, **Abstraction vs Encapsulation**, aur **Overloading vs Overriding** ki tables bilkul dimaag mein chhap lo — har Java aur Spring Boot interview ka 50% yahin se aata hai!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Abstraction:** Internal complexity chhupao, sirf **essential features** dikhao (*Car brake / ATM screen*). **Low-level** = internal steps; **High-level** = simple user-facing action.
* **Abstract Class (`abstract class`):** Partial abstraction (abstract + concrete methods, **constructors**, instance fields). Object **`new`** ❌ nahi bana sakte (`extends` se subclass poora karti hai).
* **Interface (`interface`):** Pure contract (`implements`). **Multiple Inheritance ✅ allowed!** Fields by default **`public static final`**, methods **`public abstract`** *(Java 8+: `default` & `static` methods; Java 9+: `private` helpers)*.
* **Abstraction vs Encapsulation:** **Abstraction** = *"WHAT to expose"* (Design level — hide complexity); **Encapsulation** = *"HOW to protect data"* (Implementation level — `private` + getters/setters).
* **Polymorphism ("Many Forms"):**
  * **Static (Compile-Time — Overloading):** Same name, different params (`javac` decides!).
  * **Dynamic (Run-Time — Overriding):** Child overrides Parent method; `Parent p = new Child(); p.show();` mein JVM **Heap Object (`Child`)** dekh kar runtime par decide karti hai!
* **`static` & `final` in Polymorphism:** `static` methods override nahi hote (**Method Hiding** — reference type jeet-ta hai); `final` methods override ❌ **nahi** ho sakte!

---

## 1. Abstraction & Types of Abstraction

**Abstraction** = *"Sirf ye batao ki system **kya karta hai**, ye mat dikhao ki andar se **kaise karta hai**."*

* **Low-Level Abstraction:** Implementation details ke qareeb (e.g., Car ke engine/gears/fuel injection ka logic; ATM mein bank network verification).
* **High-Level Abstraction:** User-facing simple interface (e.g., Car mein sirf `brake()` pedal; ATM mein sirf `withdrawCash()` button!).

---

## 2. Abstract Classes (`abstract class`)

Jab parent class kuch common logic (concrete methods) share kare, lekin kuch methods ka logic har child ke liye alag ho:

```java
abstract class Vehicle {
    int speed;

    Vehicle(int speed) {          // ✅ Constructor allowed! (Subclass super() se call karegi)
        this.speed = speed;
    }

    abstract void start();        // No body -> Child ko override karna hi padega!

    void stop() {                 // Concrete method (shared logic)
        System.out.println("Vehicle stopped");
    }
}

class Car extends Vehicle {
    Car() { super(80); }

    @Override
    void start() {
        System.out.println("Car starts with push button");
    }
}
```
* **Rule:** Agar class ke andar ek bhi `abstract` method hai, to class ko bhi `abstract` mark karna zaroori hai. `new Vehicle()` ❌ compile error deta hai!

---

## 3. Interfaces (`interface`)

**Interface** ek **100% contract** hai (*"Jo class mujhe `implements` karegi, usko ye methods dene hi padenge!"*).

```java
interface PaymentGateway {
    int MAX_LIMIT = 100_000;      // Implicitly: public static final!

    void pay(double amount);      // Implicitly: public abstract!

    default void log() {          // Java 8+: optional body (backward compatibility)
        System.out.println("Payment logged");
    }
}

class Razorpay implements PaymentGateway {
    @Override
    public void pay(double amount) { // 'public' likhna compulsory hai!
        System.out.println("Paid via Razorpay: " + amount);
    }
}
```
* **Multiple Inheritance:** `class Service implements Auth, Billing, Logging` ✅ **100% Valid!** *(Interfaces se Diamond Problem nahi hota kyunki traditional methods ki body nahi hoti; agar do `default` methods clash karein, to class ko khud override karke resolve karna padta hai).*

---

## 4. Abstract Class vs Interface (Top Interview Table!)

| Feature | Abstract Class | Interface |
| :--- | :--- | :--- |
| **Keyword** | `extends` (Single only) | `implements` (**Multiple allowed!**) |
| **Methods** | Abstract + Concrete | `public abstract` *(Java 8+: `default`, `static`)* |
| **Variables** | Normal instance / `static` / `final` | Implicitly **`public static final`** constants |
| **Constructors** | **YES** (for `super()` chaining) | **NO** |
| **Use-Case** | **IS-A** relation with shared state/code (*`Dog` IS-A `Animal`*) | **CAN-DO** capability / contract (*`PaymentService` CAN-DO `Payable`*) |

---

## 5. Abstraction vs Encapsulation

| Abstraction | Encapsulation |
| :--- | :--- |
| **Hides complexity** (implementation details) | **Hides data** (protects fields from illegal changes) |
| **Design level** (*What* does it do?) | **Implementation level** (*How* is data secured?) |
| Achieved via **Abstract classes & Interfaces** | Achieved via **`private` fields + `public` getters/setters** |

---

## 6. Polymorphism (Static vs Dynamic + `static`/`final`)

### A. Static / Compile-Time Polymorphism (Method Overloading)
* Ek hi class mein same naam ke methods with **different parameters**.
* `javac` **compile time** par arguments dekh kar decide kar leta hai kaunsa chalega.

### B. Dynamic / Run-Time Polymorphism (Method Overriding)
* Child class Parent ke method ko **exact same signature** ke saath dubara likhti hai (`@Override`).
* **Dynamic Method Dispatch:**
  ```java
  Vehicle v = new Car(); // Parent Reference, Child Object!
  v.start();             // Runtime par Heap Object ('Car') ka start() chalega!
  ```
* `static` methods override **nahi** hote (**Method Hiding** — reference type jeet-ta hai!).
* `final` methods override **nahi** ho sakte (**Compile Error**!).

---

## 7. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Object instantiation of abstract/interface, access modifier weakening, aur reference-type method availability compile time par hi rok deta hai.
* **Runtime Trap:** Dynamic dispatch vs Static method hiding ke beech galat output prediction hoti hai.

### ⚠️ Trap 1: `new Vehicle()` (Abstract Class) Ya `new PaymentGateway()` (Interface) (Gatekeeper Trap)
* **Kya hota hai:** Incomplete blueprint/contract ka direct object banana allowed nahi hai.
* **Nateeja:** Gatekeeper compile error deta hai (`Vehicle is abstract; cannot be instantiated`).
```java
// Vehicle v = new Vehicle(); // ❌ Gatekeeper Error!
Vehicle v = new Car();        // ✅ Parent ref -> Child object valid!
```
* **Fix:** Hamesha concrete subclass (`Car`, `Razorpay`) ko `new` se instantiate karo.

### ⚠️ Trap 2: "Abstract Class Mein Constructor Kyun Hota Hai Jab Object Hi Nahi Ban Sakta?" (Conceptual Trap)
* **Kya hota hai:** Log sochte hain constructor sirf `new AbstractClass()` ke liye hota hai, to abstract class mein uska kya kaam?
* **Nateeja:** Interview mein galat jawab ("Nahi, abstract class mein constructor nahi hota") nikal jaata hai!
* **Asli Logic:** Jab tum `new Car()` banate ho, to `Car` constructor ki Line 1 par **`super()`** chal kar Parent (`Vehicle`) ke fields (`speed`) initialize karta hai!
* **Fix:** Yaad rakho: **Abstract class = Constructor YES; Interface = Constructor NO**.

### ⚠️ Trap 3: Interface Variable Ko Change Karna Ya `public` Bhoolna (Gatekeeper Trap)
* **Kya hota hai:** Interface ke variables automatically **`public static final`** aur methods automatically **`public abstract`** hote hain!
* **Nateeja:** Implementing class mein `void pay(double a)` (bina `public` ke) likhne par weaker access modifier error aata hai, aur `MAX_LIMIT = 50;` likhne par `cannot assign a value to final variable` error aata hai!
* **Fix:** Overridden interface methods par hamesha **`public`** likho aur interface variables ko constants maano.

### ⚠️ Trap 4: `Parent p = new Child();` Se Child-Only Method Call Karna (Gatekeeper Trap)
* **Kya hota hai:** Gatekeeper (`javac`) **Reference Type (`Parent`)** ko dekh kar check karta hai ki kaunse methods callable hain — runtime Heap object (`Child`) ko nahi!
* **Nateeja:** Agar `Child` mein koi extra method `turbo()` hai jo `Parent` mein nahi hai, to `p.turbo();` par Gatekeeper compile error de deta hai!
```java
Vehicle v = new Car();
v.start();  // ✅ Valid! (Vehicle mein hai, runtime par Car ka chalega)
// v.acOn(); // ❌ Gatekeeper Error! Vehicle reference ko acOn() nahi pata
```
* **Fix:** Reference type decide karta hai **kya call ho sakta hai**; Object type decide karta hai **kaunsa overridden version chalega**!

### ⚠️ Trap 5: Overriding Mein Weaker Access Modifier Dena (Gatekeeper Trap)
* **Kya hota hai:** Parent mein method `public void pay()` hai, aur Child ne use `protected` ya `default` bana diya!
* **Nateeja:** Gatekeeper compile error deta hai (`attempting to assign weaker access privileges`).
* **Fix:** Child class mein access modifier Parent ke **barabar ya zyada wide** (`protected` $\rightarrow$ `public`) hona chahiye, kam nahi!

### ⚠️ Trap 6: `static` Aur `final` Methods Override Karne Ki Koshish (Gatekeeper vs Method Hiding Trap)
* **Kya hota hai:** `final` method ko override karne par Gatekeeper error deta hai. `static` method ko Child mein same naam se likhne par error nahi aata, par wo **Method Hiding** ban jaata hai!
* **Nateeja:** `Parent p = new Child(); p.staticMethod();` call karne par runtime par Child ka nahi, **Parent** ka method chalega!
* **Fix:** Runtime polymorphism sirf non-static, non-final, non-private instance methods par hota hai.

---

## 8. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is the difference between an Abstract Class and an Interface, and when do you use which?
* **Interviewer ko aise answer dena hai:**  
  > *"Use an **Abstract Class** when classes share an **IS-A** relationship and need common state (instance variables), constructors, or shared base code. Use an **Interface** to define a **CAN-DO** capability or contract across unrelated classes, or when you need **multiple inheritance**—in Java, a class can extend only one abstract class but implement multiple interfaces."*

---

### Q2. What is the difference between Abstraction and Encapsulation?
* **Interviewer ko aise answer dena hai:**  
  > *"**Abstraction** hides **implementation complexity** and exposes only essential operations—it works at the design level using abstract classes and interfaces. **Encapsulation** hides **internal data** using `private` fields and exposes controlled access through validated getters and setters—it works at the implementation level."*

---

### Q3. Explain Static (Compile-Time) vs Dynamic (Run-Time) Polymorphism.
* **Interviewer ko aise answer dena hai:**  
  > *"**Static Polymorphism** is **Method Overloading**—the compiler resolves which method to call at compile time based on parameter types/counts. **Dynamic Polymorphism** is **Method Overriding**—when a parent reference holds a child object (`Parent p = new Child()`), the JVM resolves which overridden method to invoke at runtime based on the actual object on the Heap."*

---

### Q4. Why can an Abstract Class have a constructor even though we cannot instantiate it?
* **Interviewer ko aise answer dena hai:**  
  > *"Although you cannot call `new AbstractClass()`, a concrete subclass invokes the abstract class's constructor via `super()` when the subclass object is created—ensuring the inherited parent fields are properly initialized."*

---

### Q5. Can we override `private`, `static`, or `final` methods in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"No. **`private`** methods aren't visible to subclasses. **`final`** methods are explicitly locked against overriding (compile error). **`static`** methods belong to the class rather than an instance, so redefining them in a subclass is **Method Hiding**, not overriding—it resolves at compile time based on the reference type."*
