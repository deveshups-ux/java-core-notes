# Daily 3-Minute Sprint: Methods, Recursion & OOPs Core (Lectures 11–15)

> ☕ **How to Use:** Roz bas **3 minute** scan karo. Har box mein **RAM Picture + Core Trigger + #1 Trap** hai — dekhte hi L11–L15 poora dimaag mein hit ho jayega!

---

## Visual Flow (Call Stack vs Heap Objects)

```text
   STACK (LIFO Frames)                        HEAP (Objects) & METASPACE (static)
┌────────────────────────┐               ┌────────────────────────────────────────┐
│ fun(1) -> fun(0) ret   │               │ Car (Empty = 16B: 12B Header + 4B Pad) │
│ fun(2) [own local n=2] │               │   brand = "BMW", speed = 120           │
│ fun(3) [own local n=3] │               └────────────────────────────────────────┘
│ main(): c1 = 0x4A ─────┼──────────────▶  0x4A (Pass-by-Value = copies 0x4A!)
└────────────────────────┘               [METASPACE: static vars, static {} once]
```

---

## L11: Methods, Overloading & Recursion
* **Overloading (Compile-Time Polymorphism):** Same naam, **different parameters** (count, type, ya order). *Sirf return type badalne se overloading ❌ nahi hoti!* `main()` overload ho sakta hai, par JVM `main(String[] args)` hi chalati hai.
* **Recursion (2 Must-Haves):** **Base Case (Brake)** + **Recursive Step (`n - 1`)**. Har call ko Stack par apna alag `n` milta hai; `return` sirf 1 step upar caller par jaata hai.
  * `print` **before** call $\rightarrow$ `3 2 1` | `print` **after** call $\rightarrow$ `1 2 3`.
* **Traps:** **`fun(n--)`** purana `n` pass karke **`StackOverflowError`** deta hai (`n - 1` likho!); `show(5, 5)` par `(int, double)` vs `(double, int)` **Ambiguity Error**; `main()` se non-static direct call ❌.

---

## L12: OOPs Intro, Classes, Objects & 16B Size
* **Blueprint vs Instance:** **Class** = naksha (no object RAM); **Object (`new`)** = Heap instance (State + Behaviour).
* **3 Steps of `Car c1 = new Car();`:** `Car c1` (Stack ref) $\rightarrow$ `new` (Heap allocation with `0`/`null`/`false`) $\rightarrow$ `Car()` (Constructor init + address to `c1`).
* **Object Size (64-bit JVM):** `12B Header + Fields + Padding (8B align)`. Empty class bhi **16 Bytes** leti hai (`0B` nahi!).
* **Traps:** `Car c1;` se object nahi banta (**`NullPointerException`**); `Car c2 = c1;` same Heap object share karta hai; 1 `.java` file mein max **1 `public class`**.

---

## L13: Constructors, `this` & `this(...)` Chaining
* **Rules:** Exact class naam, **no return type (`void` bhi nahi!)**, `static`/`final`/`abstract` ❌, manual `obj.Car()` ❌ (`private` constructor = Singleton!).
* **`this` Keyword:** `this.name = name` shadowing hatata hai; `this(...)` same class ke doosre constructor ko **Line 1** par call karta hai.
* **Traps:** Parameterized constructor likhte hi **compiler default `Car()` gayab** (`new Car()` ❌ fail); `public void Car()` normal method ban jaata hai (silent bug!); cyclic chaining (`A -> B -> A`) compile error!

---

## L14: Strictly Pass-by-Value & Shallow vs Deep Copy
* **Java = 100% Pass-by-Value:** Primitive mein value ki copy; Object mein **Heap address (`0x4A10`) ki copy**!
  * `s.name = "Amit";` $\rightarrow$ **Bahar dikhega** (same Heap object).
  * `s = new Student();` / `swap(s1, s2)` $\rightarrow$ **Bahar nahi dikhega** (sirf local Stack copy badli!).
* **Shallow vs Deep Copy:**
  * **Shallow (`Object.clone()` / JS `{...obj}`):** Outer naya, par nested `Address`/`int[]` **shared**!
  * **Deep (Copy Constructor):** Outer + saare nested objects ki bhi bilkul nayi Heap copies!

---

## L15: `static`, `final`, Static Blocks & `String[] args`
* **`static`:** Class-level 1 shared copy (Metaspace). Static method mein **`this`/`super` ❌ nahi** hote aur instance fields direct access ❌ nahi ho sakte. `static {}` block `main()` se pehle **1 baar** chalta hai.
* **`final` (3 Uses):** Variable (constant), Method (no override), Class (no `extends`, e.g., `String`).
* **`String[] args`:** CLI inputs (`java App prod 8080`); kuch na do to empty array `length == 0` (`null` nahi!).
* **Traps:** `final Student s = new Student();` mein `s = ...` ❌ fail, par **`s.name = "X";` ✅ pass**; `static` method override nahi hota (**Method Hiding**); `static final` constructor mein initialize ❌ nahi hota (`static {}` mein hota hai).

---

## ⚡ 10-Second Daily Recall Strip (Aankh Band Karke Check Karo)
1. `fun(n--)` $\rightarrow$ `StackOverflowError`; `return` sirf **1 frame upar** jaata hai.
2. Empty object = **16 Bytes**; `Car c2 = c1;` = same Heap object (2 remotes, 1 TV).
3. Parameterized constructor likha $\rightarrow$ **default constructor gayab**; `this(...)` = **Line 1**.
4. Java **strictly Pass-by-Value** (`swap()` fails); `clone()` = **Shallow Copy**.
5. `final` object reference ke fields badal sakte hain; `static` methods **hide** hote hain, override nahi!
