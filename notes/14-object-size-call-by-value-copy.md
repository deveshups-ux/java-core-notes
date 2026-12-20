# 14. Object Size in Memory, Pass-by-Value & Shallow vs Deep Copy

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is lecture mein Object ke andar ki 3 memory internals samjhayi gayi hain — **JVM mein ek Object kitni RAM leta hai** (Header + Fields + Padding), **Java Pass-by-Value hai ya Pass-by-Reference**, aur **Shallow Copy vs Deep Copy**.  
> **Tumhe kya karna hai:** *"Is Java Pass-by-Value?"* aur *"Shallow vs Deep Copy"* **100% interview favourites** hain! Stack-vs-Heap mein `0x4A10` address copy hone wala diagram pakka kar lo — kabhi confusion nahi hoga.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Actual Object Size (64-bit JVM with Compressed OOPs):**  
  `Total Size = Object Header (~12B) + Fields (Primitives + 4B References) + Padding (round up to multiple of 8)`
  * Empty `class Demo {}` bhi Heap mein **16 bytes** (12B Header + 4B Padding) leta hai (`0B` nahi!).
* **Is Java Pass-by-Value or Pass-by-Reference?:** **Java is 100% ALWAYS Pass-by-Value!**
  * **Primitive (`int x`):** Value ki copy jaati hai $\rightarrow$ method ke andar change bahar nahi dikhta.
  * **Object (`Student s`):** Heap address (`0x4A10`) ki **value ki copy** jaati hai!
    * `s.name = "Amit";` (Mutate field) $\rightarrow$ **Bahar dikhega** (dono same `0x4A10` ko point karte hain).
    * `s = new Student();` (Reassign variable) $\rightarrow$ **Bahar nahi dikhega** (sirf local copy naye object par gayi!).
* **Shallow Copy vs Deep Copy:**
  * **Reference Copy (`s2 = s1`):** Koi naya object nahi (1 TV, 2 remotes).
  * **Shallow Copy:** Outer object naya banta hai, par andar ke **nested objects/arrays ka sirf reference copy** hota hai (shared!).
  * **Deep Copy:** Outer + saare andar ke **nested objects/arrays ki bhi bilkul nayi copies** Heap par banti hain (100% independent!).
* **Top Traps:** `swap(s1, s2)` method Java mein kaam **nahi** karta; `Object.clone()` by default **Shallow Copy** banata hai!

---

## 1. Actual Size of an Object in JVM Memory

Ek object RAM mein sirf apne variables ka total nahi hota. 64-bit HotSpot JVM (with Compressed OOPs enabled by default) mein har Heap Object ke **3 hisse** hote hain:

```text
┌─────────────────────────┬──────────────────────┬───────────────────────┐
│ Object Header (~12 B)   │ Instance Fields      │ Padding (Alignment)   │
│ - Mark Word (8 B)       │ - Primitives (exact) │ - Round up total size │
│ - Klass Pointer (4 B)   │ - Object Refs (4 B)  │   to multiple of 8 B  │
└─────────────────────────┴──────────────────────┴───────────────────────┘
```

1. **Object Header (~12 Bytes):**
   * **Mark Word (8B):** Hashcode, GC generation age, synchronization locks.
   * **Klass Pointer (4B):** Metadata pointer (ye object kis class ka hai).
2. **Instance Fields:** Har primitive apni size (`int`=4B, `long`=8B, `boolean`=1B) leta hai, aur koi nested object reference (jaise `String name`) sirf **4 Bytes (reference)** leta hai *(actual `String` Heap mein alag rehti hai)*.
3. **Padding:** CPU efficiency ke liye har object ka final size **8 ke multiple** (`8, 16, 24, 32...`) mein round-up hota hai!

### Exact Class PDF Examples:
* **`class Student { String name; int age; int rollNo; String college; }`**  
  `12B (Header) + [4 + 4 + 4 + 4 = 16B Fields] = 28B` $\xrightarrow{\text{+4B Padding}}$ **`32 Bytes`**!
* **`class Person { byte age; }`**  
  `12B (Header) + 1B (byte age) = 13B` $\xrightarrow{\text{+3B Padding}}$ **`16 Bytes`**! *(8 ke multiple mein align hua).*
* **`class Empty {}`** $\rightarrow$ `12B (Header) + 0B (Fields) + 4B (Padding)` = **`16 Bytes`**!

---

## 2. Call by Value vs Call by Reference (Java Ka Sach!)

| Approach | Matlab | Java Support? |
| :--- | :--- | :---: |
| **Call by Value** | Argument ki **copy** method mein jaati hai (original variable ka address nahi). | **YES (Always!)** |
| **Call by Reference** | Original variable ka khud ka memory slot share hota hai (reassign karne par bahar wala variable bhi badal jaaye, jaise C++ `&`). | **NO (Never!)** |

### Java Objects Pass Karne Par Kya Hota Hai? (Proof!)

```text
  main() Stack                      HEAP
  s1 = [ 0x4A10 ] ───────────────▶  Student { name = "Ram" -> "Amit" }
         ▲
         │ (Address 0x4A10 ki COPY pass hui!)
  change(Student s):
  s  = [ 0x4A10 ]  ──(1) s.name = "Amit"  ──▶ Same 0x4A10 modify hua!
                   ──(2) s = new Student() ──▶ Local 's' ab 0x99F0 par gaya; 's1' abhi bhi 0x4A10 par hai!
```

```java
// Case 1: Primitives (addTen) -> Output: 4, 5  phir  4, 5 (UNCHANGED!)
static void addTen(int x, int y) { x = x + 10; y = y + 10; }

// Case 2: Object (Random) -> Output: 4, 5  phir  14, 15 (Fields changed!)
class Random {
    int x, y;
    Random(int x, int y) { this.x = x; this.y = y; }
    Random(Random r)     { this.x = r.x; this.y = r.y; } // Copy Constructor!
}
static void addTen(Random r) {
    r.x = r.x + 10;            // ✅ Same Heap object mutated (4 -> 14, 5 -> 15)!
    r = new Random(100, 200);  // ❌ Sirf local 'r' badla; bahar wala r1 unchanged!
}
```
* **Class PDF Copy Demo (`r1`, `r2`, `r3`):**
  * `Random r1 = new Random(4, 5);`
  * `Random r2 = new Random(r1);` $\rightarrow$ **Alag Heap object** (`r2.x = 14` karne par `r1.x` `4` hi rehta hai — Deep Copy for primitives!).
  * `Random r3 = r1;` $\rightarrow$ **Same Heap object** (`r3.x = 14` karne par **`r1.x` bhi `14`** ho jaata hai — Shallow / Reference Copy!).
* **Proof:** Agar Java Call-by-Reference hota, to `r = new Random(100, 200)` likhne par `main()` ka `r1` bhi `(100, 200)` ho jaata (aur `swap(a, b)` kaam kar jaata) — par aisa **nahi** hota! Kyunki `r` ko sirf `0x4A10` **value ki copy** mili thi!

---

## 3. Shallow Copy vs Deep Copy

Maan lo `Student` ke paas ek primitive `int id` aur ek nested object `Address addr` (e.g., `city = "Ayodhya"`) hai:

| Copy Type | Kaise Banti Hai? | Outer Object Naya? | Nested `Address addr` Naya? | Risk |
| :--- | :--- | :---: | :---: | :--- |
| **Reference Copy** | `Student s2 = s1;` | ❌ Nahi | ❌ Nahi (Same object) | Ek mein kuch bhi badlo, dono badlenge |
| **Shallow Copy** | Fields seedha copy (`s2.addr = s1.addr`) | ✅ Haan | ❌ **Nahi (Shared reference!)** | `s2.addr.city = "Delhi"` karoge to **`s1.addr.city` bhi `"Delhi"` ho jayega!** |
| **Deep Copy** | Nested object bhi `new Address(...)` se copy | ✅ Haan | ✅ **Haan (Alag Heap object!)** | Dono 100% independent — zero side-effects |

### Clean Code Example (Copy Constructor):
```java
class Address {
    String city;
    Address(String city) { this.city = city; }
}

class Student {
    String name;
    Address addr;

    // Shallow Copy Constructor
    Student(Student other, boolean shallow) {
        this.name = other.name;
        this.addr = other.addr; // ❌ Same Address reference shared!
    }

    // Deep Copy Constructor
    Student(Student other) {
        this.name = other.name;
        this.addr = new Address(other.addr.city); // ✅ Bilkul naya Address object!
    }
}
```

---

## 4. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime & Concept Traps)

* **Gatekeeper (`javac`):** `swap(s1, s2)` aur `clone()` ko bilkul compile kar deta hai.
* **Runtime / Memory Trap:** Pass-by-value semantics aur Shallow copy sharing ki wajah se runtime par data unexpectedly mutate (ya swap na) hota hai!

### ⚠️ Trap 1: "`s.name` Badal Gaya, Matlab Java Objects Ke Liye Call-by-Reference Hai!" (Concept Trap)
* **Kya hota hai:** Method ko object pass karne par Stack par rakhe Heap address (`0x4A10`) ki **copy** jaati hai. Us address se same Heap object ke fields (`s.name = "Amit"`) badal jaate hain, par agar tum parameter ko **reassign (`s = new Student()`)** karo to sirf local copy badalti hai!
* **Nateeja:** 80% candidates interview mein "Java objects ke liye Call-by-Reference hai" bol kar galat ho jaate hain!
* **Fix:** Yaad rakho: **Java is 100% ALWAYS Pass-by-Value** (Object mein reference *value* ki copy pass hoti hai).

### ⚠️ Trap 2: `swap(Student a, Student b)` Kaam Kyun Nahi Karta? (Runtime Logic Trap)
* **Kya hota hai:** `a` aur `b` caller ke original variables nahi, balki unke Heap addresses ki **local Stack copies** hain.
* **Nateeja:** Method ke andar `a = b; b = temp;` karne se sirf local copies swap hoti hain — `main()` ke `s1` aur `s2` bilkul swap **nahi** hote!
```java
static void swap(Student a, Student b) {
    Student temp = a; a = b; b = temp; // ❌ Sirf local Stack copies swap huin!
}
// main() mein s1 aur s2 unchanged rahenge!
```
* **Fix:** Java mein do references ko kisi helper method se directly swap nahi kiya ja sakta (values ko wrapper/array ke andar mutate karna padta hai).

### ⚠️ Trap 3: `Object.clone()` (Ya JS `{...obj}`) Ko Deep Copy Samajh Lena! (Runtime Mutation Trap)
* **Kya hota hai:** Default `super.clone()` sirf top-level fields copy karta hai — agar object ke andar `Address` ya `int[] marks` hai, to dono objects usi **same nested object** ko point karte hain!
* **Nateeja:** Copied object `s2.addr.city = "Delhi"` karne par original `s1.addr.city` bhi `"Delhi"` ban jaata hai!
* **Fix:** Nested mutable objects independent rakhne ke liye **Deep Copy Constructor** (`this.addr = new Address(other.addr.city);`) use karo.

### ⚠️ Trap 4: Empty Class Ka Size `0 Bytes` Hota Hai? (Memory Trap)
* **Kya hota hai:** Class mein koi field na ho to log size `0B` maante hain, par JVM har Heap object par **12B Header** (Mark Word + Klass Pointer) + **4B Padding** (8-byte alignment) lagati hai.
* **Nateeja:** `new Empty()` bhi Heap mein **16 Bytes** leta hai!
* **Fix:** Memory estimation mein har object ke liye minimum `16B` maan kar chalo.

---

## 5. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Is Java Pass-by-Value or Pass-by-Reference?
* **Interviewer ko aise answer dena hai:**  
  > *"Java is **strictly Pass-by-Value**—always. For primitives, a copy of the actual value is passed. For objects, a **copy of the reference (memory address)** is passed by value. That's why modifying an object's internal fields (`s.name = ...`) affects the original object, but reassigning the parameter (`s = new Student()`) does **not** change the caller's original reference."*

---

### Q2. Why doesn't a `swap(a, b)` method work in Java even for Objects?
* **Interviewer ko aise answer dena hai:**  
  > *"Because Java passes copies of the object references into `a` and `b`. Swapping `a` and `b` inside the method only swaps those local stack copies; the caller's original reference variables still point to the exact same Heap objects."*

---

### Q3. What is the difference between Shallow Copy and Deep Copy?
* **Interviewer ko aise answer dena hai:**  
  > *"A **Shallow Copy** creates a new outer object and copies primitive fields, but copies only the **references** of nested mutable objects—so changes to a nested object affect both copies. A **Deep Copy** recursively creates independent copies of all nested objects as well, so the original and copy share no mutable state."*

---

### Q4. How much memory does an empty object `new Object()` or `class Empty {}` take in JVM?
* **Interviewer ko aise answer dena hai:**  
  > *"Even an empty object takes **16 bytes** on a 64-bit HotSpot JVM (with Compressed OOPs): **12 bytes for the Object Header** (8-byte Mark Word + 4-byte Klass Pointer) plus **4 bytes of padding** to align the object size to an 8-byte boundary."*

---

### Q5. Does `Object.clone()` perform a Shallow Copy or Deep Copy by default?
* **Interviewer ko aise answer dena hai:**  
  > *"By default, `Object.clone()` performs a **field-by-field Shallow Copy**—primitives are copied, while nested object references are shared. To achieve a Deep Copy, we must either override `clone()` to clone nested objects manually or use a **Copy Constructor**."*
