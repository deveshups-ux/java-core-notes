# 21. Immutable Classes & Defensive Copying in Java

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein **Immutable Class** banana step-by-step sikhaya gaya hai — aise objects jo ek baar ban jaayein toh unka **data kabhi change nahi ho sakta** (jaise `String`, `Integer`, `BigDecimal`). Saath mein **Security, Caching, Thread-Safety**, **Shallow vs Deep Copy**, aur **Defensive Copying** (constructor aur getter dono mein!) cover hua hai.  
> **Tumhe kya karna hai:** Immutable class banane ke **5 Golden Rules** aur **Defensive Copy (`new Date(...)` / `List.copyOf(...)`)** dimaag mein lock kar lo — yeh backend/system-design interviews ka sabse favorite OOP design question hai!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Immutability:** Object banne ke baad uski **internal state kabhi change nahi hoti** (change chahiye toh **naya object** return hota hai — e.g., `String s = "hi"; s = s.toUpperCase();`).
* **Built-in Immutable Classes:** `String`, `Integer`/`Long`/saare Wrappers, `BigDecimal`, `LocalDate` / `LocalDateTime`.
* **5 Golden Rules to Create a Truly Immutable Class:**
  1. Class ko **`final`** banao *(koi child subclass inherit karke override na kar sake!)*.
  2. Saare fields **`private final`** banao *(bahar se direct access ❌, reassign ❌)*.
  3. **NO setters** (koi mutator method mat do!).
  4. **Constructor mein Defensive Copy** banao *(mutable objects jaise `Date`, `Address`, `List` ka direct reference mat rakho!)*.
  5. **Getter mein Defensive Copy** return karo *(warna caller `obj.getDate().setTime(0)` karke object andar se tod dega!)*.
* **Kyun Banate Hain?**
  * **Thread-Safety (Free!):** State badalti nahi, isliye multiple threads bina `synchronized` lock ke safely share kar sakte hain.
  * **Caching / Pooling:** `String` Pool & `Integer` Cache sirf immutability ke karan safe hain!
  * **Security & `HashMap` Keys:** DB URL, passwords, ya `HashMap` key agar beech mein badal gayi toh lookup toot jayega — immutable keys hamesha safe hain!
* **Java 16+ Shortcut:** **`record User(int id, String name) {}`** — automatically `final` class + `private final` fields + constructor + getters + `equals`/`hashCode`/`toString`! *(Par mutable fields ke liye compact constructor mein defensive copy phir bhi khud karni padti hai!)*

---

## 1. Immutable vs Mutable Objects

| Feature | Mutable Object (e.g., `StringBuilder`, `Date`, `ArrayList`) | Immutable Object (e.g., `String`, `Integer`, `LocalDate`) |
| :--- | :--- | :--- |
| **State after creation** | ✅ Change ho sakti hai | ❌ Kabhi change nahi hoti |
| **Setters?** | ✅ Hote hain | ❌ Nahi hote |
| **Thread-Safe?** | ❌ Nahi (locks/sync chahiye) | ✅ **Naturally thread-safe** |
| **Safe as `HashMap` Key?** | ❌ Risky (hashCode badal sakta hai!) | ✅ **Best choice** |
| **Modification behavior** | Same Heap object edit hota hai | **Naya Heap object** banta hai |

---

## 2. Step-by-Step: 5 Golden Rules (Complete Code!)

```java
import java.util.Date;
import java.util.List;

// Rule 1: `final` class -> koi subclass behavior change nahi kar sakti
public final class Employee {

    // Rule 2: `private final` fields -> direct access & reassignment band
    private final String name;
    private final Date joiningDate;        // Mutable object!
    private final List<String> skills;     // Mutable collection!

    // Rule 4: Constructor mein Defensive Copy (Deep Copy)
    public Employee(String name, Date joiningDate, List<String> skills) {
        this.name = name;
        this.joiningDate = new Date(joiningDate.getTime()); // ✅ Nayi Date copy
        this.skills = List.copyOf(skills);                  // ✅ Unmodifiable copy (Java 10+)
    }

    // Rule 3: NO setters! Sirf getters.
    public String getName() {
        return name; // String already immutable hai -> direct return safe!
    }

    // Rule 5: Getter mein Defensive Copy
    public Date getJoiningDate() {
        return new Date(joiningDate.getTime()); // ✅ Asli `joiningDate` safe rahegi!
    }

    public List<String> getSkills() {
        return skills; // `List.copyOf()` already unmodifiable hai -> add/remove throws exception!
    }
}
```

### Defensive Copy Kaise Bachati Hai? (Visual Proof)

```text
   BINA DEFENSIVE COPY (BROKEN ❌):
   callerDate ─────┐
                   ▼
             [ Date: 2026 ]  ◀── employee.joiningDate   (caller.setTime(0) -> Employee toot gaya!)

   DEFENSIVE COPY KE SAATH (SAFE ✅):
   callerDate  ───▶ [ Date: 2026 (0x100) ]              (caller edit kare, farak nahi padta)
   emp.joining ───▶ [ Date: 2026 (0x200) ]              (alag copy -> 100% immutable!)
```

---

## 3. Shallow Copy vs Deep Copy (Immutability Context)

* **Shallow Copy:** Sirf outer reference/container naya banta hai, par andar ke mutable objects (`Date`, `Address`, `List` elements) **wahi purane share** hote hain → ❌ immutability toot jaati hai!
* **Deep Copy (Defensive Copy):** Outer + andar ke mutable objects ki bhi **bilkul nayi copies** banti hain → ✅ 100% true immutability!

*(Note: Agar `List<Address>` mein `Address` khud mutable ho, toh `List.copyOf()` sirf list ko lock karega — `Address` ke andar ki fields phir bhi badal sakti hain! Isliye har mutable nested element ki bhi copy banao, ya `Address` ko bhi immutable banao.)*

---

## 4. Why Immutability Matters in Real Backend / Spring Boot

1. **Multithreading (Zero Race Conditions):** Multiple request threads ek hi config/user-context object ko bina kisi `synchronized` lock ke safely read kar sakte hain.
2. **Security:** Authentication tokens, DB connection strings, file paths ko koi method beech mein modify nahi kar sakta.
3. **Caching & Performance:** `String` Pool, `Integer` Cache (`-128..127`), aur `hashCode()` caching (ek baar calculate karke save kar lo!).
4. **`HashMap` / `HashSet` Keys:** Agar key object mutate ho jaaye toh uska `hashCode()` badal jaata hai → object map mein kho jaata hai (retrieval fail!).

---

## Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

### 1. Trap 1: Sirf `private final` Laga Kar Immutable Maan Lena! (Runtime Logic Trap)
* **Kya hota hai:** `private final Date joiningDate;` likh kar log sochte hain ab `Employee` immutable ho gaya.
* **Nateeja:** `final` sirf **reference ko lock** karta hai, `Date` object ke andar ke data ko nahi! Caller `joiningDate.setTime(0);` karke Employee ka data chupchaap badal deta hai!
```java
Date d = new Date();
Employee e = new Employee("Devesh", d, List.of("Java"));
d.setTime(0);                           // ❌ Bina constructor defensive copy ke e badal jayega!
e.getJoiningDate().setTime(0);          // ❌ Bina getter defensive copy ke e badal jayega!
```
* **Fix:** Constructor **AND** Getter — **dono jagah** defensive copy lagao!

### 2. Trap 2: Class Ko `final` Na Lagana (Subclass Attack Trap)
* **Kya hota hai:** Saare fields `private final` hain, defensive copy bhi hai, par `public class Employee` (bina `final`) hai.
* **Nateeja:** Koi hacker/dev `class FakeEmployee extends Employee` bana kar `getName()` override karke har baar alag/fake value return kar sakta hai!
* **Fix:** Class ko **`public final class Employee`** mark karo *(ya saare constructors `private` karke `static` factory method do)*.

### 3. Trap 3: `final List<String>` Par `.add()` Chal Jaana! (Runtime Logic Trap)
* **Kya hota hai:** `private final List<String> list = new ArrayList<>();` mein `list = new ArrayList<>();` error dega, par **`list.add("hack");` ✅ bilkul chal jaata hai!**
* **Nateeja:** Mutability leak!
* **Fix:** `List.copyOf(skills)` (Java 10+) ya `Collections.unmodifiableList(new ArrayList<>(skills))` use karo.

### 4. Trap 4: `String` Mutate Karne Ka Illusion
* **Kya hota hai:** `String s = "hello"; s.toUpperCase(); System.out.println(s);`
* **Nateeja:** Output **`hello`** hi aata hai (`HELLO` nahi!), kyunki `String` immutable hai aur naya object return hua tha jise kisi variable mein save nahi kiya!
* **Fix:** `s = s.toUpperCase();` likho.

---

## Most Important Interview Questions

1. **How do you create a truly immutable class in Java?**
   > "Follow 5 rules: (1) declare the class `final` so it can't be subclassed, (2) make all fields `private` and `final`, (3) provide no setters, (4) perform defensive deep copying of any mutable fields inside the constructor, and (5) return defensive copies of mutable fields from getters instead of exposing internal references."

2. **Why is `String` immutable in Java?**
   > "Three main reasons: (1) **String Pool caching** — sharing literal references safely saves huge memory, (2) **Thread-safety** — immutable strings can be shared across threads without synchronization, and (3) **Security & HashMap key safety** — class names, DB URLs, and cached `hashCode()` values can never be tampered with after creation."

3. **If a class has `private final List<String> items;`, is it immutable?**
   > "No. `final` only prevents reassigning the `items` reference; callers can still call `items.add()` or `items.clear()` if the underlying mutable list reference leaks through the constructor or getter. Wrap it with `List.copyOf()` or `Collections.unmodifiableList(new ArrayList<>(items))`."

4. **Is a Java `record` always deeply immutable?**
   > "A `record` is *shallowly* immutable — the compiler makes the class and its fields `final` with no setters. However, if a record holds a mutable field like a `Date` or `ArrayList`, you still need defensive copying in the compact constructor and accessor."
