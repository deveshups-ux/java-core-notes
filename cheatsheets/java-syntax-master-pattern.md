# Java Syntax Master Pattern & Decoder (6-Slot Formula)

> 📌 **Purpose:** Kisi bhi Java line ko dekh kar **3 second mein pehchanne** ka universal formula — class hai, interface hai, variable hai, method hai, ya constructor hai — aur kahan kaun sa modifier (`public`, `static`, `final`, `abstract`) allowed hai (sab `javac`-verified!).

---

## 1. Poora Universal Pattern (6 Slots)

```text
[@Annotation]  [Access]  [Modifiers...]  [<T>]  [Type / ReturnType]  Naam  [ (params) ]  [throws ...]  { body } | ; | = value;
```

* **Slot 0 — `@Annotation`:** `@Override`, `@Service`, `@Entity`, `@Autowired` (Spring Boot mein har jagah).
* **Slot 1 — Access:** `public` / `protected` / `private` / *(khaali = default/package-private)*.
* **Slot 2 — Modifiers (ek se zyada aa sakte hain):** `static`, `final`, `abstract`, `default` *(e.g., `public static final int MAX = 5;`)*.
  * *(Note: `static public void` bhi compile ho jaata hai, par 99.9% industry standard hai: **Access pehle → Modifiers baad mein**.)*
* **Slot 3 — `<T>` (Generics):** Modifiers ke **baad** aur Return Type se **pehle**.
* **Slot 4 — Type / Return Type:** `class` / `interface` / `enum` / data type (`int`, `String`) / return type (`void`, `int`) — **Constructor mein gayab!**
* **Slot 5 — Naam + Ending:** `(params)`, optional `throws`, aur end mein `{ body }`, `;`, ya `= value;`.

---

## 2. Pehchaan Ka Decoder (3-Step Shortcut)

```text
Step 1: Line mein `class` / `interface` / `enum` likha hai?
          └── HAAN  -> CLASS / INTERFACE / ENUM (aage `abstract` ho to ABSTRACT CLASS)

Step 2: `(` (round bracket) hai?
          ├── NAHI  -> VARIABLE (end mein `;` ya `= value;`)
          └── HAAN  -> Step 3 par jao

Step 3: Naam se PEHLE kuch likha hai?
          ├── Return type (`void`, `int`, `String`...) -> METHOD
          └── Kuch nahi, aur naam = Class ka naam       -> CONSTRUCTOR
```

* **Bonus check:**
  * Method ho toh end mein dekho: **`{ body }`** = normal method | **`;`** = abstract method.
  * Na naam, na `()` — sirf **`static { ... }`** = **STATIC BLOCK**.
  * Galti se `public void Razorpay()` likh diya? Naam se pehle `void` hai → **Method** ban gaya, Constructor nahi!

---

## 3. Kaun Kahan Kya Laga Sakta Hai (Complete Matrix)

| Cheez | Access | `static` | `final` | `abstract` | Type Slot | Naam ke Baad |
| :--- | :--- | :-: | :-: | :-: | :--- | :--- |
| **Top-level class** | `public` / khaali | ❌ | ✅ | ✅ | `class` | `{ }` |
| **Inner class** | sab 4 | ✅ | ✅ | ✅ | `class` | `{ }` |
| **Interface** | `public` / khaali | ❌ *(nested mein auto `static`)* | ❌ | auto `abstract` | `interface` | `{ }` |
| **Field (class variable)** | sab 4 | ✅ | ✅ | ❌ | data type | `;` ya `= val;` |
| **Local variable** | ❌ | ❌ | ✅ | ❌ | data type | `;` ya `= val;` |
| **Method** | sab 4 | ✅ | ✅ | ✅ *(abstract class mein)* | return type | `( ) { }` |
| **Abstract method** | `private` ❌ | ❌ | ❌ | ✅ | return type | `( );` |
| **Constructor** | sab 4 | ❌ | ❌ | ❌ | kuch nahi | `( ) { }` |
| **Interface method** | auto `public` *(Java 9+: `private` helper allowed)* | `static` / `default` ✅ | ❌ | auto `abstract` | return type | `( );` ya `{ }` |

---

## 4. Real `javac` Rules (Jo Aksar Galtiyan Karwate Hain)

1. **`Top-level class` par `static` ❌** — `modifier static not allowed here` *(sirf inner class `static` ho sakti hai)*.
2. **`final interface` ❌** — `illegal combination of modifiers: interface and final`.
3. **`abstract method`** sirf **`abstract class` ya `interface`** mein ho sakta hai.
4. **Invalid Combos:**
   * `abstract + final` ❌ *(override force vs override block)*
   * `abstract + static` ❌ *(static method override nahi hota)*
   * `abstract + private` ❌ *(private method child class ko dikhta hi nahi)*
5. **Local variable** par `public`/`private`/`protected`/`static` sab ❌ — sirf **`final`** allowed hai (`final int x = 10;`).
6. **`Interface` Auto-Fill:** Variable mein khud `public static final`, normal method mein khud `public abstract`.

---

## 5. Generics `<T>` aur `throws` Kahan Fit Hote Hain?

```java
public static <T> void print(T x) throws Exception { }
//     ↑ mod   ↑ <T>  ↑ return    ↑ params  ↑ throws yahan
```

* **`<T>`** hamesha **modifiers ke baad** aur **return type se pehle** aata hai.
* **`throws`** hamesha **`(params)` ke baad** aur **`{ }` se pehle** aata hai.

---

## 6. Top-Level Class vs Inner Class — Kitne Tareeke Se Banti Hain?

Bhai, yahan bilkul simple examples se dekho — confusion ek baar mein khatam!

### A. Top-Level Class (File ke andar sabse bahar wali class)

```java
// 1. Default (package-private) — sirf usi folder/package mein dikhegi
class A { }

// 2. Public — kahin se bhi access (file ka naam A.java hona zaroori!)
public class B { }

// 3. Final — ab koi is class ko `extends` (inherit) NAHI kar sakta
final class C { }
public final class D { }

// 4. Abstract — adhoori class, iska `new` nahi banega, sirf `extends` hoga
abstract class E { }
public abstract class F { }

// ❌ YE TINO TOP-LEVEL PAR INVALID HAIN (javac error dega!):
// private class G { }     -> Error: modifier private not allowed here
// protected class H { }   -> Error: modifier protected not allowed here
// static class I { }      -> Error: modifier static not allowed here
```

> **Bhai, "agar `final` na likhein toh kya hoga?"**  
> Kuch error nahi aayega! Normal `class B { }` ban jayegi — iska matlab **doosri class ise `extends` kar sakti hai** (inherit kar sakti hai). `final` sirf tab lagao jab tumhe lock lagana ho ki *"meri class ko koi inherit na kare"* (jaise Java ki `String` class!).

---

### B. Inner Class (Ek class ke ANDAR doosri class)

Yahan **saare 4 access modifiers + `static` + `final` + `abstract`** chalte hain!

```java
class Outer {

    // 1. Normal Inner Class (non-static)
    // -> Ise banane ke liye pehle Outer ka object chahiye: new Outer().new NormalInner()
    class NormalInner { }

    // 2. Private / Protected Inner Class (sirf Outer ke andar ya child mein dikhegi)
    private class SecretHelper { }
    protected class ChildHelper { }

    // 3. Static Nested Class (sabse zyada real projects mein use hoti hai!)
    // -> Bina Outer ka object banaye seedha ban jaati hai: new Outer.StaticNested()
    static class StaticNested { }

    // 4. Final & Abstract Inner Class
    final class LockedInner { }
    abstract class BaseInner { }
}
```

> **Easy Rule:**  
> * **Bahar (Top-level):** sirf `public` ya khaali, aur `final` ya `abstract`.  
> * **Andar (Inner):** kuch bhi laga lo (`private`, `protected`, `static`, `final`, `abstract`)!

---

### C. Interface (Top-Level & Nested)

```java
// 1. Default (package-private) — sirf usi package mein dikhega
interface Payable { }

// 2. Public — kahin se bhi access (file ka naam Refundable.java hona chahiye!)
public interface Refundable { }

// 3. Nested Interface (class ke andar) — apne aap `static` hoti hai!
class Payment {
    public interface Callback { }   // `static` likho ya na likho, auto static hai
    private interface Internal { }  // ✅ Nested mein `private`/`protected` bhi valid!
}

// ❌ YE INVALID HAIN:
// final interface X { }            -> Error: illegal combination (interface & final)
// private interface Y { }          -> Top-level par ❌ (nested mein ✅)
// protected interface Z { }        -> Top-level par ❌ (nested mein ✅)
```

---

### D. Field (Class Variable) vs Local Variable

```java
class Account {
    // ===== FIELD (class ke andar, method ke bahar) =====
    public int id = 1;                    // ✅ Sab 4 access modifiers chalte hain
    protected String branch = "Delhi";    // ✅
    int code = 101;                       // ✅ default (khaali)
    private double balance = 500.0;       // ✅ Encapsulation ka best tareeka!

    static int bankCode = 999;            // ✅ Poori class ka 1 shared
    final String country = "India";       // ✅ Lock — value change nahi hogi
    public static final int MAX = 100;    // ✅ Constant (sabse common combo)

    // ❌ Field par `abstract` nahi lagta:
    // abstract int x;                    -> Error: modifier abstract not allowed here

    void deposit() {
        // ===== LOCAL VARIABLE (method ke andar) =====
        int amount = 200;                 // ✅ Normal local variable
        final int bonus = 50;             // ✅ Sirf `final` allowed hai!

        // ❌ Local variable par Access ya `static` ya `abstract` sab band:
        // public int a = 1;              -> Error: illegal start of expression
        // private int b = 2;             -> Error: illegal start of expression
        // static int c = 3;              -> Error: illegal start of expression
    }
}
```

> **Yaad rakho:** Field mein default value milti hai (`0`, `null`, `false`), par **Local variable ko pehle assign karna hi padta hai** — warna compile error!

---

### E. Normal Method & Abstract Method

```java
abstract class Shape {
    // 1. Normal Methods (sab 4 access modifiers valid)
    public void draw() { }                // ✅ Kahin se bhi call
    protected void paint() { }            // ✅ Package + child classes
    void resize() { }                     // ✅ Sirf same package
    private void helper() { }             // ✅ Sirf isi class ke andar

    // 2. Special Modifiers wale Methods
    static void info() { }                // ✅ Object nahi chahiye: Shape.info()
    final void showType() { }             // ✅ Child class override NAHI kar sakti

    // 3. Abstract Method (body `{}` nahi, seedha `;` — sirf abstract class/interface mein!)
    public abstract double area();        // ✅ Child ko implement karna hi padega
    protected abstract void reset();      // ✅
    abstract void label();                // ✅

    // ❌ INVALID COMBOS (javac error!):
    // private abstract void f1();        -> Error: illegal combination (child dekh nahi payegi)
    // static abstract void f2();         -> Error: illegal combination (override nahi hota)
    // final abstract void f3();          -> Error: illegal combination (lock vs force)
}
```

---

### F. Constructor (Saare Tareeke & Traps)

```java
class User {
    String name;

    // ✅ Saare 4 access modifiers allowed hain!
    public User() { this("Guest"); }      // 1. Public (normal usage)
    User(String name) { this.name = name; } // 2. Default (package-private)
    protected User(int id) { }            // 3. Protected (sirf child/package)
    // private User() { }                 // 4. Private (Singleton — bahar se `new` band!)

    // ❌ YE SAB CONSTRUCTORS PAR INVALID HAIN:
    // static User() { }                  -> Error: modifier static not allowed here
    // final User() { }                   -> Error: modifier final not allowed here
    // abstract User() { }                -> Error: modifier abstract not allowed here

    // ⚠️ SILENT TRAP (compile hoga, par constructor NAHI rahega!):
    public void User() { }                // ❌ `void` dikha matlab ye NORMAL METHOD hai!
}
```

---

### G. Interface Methods (Saare Valid Tareeke)

```java
interface Logger {
    // 1. Normal abstract method (auto `public abstract` — bina body, `;`)
    void log(String msg);

    // 2. Default method (Java 8+ — body hoti hai, child override kar sakta hai)
    default void warn(String msg) {
        helper("WARN: " + msg);
    }

    // 3. Static method (Java 8+ — sirf Logger.info(...) se call hoga)
    static void info(String msg) {
        System.out.println("INFO: " + msg);
    }

    // 4. Private helper method (Java 9+ — sirf interface ke andar reuse ke liye)
    private void helper(String full) {
        System.out.println(full);
    }

    // ❌ Interface method par ye invalid hain:
    // protected void p();                -> Error: modifier protected not allowed here
    // final void f() { }                 -> Error: modifier final not allowed here
}
```

---

## 7. Har Keyword Ka Asli Kaam (Bhai Wali Simple Guide)

Jab bhi code likhte waqt ruko ki *"yaar ye keyword lagau ya nahi?"*, bas apne aap se neeche wala ek sawaal poochhna:

| Keyword | Asli Matlab (1 Line) | Kab Lagana Hai? |
| :--- | :--- | :--- |
| **`public`** | *"Sab dekh sakte hain"* | Jab class/method poori app (Spring Boot controller, service, getter/setter) mein use karna ho. |
| **`protected`** | *"Apne package + child classes"* | Jab sirf inheritance wale bacchon aur same folder ko access dena ho. |
| *(khaali / default)* | *"Sirf apne package mein"* | Jab sirf usi folder ke andar ki classes ko use karna ho. |
| **`private`** | *"Sirf isi class ke andar"* | Data hide karne ke liye (Encapsulation) — **fields (`private int age;`) almost hamesha `private` rakho!** |
| **`static`** | *"Object ki zaroorat nahi — class ka 1 hi shared"* | Jab cheez har object ki alag na ho (jaise `totalUsers`, `Math.max()`, utility methods, ya `Outer.StaticNested`). |
| **`final`** | *"Ab lock ho gaya — badalna mana hai"* | • **Variable:** constant (value change ❌)<br>• **Method:** override ❌<br>• **Class:** `extends` ❌ (`String`) |
| **`abstract`** | *"Kaam adhoora hai — child poora karega"* | Jab parent class ko sirf rule/name dena ho aur implementation alag-alag child classes khud likhein (`start()`). |
| **`interface`** | *"Sirf vaada (contract) — kya karna hai"* | Jab alag-alag classes ko ek common skill/rule dena ho (multiple inheritance yahin se hoti hai!). |
| **`default`** *(Java 8+)* | *"Interface mein body wala method"* | Jab interface mein kisi method ka ready-made default code dena ho taaki purani classes na tootein. |
| **`extends` / `implements`** | *"Virsa lena / Vaada nibhana"* | Class → Class: `extends` \| Class → Interface: `implements` \| Interface → Interface: `extends`. |
| **`@Annotation`** | *"Java / Spring ko extra instruction"* | Jaise `@Override` (typos pakadta hai), `@Entity`, `@Service`, `@RestController` (Spring Boot ki jaan!). |
| **`<T>`** | *"Generic — abhi type fix nahi, baad mein batayenge"* | Reusable method/class banane ke liye (`List<String>`, `List<Integer>`). |
| **`throws`** | *"Warning: ye method error fek sakta hai"* | Checked exception ko caller tak pass karne ke liye (`throws IOException`). |

---

> **Cross-Reference:** Live compilable code dekhne ke liye dekho [`examples/Main.java`](../examples/Main.java).
