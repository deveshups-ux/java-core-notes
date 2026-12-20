# 13. Constructors, `this` Keyword, Overloading & Constructor Chaining

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is lecture mein object ko `new` ke time par hi initialize karne ka tareeka — **Constructors** — sikhaya gaya hai (Default vs Parameterized, Rules, Overloading), saath hi **`this` keyword** aur **Constructor Chaining (`this(...)`)**.  
> **Tumhe kya karna hai:** Ye lecture OOPs aur Spring Boot (dependency injection / POJOs) ki jaan hai! Khas kar **`this.name = name`**, **default constructor gayab hone wala rule**, aur **`this(...)` chaining** ko khud code karke dekhna.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Default Values:** Instance vars (Heap) ko auto values (`0`, `0.0`, `false`, `null`) milti hain; Local vars (Stack) ko **nahi** miltin.
* **Constructor Kya Hai:** Special code block jo `new ClassName()` likhte hi **automatically once** run hota hai object initialize karne ke liye.
* **5 Constructor Rules:** (1) Naam **exact class naam** jaisa, (2) **No return type** (`void` bhi nahi!), (3) `static`/`final`/`abstract` ❌ nahi ho sakte, (4) `private`/`public` allowed (`private` = Singleton), (5) Sirf `new` ya `this(...)`/`super(...)` se call hota hai — `obj.Car()` manual call ❌ **not allowed!**
* **Types:**
  * **Compiler Default:** Jab class mein **ek bhi constructor na ho**, tab compiler `Car() {}` khud daalta hai.
  * **Parameterized:** `Car(String b, int s)` — values pass karke object banana.
  * **Overloading:** Same class mein multiple constructors with different parameters.
* **`this` Keyword:** Current Heap object ka reference (`this.brand = brand` parameter shadowing hatata hai; `this(...)` chaining karta hai).
* **Constructor Chaining (`this(...)`):** Ek constructor se doosre ko call karna (DRY code). **Strict Rule:** `this(...)` constructor ki **FIRST line** honi chahiye, aur cyclic chain (`A -> B -> A`) compile error deti hai!
* **#1 Killer Trap:** Ek baar **Parameterized Constructor** likh diya, to compiler apna Default `Car()` **hatata** hai — fir `new Car()` bina arguments ke fail ho jayega!

---

## 1. Default Values Recap (Instance vs Local)

* **Instance Variables (Class ke andar, Heap par):** Object bante hi default milta hai $\rightarrow$ `0` (numbers), `0.0` (float/double), `false` (boolean), `'\u0000'` (char), `null` (Strings/Objects).
* **Local Variables (Method ke andar, Stack par):** Koi default value **nahi** milti — use karne se pehle value dena mandatory hai.

---

## 2. Constructors & Golden Rules

Har baar `c1.brand = ...; c1.speed = ...;` alag-alag lines mein likhne ke bajaye, object bante hi (`new` ke time) values set karne ke liye **Constructor** use hota hai.

### 5 Rules of Constructor:
1. Constructor ka naam **100% Class ke naam** jaisa hona chahiye (`Car` class $\rightarrow$ `Car()`).
2. **Koi Return Type nahi hota** — `void` bhi nahi likh sakte!
3. **`static`, `final`, ya `abstract` nahi** ho sakta.
4. Access modifiers (`public`, `protected`, `private`, default) allowed hain (`private` constructor Singleton design pattern mein use hota hai).
5. Object create hone par **automatically ek baar** chalta hai.

---

## 3. Types of Constructors & Overloading (Exact Class PDF Example!)

```java
class Student {
    String name;
    int age;
    int rollNo;
    String college;

    // 1. User-defined No-Arg Constructor
    Student() {
        name = "Aditya";
        age = 28;
        rollNo = 101;
        college = "IIT G";
    }

    // 2. Parameterized Constructor (Overloaded! Note: String c, board typo 'int c' nahi)
    Student(String name, int age, int rollNo, String college) {
        this.name = name;
        this.age = age;
        this.rollNo = rollNo;
        this.college = college;
    }
}
```
* **Constructor is Mandatory:** Har Java class ke paas kam se kam ek constructor hona zaroori hai — agar tum koi bhi nahi likhte, to `javac` chupchap **Default No-Arg Constructor** (`Student() { super(); }`) add kar deta hai!
* **Constructor Overloading:** Ek hi class mein alag-alag parameter lists wale multiple constructors (`new Student()` aur `new Student("Aditya", 28, 101, "IIT G")` dono chal sakte hain!).

---

## 4. `this` Keyword (Current Object Ka Reference)

Jab constructor ke parameter ka naam aur class ke instance variable ka naam **exact same** ho (`name`, `age`), to `name = name;` likhne par dono local variable ko hi point karte hain (**Shadowing Problem**)!

**Solution:** **`this`** hamesha **current calling Heap object** ko point karta hai:

```java
class Student {
    String name;
    int age;

    Student(String name, int age) {
        this.name = name; // Left: Heap instance field | Right: Local parameter
        this.age = age;
    }
}
```

### `this` Ke 3 Main Uses:
1. **`this.variable` / `this.method()`:** Instance variables aur parameters ka naam same hone par conflict solve karna.
2. **`this(...)`:** Same class ke doosre constructor ko call karna (**Constructor Chaining**).
3. **`return this;`:** Current object ko return karna (Method Chaining / Builder pattern mein use hota hai).

---

## 5. Constructor Chaining (`this(...)`) & Manual Call

Ek constructor se same class ke doosre constructor ko call karne ko **Constructor Chaining** kehte hain — taaki common initialization code repeat na ho:

```java
class Car {
    String brand;
    int speed;

    Car() {
        this("Generic", 60); // Calls 2-arg constructor (MUST be Line 1!)
        System.out.println("Default Car ready");
    }

    Car(String brand, int speed) {
        this.brand = brand;
        this.speed = speed;
    }
}
```
* **Strict Rule:** `this(...)` hamesha constructor ke andar **pehli statement** honi chahiye (warna compile error: `call to this must be first statement in constructor`).
* **Can we call Constructor manually (`s1.Student(...)`)?**  
  **Nahi!** Constructor normal method nahi hai — aap `s1.Student(...)` likh kar dobara run nahi kar sakte. Constructor sirf object creation (`new Student()`) ke waqt (ya chaining mein `this(...)` / `super(...)` se) hi call hota hai.

> 🔥 **Bonus Runtime Note (Heap Full — Class PDF Page 4):**  
> Agar loop mein lagatar `new Student()` banate raho aur Heap memory bhar jaye (enough space na bache), to runtime par JVM **`java.lang.OutOfMemoryError: Java heap space`** throw karti hai! *(Technically ye ek `Error` hai, checked `Exception` nahi).*

---

## 6. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Default constructor removal, `this(...)` placement, aur cyclic chaining compile time par hi check karta hai.
* **Runtime / Silent Logic Trap:** `void` lagane se constructor normal method ban jaata hai aur `this` bhoolne se fields `null` reh jaati hain.

### ⚠️ Trap 1: Parameterized Constructor Likhne Ke Baad `new Car()` Fail! (Gatekeeper Trap)
* **Kya hota hai:** Java compiler apna Default No-Arg Constructor sirf tabhi add karta hai jab class mein **zero** constructors hon. Jaise hi tumne `Car(String brand)` likha, compiler default `Car()` banana band kar deta hai!
* **Nateeja:** `new Car()` likhne par Gatekeeper turant compile error dega (`constructor Car in class Car cannot be applied to given types`).
```java
class Car {
    Car(String brand) {}
}
// Car c = new Car(); // ❌ Gatekeeper Error! Default constructor ab exist nahi karta!
```
* **Fix:** Agar bina arguments ke `new Car()` bhi chahiye, to khud `Car() {}` explicitly likho.

### ⚠️ Trap 2: Galti Se Constructor Ke Aage `void` Likh Dena! (Silent Logic Trap)
* **Kya hota hai:** Constructor ke aage return type (`void` bhi) nahi hota. Agar tum `public void Car()` likh doge, to Gatekeeper ise error nahi maanta — wo ise ek **normal method** maan leta hai!
* **Nateeja:** `new Car()` chalane par tumhara constructor logic **kabhi chalega hi nahi**, aur saari fields `null`/`0` reh jayengi!
```java
class Car {
    String brand;
    public void Car() { brand = "Honda"; } // ❌ Method ban gaya, constructor nahi!
}
// new Car().brand -> null!
```
* **Fix:** Constructor ke naam ke aage kabhi `void` ya koi return type mat lagao.

### ⚠️ Trap 3: `this` Bhoolne Se Values `null` / `0` Reh Jaati Hain (Silent Logic Trap)
* **Kya hota hai:** `Student(String name) { name = name; }` mein dono `name` local parameter ko hi point karte hain (Variable Shadowing) — object ka Heap field untouched reh jaata hai!
* **Nateeja:** Gatekeeper pass kar deta hai, par runtime par `s1.name` hamesha **`null`** print karta hai!
```java
Student(String name) {
    // name = name;      // ❌ Parameter khud ko hi assign hua -> this.name abhi bhi null!
    this.name = name;    // ✅ Heap field updated!
}
```
* **Fix:** Jab parameter aur field naam same hon, left side par hamesha **`this.field`** lagao.

### ⚠️ Trap 4: Recursive / Cyclic Constructor Chaining (Gatekeeper Trap)
* **Kya hota hai:** `Car()` `this(10)` ko call kare aur `Car(int)` wapas `this()` ko call kare!
* **Nateeja:** Runtime stack overflow hone se pehle hi Gatekeeper compile error dekar rok deta hai (`recursive constructor invocation`).
* **Fix:** Constructor chaining hamesha ek-tarfa (**acyclic**) rakho — chhote constructors bade master constructor ko call karein.

### ⚠️ Trap 5: `this(...)` Ko Second Line Par Rakhna (Gatekeeper Trap)
* **Kya hota hai:** Chained constructor pehle base initialization karta hai, isliye Java `this(...)` ko **Line 1** par hi allow karta hai.
* **Nateeja:** `System.out.println("Hi"); this("BMW", 100);` likhne par Gatekeeper compile error dega (`call to this must be first statement in constructor`).
* **Fix:** `this(...)` ko hamesha constructor ki sabse pehli line par rakho.

---

## 7. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What happens if you define a parameterized constructor in a class and then call `new MyClass()`?
* **Interviewer ko aise answer dena hai:**  
  > *"It causes a **compilation error**. The Java compiler only generates the default no-argument constructor if the class has **zero** explicitly defined constructors. Once you add a parameterized constructor, you must explicitly write a no-arg constructor if you still want `new MyClass()` to work."*

---

### Q2. Why doesn't a constructor have a return type in Java, and what if we add `void`?
* **Interviewer ko aise answer dena hai:**  
  > *"A constructor's sole job is to initialize a newly created object—its implicit 'return' is the reference to that new instance managed by the `new` operator, so declaring a return type isn't needed. If you accidentally write `void ClassName()`, the compiler treats it as a regular method, not a constructor, so it won't execute automatically on `new`."*

---

### Q3. What is the `this` keyword in Java, and what are its main uses?
* **Interviewer ko aise answer dena hai:**  
  > *"`this` is a reference variable inside an instance method or constructor that points to the **current calling object** on the Heap. Its primary uses are: (1) resolving naming conflicts between instance fields and local parameters (`this.name = name`), (2) **constructor chaining** via `this(...)`, and (3) passing or returning the current object reference."*

---

### Q4. Why must `this(...)` (or `super(...)`) be the first statement in a constructor?
* **Interviewer ko aise answer dena hai:**  
  > *"To guarantee that the object's base state (via a chained constructor or parent class constructor) is completely initialized before the current constructor executes any logic that depends on those fields."*

---

### Q5. Can a constructor be `private`, `static`, or `final`?
* **Interviewer ko aise answer dena hai:**  
  > *"Yes, a constructor can be **`private`**—which prevents outside classes from calling `new` directly and is famously used in the **Singleton Design Pattern** and utility classes (like `Math`). However, constructors **cannot be `static`** (they initialize instance objects, not class-level state) and **cannot be `final`** (constructors are never inherited, so overriding them isn't possible anyway)."*
