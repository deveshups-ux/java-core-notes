# 13. Constructors, `this` aur Constructor Chaining

> **Bhai, pehle yeh sun:**
> Pichle lecture mein humne object banaya aur phir ek-ek line mein uski values daali (`s1.name = ...`, `s1.age = ...`). Yeh lecture isi dikkat ka **solution** hai. Aur Spring Boot mein jo POJO / Dependency Injection aayega, uski jad yahi hai.
>
> `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna. Wahan galti hone se pehle hi tumhe bata raha hoon.

---

## 🗺️ Raasta (kahani ek line mein)

```
Object banaya, par values ek-ek karke daalni pad rahi thi (lecture 12)
        ↓
Chahiye: object bante hi values bhar jaayein        →  CONSTRUCTOR
        ↓
Values dene wale constructor mein naam same ho gaye →  this keyword
        ↓
Alag-alag tareeke se object banana chahte hain      →  Constructor Overloading
        ↓
Overloading mein code repeat ho raha hai            →  Constructor Chaining (this(...))
        ↓
Rules todne par kya error aata hai                  →  Traps
```

---

## 1. Pehle problem: object banane ke baad values ek-ek karke?

Lecture 12 ka code yaad karo:

```java
Student s1 = new Student();
s1.name = "Aditya";
s1.age = 28;
s1.rollNo = 101;
s1.college = "IIT G";
```

**Dikkatein:**
- 100 students banane hain toh yeh 5-5 lines 100 baar.
- Koi ek line likhna bhool gaya toh `name = null` ya `age = 0` reh jayega, aur program chalta rahega (silent bug).

**Chahiye:** `new` likhte hi object **pehle se bhara hua** mile.

Isi kaam ke liye Java mein **Constructor** hota hai.

### Pehle ek chhota recap (default values)
Jab `new Student()` chalta hai tab Heap mein object ke variables ko Java khud default values deta hai: `0`, `0.0`, `false`, `null`. Par method ke andar ke **local variables** ko kuch nahi milta, unko khud value deni padti hai.

---

## 2. Constructor kya hota hai?

> **Constructor = ek special block jo `new` likhte hi object banne ke time apne aap, ek baar chalta hai, aur object ko initialize karta hai.**

```java
class Student {
    String name;
    int age;

    Student() {            // constructor
        name = "Aditya";
        age = 28;
    }
}

Student s1 = new Student();            // constructor yahin chal gaya
System.out.println(s1.name);           // Aditya (hamne khud kuch set nahi kiya)
```

Matlab ab `new` ek line mein object bhi bana deta hai aur bhar bhi deta hai.

### Constructor ke 5 rules (Golden rules)

| # | Rule | Kyun/Matlab |
|---|---|---|
| 1 | Naam **bilkul class ke naam jaisa** (case ke saath) | Java isi se pehchanta hai ki yeh constructor hai |
| 2 | **Koi return type nahi**, `void` bhi nahi | Constructor kuch "return" nahi karta, object khud banta hai |
| 3 | `static`, `final`, `abstract` **nahi** ho sakta | Yeh object ko initialize karta hai, class-level cheez nahi hai |
| 4 | `public`, `protected`, `private`, default sab allowed | `private` constructor Singleton pattern mein use hota hai |
| 5 | Sirf `new` se (ya `this(...)`/`super(...)` se) chalta hai | Alag se `s1.Student()` likh ke nahi bula sakte |

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (Trap: `void` laga diya):**
> ```java
> class Car {
>     String brand;
>     public void Car() { brand = "Honda"; }   // ❌ yeh constructor nahi, ek NORMAL method ban gaya
> }
>
> System.out.println(new Car().brand);          // null
> ```
> Java koi error nahi deta! Wo `void Car()` ko ek normal method maan leta hai, aur `new Car()` par kuch chalta hi nahi. Isliye `brand` `null` rehta hai.
> **Yaad rakho:** Constructor ke aage kuch nahi lagana. Na `void`, na `int`.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (manual call):**
> ```java
> s1.Student();    // ❌ error. Constructor ko baad mein bulaya nahi jaata
> ```
> Constructor sirf object banne ke time chalta hai.

**Ab sawaal aaya:** abhi constructor mein "Aditya" fix likha hai. Har student ka naam alag hoga. Toh bahar se values kaise dein?

---

## 3. Parameterized Constructor (values bahar se do)

```java
class Student {
    String name;
    int age;
    int rollNo;
    String college;

    Student(String n, int a, int r, String c) {
        name = n;
        age = a;
        rollNo = r;
        college = c;
    }
}

Student s1 = new Student("Aditya", 28, 101, "IIT G");
Student s2 = new Student("Rohit", 28, 102, "IIT G");
```

Ek line mein poora object ready. Yahi hai real life ka tareeka.

Par ek cheez dekho: parameter ka naam `n`, `a`, `r`, `c` rakha. Asli code mein hum chahenge ki parameter ka naam bhi `name`, `age` ho (padhne mein saaf lagta hai). Tab kya hoga? Agle section mein.

---

## 4. `this` keyword (same naam ki problem ka solution)

Maan lo parameter ka naam bhi `name` rakh diya:

```java
Student(String name, int age) {
    name = name;      // ❌ yeh kya hua?
    age = age;
}
```

**Problem:** Java dekhta hai constructor ke andar `name` matlab **sabse paas wala** `name`, yaani parameter. Toh `name = name;` ka matlab hua "parameter apne aap ko hi assign ho gaya". Object ka asli `name` field koi chhoota hi nahi. Isko **Variable Shadowing** kehte hain.

**Dry-run karke dekho:**
```java
Student s1 = new Student("Aditya", 28);
System.out.println(s1.name);   // null !!
System.out.println(s1.age);    // 0 !!
```
Na error, na warning. Program chalta rahega par data galat.

### Solution: `this`
> **`this` = "yeh jo object abhi bana raha hai/chal raha hai, uska khud ka reference"**

```java
Student(String name, int age) {
    this.name = name;    // left: object ka field | right: parameter
    this.age = age;
}
```
Yahan `this.name` = "is object ka `name`" (Heap wala), aur seedha `name` = parameter.

**Yaad rakhne ka trick:** `this.name = name;` ko aise padho: **"mere object ka name = jo abhi mila hai woh name"**.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI:** Jab bhi parameter aur field ka naam same ho, left side pe **hamesha `this.`** lagao. Bhool gaye toh error nahi aayega, bas data `null`/`0` reh jayega. Yeh bug dhoondna sabse mushkil hota hai.

### `this` ke 3 uses (abhi ek hi dekha, baaki aage aayenge)
1. **`this.variable`:** field aur parameter ka naam same ho toh (abhi seekha).
2. **`this(...)`:** same class ka doosra constructor bulana (section 6 mein).
3. **`return this;`:** current object ko return karna (aage Builder pattern / method chaining mein kaam aayega).

**Ab sawaal aaya:** kabhi hum bina values ke bhi object banana chahte hain, kabhi sirf naam ke saath, kabhi poori values ke saath. Kya ek class mein kai constructors ho sakte hain?

---

## 5. Constructor Overloading (ek class, kai constructors)

Lecture 11 mein method overloading seekhi thi: same naam, alag parameters. Wahi rule constructors par bhi lagta hai.

```java
class Student {
    String name;
    int age;
    int rollNo;
    String college;

    // 1. No-arg constructor
    Student() {
        name = "Aditya";
        age = 28;
        rollNo = 101;
        college = "IIT G";
    }

    // 2. Parameterized constructor
    Student(String name, int age, int rollNo, String college) {
        this.name = name;
        this.age = age;
        this.rollNo = rollNo;
        this.college = college;
    }
}

Student a = new Student();                              // 1 wala chalega
Student b = new Student("Rohit", 28, 102, "IIT G");     // 2 wala chalega
```
Java arguments dekh ke tay karta hai kaunsa constructor chalana hai.

### Ek important sawaal: "Maine toh constructor likha hi nahi, phir bhi `new Student()` chal gaya?"

**Haan, kyunki Java ne tumhare liye banaya.**

> Agar tumne class mein **ek bhi constructor nahi likha**, toh compiler chupchap ek **Default No-Arg Constructor** (`Student() { super(); }`) jod deta hai. Isliye lecture 12 mein `new Student()` bina constructor ke chal raha tha.

Yehi baat agle trap ki jad hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (sabse badi galti, isko dhyan se padho):**
> Compiler default constructor **sirf tab** jodta hai jab class mein **zero** constructors hon. Jaise hi tumne koi bhi constructor likha, compiler apna wala **hata deta hai**.
> ```java
> class Car {
>     String brand;
>
>     Car(String brand) {         // tumne sirf yeh likha
>         this.brand = brand;
>     }
> }
>
> Car c = new Car();   // ❌ ab yeh chalega hi nahi
> ```
> **Error:**
> ```
> error: constructor Car in class Car cannot be applied to given types;
>   required: String
>   found:    no arguments
> ```
> **Matlab:** "tumne `Car(String)` likha, toh mujhe lagaa ki ab tum bina argument ke nahi banaoge, isliye maine apna wala hata diya."
>
> **Fix:** Bina arguments ka bhi chahiye toh khud likho:
> ```java
> Car() { }
> ```
> **Kab aati hai yeh dikkat:** Pehle bina constructor ke code chal raha tha. Phir tumne parameterized constructor add kiya. Ab purani jagah `new Car()` toot gaya. Jab bhi constructor add karo, ek baar poore code mein `new` search kar lo.

**Ab sawaal aaya:** upar ke code mein `Student()` mein bhi sab fields set ho rahe hain, aur parameterized mein bhi. Code repeat ho raha hai. Kya ek constructor, doosre ko bula nahi sakta?

---

## 6. Constructor Chaining: `this(...)` (repeat khatam)

```java
class Car {
    String brand;
    int speed;

    Car() {
        this("Generic", 60);               // doosre constructor ko bulaya
        System.out.println("Default Car ready");
    }

    Car(String brand, int speed) {
        this.brand = brand;
        this.speed = speed;
        System.out.println("Master constructor chala");
    }
}

Car c = new Car();
```

**Output:**
```
Master constructor chala
Default Car ready
```

**Dry-run (step by step):**
1. `new Car()` → `Car()` shuru hua.
2. Pehli line `this("Generic", 60)` → Java `Car(String, int)` par chala gaya.
3. `Car(String, int)` ne `brand = "Generic"`, `speed = 60` set kiya aur "Master constructor chala" print kiya.
4. Master khatam, wapas `Car()` mein aaye (lecture 11 ke call stack jaisa).
5. Ab `Car()` ki agli line chali: "Default Car ready".

**Fayda:** asli kaam (fields set karna) ek hi jagah (master constructor) mein likha, baaki constructors sirf default values ke saath usko bulate hain. Isko **DRY** (Don't Repeat Yourself) kehte hain.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (rule: `this(...)` pehli line pe):**
> Classic Java rule yeh hai ki `this(...)` constructor ki **sabse pehli statement** honi chahiye.
> ```java
> Car() {
>     System.out.println("Hi");
>     this("BMW", 100);       // ❌ error: call to this must be first statement in constructor
> }
> ```
> **Fix:** `this(...)` ko pehli line pe rakho.
> **Note:** Naye Java versions (25 aur upar) mein is rule mein thodi dheel di gayi hai (this(...) se pehle aise statements aa sakte hain jo object ke `this` ko touch nahi karte). Par exam, interview, aur purane Java version mein hamesha "pehli line" hi bolna aur likhna, aur seekhne ke time yahi rakho.
>
> **Kyun rule hai:** pehle object ka base state (chained constructor se) poora tayyar hona chahiye, phir baaki logic.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (cyclic chaining):**
> ```java
> Car()        { this(10); }
> Car(int a)   { this(); }    // ❌ A → B → A, kabhi khatam nahi
> ```
> **Error:** `recursive constructor invocation`. Compiler pehle hi pakad leta hai, runtime tak pahunchne nahi deta.
> **Fix:** chain hamesha ek taraf jaye: chhote constructor, bade (master) constructor ko bulayein. Wapas nahi.

---

## 7. Bonus: Heap bhar gaya toh?

Agar loop mein lagatar `new Student()` banate jao aur Heap mein jagah hi na bache, toh runtime par:
```
java.lang.OutOfMemoryError: Java heap space
```
Yeh `Error` hai, `Exception` nahi. (Lecture 12 mein `StackOverflowError` bhi `Error` tha: dono "memory khatam" wali baatein hain, ek Stack ki, ek Heap ki.)

---

## 8. Interview mein aise bolna

**Q1. Parameterized constructor likhne ke baad `new MyClass()` kya karega?**
> Compilation error. Compiler default no-arg constructor tabhi generate karta hai jab class mein koi bhi explicit constructor na ho. Parameterized constructor likhne ke baad agar `new MyClass()` chahiye toh no-arg constructor khud likhna padega.

**Q2. Constructor ka return type kyun nahi hota? `void` laga diya toh?**
> Constructor ka kaam naye object ko initialize karna hai, aur object ka reference `new` operator sambhalta hai, isliye return type nahi hota. `void ClassName()` likhne par compiler use normal method maan leta hai, toh woh `new` par automatically nahi chalega.

**Q3. `this` keyword kya hai aur uses?**
> `this` ek reference hai jo current object ko point karta hai. Uses: (1) field aur parameter ke naam ka conflict hatana (`this.name = name`), (2) constructor chaining `this(...)`, (3) current object ko pass ya return karna.

**Q4. `this(...)` ya `super(...)` pehli statement kyun?**
> Taaki current constructor ka logic chalne se pehle object ka base state (chained ya parent constructor se) poora initialize ho jaye.

**Q5. Kya constructor `private`, `static`, ya `final` ho sakta hai?**
> `private` ho sakta hai: bahar se `new` rok deta hai, Singleton pattern aur utility classes (jaise `Math`) mein use hota hai. `static` nahi ho sakta kyunki constructor instance initialize karta hai. `final` nahi ho sakta kyunki constructor inherit hi nahi hote, toh override ka sawaal hi nahi.

---

## 9. Khud karke dekho (practice)

**Q1.** `Book` class banao (`title`, `price`). Do constructors likho: ek no-arg (`"Unknown"`, `0`), aur ek parameterized `this.` ke saath. `main` mein dono se object banao aur print karo.

**Q2. Output batao:**
```java
class A {
    A() { this(5); System.out.println("A()"); }
    A(int x) { System.out.println("A(int) " + x); }
}
new A();
```

**Q3. Yeh code kya print karega aur kyun?**
```java
class P {
    String name;
    P(String name) { name = name; }
}
System.out.println(new P("Devesh").name);
```

**Q4. Error batao aur theek karo:**
```java
class Car {
    Car(String brand) { }
}
Car c = new Car();
```

**Q5.** Yeh kyun nahi chalega? Do line mein likho:
```java
Car() {
    System.out.println("Hi");
    this("BMW", 100);
}
```

**Q6.** Kaunsa constructor hai aur kaunsa normal method?
```java
public void Dog() { }
public Dog() { }
```

---

## ⚡ 1-Page Revision

- **Problem:** `new` ke baad values ek-ek karke daalna → **Solution: Constructor**.
- **Constructor** = `new` par apne aap ek baar chalne wala special block. Naam = class ka naam, **return type nahi (void bhi nahi)**, `static/final/abstract` nahi.
- **Default constructor:** compiler tabhi deta hai jab class mein **zero** constructors hon.
- **Parameterized constructor likha → default gaya.** `new Car()` chahiye toh `Car() {}` khud likho.
- **Constructor Overloading:** same naam, alag parameters (method overloading jaisa).
- **`this`** = current object ka reference. Parameter aur field same naam → `this.name = name;`. Bhoolne par `null`/`0` (silent bug).
- **`this(...)`** = same class ka doosra constructor. Classic rule: **pehli line**, aur chain **cyclic nahi** honi chahiye.
- **Traps:**
  1. Parameterized constructor ke baad `new Car()` toot jaata hai.
  2. Constructor ke aage `void` → normal method ban jaata hai.
  3. `this.` bhool gaye → fields `null`/`0`.
  4. `this(...)` pehli line pe nahi → error. Cyclic chaining → `recursive constructor invocation`.
  5. `s1.Student()` se manual call nahi hota.
- **Heap full** → `OutOfMemoryError: Java heap space` (yeh `Error` hai).
- **Agla topic:** Object ka memory mein size, method call aur `static`/`final`/blocks (lecture 14-15).
