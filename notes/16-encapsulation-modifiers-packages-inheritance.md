# 16. Encapsulation, Access Modifiers, Packages & Inheritance (`super`)

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein OOPs ke 2 bade pillars cover hue hain — **Encapsulation** (Data hiding, **Access Modifiers**, Class modifiers, **Java Packages**) aur **Inheritance** (`extends`, Types, **Diamond Problem** ki wajah se Multiple Inheritance kyun nahi chalti, aur **`super`** keyword).  
> **Tumhe kya karna hai:** 4 Access Modifiers ki visibility table dimaag mein bitha lo aur `super()` constructor chaining ka code ek baar khud chala kar dekho — Spring Boot projects mein packages, private fields, aur inheritance har file mein dikhenge!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Encapsulation:** Data (`private` fields) + Controlled Methods (`public` Getters/Setters with validation) ko ek class capsule mein band karna.
* **4 Access Modifiers (Chhote Se Bada):**
  1. **`private`:** Sirf **same class** ke andar.
  2. **`default` (no keyword):** Same class + **same package**.
  3. **`protected`:** Same package + **different package ki Child (`extends`) class**.
  4. **`public`:** Kahin se bhi accessible!
* **Top-Level Class Modifiers:** Sirf **`public`** ya **`default`** allowed (`private`/`protected` ❌ compile error on top-level class!).
* **Packages:** Folder structure / namespace (`package com.kaido.auth;`) — naming conflict bachata hai. Order in file: `package` $\rightarrow$ `import` $\rightarrow$ `class`. (`java.lang` auto-imported rehta hai).
* **Inheritance (`extends` — IS-A Relation):** Child class Parent ki non-private properties & methods inherit karti hai (Reusability).
  * **Types (Classes):** Single (`A->B`), Multilevel (`A->B->C`), Hierarchical (`A->B, A->C`).
  * **Multiple Inheritance (`A, B -> C`) ❌ NOT supported in Classes** (Diamond Problem / Ambiguity ki wajah se — Interfaces se hoti hai!).
* **`super` Keyword:** Immediate Parent ka reference: `super.field`, `super.method()`, aur **`super(...)`** (Parent constructor call — **MUST be Line 1**!).

---

## 1. Encapsulation (Data Security & Validation)

Agar `Account` class ka `balance` `public` hoga, to koi bhi bahar se `acc.balance = -5000;` kar dega!  
**Encapsulation = Fields ko `private` rakho + `public` Getters/Setters se validation lagao:**

```java
class BankAccount {
    private double balance; // 🔒 Bahar se direct access band!

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) { // ✅ Validation logic
            this.balance += amount;
        }
    }
}
```

---

## 2. Access Modifiers & Class Modifiers

| Modifier | Same Class | Same Package | Diff Pkg (Subclass `extends`) | Diff Pkg (Non-Subclass) |
| :--- | :---: | :---: | :---: | :---: |
| **`private`** | ✅ | ❌ | ❌ | ❌ |
| **`default`** *(package-private)* | ✅ | ✅ | ❌ | ❌ |
| **`protected`** | ✅ | ✅ | ✅ | ❌ |
| **`public`** | ✅ | ✅ | ✅ | ✅ |

* **Top-Level Class Modifiers:** Sirf `public` ya `default` (package-private) allowed hain (plus `final` / `abstract`). Top-level class ko `private` ya `protected` ❌ nahi bana sakte!

---

## 3. Java Packages (`package` & `import`)

* **Package = Folder**, jo related classes ko group karta hai aur naming clashes rokta hai (e.g., `java.util.Date` vs `java.sql.Date`).
* **File Order Rule:**
  1. `package com.myapp.service;` (Sabse pehli line)
  2. `import java.util.Scanner;`
  3. `public class UserService { ... }`
* `java.lang` (e.g., `String`, `System`, `Math`) bina `import` ke automatically available rehta hai.

---

## 4. Inheritance (`extends`) & Types of Inheritance

**Inheritance** ka matlab hai **Child (Subclass)** ka **Parent (Superclass)** ke features reuse karna (`IS-A` relationship: *Car IS-A Vehicle*).

```java
class Vehicle {
    int speed = 60;
    void start() { System.out.println("Vehicle started"); }
}

class Car extends Vehicle { // Single Inheritance
    void honk() { System.out.println("Beep! Speed: " + speed); }
}
```

### Properties of Inheritance:
* Parent ke `public` aur `protected` (aur same-package `default`) members inherit hote hain.
* **`private` members aur Constructors inherit nahi hote** (halanki `super()` se Parent constructor call hota hai aur `public` getters/setters se `private` data access ho sakta hai).
* Har Java class (bina likhe bhi) secretly **`java.lang.Object`** class ko `extends` karti hai (Root of all classes!).

### Types of Inheritance (For Java Classes):
1. **Single:** `A` $\rightarrow$ `B`
2. **Multilevel:** `A` $\rightarrow$ `B` $\rightarrow$ `C`
3. **Hierarchical:** `A` $\rightarrow$ `B` aur `A` $\rightarrow$ `C`
4. **Multiple (`A, B` $\rightarrow$ `C`) & Hybrid:** ❌ **Classes ke saath NOT allowed!**

### Why Multiple Inheritance Is NOT Supported in Java Classes? (**Diamond Problem**)
```text
      Class A (show())
       /           \
  Class B         Class C
  (show())        (show())
       \           /
      Class D extends B, C  ❌ (Allowed nahi hai!)
```
Agar `D` ne `d.show()` call kiya, to JVM confuse (**Ambiguity**) ho jayegi ki `B` ka `show()` chalaye ya `C` ka! Simple aur clean design ke liye Java ne classes mein multiple inheritance hata di *(Interfaces mein allowed hai kyunki wahan implementation clash resolve ho jaata hai)*.

---

## 5. `super` Keyword (Immediate Parent Reference)

Jaise `this` current object ko point karta hai, waise hi **`super`** immediate **Parent class** part ko point karta hai:

```java
class Animal {
    String color = "Brown";
    Animal(String type) {
        System.out.println("Animal: " + type);
    }
    void eat() { System.out.println("Animal eats"); }
}

class Dog extends Animal {
    String color = "Black";

    Dog() {
        super("Mammal");             // 1. Call Parent constructor (MUST be Line 1!)
        System.out.println("Dog ready");
    }

    void printInfo() {
        System.out.println(color);       // "Black" (Child)
        System.out.println(super.color); // 2. "Brown" (Parent variable!)
        super.eat();                     // 3. Call Parent method!
    }
}
```

---

## 6. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Missing `super(...)`, `this(...) + super(...)` clash, aur cross-package visibility violations ko compile time par hi rok deta hai.
* **Conceptual / Order Trap:** Parent-first constructor execution order aur `default` vs `protected` scope difference mein confusion hota hai.

### ⚠️ Trap 1: Parent Mein Parameterized Constructor Ho Aur Child Mein `super(...)` Bhool Jaana! (Gatekeeper Trap)
* **Kya hota hai:** Child ke har constructor ki Line 1 par compiler chupchap no-arg **`super();`** daal deta hai (agar tumne kuch nahi likha). Lekin agar Parent mein parameterized `Animal(String type)` likha hai, to Parent ka default no-arg `Animal()` gayab ho chuka hai!
* **Nateeja:** Gatekeeper Child class par compile error dekar rok deta hai (`constructor Animal in class Animal cannot be applied to given types`).
```java
class Animal {
    Animal(String type) {} // No-arg Animal() gayab!
}
class Dog extends Animal {
    Dog() {
        super("Mammal");   // ✅ Explicitly likhna zaroori hai, warna Gatekeeper Error!
    }
}
```
* **Fix:** Child constructor ki Line 1 par explicitly `super(...)` pass karo (ya Parent mein no-arg `Animal() {}` rakho).

### ⚠️ Trap 2: `this(...)` Aur `super(...)` Ek Constructor Mein Saath Likhna (Gatekeeper Trap)
* **Kya hota hai:** `this(...)` aur `super(...)` dono rule ke hisaab se constructor ki **Line 1** par hi hone chahiye.
* **Nateeja:** Ek hi constructor mein dono saath likhne par Gatekeeper compile error deta hai (`call to super must be first statement`).
* **Fix:** Ek constructor mein dono mein se sirf **ek** hi use karo (`this(...)` wala constructor aakhir mein jis constructor ko call karega, usme `super(...)` chal jayega).

### ⚠️ Trap 3: `default` vs `protected` Across Different Packages (Gatekeeper Access Trap)
* **Kya hota hai:** Same package ke andar `default` aur `protected` bilkul ek jaise behave karte hain. Farq **doosre package** mein aata hai!
* **Nateeja:** Doosre package se `default` member access karne par Gatekeeper error deta hai — jabki `protected` member doosre package ki **Child (`extends`) class** mein access ho jaata hai!
* **Fix:** Package ke bahar sirf subclasses ko access dena ho to `protected` lagao; package ke andar hi lock rakhna ho to `default` (no keyword).

### ⚠️ Trap 4: Constructor Chaining Execution Order (Runtime Initialization Trap)
* **Kya hota hai:** Log sochte hain `new Dog()` chalne par pehle `Dog()` constructor execute hota hai, fir `Animal()`.
* **Nateeja:** Order predictions galat ho jaati hain! Asal mein `Dog()` ki Line 1 par `super()` turant upar call bhej deta hai — isliye pehle **`Object` $\rightarrow$ `Animal` (Parent) $\rightarrow$ `Dog` (Child)** ki body poori hoti hai!
* **Fix:** Yaad rakho: **Neev (Parent) hamesha pehle banti hai, chhat (Child) baad mein!**

---

## 7. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is Encapsulation in Java, and why is it important?
* **Interviewer ko aise answer dena hai:**  
  > *"Encapsulation is wrapping data (fields) and methods that operate on that data into a single unit (class), while restricting direct access from outside using **`private`** variables and exposing controlled access via **`public` getters and setters**. It improves data security, allows input validation, and lets us change internal implementation without breaking callers."*

---

### Q2. Explain the difference between `default` and `protected` access modifiers.
* **Interviewer ko aise answer dena hai:**  
  > *"Both allow access within the same class and same package. However, across **different packages**, `default` (package-private) members are completely inaccessible, whereas `protected` members remain accessible inside **subclasses (`extends`)** in other packages."*

---

### Q3. Why doesn't Java support Multiple Inheritance with classes?
* **Interviewer ko aise answer dena hai:**  
  > *"To avoid ambiguity caused by the **Diamond Problem**. If a subclass extended two parent classes that both defined a method with the same signature, the compiler wouldn't know which parent's implementation to inherit. Java keeps class hierarchies simple with single class inheritance and supports multiple inheritance of types through **Interfaces**."*

---

### Q4. What is the `super` keyword, and what happens if you don't write `super()` in a child constructor?
* **Interviewer ko aise answer dena hai:**  
  > *"`super` refers to the immediate parent class instance and is used to access parent fields (`super.x`), call overridden parent methods (`super.show()`), or invoke a parent constructor (`super(...)`). If we don't explicitly write `super(...)` or `this(...)`, the compiler automatically inserts a no-arg **`super()`** as the first line—which causes a compilation error if the parent class has no no-arg constructor."*

---

### Q5. Are `private` members or Constructors inherited by a subclass?
* **Interviewer ko aise answer dena hai:**  
  > *"No, **`private` members** are not directly accessible in subclasses (though they still exist inside the subclass object's Heap memory and can be accessed via parent `public`/`protected` getters/setters). **Constructors** are also not inherited—instead, a subclass constructor invokes its parent constructor via `super(...)`."*
