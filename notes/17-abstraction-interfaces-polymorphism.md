# 17. Abstraction, Abstract Class, Interface aur Polymorphism

> **Bhai, pehle yeh sun:**
> Is lecture ke saath OOPs ke **chaaron pillars** poore ho jaate hain: Encapsulation (16), Inheritance (16), **Abstraction** aur **Polymorphism** (aaj). Interview ka bahut bada hissa yahin se aata hai, aur Spring Boot ka poora design (Service interfaces, Dependency Injection) isi par khada hai.
>
> Acchi baat: aaj jo bhi seekhoge, usme pichhle lectures ke kaafi tukde wapas aayenge. Maine jahan jodna tha, jod diya hai.
>
> `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Problem: bahar walon ko andar ki jhanjhat kyun dikhayein?
        ↓
1. Abstraction              → "kya karta hai" dikhao, "kaise karta hai" chhupao
        ↓
2. Abstract Class           → thoda kaam khud, thoda Child par chhodo
        ↓
3. Interface                → poora contract: "yeh methods dene hi padenge"
        ↓
4. Abstract Class vs Interface (sabse zyada poochha jaane wala table)
        ↓
5. Abstraction vs Encapsulation (lecture 16 se farak)
        ↓
6. Polymorphism             → ek naam, kai roop (overloading + overriding)
        ↓
7. Parent p = new Child()   → remote aur TV ka khel
        ↓
8. Traps → Interview → Practice
```

---

## 1. Abstraction: "kya" dikhao, "kaise" chhupao

Car chalate waqt tum **brake pedal** dabate ho. Andar brake fluid, disc, pads kaise kaam karte hain, yeh tumhe dekhna nahi padta. ATM mein tum **"Withdraw"** dabate ho. Bank ka network, verification, balance update tumhe nahi dikhta.

> **Abstraction = sirf zaroori cheez dikhao, andar ki complexity chhupa do.**

| Level | Matlab | Example |
|---|---|---|
| **Low-level** | Andar ke asli steps | Engine, gears, bank network verification |
| **High-level** | Bahar ka simple kaam | `brake()`, `withdrawCash()` |

**Code mein kaise?** Do tareeke: **Abstract Class** aur **Interface**.

---

## 2. Abstract Class: aadha kaam khud, aadha Child par

Maan lo `Vehicle` Parent hai. `stop()` sab gaadiyon ke liye same hai, par `start()` har gaadi ka alag (Car push button se, Bike kick se). Toh `start()` ki body Parent mein likhna bekaar hai.

```java
abstract class Vehicle {
    int speed;

    Vehicle(int speed) {                 // ✅ constructor allowed
        this.speed = speed;
    }

    abstract void start();               // body nahi: Child ko likhna hi padega

    void stop() {                        // normal (concrete) method: shared kaam
        System.out.println("Vehicle stopped");
    }
}

class Car extends Vehicle {
    Car() { super(80); }

    @Override
    void start() { System.out.println("Car starts with push button"); }
}

class Bike extends Vehicle {
    Bike() { super(50); }

    @Override
    void start() { System.out.println("Bike starts with kick"); }
}
```

```java
public class Main {
    public static void main(String[] args) {
        Vehicle v1 = new Car();
        Vehicle v2 = new Bike();
        v1.start();     // Car starts with push button
        v2.start();     // Bike starts with kick
        v1.stop();      // Vehicle stopped
    }
}
```

**Rules:**
1. `abstract method` ki **body nahi** hoti (`;` se khatam).
2. Class mein ek bhi abstract method hai toh class bhi `abstract` honi chahiye.
3. **`new Vehicle()` ❌**, kyunki naksha adhura hai.
4. Child ko **saare abstract methods likhne hi padenge**, ya Child khud bhi `abstract` ho.
5. Abstract class mein **constructor, instance variables, normal methods** sab ho sakte hain.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (object banana):**
> ```java
> Vehicle v = new Vehicle();   // ❌
> ```
> ```
> error: Vehicle is abstract; cannot be instantiated
> ```
> **Fix:** Concrete Child ka object banao, **par reference Parent ka rakh sakte ho**: `Vehicle v = new Car();` ✅

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (method likhna bhool gaye):**
> ```java
> class Truck extends Vehicle { }     // start() likha hi nahi
> ```
> ```
> error: Truck is not abstract and does not override abstract method start() in Vehicle
> ```
> **Fix:** `start()` likho, ya `Truck` ko bhi `abstract` kar do.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (galat combination):**
> `abstract` ko `final`, `private`, `static` ke saath nahi laga sakte (`illegal combination of modifiers`). Soch lo kyun: `abstract` ka matlab "Child likhega", par `final` kehta hai "koi override nahi karega", aur `private` Child ko dikhta hi nahi. Teeno `abstract` se ladte hain.

**Ab sawaal aaya:** agar mujhe **poora** contract chahiye (ek bhi body nahi) aur woh bhi aisa jo **kai alag classes** follow kar sakein?

---

## 3. Interface: poora contract

> **Interface = ek contract. "Jo class mujhe `implements` karegi, use yeh saare methods dene hi padenge."**

Tumhare Razorpay billing wale kaam se socho: aaj Razorpay hai, kal Stripe bhi aa sakta hai. Baaki code ko bas itna pata hona chahiye ki "ek payment gateway hai jo `pay()` kar sakta hai."

```java
interface PaymentGateway {
    int MAX_LIMIT = 100_000;           // apne aap: public static final

    void pay(double amount);           // apne aap: public abstract

    default void log() {               // Java 8+: body wala method (optional)
        System.out.println("Payment logged");
    }
}

class Razorpay implements PaymentGateway {
    @Override
    public void pay(double amount) {   // 'public' likhna zaroori hai
        System.out.println("Paid via Razorpay: " + amount);
    }
}

class Stripe implements PaymentGateway {
    @Override
    public void pay(double amount) {
        System.out.println("Paid via Stripe: " + amount);
    }
}
```

```java
PaymentGateway g = new Razorpay();
g.pay(500);       // Paid via Razorpay: 500.0
g.log();          // Payment logged

g = new Stripe();
g.pay(500);       // Paid via Stripe: 500.0
```
`g` ka type same rakha, andar ka gateway badal diya. Baaki code ko kuch badalna nahi pada. Isi ko **loose coupling** kehte hain, aur Spring Boot isi par chalta hai.

### Interface ke rules
- Variables apne aap **`public static final`** (constants).
- Methods apne aap **`public abstract`**. (Java 8+: `default` aur `static` methods bhi body ke saath. Java 9+: `private` helper methods.)
- **Constructor nahi** hota.
- **Multiple `implements` ✅:** `class Service implements Auth, Billing, Logging`.
- Interface doosre interfaces ko `extends` kar sakta hai (kai ko bhi).
- Ek saath: `class X extends Y implements A, B` (pehle `extends`, phir `implements`).

### Lecture 16 ka Diamond Problem yaad hai?
Interfaces mein multiple inheritance isliye chalta hai ki unme (traditionally) body hi nahi hoti, toh "kaunsa chalaun" ka sawaal nahi uthta. Agar do interfaces ke `default` methods clash karein, toh **class ko khud override karke** batana padta hai ki kaunsa chalana hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (`public` bhoolna):**
> ```java
> class Razorpay implements PaymentGateway {
>     void pay(double amount) { }     // ❌ public nahi likha
> }
> ```
> ```
> error: pay(double) in Razorpay cannot implement pay(double) in PaymentGateway
>   attempting to assign weaker access privileges; was public
> ```
> Interface ka method `public` hai, toh implement karte waqt bhi `public` hi likhna padega (access kam nahi kar sakte).

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (constant badalna):**
> ```java
> PaymentGateway.MAX_LIMIT = 50;      // ❌
> ```
> ```
> error: cannot assign a value to final variable MAX_LIMIT
> ```

---

## 4. Abstract Class vs Interface (interview ka sabse bada table)

| | Abstract Class | Interface |
|---|---|---|
| **Keyword** | `extends` (sirf **ek**) | `implements` (**kai**) |
| **Methods** | Abstract + normal dono | `public abstract` (+ `default`, `static` Java 8+) |
| **Variables** | Normal instance + static + final | Sirf `public static final` constants |
| **Constructor** | ✅ haan | ❌ nahi |
| **Rishta** | **IS-A** (Dog IS-A Animal), shared state/code | **CAN-DO** (Razorpay CAN-DO pay) |
| **Kab use karein** | Related classes ka common code aur data hai | Alag-alag classes ko ek contract follow karwana hai |

**Ek line mein faisla:** shared **data + code** chahiye → Abstract Class. Sirf **capability/contract** chahiye (ya multiple chahiye) → Interface.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (interview ka favourite sawaal):**
> *"Abstract class mein constructor kyun, jab uska object ban hi nahi sakta?"*
> Galat jawab: "nahi hota." **Sahi:** `new Car()` karne par `Car()` ki pehli line `super(80)` Parent `Vehicle` ka constructor chalati hai, aur woh Parent ke fields (`speed`) initialize karta hai (lecture 16 ka "pehle Parent, phir Child"). Constructor object banane ke liye nahi, **Parent ka hissa tayyar karne** ke liye hai.

---

## 5. Abstraction vs Encapsulation (lecture 16 ke saath mix mat karna)

| | Abstraction | Encapsulation |
|---|---|---|
| **Kya chhupata hai** | **Complexity** (kaise kaam hota hai) | **Data** (fields ko galat badlav se bachata hai) |
| **Level** | Design: "kya expose karun?" | Implementation: "data kaise surakshit rakhun?" |
| **Kaise** | Abstract class, Interface | `private` fields + getters/setters |
| **Example** | ATM ka "Withdraw" button | `private balance` + `deposit()` mein check |

**Yaad rakhne ka tareeka:** Abstraction = **kya dikhana hai** (parda). Encapsulation = **data ka tala**.

**Ab sawaal aaya:** Razorpay aur Stripe dono ka `pay()` alag chalta hai, par bulate hum ek hi naam se hain. Isi ko kehte hain polymorphism.

---

## 6. Polymorphism: ek naam, kai roop

> **Poly = kai, morph = roop.** Ek hi naam ka method, situation ke hisaab se alag kaam kare.

### A. Static / Compile-Time = Method Overloading (lecture 11)
Ek hi class mein same naam, alag parameters. **Compiler arguments dekh ke compile time par** tay kar leta hai kaunsa chalega.

### B. Dynamic / Run-Time = Method Overriding
Child, Parent ke method ko **bilkul same signature** ke saath dobara likhta hai. **JVM runtime par** tay karta hai ki kaunsa chalega.

### Overloading vs Overriding

| | Overloading | Overriding |
|---|---|---|
| **Kahan** | Ek hi class mein | Parent-Child ke beech |
| **Signature** | Parameters **alag** | **Bilkul same** |
| **Faisla kab** | Compile time (arguments se) | Run time (asli object se) |
| **Access** | Kuch bhi | Parent se **kam nahi** (wide ya barabar) |
| **`static` / `private` / `final`** | `static` overload ho sakta hai | ❌ override nahi hote |

### `@Override` ko hamesha likho
```java
class Car extends Vehicle {
    @Override
    void strat() { }          // spelling galat
}
```
```
error: method does not override or implement a method from a supertype
```
`@Override` ke bina yeh chupchap ek **naya method** ban jaata, aur tumhe pata bhi nahi chalta ki asli `start()` override hi nahi hua.

---

## 7. `Parent p = new Child();`: remote aur TV

Lecture 12 ka **remote aur TV** yaad hai? Ab uska doosra pehlu:

```java
Vehicle v = new Car();
```
- **`Vehicle`** = **remote ka type** (is remote mein kaunse buttons hain).
- **`Car`** = **asli TV** (button dabane par TV kya karegi).

**Do rules (yeh poora polymorphism hai):**

| Sawaal | Kaun decide karta hai |
|---|---|
| Kaunsa method **call ho sakta hai**? (compiler check) | **Reference type** (`Vehicle`, remote ke buttons) |
| Kaunsa **version chalega**? (runtime) | **Asli object** (`Car`, TV) |

```java
Vehicle v = new Car();
v.start();      // ✅ Vehicle mein hai. Chalega Car ka start()
v.acOn();       // ❌ Vehicle ke remote mein yeh button hi nahi hai
```
```
error: cannot find symbol
  symbol:   method acOn()
  location: variable v of type Vehicle
```
`Car` mein `acOn()` hai toh bhi, kyunki remote (`Vehicle`) ko woh button pata hi nahi.

**Ek loop mein sabka alag kaam (polymorphism ka asli fayda):**
```java
Vehicle[] arr = { new Car(), new Bike(), new Car() };
for (Vehicle v : arr) {
    v.start();         // har ek apna start() chalata hai
}
```
Ek hi `v.start()` likha, aur har object ne apna kaam kiya. Naya vehicle add karo toh yeh loop badalna nahi padega.

> **Lecture 14 ka connect:** Remote (reference) ka type compile time par pata hota hai. Asli object Heap mein runtime par pata chalta hai. Isliye overloading compile time par aur overriding runtime par tay hoti hai.

---

## 8. Traps (jahan galti hoti hai)

### ⚠️ Trap 1: `static` method ka "override" nahi hota (Method Hiding)

```java
class Parent { static void hello() { System.out.println("Parent"); } }
class Child extends Parent { static void hello() { System.out.println("Child"); } }

Parent p = new Child();
p.hello();       // Parent !
```
`static` ka faisla **compile time par reference type** se hota hai (`Parent`), object se nahi. Isko **Method Hiding** kehte hain. (Lecture 15 mein yeh aaya tha, ab poora maza samjha.)

### ⚠️ Trap 2: Variables bhi override nahi hote (sirf methods)

```java
class Animal { String color = "Brown"; }
class Dog extends Animal { String color = "Black"; }

Animal a = new Dog();
System.out.println(a.color);     // Brown  (Black nahi!)
```
**Polymorphism sirf instance methods par chalta hai.** Variable ka faisla reference type (`Animal`) se hota hai. (Lecture 16 ke `Q7` wala sawaal yahi tha.)

### ⚠️ Trap 3: `final` aur `private` override nahi hote
- `final` method override karne par **compile error**.
- `private` method Child ko dikhta hi nahi, toh Child mein same naam ka method likha toh woh **naya alag method** hai (override nahi).

### ⚠️ Trap 4: Override mein access kam karna
Parent mein `public void pay()` aur Child mein `void pay()` (ya `protected`) → `attempting to assign weaker access privileges; was public`. Override mein access **barabar ya zyada** hona chahiye.

### ⚠️ Trap 5: Interface ya abstract ka seedha object
`new PaymentGateway()` → `PaymentGateway is abstract; cannot be instantiated`. Hamesha concrete class: `PaymentGateway g = new Razorpay();`.

### ⚠️ Trap 6: "Abstract class mein abstract method hona hi chahiye"? Nahi
Abstract class mein **ek bhi abstract method na ho** toh bhi chalta hai (sirf object banana rok dene ke liye). Par ulta rule pakka hai: **abstract method hai toh class abstract honi hi chahiye.**

---

## 9. Interview mein aise bolna

**Q1. Abstract Class aur Interface mein farak, aur kab kya?**
> Abstract class tab jab classes ka IS-A rishta ho aur common state, constructor ya shared code chahiye. Interface tab jab alag-alag classes ko ek CAN-DO contract follow karwana ho, ya multiple inheritance chahiye. Ek class sirf ek abstract class extend kar sakti hai, par kai interfaces implement kar sakti hai.

**Q2. Abstraction aur Encapsulation mein farak?**
> Abstraction implementation ki complexity chhupata hai aur sirf zaroori operations dikhata hai, design level par abstract classes aur interfaces se. Encapsulation data ko `private` fields se chhupata hai aur validated getters/setters se controlled access deta hai, implementation level par.

**Q3. Static aur Dynamic Polymorphism samjhao.**
> Static polymorphism method overloading hai: compiler compile time par parameters dekh kar method chunta hai. Dynamic polymorphism method overriding hai: jab Parent reference Child object ko pakadta hai (`Parent p = new Child()`), JVM runtime par Heap ke asli object ke hisaab se overridden method chalata hai.

**Q4. Abstract class mein constructor kyun, jab object nahi ban sakta?**
> Subclass ka object banne par subclass ka constructor `super()` se abstract class ka constructor chalata hai, jisse inherited parent fields initialize hote hain.

**Q5. Kya `private`, `static` ya `final` methods override ho sakte hain?**
> Nahi. `private` Child ko dikhta hi nahi. `final` override par compile error deta hai. `static` class se belong karta hai, toh Child mein wahi static method likhna Method Hiding hai aur compile time par reference type se resolve hota hai.

**Q6. `Parent p = new Child(); p.childOnlyMethod();` kyun fail hota hai?**
> Compiler reference type (`Parent`) ke hisaab se check karta hai ki kaunse methods callable hain. `childOnlyMethod()` Parent mein nahi hai, toh compile error aata hai, chahe asli object Child ka ho.

---

## 10. Khud karke dekho (practice)

**Q1.** `Shape` abstract class banao (`abstract double area();`). `Circle` aur `Rectangle` banao. `Shape[]` array mein dono daalke loop se `area()` print karo.

**Q2. Error batao aur theek karo:**
```java
abstract class A { abstract void show(); }
class B extends A { }
```

**Q3.** `interface Payable { void pay(double amt); }` banao, `UPI` aur `Card` classes isko implement karein. `Payable p = new UPI();` se `pay(100)` bulao. Phir `p = new Card();` karke dobara.

**Q4. Output batao:**
```java
class P { void show() { System.out.println("P"); } }
class C extends P { void show() { System.out.println("C"); } void only() { } }
P p = new C();
p.show();
p.only();
```

**Q5. Output batao:**
```java
class A { String name = "A"; }
class B extends A { String name = "B"; }
A obj = new B();
System.out.println(obj.name);
```

**Q6. Yeh kyun nahi chalega?**
```java
interface I { void go(); }
class X implements I { void go() { } }
```

**Q7.** `abstract final void run();` kyun galat hai? Ek line mein likho.

**Q8.** Apne shabdon mein 2 line: Abstraction aur Encapsulation mein kya farak hai?

---

## ⚡ 1-Page Revision

- **Abstraction** = "kya" dikhao, "kaise" chhupao. Tareeke: **Abstract Class** aur **Interface**.
- **Abstract class:** `abstract` method (body nahi) + normal methods + **constructor** + variables. `new` ❌. Child saare abstract methods likhe, ya khud abstract ho. Ek hi `extends`.
- **Interface:** contract. Variables `public static final`, methods `public abstract` (+ `default`/`static`). **Constructor nahi.** **Multiple `implements` ✅.** Implement karte waqt **`public`** likho.
- **Abstract class = IS-A + shared code. Interface = CAN-DO contract.**
- **Abstraction** = design level (kya dikhana hai). **Encapsulation** = `private` + getters/setters (data ka tala).
- **Polymorphism:** Overloading (compile time, ek class, alag params) vs **Overriding** (run time, Parent-Child, same signature, access kam nahi, `@Override` lagao).
- **`Parent p = new Child();`:** reference type decide karta hai **kya call ho sakta hai**; asli object decide karta hai **kaunsa version chalega**. Child-only method ❌ (`cannot find symbol`).
- **Override nahi hote:** `static` (Method Hiding), `final`, `private`, aur **variables**.
- **Abstract ke saath ❌:** `final`, `private`, `static`.
- Abstract class mein constructor kyun: `super()` se Parent ka hissa initialize karne ke liye.
- **Lecture 18 (aage):** course ke order se dekh lena, tab bhej dena, usi style mein bana dunga.
