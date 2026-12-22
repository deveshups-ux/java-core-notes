# 16. Encapsulation, Access Modifiers, Packages aur Inheritance (`super`)

> **Bhai, pehle yeh sun:**
> Is lecture se tum "Java likhne wale" se "Java mein **design** karne wale" ban rahe ho. Yahan jo bhi seekhoge (`private` fields, packages, `extends`, `super`), wahi tumhe Spring Boot ki har file mein dikhega.
>
> Ek achhi baat: iske zyada tar parts tum pichhle lectures se jod ke samajh jaoge. Maine jahan-jahan jodna tha, jod diya hai.
>
> `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Problem: koi bhi bahar se acc.balance = -5000 kar sakta hai
        ↓
1. Encapsulation         → fields ko private karo, public methods se controlled access
        ↓
2. Access Modifiers      → private / default / protected / public (kaun dekh sakta hai)
        ↓
3. Packages              → classes ko folders mein baanto (aur "kaun dekh sakta hai" ka ek aur level)
        ↓
4. Inheritance (extends) → ek class ka kaam doosri class dobara na likhna pade
        ↓
5. super                 → Parent ko bulane ka tareeka (this ka bhai)
        ↓
6. Traps
```

---

## 1. Encapsulation: data ko tijori mein rakho

Socho `BankAccount` ka `balance` `public` hai:

```java
class BankAccount {
    public double balance;
}

BankAccount acc = new BankAccount();
acc.balance = -5000;       // koi bhi, kahin se, kuch bhi daal sakta hai!
```
Na koi rok, na koi check. Lecture 12 mein bhi yeh dikkat bataayi thi ("data ki koi suraksha nahi").

**Solution: Encapsulation**
> Fields ko **`private`** rakho. Bahar walon ko **`public` methods** do, jinke andar tumhara **validation** ho.

```java
class BankAccount {
    private double balance;                 // 🔒 bahar se seedha access band

    public double getBalance() {            // getter: padhne ke liye
        return balance;
    }

    public void deposit(double amount) {    // controlled tareeka badalne ka
        if (amount > 0) {                   // ✅ validation
            this.balance += amount;
        }
    }
}
```

Ab bahar se:
```java
BankAccount acc = new BankAccount();
acc.deposit(1000);                  // ✅
System.out.println(acc.getBalance());   // 1000.0
acc.balance = -5000;                // ❌ compile error
```
**Error:**
```
error: balance has private access in BankAccount
```

**Tumhare backend ke experience se:** Yeh bilkul waisa hai jaise Mongoose schema mein validation lagana ya Express controller mein check karna ki data sahi hai, tabhi DB mein jaaye. Yahan check class ke andar hi hai.

**Encapsulation ke 3 fayde:**
1. **Security:** koi galat value nahi daal sakta.
2. **Validation:** ek jagah (setter/method) mein saare checks.
3. **Flexibility:** andar ka implementation badal do, bahar wale code ko pata bhi nahi chalega.

> **Naam yaad rakho:** `getX()` = getter (value do), `setX(value)` = setter (value badlo, check ke saath). Spring Boot mein tumhe yeh har model class mein dikhenge.

**Ab sawaal aaya:** `private` toh dekha. Aur kaun-kaun se "kaun dekh sakta hai" ke levels hain?

---

## 2. Access Modifiers: 4 levels

Socho ek ghar:
- **`private`** = tumhara apna kamra. Sirf tum (same class).
- **`default`** (kuch nahi likha) = ghar ka hall. Ghar ke log (same package).
- **`protected`** = ghar ke log + tumhare bachche jo doosre ghar mein rehte hain (doosre package ke subclass).
- **`public`** = ghar ka gate. Sab.

| Modifier | Same Class | Same Package | Doosra Package (Subclass) | Doosra Package (Baaki) |
|---|:---:|:---:|:---:|:---:|
| `private` | ✅ | ❌ | ❌ | ❌ |
| `default` (kuch nahi) | ✅ | ✅ | ❌ | ❌ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| `public` | ✅ | ✅ | ✅ | ✅ |

(Upar se neeche jaate hue visibility badhti hai.)

### Class par kaun sa modifier lag sakta hai?
Top-level class par sirf **`public`** ya **`default`** (kuch nahi). `private class Student { }` ya `protected class Student { }` ❌ (compile error).
**Kyun?** `private` ka matlab "sirf isi class ke andar", par top-level class ke "upar" koi class hai hi nahi. Toh matlab nahi banta.

> **Lecture 12 ka rule yaad karo:** ek file mein ek hi `public class` aur file ka naam usi ke naam par. Baaki classes `default` rakhi thi (bina `public` ke). Yahi hai woh `default` access.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI:**
> Kuch likha hi nahi (`int age;`) → woh **`default`** hai, **`public` nahi**. Same package mein chalega, doosre package se nahi. Beginners ko lagta hai "kuch nahi likha toh sab ke liye khula hoga."

**Ab sawaal aaya:** "same package" aur "doosra package" bol rahe ho. Package hota kya hai?

---

## 3. Packages: classes ke folders

> **Package = classes ka folder (namespace).** Related classes ko group karta hai, aur naam ke takraav (naming conflict) se bachata hai.

**Naam ke takraav ka example:** `java.util.Date` aur `java.sql.Date` dono `Date` hain, par alag packages mein, isliye alag hain.

**Tumhare Kaido project jaisa:** Alag-alag microservices mein `auth`, `chat`, `billing` folders hote hain. Package wahi idea hai, bas Java ka.

```java
package com.kaido.auth;              // 1. sabse pehli line

import java.util.Scanner;            // 2. imports

public class UserService { }         // 3. class
```

**Order yaad rakho:** `package` → `import` → `class`. Ulta likha toh error.

**Convention:** package ka naam chhote letters mein, aur company ka ulta domain: `com.kaido.auth`. Folder structure bhi isi ke hisaab se: `com/kaido/auth/UserService.java`.

**`java.lang` ko import nahi karna padta:** `String`, `System`, `Math` isi mein hain, isliye `import` ke bina chalte hain.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (doosre package se `default` member):**
> ```java
> // File: pkg1/Student.java
> package pkg1;
> public class Student {
>     int age = 20;                    // default (kuch nahi likha)
> }
>
> // File: pkg2/Main.java
> package pkg2;
> import pkg1.Student;
> public class Main {
>     public static void main(String[] args) {
>         Student s = new Student();
>         System.out.println(s.age);   // ❌
>     }
> }
> ```
> **Error:**
> ```
> error: age is not public in Student; cannot be accessed from outside package
> ```
> **Fix:** `age` ko `public` karo (ya getter do). Ab sochna: doosre package se access chahiye par poori duniya ko nahi dena? Tab `protected` aur subclass.

---

## 4. Inheritance: `extends` (IS-A relation)

Maan lo tumhare paas `Car`, `Bike`, `Truck` hain. Teeno mein `speed`, `start()` common hai. Teeno mein copy-paste karoge?

**Solution:** Common cheezein ek **Parent** class mein, baaki **Child** classes us se **`extends`** karein.

```java
class Vehicle {                      // Parent (Superclass)
    int speed = 60;
    void start() { System.out.println("Vehicle started"); }
}

class Car extends Vehicle {          // Child (Subclass)
    void honk() { System.out.println("Beep! Speed: " + speed); }
}

Car c = new Car();
c.start();     // Vehicle started  (Car ne khud nahi likha, Vehicle se mila)
c.honk();      // Beep! Speed: 60
```

**Test:** "Car **IS-A** Vehicle" bolo, sahi lagta hai? Toh `extends` sahi hai.
"Car IS-A Engine" galat lagta hai. Wahan "Car **HAS-A** Engine" hota hai, yaani Car ke andar Engine ka field hoga (`extends` nahi).

### Kya-kya inherit hota hai?
- Parent ke `public` aur `protected` members → ✅
- `default` members → ✅ sirf agar Child **same package** mein ho
- **`private` members** → ❌ Child unko seedha nahi dekh sakta (hain toh object ke andar, par access nahi)
- **Constructors** → ❌ inherit nahi hote (Child `super(...)` se Parent ko bulata hai, section 5)

**Yaad rakho (bohot pasand kiya jaane wala fact):** Har class chupchap **`java.lang.Object`** ko `extends` karti hai. Matlab Java ki har class ke saath kuch methods bina likhe aate hain (`toString()`, `equals()`...). `Object` sabka "dada" hai.

### Inheritance ke types (classes mein)

```
1. Single:        A → B
2. Multilevel:    A → B → C
3. Hierarchical:  A → B  aur  A → C     (ek parent, kai bachche)
4. Multiple:      A, B → C              ❌ classes mein NAHI chalta
```

### Multiple Inheritance kyun nahi? (Diamond Problem)

```
        Class A  (show())
         /    \
    Class B   Class C       (dono ne show() apne tareeke se badla)
    (show())  (show())
         \    /
     Class D extends B, C   ❌
```
`d.show()` likha toh Java kaunsa `show()` chalaye, B wala ya C wala? Confusion (**ambiguity**). Isliye Java ne classes mein ek hi Parent ki ijaazat di (`extends` ke baad sirf ek naam).

(Interfaces mein multiple chalta hai, kyunki wahan aam taur par sirf "kya karna hai" likha hota hai, "kaise" nahi. Interfaces aage padhoge.)

> ⚠️ **RUK, YAHAN GALTI HOTI HAI:**
> `class D extends B, C { }` ❌ compile error. `extends` ke baad ek hi class.
> Aur `final class` ko `extends` bhi nahi kar sakte (lecture 15 ka `final`). `String` isiliye extend nahi hota.

**Ab sawaal aaya:** Child ke andar Parent ke variable, method aur constructor ko kaise bulaen? Wahi `this` ka bhai: `super`.

---

## 5. `super`: Parent ko bulane ka tareeka

> **`this` = current object. `super` = uska Parent wala hissa.**

`super` ke 3 kaam:
1. **`super.variable`** → Parent ka variable
2. **`super.method()`** → Parent ka method
3. **`super(...)`** → Parent ka constructor (**pehli line**)

```java
class Animal {
    String color = "Brown";

    Animal(String type) {
        System.out.println("Animal: " + type);
    }
    void eat() { System.out.println("Animal eats"); }
}

class Dog extends Animal {
    String color = "Black";

    Dog() {
        super("Mammal");                     // 1. Parent constructor (pehli line)
        System.out.println("Dog ready");
    }

    void printInfo() {
        System.out.println(color);           // Black  (Dog ka)
        System.out.println(super.color);     // Brown  (Animal ka)
        super.eat();                         // Animal eats
    }
}

new Dog().printInfo();
```

**Output:**
```
Animal: Mammal
Dog ready
Black
Brown
Animal eats
```

**Dhyan do:** `new Dog()` likhte hi pehle **Animal ka constructor** chala ("Animal: Mammal"), phir Dog ka ("Dog ready"). Yehi agla trap hai.

---

## 6. Traps (jahan galti hoti hai)

### ⚠️ Trap 1: Parent mein parameterized constructor aur Child mein `super(...)` bhool gaye

**Pehle ek chhupi hui baat:** Child ke har constructor ki **pehli line** pe, tumne kuch nahi likha toh, compiler chupchap **`super();`** (bina argument wala) daal deta hai. (Lecture 13 mein default constructor wala jaisa hi: compiler tumhare liye likhta hai.)

Ab agar Parent mein sirf `Animal(String type)` hai, toh bina argument wala `Animal()` **hai hi nahi** (lecture 13 ka rule: parameterized likha → default gaya). Toh Child ka chhupa `super();` toot jaata hai:

```java
class Animal {
    Animal(String type) { }       // sirf yeh, no-arg Animal() nahi hai
}
class Dog extends Animal {
    Dog() { }                     // ❌ chhupa super() Animal() dhoondega, mila nahi
}
```
**Error:**
```
error: constructor Animal in class Animal cannot be applied to given types;
  required: String
  found:    no arguments
```
(Yahi error tab bhi aayega jab Dog mein koi constructor likha hi nahi, kyunki compiler ka default constructor bhi `super();` hi chalata hai.)

**Fix:** Child ki pehli line mein explicitly `super("Mammal");` likho. Ya Parent mein khud `Animal() { }` rakh do.

### ⚠️ Trap 2: `this(...)` aur `super(...)` ek hi constructor mein

Dono ko **pehli line** chahiye (classic rule), toh ek constructor mein dono saath ho hi nahi sakte. Compile error aayega (message Java version ke hisaab se thoda alag ho sakta hai).

**Fix:** Ek constructor mein ek hi. Jo constructor `this(...)` bulata hai, woh chain ke aakhri constructor ke through `super(...)` tak pahunch jaata hai.

### ⚠️ Trap 3: `default` vs `protected` (doosre package mein)

Same package mein dono ek jaise hain. Farak **doosre package** mein dikhta hai:
- `default` member → doosre package mein **bilkul nahi** dikhta
- `protected` member → doosre package ki **Child class** (`extends`) mein dikhta hai

**Rule of thumb:** package ke andar hi rakhna hai → `default`. Package ke bahar sirf Child classes ko dena hai → `protected`. Sabko dena hai → `public`.

(Ek chhoti baat: `protected` ka access Child ke andar **Child ke apne object** (ya `this`) ke through milta hai, kisi aur Parent object ke through nahi. Isse abhi mat ghabrao, bas yaad rakhna ki "kuch limits hain".)

### ⚠️ Trap 4: Constructor ka order: pehle Parent, phir Child

```java
class A { A() { System.out.println("A"); } }
class B extends A { B() { System.out.println("B"); } }
class C extends B { C() { System.out.println("C"); } }

new C();
```
**Output:**
```
A
B
C
```
**Kyun?** `C()` ki pehli line `super()` hai, jo `B()` ko bulati hai, jiski pehli line `super()` hai, jo `A()` ko bulati hai, jo `Object()` tak pahunchti hai. Phir andar se bahar ki taraf body chalti hai: Object → A → B → C.

**Yaad rakhne ka tareeka:** **Neev (Parent) pehle banti hai, chhat (Child) baad mein.**

### ⚠️ Trap 5: `private` ko "inherit nahi hota" ka matlab "exist nahi karta" samajhna

Parent ka `private` field Child object ke andar **memory mein hota hai** (lecture 14 mein object size mein gina jaata hai). Bas Child **seedha** use nahi kar sakta. Parent ke `public`/`protected` getter se mil sakta hai.

---

## 7. Interview mein aise bolna

**Q1. Encapsulation kya hai aur zaroori kyun?**
> Encapsulation data (fields) aur unpar kaam karne wale methods ko ek class mein bundle karna hai, aur bahar se seedha access rokna hai (`private` fields) aur controlled access dena hai (`public` getters/setters). Isse data security, input validation, aur internal implementation badalne ki flexibility milti hai.

**Q2. `default` aur `protected` mein farak?**
> Dono same class aur same package mein accessible hain. Doosre package mein `default` members bilkul accessible nahi hote, jabki `protected` members doosre package ki subclasses mein accessible hote hain.

**Q3. Java classes mein multiple inheritance kyun nahi?**
> Diamond Problem ki wajah se. Agar ek class do parents se extend kare jinme same signature ka method ho, toh compiler ko pata nahi chalega kaunsa implementation inherit karna hai. Java classes mein single inheritance rakhta hai aur multiple inheritance of types Interfaces se deta hai.

**Q4. `super` kya hai, aur child constructor mein `super()` na likho toh?**
> `super` immediate parent class ko refer karta hai: parent field (`super.x`), parent method (`super.show()`), ya parent constructor (`super(...)`). Agar `super(...)` ya `this(...)` explicitly nahi likha toh compiler pehli line mein automatically no-arg `super()` daal deta hai. Parent mein no-arg constructor na ho toh compile error aata hai.

**Q5. Kya `private` members ya constructors inherit hote hain?**
> Nahi. `private` members subclass mein seedha accessible nahi hote (par object ki memory mein maujood hote hain aur parent ke public/protected methods se access ho sakte hain). Constructors bhi inherit nahi hote, subclass constructor `super(...)` se parent constructor bulata hai.

**Q6. Top-level class `private` ho sakti hai?**
> Nahi. Top-level class sirf `public` ya default (package-private) ho sakti hai, kyunki `private` ya `protected` ka top-level scope mein koi matlab nahi banta.

---

## 8. Khud karke dekho (practice)

**Q1.** `Student` class banao jisme `private int age`. `setAge(int age)` aise likho ki sirf `0` se `120` ke beech ki value hi set ho. `getAge()` bhi likho. `main` se `s.age = 5;` likh ke error dekho.

**Q2. Output batao:**
```java
class P { P() { System.out.println("P"); } }
class Q extends P { Q() { System.out.println("Q"); } }
class R extends Q { R() { System.out.println("R"); } }
new R();
```

**Q3. Error batao aur theek karo:**
```java
class Person {
    Person(String name) { }
}
class Student extends Person {
    Student() { }
}
```

**Q4.** `Vehicle` (Parent) mein `protected int speed` rakho. Doosre package ki `Car extends Vehicle` se `speed` print karo. Phir `speed` ko `default` karke dekho kya error aata hai.

**Q5. Yeh kyun nahi chalega?**
```java
private class Demo { }
```

**Q6.** `class D extends B, C` kyun galat hai? Diamond Problem apne shabdon mein 2-3 line mein likho.

**Q7.** `Dog` mein `String color = "Black"` hai aur `Animal` mein `"Brown"`. Dog ke andar dono ko print kaise karoge?

---

## ⚡ 1-Page Revision

- **Encapsulation:** fields `private` + `public` getters/setters (validation ke saath). Bahar se `acc.balance` → `has private access` error.
- **4 modifiers (chhota se bada):** `private` (class) < `default` (+package) < `protected` (+doosre package ke subclass) < `public` (sab).
- Kuch nahi likha = **`default`**, `public` nahi.
- **Top-level class:** sirf `public` ya `default`. `private`/`protected` ❌.
- **Package:** classes ka folder. Order: `package` → `import` → `class`. `java.lang` auto-import.
- **Inheritance (`extends`, IS-A):** Parent ka kaam Child ko mil jaata hai. Sab classes `Object` ki child hain.
- **Inherit nahi hota:** `private` members (access nahi, par memory mein hote hain) aur constructors.
- **Types:** Single, Multilevel, Hierarchical ✅. **Multiple (classes) ❌** (Diamond Problem). `extends` ke baad ek hi class.
- **`super`:** `super.var`, `super.method()`, `super(...)` (pehli line).
- **Chhupa `super();`:** Child constructor ki pehli line mein compiler daalta hai. Parent mein no-arg na ho toh error.
- **Constructor order:** Parent pehle, Child baad mein (Object → A → B → C).
- **Package ke bahar:** `default` ❌, `protected` ✅ (Child mein), `public` ✅.
- **Lecture 13 jod:** `this(...)` aur `super(...)` dono pehli line → ek saath nahi.
- **Lecture 15 jod:** `final class` extend nahi hoti.
- **Agla topic (aage):** Polymorphism / method overriding. Wahan `Parent p = new Child();` ka poora maza aayega, aur lecture 15 ka "static method hiding" bhi saaf ho jaayega.
