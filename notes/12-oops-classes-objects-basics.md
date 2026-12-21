# 12. OOPs Ki Shuruaat: Class, Object, `new` aur Memory

> **Bhai, pehle yeh sun:**
> Yahan se Java ka asli maza shuru hota hai. Jo bhi aage aayega (Constructors, `this`, Inheritance, Spring Boot ke Beans) sab isi lecture par khada hai. Isliye yeh aaram se, ek baar mein, dil se samajh lo.
>
> Jahan-jahan `⚠️ RUK, YAHAN GALTI HOTI HAI` likha dikhe, wahan ruk ke padhna. Wahi jagah hain jahan log atakte hain, aur main tumhe pehle hi bata raha hoon.

---

## 🗺️ Raasta (kahani ek line mein)

```
Purane tareeke (C jaise) mein data bikhra tha, bahut dikkat thi
        ↓
Solution: data + kaam ko ek dabbe mein band karo  →  OBJECT
        ↓
Par har object ka dhancha pehle tay hona chahiye   →  CLASS (naksha)
        ↓
Naksha se asli cheez banane ka tareeka             →  new keyword
        ↓
Ban gaya toh RAM mein kahan rehta hai?             →  Stack vs Heap
        ↓
Do variable ek hi object ko pakad lein toh?        →  Reference / Aliasing
        ↓
Code mein poora likh ke dekhna                     →  Student + Main
```

---

## 1. Pehle problem samjho: purane tareeke mein dikkat kya thi?

Maan lo tumhe ek student ka data rakhna hai. C jaisi language mein tum aise likhte:

```c
name = "Aditya";
age = 28;
rollNo = 101;
college = "IIT Guwahati";
```

Ab 4 dikkatein dekho, ek-ek karke:

1. **Variables bahut ho jaate hain.** Ek student ke liye 4 alag variables.
2. **Function ko dena mushkil.** `print(name, age, rollNo, college)`: har baar saare 4 pass karo.
3. **Doosra student aaya toh?** `name2`, `age2`, `rollNo2`, `college2`. Phir 3rd ke liye `name3`... code gandh ho jaata hai.
4. **Data ki koi suraksha nahi.** Data alag, functions alag. Koi bhi kahin se aake `age = -500` kar sakta hai, rokne wala koi nahi.

**Solution (OOPs):** Student ka **data** (naam, age...) aur uska **kaam** (attendance lagana...) dono ko ek hi dabbe mein band kar do. Us dabbe ko kehte hain **Object**.

Isko aise yaad rakho: *"Data + kaam = ek capsule."*

**Ab sawaal aaya:** har student ka dabba banane ke liye har baar naye sire se likhoge? Nahi. Pehle ek **naksha** banate hain. Agle section mein.

---

## 2. Class aur Object: Naksha aur Ghar

| | Class | Object |
|---|---|---|
| **Real life** | Ghar ka **naksha** (blueprint) | Naksha se bana **asli ghar** |
| **Matlab** | Batata hai kaisa dhancha hoga | Asli cheez jiski apni values hain |
| **RAM mein** | Object ki jagah nahi leti | Heap memory mein jagah leta hai |
| **Kitne?** | Ek hi naksha | Us naksha se jitne chaho utne ghar |

Ek class ko aap **apna khud ka data type** bhi samajh sakte ho. `int` Java ne diya, `Student` tumne banaya.

### Har object ke 2 hisse hote hain
1. **State / Characteristics** (uske paas kya hai) → variables. Jaise `Car` ke paas `brand`, `speed`.
2. **Behaviour** (woh kya kar sakta hai) → methods. Jaise `Car` kar sakti hai `drive()`, `brake()`.

> Lecture 11 mein jo methods seekhe the, woh ab object ke "kaam" ban gaye. Isi tarah sab jud raha hai.

### Object sirf dikhne wali cheezein nahi hote
- **Physical:** `Student`, `Car`, `Chair`.
- **Non-physical (real projects mein sabse zyada yahi hote hain):** `BankAccount`, `Order`, `Payment`, `UserSession`. Tumhare Razorpay wale billing project mein jo `Payment` model hai, woh bhi isi tarah ek object ka dhancha hai.

### Naam kaise rakhein (naming rules)
- **Class:** `PascalCase`, bade letter se shuru → `Student`, `BankAccount`.
- **Variable aur method:** `camelCase`, chhote letter se shuru → `firstName`, `markAttendance()`.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI:** Java **case-sensitive** hai. `Student` aur `student` do alag naam hain. Class `Student` likhi aur neeche `student s1 = new student();` likh diya toh error aayega:
> ```
> error: cannot find symbol
>   symbol:   class student
> ```
> Yaad rakho: class ka naam jaise banaya, waise hi likhna hai. Pichhli baar `demo` vs `Demo` wale error ki yehi jad thi.

**Ab sawaal aaya:** naksha toh bana liya, ab us se asli ghar (object) banate kaise hain?

---

## 3. `new` keyword: naksha se ghar banane ka order

Poora code dekho pehle, phir tod ke samjhata hoon:

```java
Student s1 = new Student();
```

Is **ek line mein 3 kaam** hote hain:

| Step | Kaun sa hissa | Kya hota hai | Kab? |
|---|---|---|---|
| 1 | `Student s1` | Stack par `s1` naam ka **remote control** (reference) bana. Compiler bhi check karta hai ki `Student` class exist karti hai ya nahi | Compile time |
| 2 | `new` | **Heap** mein asli Student object bana. Saare variables ko default value mili | Run time |
| 3 | `Student()` | Constructor ne object ko initialize kiya, aur object ka address `s1` mein daal diya | Run time |

**Picture dekho (yeh sabse zaroori hai):**

```
      STACK                            HEAP
 ┌──────────────┐             ┌──────────────────────────┐
 │ s1 = 0x4A10  │ ──────────▶ │ Student object           │
 └──────────────┘             │   name    = null         │
                              │   age     = 0            │
                              │   rollNo  = 0            │
                              │   college = null         │
                              └──────────────────────────┘
```

**Dhyan se samjho:** `s1` khud object nahi hai. `s1` sirf ek **remote control** hai jisme object ka **address** likha hai. Asli object Heap mein hai.

Ek TV aur uska remote socho. Remote ke bina TV chalana mushkil, par TV ke bina remote kuch nahi.

### Default values (Heap mein object banne par)
| Type | Default |
|---|---|
| `int`, `long`, `short`, `byte` | `0` |
| `double`, `float` | `0.0` |
| `boolean` | `false` |
| `char` | `'\u0000'` (khali character) |
| `String`, aur koi bhi object | `null` |

### Compile time vs Run time (chhota sa clarity)
- **Compile time (`javac`):** sirf check hota hai (syntax, types). Abhi koi object RAM mein bana hi nahi.
- **Run time (`java`):** program chalta hai, `new` milte hi **tab** Heap mein asli object banta hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI:** `new` ke baad `()` lagana mat bhoolna. 
> ```java
> Student s1 = new Student;    // ❌ compile error
> Student s1 = new Student();  // ✅
> ```

**Ab sawaal aaya:** remote bana, object bana. Agar remote bana ke object nahi banaya toh? Seedha trap par aate hain.

---

## 4. Ab poora code likh ke dekhte hain (Student + Main)

```java
// 1. Naksha (class)
class Student {
    // State (data)
    String name;
    int age;
    int rollNo;
    String college;

    // Behaviour (kaam)
    void markAttendance() {
        System.out.println(name + " marked present (" + college + ")");
    }
}

// 2. Entry point (yahan se program chalta hai)
public class Main {
    public static void main(String[] args) {
        Student s1 = new Student();      // object 1
        s1.name = "Aditya";
        s1.age = 28;
        s1.rollNo = 101;
        s1.college = "IIT Guwahati";

        Student s2 = new Student();      // object 2 (bilkul alag Heap jagah)
        s2.name = "Rohit";
        s2.age = 28;
        s2.rollNo = 102;
        s2.college = "IIT Guwahati";

        s1.markAttendance();   // Aditya marked present (IIT Guwahati)
        s2.markAttendance();   // Rohit marked present (IIT Guwahati)
    }
}
```

**Is code ko line by line aise padho:**
- `s1.name = "Aditya";` → "s1 ke object ke andar ka `name`" (yeh `.` dot ka matlab hai).
- `s1.markAttendance();` → "s1 ke object par `markAttendance` method chalao". Method `s1` ka naam use karega.
- `s2.markAttendance();` → yahi method, par `s2` ka data. Isliye alag output aaya.

**Dhyan do:** `s1` aur `s2` dono alag-alag objects hain. `s1.name` badalne se `s2.name` par koi asar nahi.

### `Main` class ka kaam kya hai?
Sirf program ka **Entry Point** (`public static void main`). Woh doosri classes ke objects banati hai aur unko chalati hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (File ka rule):**
> - Ek `.java` file mein **kitni bhi classes** likh sakte ho (side-by-side, ek ke andar ek nahi).
> - Par **`public class` sirf ek** ho sakti hai, aur **file ka naam bilkul usi ka** hona chahiye.
> - Upar wale code mein `public class Main` hai, toh file ka naam **`Main.java`**. Chalane ke liye:
>   ```
>   javac Main.java
>   java Main
>   ```
> - Agar `Student` ke aage bhi `public` laga diya aur file `Main.java` hai:
>   ```
>   error: class Student is public, should be declared in a file named Student.java
>   ```
>   **Fix:** `Student` se `public` hata do, ya usko apni alag file `Student.java` mein rakho (professional tareeka yehi hai).

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (lecture 11 se connect):** Method ko class ke naam se bulane ki galti.
> ```java
> Student.markAttendance();   // ❌ 
> s1.markAttendance();        // ✅ object se bulao
> ```
> `markAttendance()` static nahi hai, toh usko **object chahiye**. Error aayega:
> ```
> non-static method markAttendance() cannot be referenced from a static context
> ```
> Wahi notice board vs ID card wali baat: ID card ke liye student (object) chahiye.

---

## 5. Trap Zone: yahan 90% beginners phaste hain

### ⚠️ Trap 1: `Student s1;` likhne se object ban gaya? **Nahi!**

```java
Student s1;     // sirf khali remote control, TV (object) hai hi nahi
```
Yeh sirf Stack par ek remote bana, Heap mein koi Student bana hi nahi.

**Case A:** local variable hai aur bina object banaye use kiya:
```java
Student s1;
s1.name = "Aditya";
// error: variable s1 might not have been initialized
```
Compiler pehle hi pakad leta hai.

**Case B (zyada khatarnak):** tumne `null` likh diya:
```java
Student s1 = null;
s1.name = "Aditya";
```
Compiler chup rahega, par **program chalte waqt crash:**
```
Exception in thread "main" java.lang.NullPointerException:
  Cannot assign field "name" because "s1" is null
```
Matlab: "remote hai par kisi TV se juda nahi, button dabaoge kahan?"

**Fix:** use karne se pehle hamesha `new Student()` karo.
```java
Student s1 = new Student();   // ✅
```

> `NullPointerException` Java ka sabse common runtime error hai. Jab bhi dikhe, sochna: *"kaunsa remote hai jisme object nahi juda?"*

---

### ⚠️ Trap 2: `Student s2 = s1;` se nayi copy NAHI banti

Yeh sabse badi galti hai. Dekho:

```java
Student s1 = new Student();
s1.age = 20;

Student s2 = s1;       // ❌ naya object nahi bana!
s2.age = 99;

System.out.println(s1.age);   // 99 !!! (20 nahi)
```

**Kyun?** `Student s2 = s1;` mein sirf **address copy** hua. Dekho:

```
      STACK                      HEAP
 ┌──────────────┐        ┌───────────────────┐
 │ s1 = 0x4A10  │ ─────▶ │ Student (age = 99)│
 ├──────────────┤  ┌───▶ └───────────────────┘
 │ s2 = 0x4A10  │ ─┘
 └──────────────┘
```

Ek hi TV ke **do remote**. Ek remote se volume badhaya toh dono ko dikhega.

**Fix:** alag object chahiye toh `new Student()` dobara chalao (ya aage Copy Constructor seekhoge).

---

### ⚠️ Trap 3: Local variable ko default value nahi milti

Object ke andar ke variables (jaise `age`) ko Java khud default value deta hai. Par method ke andar likhe **local variable** ko nahi.

```java
public static void main(String[] args) {
    Student s1 = new Student();
    System.out.println(s1.age);   // ✅ 0 (object ka variable, default mila)

    int x;
    System.out.println(x);        // ❌ error: variable x might not have been initialized
}
```

**Fix:** local variable ko use se pehle value do: `int x = 0;`.

---

### ⚠️ Trap 4: Dono `s1` aur `s2` ko `null` kar do toh object kahan gaya?

```java
Student s1 = new Student();
s1 = null;    // ab koi remote is object se juda nahi
```
Ab us object tak koi pahunch nahi sakta. Java ka **Garbage Collector** use kuch der baad khud saaf kar deta hai. Tumhe `delete` jaisa kuch likhna nahi padta (C++ ki tarah).

---

## 6. Interview mein aise bolna

**Q1. Class aur Object mein farak?**
> Class ek logical blueprint ya user-defined data type hai jo state aur behaviour define karta hai, aur khud object ki memory allocate nahi karta. Object class ka runtime instance hota hai jo `new` keyword se banta hai aur Heap memory leta hai.

**Q2. OOP ne Procedural ko kyun replace kiya?**
> Procedural mein data aur functions alag hote hain, jisse data aasaani se corrupt ho sakta hai aur code scale karna mushkil hota hai. OOP data aur methods ko ek object mein bundle karta hai, jisse encapsulation, modularity, reusability aur maintenance aasaan hota hai.

**Q3. `Car c = new Car();` par memory mein kya hota hai?**
> Pehle reference variable `c` Stack par banta hai. Run time par `new` Heap mein Car object allocate karta hai aur fields ko default values deta hai. Phir constructor chalta hai aur Heap address `c` mein assign ho jaata hai.

**Q4. Kya ek `.java` file mein multiple classes ho sakti hain? Kitni `public`?**
> Haan, multiple classes ho sakti hain aur har class ke liye alag `.class` file banti hai. Par ek top-level `public` class hi ho sakti hai, aur file ka naam usi ke naam par hona chahiye.

**Q5. Compile time aur Run time mein farak?**
> Compile time par `javac` syntax aur types check karke bytecode banata hai. Run time par JVM bytecode chalata hai, `new` se Heap mein objects banata hai, methods Stack par chalte hain, aur Garbage Collector memory saaf karta hai.

---

## 7. Khud karke dekho (practice)

**Q1.** `Car` class banao: `brand` (String), `speed` (int), aur `drive()` method jo `brand + " is driving at " + speed` print kare. `Main` mein 2 alag Car objects banao.

**Q2. Output kya aayega, aur kyun?**
```java
Car c1 = new Car();
c1.speed = 50;
Car c2 = c1;
c2.speed = 120;
System.out.println(c1.speed);
```

**Q3.** Yeh code kaunsa error dega? Compile time ya Run time?
```java
Car c = null;
c.speed = 10;
```

**Q4.** Yeh error kyun aaya aur kaise theek karoge?
```
error: class Car is public, should be declared in a file named Car.java
```
(File ka naam `Main.java` hai aur dono classes `public` hain.)

**Q5.** `Car c; c.drive();` yeh kyun nahi chalega? Do line mein likho.

---

## ⚡ 1-Page Revision

- **Problem:** data bikhra tha → **Solution:** data + kaam ek **Object** mein.
- **Class** = naksha (data type), **Object** = asli ghar (Heap mein).
- **Object ke 2 hisse:** State (variables) + Behaviour (methods).
- `Student s1 = new Student();` → `s1` Stack ka **remote**, `new` Heap mein **TV** banata hai, `()` constructor chalata hai.
- **Default values:** `0`, `0.0`, `false`, `null` (sirf object ke andar ke variables ko).
- **Naming:** Class `PascalCase`, variable/method `camelCase`. Java case-sensitive hai.
- **File rule:** ek `public class`, file ka naam usi ke jaisa, `java` se wohi chalao jisme `main` hai.
- **Traps:**
  1. `Student s1;` ≠ object. `null` par use → `NullPointerException`.
  2. `s2 = s1` ≠ copy. Dono ek hi object ke remote.
  3. Local variable ko default value nahi milti.
  4. Method ko class ke naam se nahi, **object se** bulao (non-static ho toh).
- **Agla topic:** Constructors. Abhi hum `s1.name = ...` karke ek-ek value daal rahe hain. Constructor se object banate hi values bhar sakte hain.
