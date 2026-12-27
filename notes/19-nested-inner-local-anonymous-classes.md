# 19. Nested Classes: Static Nested, Inner, Local & Anonymous

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein **ek class ke andar doosri class** banane ke chaaro tareeke cover hue hain: **Static Nested Class**, **Non-Static Inner Class** (with Heap memory link `Outer.this`), **Local Class** (+ **Effectively Final** rule!), aur **Anonymous Class** (jiska upgrade Java 8 Lambdas hain!).  
> **Tumhe kya karna hai:** **Static Nested vs Inner Class** ka difference, **Builder Pattern** use case, aur **Effectively Final variable trap** lock kar lo — baaki sab ek-baar samajh ke aage badhna hai, kyunki interviews mein yahi 3 cheezein sabse zyada aati hain!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Nested Class (4 Types):**
  1. **Static Nested Class** (`static class B` inside `A`): Outer ka object **nahi** chahiye (`new A.B()`). Sirf Outer ke `static` members directly access kar sakti hai. *(Most used in real code — e.g., **Builder Pattern**, `Map.Entry`!)*
  2. **Non-Static Inner Class** (`class B` inside `A`): Outer ka object **ZAROOORI** (`outer.new B()`). Outer ke **saare** (`private` bhi!) members access kar sakti hai kyunki iske andar hidden reference **`Outer.this`** hota hai!
  3. **Local Class** (method ke andar class): Sirf us method ke andar dikhti hai. Method ke local variable ko access karne ke liye woh variable **`final` ya *effectively final*** hona zaroori hai!
  4. **Anonymous Class** (bina naam ki one-time class): Interface ya abstract class ko turant implement/extend karke object banati hai *(Java 8 ke baad functional interfaces ke liye **Lambdas `->`** ne iski jagah le li)*.
* **Why Nest a Class?** Logical grouping (sirf ek class ka helper ho), stronger Encapsulation (`private` helper class), aur cleaner code.
* **Old Java vs Java 16+:** Java 16 se pehle Non-Static Inner Class mein `static` members ❌ allowed nahi the (sirf `static final` constants allowed); **Java 16+** mein allowed hain!
* **Memory Leak Trap:** Non-static inner class hidden **`Outer.this`** reference pakad ke rakhti hai — agar inner object zinda raha toh GC Outer ko saaf nahi kar payega!

---

## 1. Types of Nested Classes (Poora Map)

```text
                       Nested Class (class inside a class)
                                       │
              ┌────────────────────────┴────────────────────────┐
              ▼                                                 ▼
    Static Nested Class                               Non-Static Nested Class
    (static class B)                                  (Inner Classes — 3 types)
                                                                │
                                        ┌───────────────────────┼───────────────────────┐
                                        ▼                       ▼                       ▼
                                Member Inner Class         Local Class           Anonymous Class
                                (inside class)           (inside method)       (no name, 1-time)
```

---

## 2. Reasons to Nest a Class

1. **Logical Grouping:** Agar `Node` sirf `LinkedList` ke liye bani hai, toh use alag file mein rakhne ke bajay `LinkedList` ke andar hi rakho.
2. **Stronger Encapsulation:** Inner class ko `private` kar sakte ho (top-level par `private` allowed nahi hai!).
3. **Readability & Maintainability:** Helper code wahi rehta hai jahan woh use hota hai.

---

## 3. Static Nested Class (Sabse Zyada Use Hone Wali!)

```java
class Outer {
    static int x = 10;
    int y = 20;

    static class Helper {
        void show() {
            System.out.println(x);   // ✅ static member direct access
            // System.out.println(y); // ❌ Compile Error: Outer ka object nahi hai!
        }
    }
}

// Object creation (bina Outer ka object banaye!):
Outer.Helper h = new Outer.Helper();
h.show();
```

* **Real-World Use Case:**
  * **Builder Pattern:** `User u = new User.Builder().name("Devesh").build();` (Spring Boot / Lombok mein bahut common!).
  * `Map.Entry` (Java Collections mein).
  * Request/Response helper DTOs.
* **Kyun best hai?** Koi hidden `Outer.this` reference nahi rakhti → **zero extra memory, zero memory leak risk!**

---

## 4. Non-Static (Member) Inner Class & Memory Representation

```java
class Outer {
    private int secret = 99;

    class Inner {
        void reveal() {
            System.out.println(secret);        // ✅ Outer ke `private` field bhi access!
            System.out.println(Outer.this.secret); // Exact syntax
        }
    }
}

// Object creation (Outer ka object PEHLE chahiye!):
Outer out = new Outer();
Outer.Inner in = out.new Inner();
in.reveal();
```

### Memory Representation (Heap par kya hota hai?)

```text
   STACK                               HEAP
┌───────────┐               ┌────────────────────────┐
│ out ──────┼──────────────▶│ Outer object (0x100)   │
│           │               │   secret = 99          │
│           │               └───────────▲────────────┘
│           │                           │ (hidden ref: Outer.this = 0x100)
│ in  ──────┼──────────────▶┌───────────┴────────────┐
└───────────┘               │ Inner object (0x200)   │
                            │   this$0 = 0x100       │
                            └────────────────────────┘
```

* **Compiler trick:** Har non-static `Inner` object ke andar `javac` chupchaap ek hidden field `final Outer this$0;` daal deta hai!
* **Why Old Java (< Java 16) Blocked `static` Members in Inner Class:** Kyunki `Inner` ka astitva (existence) `Outer` ke object se juda tha — par `static` ka matlab hota hai *"bina object ke exist kare"*. Is conceptual contradiction ki wajah se purani Java mein `static` methods/fields ❌ band the (sirf `static final` constants allowed the). **Java 16+** ne yeh restriction hata di!

---

## 5. Local Class & "Effectively Final" Rule

Method (ya block) ke andar bani hui class — sirf usi method ke andar use hoti hai:

```java
class Demo {
    void process() {
        int base = 10;          // Effectively final (kabhi modify nahi hua!)

        class LocalHelper {
            void add(int x) {
                System.out.println(base + x); // ✅ Allowed!
            }
        }
        // base = 20;           // ❌ Agar ye likh diya toh upar error aa jayega!
        new LocalHelper().add(5);
    }
}
```

### Effectively Final Rule Kyun Hai? (Real Reason!)
* Local variable `base` **Stack** par hota hai — method khatam hote hi **destroy** ho jaata hai.
* `LocalHelper` ka object **Heap** par zinda reh sakta hai (e.g., return ho jaye ya thread mein chale).
* Isliye Java `base` ki ek **copy** `LocalHelper` ke andar rakhta hai.
* Agar baad mein `base = 20;` allow ho jaata, toh **Stack par `20` aur Heap object ki copy mein `10`** — dono alag (inconsistent) ho jaate! Isiliye Java bolta hai: ya toh `final` likho, ya kabhi modify mat karo (**effectively final**).

---

## 6. Anonymous Class (Bina Naam Ki Class)

Ek baar use hone wala subclass ya interface implementation — seedha `new` ke saath body likh do:

```java
interface Greeting {
    void sayHi();
}

public class Main {
    public static void main(String[] args) {
        // Anonymous Class (bina alag class banaye)
        Greeting g = new Greeting() {
            @Override
            public void sayHi() {
                System.out.println("Hello from anonymous class!");
            }
        };
        g.sayHi();
    }
}
```

* *(Note: Modern Java 8+ mein agar interface mein sirf **1 abstract method** ho (Functional Interface), toh iski jagah **Lambda** `Greeting g = () -> System.out.println("Hi!");` likhte hain!)*

---

## 7. Quick Comparison: Real Projects Mein Kitni Use Hoti Hain?

| Type | Outer Obj Chahiye? | Outer Non-Static Access? | Real-World Frequency |
| :--- | :-: | :-: | :--- |
| **Static Nested Class** | ❌ Nahi (`new A.B()`) | ❌ Nahi | ⭐⭐⭐⭐⭐ **Sabse zyada** (Builder, DTO helpers) |
| **Anonymous Class** | Outer ke andar ho toh yes | Effectively final local | ⭐⭐⭐ Medium *(Java 8 Lambdas ne mostly replace kiya)* |
| **Inner Class (Non-static)** | ✅ Haan (`a.new B()`) | ✅ Haan (`Outer.this`) | ⭐⭐ Rare *(memory leak risk ke karan kam use)* |
| **Local Class** | Method ke andar | Effectively final local | ⭐ **Bahut rare** |

---

## Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

### 1. Trap 1: Calling `new Outer.Inner()` Without Outer Object (Gatekeeper Trap)
* **Kya hota hai:** Developers `static` nested aur non-static inner class ka creation syntax mix kar dete hain.
* **Nateeja:** Non-static `Inner` ke liye `new Outer.Inner()` likhte hi **`javac` error** deta hai (`an enclosing instance that contains Outer.Inner is required`).
```java
Outer.Helper h = new Outer.Helper();    // ✅ Static Nested (no Outer obj needed)
// Outer.Inner i = new Outer.Inner();   // ❌ Gatekeeper Error!
Outer.Inner i = new Outer().new Inner(); // ✅ Non-Static Inner (needs Outer obj)
```
* **Fix:** Agar `Inner` ko Outer ke instance fields nahi chahiye, toh usse **`static class`** bana do!

### 2. Trap 2: Modifying Local Variable Used in Local/Anonymous Class (Gatekeeper Trap)
* **Kya hota hai:** Method ka local variable `count` local/anonymous class ke andar use kiya, aur neeche `count++` likh diya.
* **Nateeja:** **`javac` error:** `local variables referenced from an inner class must be final or effectively final`.
```java
void demo() {
    int count = 0;
    Runnable r = new Runnable() {
        public void run() {
            // System.out.println(count); // ❌ Error if count++ exists below!
        }
    };
    count++;
}
```
* **Fix:** Agar value change karni hi hai, toh `int[] count = {0};` (array wrapper) ya `AtomicInteger` (multithreading mein) use karo — reference final rahega, andar ki value update hogi!

### 3. Trap 3: Accessing Outer Instance Field From Static Nested Class (Gatekeeper Trap)
* **Kya hota hai:** `static class Helper` ke andar Outer ka non-static field `y` direct print kar diya.
* **Nateeja:** **`javac` error:** `non-static variable y cannot be referenced from a static context`.
* **Fix:** Outer ka object pass karo (`void show(Outer o) { System.out.println(o.y); }`), ya `y` ko `static` banao.

### 4. Trap 4: Hidden Memory Leak With Non-Static Inner Class (Runtime Architecture Trap)
* **Kya hota hai:** Non-static inner class ka object (`this$0`) poore **Outer object** ko Heap mein pakad ke rakhta hai — chahe tumhe sirf 1 chhota field chahiye ho.
* **Nateeja:** Agar Outer bahut bada object hai aur inner object kahin cache/thread mein ruk gaya, toh **Garbage Collector Outer ko free nahi kar pata → Memory Leak!**
* **Fix:** Default rule banao — **hamesha `static` nested class hi prefer karo**, non-static sirf tab jab sach mein `Outer.this` chahiye!

---

## Most Important Interview Questions

1. **What is the difference between a Static Nested Class and a Non-Static Inner Class?**
   > "A static nested class doesn't require an outer class instance (`new Outer.Nested()`), holds no hidden reference to the outer object, and can only directly access static members of the outer class. A non-static inner class requires an outer instance (`outer.new Inner()`), carries a hidden `Outer.this` reference, and can access all outer members including `private` ones — which also introduces potential memory leak risk if the inner instance outlives the outer."

2. **Why must local variables accessed inside a Local or Anonymous class be `final` or effectively final?**
   > "Local variables live on the Stack and vanish when the method returns, whereas the local/anonymous class object lives on the Heap and may outlive the method. Java copies the variable's value into the inner object; enforcing `final` / effectively final guarantees the Stack value and the Heap copy can never diverge."

3. **Why should you prefer a Static Nested Class over a Non-Static Inner Class by default?**
   > "Because a non-static inner class implicitly holds a reference to its enclosing instance (`this$0`), which consumes extra memory and prevents the outer object from being garbage-collected as long as the inner object is alive."

4. **Can you write an Anonymous Class for a class (not just an interface)?**
   > "Yes! You can anonymously extend a concrete or abstract class as well as implement an interface — though in modern Java (8+), lambdas have largely replaced anonymous classes for single-abstract-method (functional) interfaces."
