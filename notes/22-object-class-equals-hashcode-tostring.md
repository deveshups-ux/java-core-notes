# 22. `Object` Class — Root of All Java Classes (`equals`, `hashCode`, `toString`)

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein Java ki sabse important class **`java.lang.Object`** (har class ka baap!) cover hui hai: **kyun har class `Object` ko extend karti hai**, **`equals()` vs `==`**, **`hashCode()` & `equals()` contract (`HashMap` ke saath)**, **`toString()`**, **`clone()` (shallow vs deep copy)**, **`wait()`/`notify()`/`notifyAll()`**, **`getClass()`**, aur deprecated **`finalize()`**.  
> **Tumhe kya karna hai:** **`equals()` + `hashCode()` contract** ko dil par likh lo — yeh Core Java aur Collections interviews ka **#1 guaranteed question** hai!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **`java.lang.Object`:** Java ki **root (sabse upar wali) class**. Koi bhi class `extends` na likhe toh compiler khud `extends Object` laga deta hai! *(Only `Object` itself has no superclass.)*
* **Kyun?** Common behavior har object ko dena (`toString`, `equals`, `hashCode`, `wait/notify`) + polymorphic containers (`Object[]`, `List<Object>`).
* **Core Methods (11 total):**
  1. `toString()` → default `ClassName@hexHash`. Override karo readable logs/debugging ke liye!
  2. `equals(Object obj)` → default `==` (memory address!). Override karo **content/value** comparison ke liye.
  3. `hashCode()` → object ka `int` bucket fingerprint return karta hai (`HashMap`/`HashSet` fast lookup ke liye!).
  4. `getClass()` → `final` method, runtime actual `Class<?>` return karta hai (override ❌ nahi ho sakta).
  5. `clone()` → `protected` method, **`Cloneable`** marker interface na lagao toh **`CloneNotSupportedException`**! Default = **Shallow Copy**.
  6. `wait()`, `notify()`, `notifyAll()` → `final` methods for **multithreading** inter-thread communication (sirf `synchronized` block ke andar!).
  7. `finalize()` → GC se pehle chalta tha — **deprecated since Java 9** (unpredictable, memory leaks!). Never use!
* **Golden `equals()` & `hashCode()` Contract:**
  * Agar `a.equals(b)` **`true`** hai → **`a.hashCode() == b.hashCode()` MUST be `true`!**
  * Ulta zaroori nahi: same `hashCode()` wale objects `equals() == false` ho sakte hain (**Hash Collision**).

---

## 1. Why Every Class Extends `Object`

```text
                java.lang.Object   (root — no parent!)
                       ▲
        ┌──────────────┼──────────────┐
        │              │              │
     String         Integer        Student  (auto `extends Object`!)
                                      ▲
                                      │
                                  PhDStudent (indirectly extends Object!)
```

* Agar tum `class Car { }` likhte ho, `javac` use `class Car extends Object { }` maanta hai.
* Arrays aur enums bhi `Object` ko extend karte hain! *(Note: interfaces `Object` extend nahi karte, par unke methods `Object` ke `public` methods se implicitly match karte hain.)*

---

## 2. `toString()` — Readable Debugging

Default `Object.toString()` output:
```java
getClass().getName() + "@" + Integer.toHexString(hashCode())
// Example: Student@1b6d3586   (useless for debugging!)
```

Override karke readable banao:
```java
@Override
public String toString() {
    return "Student{id=" + id + ", name='" + name + "'}";
}
```
* `System.out.println(student);` apne aap `student.toString()` call kar deta hai!

---

## 3. `equals()` vs `==` & The `hashCode()` Contract

| Feature | `==` Operator | `equals(Object o)` |
| :--- | :--- | :--- |
| **Default behavior** | Memory address (primitives par value) | `Object` class mein bhi **`this == obj`** hi likha hai! |
| **Override kar sakte ho?** | ❌ Nahi (operator hai) | ✅ **Haan** (`String`, `Integer`, custom POJOs) |
| **Use case** | Same Heap object check | Logical/value equality (`id` ya `email` match) |

### `hashCode()` Ka `HashMap` / `HashSet` Mein Asli Role

```text
   map.put(user, "Admin")  ──▶  Step 1: user.hashCode() -> Bucket index nikaalo (O(1)!)
                                Step 2: Bucket ke andar `equals()` se exact key match karo!
```

**Production-Grade `equals()` + `hashCode()` Template:**
```java
import java.util.Objects;

class Student {
    private final int id;
    private final String name;

    Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                          // Same reference -> fast true!
        if (o == null || getClass() != o.getClass()) return false; // Null / diff class -> false
        Student s = (Student) o;
        return id == s.id && Objects.equals(name, s.name);   // Field comparison
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);                       // Same fields as equals()!
    }
}
```

---

## 4. Remaining Important `Object` Methods

| Method | Purpose | Important Note |
| :--- | :--- | :--- |
| **`clone()`** | Object ki copy banata hai | `Cloneable` interface implement karna **must**; default **Shallow Copy**! *(Modern Java mein Copy Constructor prefer karo.)* |
| **`getClass()`** | Runtime class info (`obj.getClass().getName()`) | `final` method — Reflection ka base! |
| **`wait()` / `notify()` / `notifyAll()`** | Threads ko pause / wake up karna | Sirf **`synchronized`** block ke andar call karo, warna `IllegalMonitorStateException`! |
| **`finalize()`** | GC se pehle cleanup hook | **Deprecated (Java 9+)** — kab chalega guarantee nahi! Use **`try-with-resources`** (`AutoCloseable`). |

---

## Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

### 1. Trap 1: `equals()` Override Kiya, `hashCode()` Bhool Gaye! (Runtime Logic Trap)
* **Kya hota hai:** `Student` class mein sirf `equals()` override kiya, `hashCode()` nahi.
* **Nateeja:** `s1.equals(s2)` **`true`** dega, **par `HashSet` mein dono duplicate add ho jayenge** aur `HashMap.get(s2)` **`null`** dega — kyunki dono ke `hashCode()` alag buckets mein gaye!
```java
Set<Student> set = new HashSet<>();
set.add(new Student(1, "Devesh"));
set.add(new Student(1, "Devesh"));
System.out.println(set.size()); // ❌ 2 (agar hashCode() override nahi kiya!)
                                // ✅ 1 (jab equals + hashCode dono override hon!)
```
* **Fix:** **Golden Rule:** Jab bhi `equals()` override karo, **hamesha `hashCode()` bhi override karo** (same fields ke saath)!

### 2. Trap 2: `equals(Student s)` Overloading Instead of Overriding! (Silent Bug Trap)
* **Kya hota hai:** Developer `public boolean equals(Student s)` likh deta hai (`Object` ki jagah `Student`).
* **Nateeja:** Yeh override nahi, **overloading** ban jaata hai! `HashMap`/`HashSet` internally `equals(Object)` call karte hain — tumhara method chalta hi nahi!
* **Fix:** Hamesha **`@Override`** annotation lagao + parameter **`Object o`** rakho (`javac` galti turant pakad lega!).

### 3. Trap 3: `clone()` Without `implements Cloneable` (Runtime Trap)
* **Kya hota hai:** `super.clone()` call kiya, par class par `implements Cloneable` lagana bhool gaye.
* **Nateeja:** Compile ho jaata hai, par runtime par **`CloneNotSupportedException`** crash!
* **Fix:** Ya toh `implements Cloneable` lagao, ya better — **Copy Constructor (`new Student(other)`)** use karo!

### 4. Trap 4: Calling `wait()` / `notify()` Outside `synchronized` (Runtime Trap)
* **Kya hota hai:** Normal method mein seedha `obj.wait();` likh diya.
* **Nateeja:** Runtime par **`IllegalMonitorStateException`** crash!
* **Fix:** Hamesha `synchronized (obj) { obj.wait(); }` block ke andar call karo.

---

## Most Important Interview Questions

1. **Explain the contract between `equals()` and `hashCode()`.**
   > "If two objects are equal according to `equals()`, they **must** return the same `hashCode()`. However, the reverse isn't required: two unequal objects may share the same `hashCode()` (a hash collision), which `HashMap` resolves using `equals()` inside the bucket."

2. **What happens if you override `equals()` without overriding `hashCode()`?**
   > "Hash-based collections like `HashMap` and `HashSet` break silently. Even though `s1.equals(s2)` returns `true`, their default `hashCode()` values likely differ, so they land in different buckets — `HashSet` allows duplicate entries and `HashMap.get(s2)` returns `null`."

3. **Why are `wait()`, `notify()`, and `notifyAll()` inside `Object` class instead of `Thread` class?**
   > "Because locking in Java works at the **object monitor level**, not the thread level. Any object can act as a lock in a `synchronized(obj)` block, so threads wait on and get notified through that shared object."

4. **Why is `finalize()` deprecated in Java?**
   > "It has unpredictable execution timing (you never know when or even if GC will run it), degrades GC performance, can resurrect dead objects, and silently swallows exceptions. Modern Java uses `try-with-resources` with `AutoCloseable` for deterministic cleanup."
