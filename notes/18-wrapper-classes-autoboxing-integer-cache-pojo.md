# 18. Wrapper Classes, Autoboxing, `Integer` Cache & POJO Classes

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein Java ke 5 super-common interview topics cover hue hain: **1 `.java` file mein sirf 1 `public class` kyun**, **Wrapper Classes & Autoboxing/Unboxing** (`int` ↔ `Integer`), **`==` vs `.equals()`**, **JVM `Integer` Caching (`-128` to `127`)**, **Abstract Class interview questions**, aur **POJO Classes** (Spring Boot/Hibernate ka base!).  
> **Tumhe kya karna hai:** `Integer a = 127; Integer b = 127;` (`true`) vs `128` (`false`), **unboxing `NullPointerException`**, aur **POJO rules** bilkul dimaag mein lock kar lo — yeh har Core Java + Spring Boot interview mein pakka pooche jaate hain!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **1 `public class` per `.java` file:** Compiler (`javac`) ko entry/class lookup fast aur unambiguous rakhne ke liye file ka naam = `public class` ka naam chahiye. Non-public classes ek file mein jitni marzi bana sakte ho.
* **Wrapper Classes (8):** Primitives ko Object mein wrap karti hain (`int` → `Integer`, `char` → `Character`, `boolean` → `Boolean`, `byte` → `Byte`, `short` → `Short`, `long` → `Long`, `float` → `Float`, `double` → `Double`).
  * **Kyun zaroori?** Collections (`ArrayList<Integer>`), Generics, Serialization, aur `null` value store karne ke liye (primitives `null` nahi rakh sakte!).
* **Autoboxing & Unboxing (Java 5+):**
  * **Autoboxing:** `int` → `Integer` (compiler actually `Integer.valueOf(x)` call karta hai).
  * **Unboxing:** `Integer` → `int` (compiler actually `obj.intValue()` call karta hai).
* **Unboxing NPE Trap:** `Integer x = null; int y = x;` → compile ho jaata hai, par runtime par `x.intValue()` chalte hi **`NullPointerException`**!
* **`==` vs `.equals()`:**
  * `==` → **reference / memory address** compare karta hai (primitives ke liye value).
  * `.equals()` → Wrapper classes (`Integer`, `String`) mein **content / value** compare karta hai.
* **`Integer` Caching (`-128` to `127`):** `Integer.valueOf()` `-128..127` ke liye Heap mein pre-built **same cached object** return karta hai (`127 == 127` → `true`, `128 == 128` → `false`!).
* **Abstract Class Interview Gems:** Constructor ✅ hota hai, `final` + `abstract` ❌ saath nahi, `private` + `abstract` ❌, `static` + `abstract` ❌, bina abstract method ke bhi class `abstract` ban sakti hai!
* **POJO (Plain Old Java Object):** Simple data holder class (private fields + public getters/setters + no-arg constructor) — koi framework class `extends` ya `implements` nahi karti. Spring Boot / Jackson / Hibernate isi par kaam karte hain!

---

## 1. Why Only One `public class` Per `.java` File?

Jab JVM ya `javac` kisi class ko dhoondhta hai, to woh seedha **file ke naam se** match karta hai.
* **Rule:** Agar file mein `public class Student` hai, to file ka naam **`Student.java`** hi hona chahiye — warna **compile error**.
* Ek hi file mein **multiple non-public classes** (package-private) allowed hain, par **`public class` max 1** hi ho sakti hai.
* **Fayda:** Fast compilation & easy code navigation (ek file = ek main public identity).

```java
// File name: Demo.java
public class Demo {          // ✅ Matches file name
    public static void main(String[] args) {}
}

class Helper {}              // ✅ Allowed (non-public)
class Utility {}             // ✅ Allowed (non-public)
// public class Extra {}     // ❌ Compile Error: class Extra is public, should be declared in Extra.java
```

---

## 2. Wrapper Classes & Why They Exist

Java **pure OOP language nahi hai** kyunki isme 8 primitives (`int`, `double`, `char`, etc.) hain jo Stack par raw value rakhte hain.

| Primitive | Wrapper Class | Package |
|---|---|---|
| `byte` | `Byte` | `java.lang` |
| `short` | `Short` | `java.lang` |
| **`int`** | **`Integer`** | `java.lang` |
| `long` | `Long` | `java.lang` |
| `float` | `Float` | `java.lang` |
| `double` | `Double` | `java.lang` |
| **`char`** | **`Character`** | `java.lang` |
| `boolean` | `Boolean` | `java.lang` |

**Wrapper Classes kyun banayi gayi?**
1. **Generics & Collections:** `ArrayList<int>` ❌ allowed nahi hai — Java Generics sirf **Objects** ke saath kaam karte hain (`ArrayList<Integer>` ✅).
2. **`null` support:** Database/JSON API mein missing age ya score ko `Integer age = null;` rakh sakte ho (`int` mein `null` ❌ possible nahi).
3. **Utility methods:** `Integer.parseInt("123")`, `Integer.toBinaryString(5)`, `Integer.MAX_VALUE`.
4. **Immutable:** Saari wrapper classes **`final` & immutable** hain (`Integer` ke andar `private final int value;`).

*(Note: JS/Node mein `number` aur `string` primitive hone par bhi methods `.toString()` autobox karke chal jaate hain — Java mein yeh kaam Wrapper Classes explicitly ya Java 5+ autoboxing se karti hain.)*

---

## 3. Autoboxing & Unboxing (Behind the Scenes)

Java 5 se compiler khud primitive ↔ wrapper conversion likh deta hai:

```text
   Autoboxing:  Integer a = 10;   ──javac──▶  Integer a = Integer.valueOf(10);
   Unboxing:    int b = a;        ──javac──▶  int b = a.intValue();
```

**Autoboxing / Unboxing kab automatically hota hai?**
1. **Assignment:** `Integer a = 5;` ya `int x = a;`
2. **Method calls:** `list.add(10);` (`ArrayList<Integer>` mein `int` pass kiya → autoboxed!)
3. **Arithmetic / Comparisons:** `Integer sum = a + b;` (pehle dono **unbox** hote hain → `int + int` → result wapas **autobox** hota hai!)
4. **Control flow:** `if (boolWrapper)` (unboxes `Boolean` → `boolean`), `switch (intWrapper)`.

*(Performance tip: Tight loop mein `Integer sum = 0; sum += i;` likhna bahut slow hai — har iteration mein unbox + naya `Integer` object allocate hota hai! `int sum = 0;` use karo.)*

---

## 4. `==` vs `.equals()`

| Operator / Method | Primitives (`int`, `char`) | Objects (`Integer`, `String`) |
|---|---|---|
| **`==`** | **Value** compare karta hai | **Heap Memory Address (reference)** compare karta hai |
| **`.equals()`** | ❌ Primitives par call nahi hota | **Content / Value** compare karta hai *(Wrapper classes & `String` mein overridden)* |

```java
Integer x = 200;
Integer y = 200;

System.out.println(x == y);       // false  ❌ (alag Heap objects!)
System.out.println(x.equals(y));  // true   ✅ (value same: 200)
```

---

## 5. Internal Working of `Integer` & JVM Caching (`-128` to `127`)

`Integer` class ke andar conceptually kuch aisa hota hai:

```java
public final class Integer {
    private final int value;

    private static class IntegerCache {
        static final int low = -128;
        static final int high = 127;
        static final Integer[] cache;  // 256 pre-created objects (-128 se 127)
    }

    public static Integer valueOf(int i) {
        if (i >= IntegerCache.low && i <= IntegerCache.high) {
            return IntegerCache.cache[i + 128];  // ✅ Same cached object!
        }
        return new Integer(i);                   // ❌ Har baar naya Heap object!
    }
}
```

```text
  Integer a = 127;   ──▶  cache[255] (0x100)  ◀── Integer b = 127;   (a == b  ➜  true ✅)
  Integer c = 128;   ──▶  new Heap   (0x240)
  Integer d = 128;   ──▶  new Heap   (0x380)                         (c == d  ➜  false ❌)
```

* **Kyun cache kiya?** Small numbers (`-128..127`) code/loops mein sabse zyada use hote hain — baar-baar Heap allocation bachane ke liye JVM unke 256 objects pehle se pool karke rakhti hai *(same concept for `Byte`, `Short`, `Long` in `-128..127`, `Character` in `0..127`, aur `Boolean` ke sirf `TRUE`/`FALSE`)*.
* `Float` aur `Double` mein caching **nahi** hoti (kyunki range infinite decimals hai!).
* *(Note: `new Integer(10)` Java 9+ se **deprecated** hai — woh cache bypass karke hamesha naya object banata tha.)*

---

## 6. Important Abstract Class Interview Questions

1. **Kya Abstract Class mein constructor ho sakta hai?**
   * **Haan!** Direct `new AbstractClass()` nahi kar sakte, par jab child class ka object banta hai tab `super()` se parent abstract class ka constructor chalta hai (common fields initialize karne ke liye).
2. **Kya bina kisi `abstract` method ke class `abstract` ho sakti hai?**
   * **Haan!** Agar tum sirf us class ka direct object banna rokna chahte ho (sirf inheritance allow karna ho).
3. **Invalid keyword combos with `abstract` method:**
   * `private abstract` ❌ (child override nahi kar payegi!)
   * `static abstract` ❌ (static method override nahi hoti, hide hoti hai!)
   * `final abstract` ❌ (final override hone se rokta hai, abstract force karta hai — contradiction!)
4. **Kya `abstract class` mein `main()` method ho sakta hai?**
   * **Haan!** Kyunki `main()` `static` hota hai — JVM bina object banaye chala leti hai.

---

## 7. POJO Classes (Plain Old Java Object)

**POJO** = ek seedhi-saadhi, simple Java class jo sirf **data hold** karne ke liye hoti hai — koi heavy framework dependency (`extends`/`implements`) nahi!

```java
public class User {
    private int id;
    private String name;

    public User() {}                          // No-arg constructor

    public int getId() { return id; }         // Getters
    public void setId(int id) { this.id = id; } // Setters

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
```

**Frameworks (Spring Boot, Hibernate, Jackson) POJO par kyun rely karte hain?**
* **Loose coupling:** Tumhari `User` class kisi framework se bandhi nahi hai.
* **JSON ↔ Object (Jackson) & DB Row ↔ Object (Hibernate):** Reflection use karke no-arg constructor se object banate hain aur getters/setters se data bharte hain! *(Spring Boot mein `DTO` aur `Entity` classes almost hamesha POJOs hi hoti hain.)*

---

## Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

### 1. Trap 1: Unboxing `null` = `NullPointerException` (Runtime Trap)
* **Kya hota hai:** `Integer count = null;` valid hai kyunki `Integer` object hai. Jab tum ise `int` mein assign karte ho ya `count + 1` karte ho, compiler chupchaap `count.intValue()` likh deta hai.
* **Nateeja:** **Gatekeeper (`javac`) pass kar deta hai**, par runtime par `null.intValue()` chalte hi **`NullPointerException`** crash!
```java
Integer count = null;
int c = count;              // ❌ Runtime: NullPointerException (count.intValue())
if (count != null) {        // ✅ Fix: unboxing se pehle null check
    int safe = count;
}
```
* **Fix:** Wrapper ko unbox karne se pehle `!= null` check lagao (ya `Objects.requireNonNullElse(count, 0)`).

### 2. Trap 2: `Integer` Cache Trap (`127` vs `128`) (Runtime Logic Trap)
* **Kya hota hai:** `Integer a = 127; Integer b = 127;` par `a == b` **`true`** deta hai (cached same object), to beginners sochte hain `==` Wrapper values ke liye kaam karta hai!
* **Nateeja:** Jaise hi value `128` (ya `-129`) hoti hai, `c == d` **`false`** ho jaata hai — production bug!
```java
Integer a = 127, b = 127;
System.out.println(a == b);       // true  (cache hit)
Integer c = 128, d = 128;
System.out.println(c == d);       // ❌ false (alag Heap objects!)
System.out.println(c.equals(d));  // ✅ true  (always use .equals()!)
```
* **Fix:** Wrapper Objects ko **hamesha `.equals()`** se compare karo, kabhi `==` se nahi!

### 3. Trap 3: `Integer` vs `int` with `==` (Mixed Comparison Trap)
* **Kya hota hai:** Agar ek side `Integer` (Wrapper) hai aur doosri side `int` (primitive), to Java `Integer` ko **unbox** karke **value** compare karta hai — reference nahi!
* **Nateeja:** `Integer x = 200; x == 200` **`true`** dega (even outside cache!), **par agar `x` `null` hua** to `x == 200` **`NullPointerException`** de dega!
```java
Integer x = 200;
System.out.println(x == 200);   // ✅ true (auto-unboxed to int)
Integer y = null;
System.out.println(y == 200);   // ❌ NullPointerException!
```
* **Fix:** Null-safe comparison ke liye **`Integer.valueOf(200).equals(y)`** ya `Objects.equals(y, 200)` use karo.

### 4. Trap 4: `final` / `private` / `static` with `abstract` (Gatekeeper Trap)
* **Kya hota hai:** `abstract` method ka matlab hai *"child class ko ise override karna hi hoga"*.
* **Nateeja:** `private`, `static`, ya `final` overriding ko block karte hain — **`javac` turant compile error** deta hai (`illegal combination of modifiers`).
```java
abstract class Base {
    // ❌ Gatekeeper Error: illegal combination of modifiers
    private abstract void f1();
    static abstract void f2();
    final abstract void f3();
}
```
* **Fix:** `abstract` method ko sirf `public`, `protected`, ya default (package-private) rakho.

---

## Most Important Interview Questions

1. **Why do Wrapper Classes exist when Java already has primitives?**
   > "Java Collections and Generics work only with objects, not primitives (`ArrayList<Integer>` works, `ArrayList<int>` doesn't). Wrappers also allow `null` representation, provide utility methods like `Integer.parseInt()`, and enable object-oriented APIs across frameworks."

2. **What is the output of `Integer a = 127, b = 127; a == b` vs `Integer c = 128, d = 128; c == d`?**
   > "`a == b` prints `true`, while `c == d` prints `false`. Autoboxing calls `Integer.valueOf()`, which caches `Integer` instances from `-128` to `127` in `IntegerCache` to save memory. Outside that range, new Heap objects are created, so `==` compares distinct references. Always use `.equals()` for value comparison."

3. **Why can `int x = wrapper;` throw a `NullPointerException` even though there's no method call visible in code?**
   > "During unboxing, the compiler secretly rewrites `int x = wrapper;` to `int x = wrapper.intValue();`. If `wrapper` is `null`, invoking `.intValue()` throws a `NullPointerException` at runtime."

4. **Can an `abstract class` have a constructor? If we can't instantiate it, why is it allowed?**
   > "Yes, an abstract class can have a constructor. Although you cannot instantiate it directly with `new`, its constructor runs automatically via `super()` whenever a concrete subclass is instantiated, allowing the parent class to initialize its fields."

5. **What is a POJO class, and why do Spring Boot / Hibernate love it?**
   > "A POJO (Plain Old Java Object) is a simple Java object with private fields, public getters/setters, and a no-arg constructor, free from any framework-specific inheritance or interfaces. Frameworks like Jackson and Hibernate use reflection with the no-arg constructor and getters/setters to serialize JSON and map database rows cleanly without tight coupling."
