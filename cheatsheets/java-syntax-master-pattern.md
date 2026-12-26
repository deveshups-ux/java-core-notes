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

> **Cross-Reference:** Live compilable code dekhne ke liye dekho [`examples/Main.java`](../examples/Main.java).
