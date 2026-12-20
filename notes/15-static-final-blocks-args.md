# 15. `static` & `final` Keywords, Static Blocks & `String[] args`

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is lecture mein Java ke 2 sabse powerful modifiers padhaye gaye hain — **`static`** (Class-level memory sharing, static methods, static blocks, aur `main()` static kyun hai) aur **`final`** (constants, un-overridable methods, un-inheritable classes), plus **`String[] args`**.  
> **Tumhe kya karna hai:** `static` vs `instance` ka memory difference samjho, `final` object reference wala trap (bilkul JS `const` jaisa!) yaad rakho, aur `static final` constants likhna seekho.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **`static` Keyword:** **Class** ko belong karta hai, kisi ek Object ko nahi! Ek hi shared copy **Method Area / Metaspace** mein banti hai (memory bachti hai, e.g., `Student.collegeName`, object counter).
* **Static Rules:**
  * Static method bina object banaye `ClassName.method()` se call hota hai (jaise `Math.sqrt(16)`).
  * Static method ke andar se **non-static fields/methods direct access ❌ nahi** ho sakte (`this` aur `super` ❌ invalid in static!).
  * **Static Block (`static { ... }`):** Class load hote hi **sirf 1 baar, `main()` se bhi pehle** chalta hai!
* **Why `main()` is `static`?** Taaki JVM bina class ka object banaye seedha `Main.main()` run kar sake.
* **`final` Keyword (3 Uses):**
  1. **`final` Variable:** Reassign ❌ nahi ho sakta (**Constant**). *Trap:* `final Student s = new Student();` mein `s = ...` ❌ fail hoga, par **`s.name = "Amit";` ✅ chal jayega!**
  2. **`final` Method:** Child class override ❌ nahi kar sakti.
  3. **`final` Class:** Inherit (`extends`) ❌ nahi ho sakti (e.g., `String`, `Math`).
* **`static final`:** True Class Constant (`public static final double PI = 3.14;`, `UPPER_SNAKE_CASE`).
* **`String[] args`:** Terminal se command-line inputs lene ka array (`java App arg1 arg2`). Agar kuch pass na karo to `args` `null` nahi, **empty array (`length == 0`)** hota hai!

---

## 1. `static` Keyword (Variables, Methods & Memory Sharing)

Normal (instance) variables har object ke liye alag-alag Heap mein bante hain. Lekin agar 10,000 `Student` objects ka `collegeName` same hai, to 10,000 baar store karne se RAM barbaad hogi!

**Solution:** **`static`** lagao — ab poori class ke liye sirf **1 single shared copy** banegi:

```java
class Student {
    String name;                         // Instance: Har student ka alag
    static String college = "RMLAU";     // Static: Sabhi students ke liye 1 shared copy
    static int totalStudents = 0;

    Student(String name) {
        this.name = name;
        totalStudents++;                 // Har naye object par shared counter +1!
    }

    static void showCount() {            // Static Method
        System.out.println("Total: " + totalStudents);
        // System.out.println(name);     // ❌ Compile Error! Static se non-static access nahi!
    }
}
```

### Rules of `static` (Must Remember):
1. Static members ko **`ClassName.member`** (`Student.showCount()`) se call karna best practice hai (object banana zaroori nahi).
2. Static method ke paas **`this`** ya **`super`** reference **nahi** hota — isliye wo non-static variables/methods ko bina object reference ke call nahi kar sakta.
3. Non-static (instance) methods ke andar se static variables/methods ko **aaram se call kar sakte hain**.

---

## 2. Static Block (`static { ... }`) & Execution Order

Static block class ke JVM mein load hote hi **automatically ek baar** chalta hai — **`main()` chalne se bhi pehle!**

```java
public class App {
    static String dbUrl;

    static {
        dbUrl = "jdbc:postgresql://localhost:5432/kaido"; // Setup before main!
        System.out.println("1. Static Block ran!");
    }

    public static void main(String[] args) {
        System.out.println("2. Main ran! DB: " + dbUrl);
    }
}
/* Output:
1. Static Block ran!
2. Main ran! DB: jdbc:postgresql://localhost:5432/kaido
*/
```
*(Order of execution agar class ka object bane: **Static Block** (once on class load) $\rightarrow$ **Instance Initializer Block** $\rightarrow$ **Constructor**).*

---

## 3. Why `main()` Is `static`?

* Program start hote waqt Heap mein **koi bhi object bana hi nahi hota**!
* Agar `main()` non-static hota, to JVM ko pehle `new Main()` banana padta — par agar constructor mein parameters hote (`Main(int x)`), to JVM ko kya pata kya pass karna hai?
* `static` hone se JVM bina kisi confusion ya object creation ke seedha **`Main.main(args)`** call kar leti hai!

---

## 4. `final` Keyword & `static final` Constants

`final` ka matlab hai **"Ab change/extend nahi ho sakta (Lock)"**:

| `final` Kahan Lagaya? | Asli Asar | Example |
| :--- | :--- | :--- |
| **`final` Variable** | Value dubara reassign ❌ nahi ho sakti | `final int MAX = 100;` |
| **`final` Method** | Subclass isse override ❌ nahi kar sakti | `final void verifyPayment() {}` |
| **`final` Class** | Koi subclass isse `extends` ❌ nahi kar sakti | `public final class String {}` |

### `static final` (Industry Standard Constants):
```java
public class Config {
    public static final int MAX_RETRIES = 3;
    public static final double TAX_RATE = 0.18;
}
```
* `static` $\rightarrow$ Memory mein sirf 1 copy.
* `final` $\rightarrow$ Koi change nahi kar sakta.
* Naming convention: **`UPPER_SNAKE_CASE`**.

---

## 5. Understanding `String[] args` Parameter

Jab tum terminal se Java app chalate ho, to bahar se configuration/inputs bhej sakte ho:
```bash
javac CliTool.java
java CliTool prod 8080
```
```java
public class CliTool {
    public static void main(String[] args) {
        System.out.println("Count: " + args.length); // 2
        System.out.println("Env: " + args[0]);       // "prod"
        System.out.println("Port: " + args[1]);      // "8080" (String format mein!)
    }
}
```
* Agar koi argument nahi bheja (`java CliTool`), to `args.length` **`0`** hota hai (`args` `null` **nahi** hota!).
* Numbers pass karne par (`8080`) wo `"8080"` (`String`) ban ke aate hain — `Integer.parseInt(args[1])` se `int` mein convert karna padta hai.

---

## 6. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** `final` reassignment, blank `final` initialization rules, aur `static` se non-static access ko compile time par rok deta hai.
* **Runtime / Concept Trap:** `final` reference ka mutation, Static Method Hiding, aur empty `args` array behavior mein confusion hota hai.

### ⚠️ Trap 1: `final` Object Reference Ka Matlab Object Immutable Nahi Hota! (Gatekeeper vs Mutation Trap)
* **Kya hota hai:** Bilkul JS `const` ki tarah, `final` variable ke andar rakhi value (Heap **address**) ko lock karta hai — Heap object ke andar ke mutable fields ko nahi!
* **Nateeja:** `s = new Student("Ali");` par Gatekeeper compile error dega, par **`s.name = "Shyam";` ✅ compile aur run dono ho jayega!**
```java
final Student s = new Student("Ram");
s.name = "Shyam";          // ✅ VALID! Object ke andar ka data badal sakta hai!
// s = new Student("Ali"); // ❌ Gatekeeper Error: final reference reassign nahi ho sakta!
```
* **Fix:** Agar object ko poora immutable banana hai, to uske fields ko `private final` rakho aur setters mat do (jaise `String`).

### ⚠️ Trap 2: Static Method Ko Override Kiya Ja Sakta Hai? (Compile-Time Hiding Trap)
* **Kya hota hai:** Agar Child class mein Parent ke `static` method jaisa exact same `static` method likh do, to wo Overriding (Runtime Polymorphism) **nahi** hota — use **Method Hiding** kehte hain!
* **Nateeja:** `Parent p = new Child(); p.staticMethod();` call karne par Child ka nahi, **Parent (Reference type)** ka static method chalega!
* **Fix:** Runtime overriding sirf non-static instance methods par hoti hai, `static` methods par nahi.

### ⚠️ Trap 3: Blank `final` Variable Kab Initialize Kar Sakte Hain? (Gatekeeper Trap)
* **Kya hota hai:** Bina value diye chhoda gaya `final` variable (`final int id;`) life mein sirf **1 baar** set ho sakta hai.
* **Nateeja:** Instance `final` ko **Constructor** mein set na karo ya `static final` ko Constructor mein set karne ki koshish karo, to Gatekeeper compile error de dega!
* **Fix:** Instance blank `final` $\rightarrow$ **Constructor** mein set karo; `static final` $\rightarrow$ declaration par ya **`static { }`** block mein set karo.

### ⚠️ Trap 4: Static Block Bina `main()` Ke Chal Sakta Hai? (Runtime Entry Trap)
* **Kya hota hai:** Java 6 tak `static {}` bina `main()` ke chal jaata tha, par Java 7+ mein JVM program launch karte hi pehle `main` method dhundhti hai.
* **Nateeja:** Gatekeeper compile to kar dega, par runtime par `Main method not found` error aayega aur `static {}` nahi chalega.
* **Fix:** Program entry ke liye hamesha `public static void main(String[] args)` rakho.

---

## 7. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Why is `main` declared `static` in Java, and why can't static methods access instance variables directly?
* **Interviewer ko aise answer dena hai:**  
  > *"`main` is `static` so the JVM can invoke it directly to start the program without needing to instantiate the class first. Static methods belong to the class rather than any object—they have no `this` reference—so they cannot directly access instance variables or instance methods without an explicit object reference."*

---

### Q2. Explain the `final` keyword across variables, methods, and classes.
* **Interviewer ko aise answer dena hai:**  
  > *"A `final` variable cannot be reassigned once initialized (making primitives constant, and locking object references to one instance). A `final` method cannot be overridden by subclasses, and a `final` class (like `String`) cannot be subclassed/inherited."*

---

### Q3. If an object reference is marked `final`, can we still modify the object's fields?
* **Interviewer ko aise answer dena hai:**  
  > *"Yes, if the object itself is mutable. `final` only prevents reassigning the reference variable to a different object on the Heap—it does **not** make the referenced object immutable (unless the class itself is designed immutable like `String`)."*

---

### Q4. What is a `static` block and when does it execute?
* **Interviewer ko aise answer dena hai:**  
  > *"A `static` block is executed **exactly once** when the class is first loaded into memory by the ClassLoader—before `main()` or any constructors run. It is typically used to initialize complex `static` variables or load static resources."*

---

### Q5. Can we override a `static` method in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"No, `static` methods cannot be overridden because overriding relies on runtime polymorphism (dynamic dispatch based on the object), whereas static methods are resolved at compile-time based on the class/reference type. Redefining the same static method in a subclass is called **Method Hiding**."*
