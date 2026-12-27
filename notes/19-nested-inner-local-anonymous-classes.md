# 19. Nested Classes: Class ke andar Class

> **Bhai, pehle yeh sun:**
> Ab tak har class alag-alag thi, side-by-side. Aaj dekhenge **class ke andar class**. Pehli nazar mein ajeeb lagta hai, par real code mein yeh har jagah hai: **Builder Pattern**, `Thread` ke saath `new Runnable() {...}`, Spring/Lombok ke andar ka code.
>
> Chaar types hain, par sirf **ek** (static nested) tum roz use karoge. Baaki ko pehchanna aana chahiye, aur interview ke 3 sawaal pakke karne hain.
>
> Maine har example aur har error Java par chalake check kiya hai. `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Problem: Node class sirf LinkedList ke kaam ki hai, alag file mein kyun rakhein?
        ↓
1. Nested class kyun (3 wajah)
        ↓
2. Static Nested   → Outer ka object nahi chahiye (sabse zyada use hoti hai)
        ↓
3. Inner (non-static) → Outer ka object chahiye, Outer ke private tak dikhta hai
        ↓
4. Local class     → method ke andar, aur "effectively final" ka rule
        ↓
5. Anonymous class → bina naam ki, ek baar ke liye (aur Lambda ka rishta)
        ↓
6. Kaun kitni use hoti hai + Traps
```

**Poora map:**
```
                    Nested Class (class ke andar class)
                                  │
            ┌─────────────────────┴─────────────────────┐
            ▼                                           ▼
     Static Nested                          Non-Static (Inner) — 3 types
     (static class B)                                   │
                                  ┌─────────────────────┼─────────────────────┐
                                  ▼                     ▼                     ▼
                           Member Inner            Local Class          Anonymous Class
                        (class ke andar)         (method ke andar)     (naam hi nahi)
```

---

## 1. Class ke andar class kyun?

1. **Logical grouping:** `Node` sirf `LinkedList` ke liye hai, toh `LinkedList` ke andar hi rakho.
2. **Zyada encapsulation:** Lecture 16 mein dekha tha ki top-level class `private` nahi ho sakti. Par **nested class `private` ho sakti hai**, taaki sirf Outer hi use kar sake.
3. **Saaf code:** Helper wahin rehta hai jahan use hota hai.

**Tumhare folder mein kuch dikhega:** compile karne par har nested class ki **apni `.class` file** banti hai, naam `Outer$Inner.class` jaisa:
```
Outer.class
Outer$Helper.class        ← static nested
Outer$Inner.class         ← inner
Outer$1LocalHelper.class  ← local class
Main$1.class              ← anonymous class (naam ki jagah number)
```
(`$` dekho toh samajh jao ki yeh nested class hai.)

---

## 2. Static Nested Class (sabse zyada kaam ki)

```java
class Outer {
    static int x = 10;
    int y = 20;

    static class Helper {                        // static nested
        void show() {
            System.out.println(x);               // ✅ Outer ka static member
            // System.out.println(y);            // ❌ Outer ka object hi nahi hai
        }
    }
}

Outer.Helper h = new Outer.Helper();   // ✅ Outer ka object banaye bina
h.show();                              // 10
```

**Static ka matlab yahan wahi hai jo lecture 15 mein tha:** "class ka hai, kisi object ka nahi". Isliye `Helper` ko Outer ke object ki zaroorat nahi, aur woh Outer ke **instance fields** (`y`) seedha nahi dekh sakti.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (Outer ka instance field):**
> `System.out.println(y);` likha toh:
> ```
> error: non-static variable y cannot be referenced from a static context
> ```
> Wahi purana error (lecture 11 ka `sub(10, 5)`, lecture 15 ka `static void show()`). Jad same: object kahan hai?
> **Fix:** Outer ka object pass karo:
> ```java
> void showY(Outer o) { System.out.println(o.y); }     // ✅
> ```

### Asli use: Builder Pattern

Tumne JS mein `User.find().sort().limit()` jaisa chaining dekha hoga. Java mein yeh aise banta hai:

```java
class User {
    private final String name;                       // final (lecture 15)
    private final int age;

    private User(Builder b) {                        // private constructor (lecture 13)
        this.name = b.name;
        this.age = b.age;
    }

    static class Builder {                           // static nested class
        private String name;
        private int age;

        Builder name(String n) { this.name = n; return this; }   // return this (lecture 13)
        Builder age(int a)     { this.age = a;  return this; }
        User build()           { return new User(this); }
    }

    public String toString() { return name + ", " + age; }
}

User u = new User.Builder().name("Devesh").age(20).build();
System.out.println(u);        // Devesh, 20
```

**Isme pichhle lectures ek saath dikhe:** `private` constructor (13), `final` fields (15), `return this` (13), aur ab static nested (19). Sab connect.

**Fayda:** `User` ke 10 fields ho toh `new User("a", 20, null, null, ...)` ki jagah naam ke saath padhne mein saaf code. Aur ek baar bana toh `final` ki wajah se badal nahi sakta (immutable).

**Real jagah:** Lombok ka `@Builder` isi ka code khud generate karta hai. Spring ke DTO helpers, aur `Map.Entry` (yeh technically ek nested **interface** hai, jo apne aap static hota hai).

**Kyun best hai?** Static nested ke andar koi **chhupa hua Outer ka reference nahi** hota. Na extra memory, na leak ka risk (Section 3 mein aayega).

---

## 3. Inner Class (non-static): Outer ka object chahiye

Agar `static` hata do toh yeh **inner class** ban jaati hai. Ab woh Outer ke **object** se juda hai.

```java
class Outer {
    private int secret = 99;
    int val = 1;

    class Inner {                                // static nahi
        int val = 2;

        void reveal() {
            System.out.println(secret);                 // 99  ✅ Outer ka PRIVATE bhi dikhta hai
            System.out.println(this.val);               // 2   (Inner ka)
            System.out.println(Outer.this.val);         // 1   (Outer ka)
        }
    }
}

Outer out = new Outer();
Outer.Inner in = out.new Inner();     // pehle Outer ka object, phir uske through Inner
in.reveal();
```

**Output (maine chalaya):**
```
99
2
1
```

**Dhyan do:** `out.new Inner()`. Naam `Inner` ka object banane ke liye pehle `out` chahiye. Aur `Outer.this.val` mein `Outer.this` = "mera Outer wala object", jaise lecture 13 mein `this.name` = "mera object". Naam same ho toh (`val` dono mein) yahi se alag karte hain.

### Andar kya hota hai (Heap ka picture)

```
  STACK                         HEAP
┌─────────┐          ┌────────────────────────┐
│ out ────┼─────────▶│ Outer object (0x100)   │
│         │          │   secret = 99          │
│         │          └───────────▲────────────┘
│         │                      │  chhupa hua reference: this$0 = 0x100
│ in  ────┼─────────▶┌───────────┴────────────┐
└─────────┘          │ Inner object (0x200)   │
                     └────────────────────────┘
```
Compiler har inner object ke andar ek chhupa field `this$0` daal deta hai, jo Outer object ko pakadta hai. Isi se Inner ko Outer ka private data dikhta hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (galat tareeke se banana):**
> ```java
> Outer.Inner i = new Outer.Inner();     // ❌
> ```
> ```
> error: an enclosing instance that contains Outer.Inner is required
> ```
> Inner ko Outer ka object chahiye. **Fix:** `new Outer().new Inner()`, ya agar Outer ka data chahiye hi nahi toh `Inner` ko `static` bana do.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (memory leak):**
> Inner object `this$0` se **poora Outer object** pakde rehta hai. Agar Inner kisi cache ya thread mein zinda raha, toh Garbage Collector Outer ko hata hi nahi paayega, chahe tumne Outer kabka chhod diya ho.
> **Rule:** Default mein **`static` nested hi likho.** Non-static tabhi jab sach mein `Outer.this` ki zaroorat ho.

**Purani Java ki baat:** Java 16 se pehle inner class mein `static` variable/method ❌ the (sirf `static final` constants). Java 16+ mein allowed hain (maine Java 21 par test kiya: `static int counter` inner class mein chal gaya). Interview mein "purani Java mein nahi, 16+ mein haan" bolna.

---

## 4. Local Class: method ke andar, aur "effectively final"

```java
class Demo {
    void process() {
        int base = 10;

        class LocalHelper {                      // method ke andar class
            void add(int x) {
                System.out.println(base + x);    // ✅ method ka local variable use kiya
            }
        }

        new LocalHelper().add(5);                // 15
    }
}
```
Yeh sirf `process()` ke andar dikhti hai. Bahut kam use hoti hai, par rule dhyan se samjho.

### "Effectively final" kya hai?

> **Local variable ko jo ek baar value mili, uske baad kabhi badli nahi** = effectively final. `final` likhna zaroori nahi, bas badlo mat.

### Yeh rule kyun? (Asli wajah, stack aur heap se)

1. `base` ek local variable hai, **Stack** par. Method khatam hote hi **gayab**.
2. Par `LocalHelper` ka object **Heap** par hai, aur method ke baad bhi zinda reh sakta hai (return ho jaye ya thread mein chale).
3. Isliye Java `base` ki **copy** `LocalHelper` ke andar rakh leta hai.
4. Agar baad mein `base = 20` allow hota, toh Stack par `20` aur copy mein `10`: do alag value. Java yeh gadbad hone hi nahi deta, isliye variable ko **badalne par pabandi**.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (variable badal diya):**
> ```java
> int count = 0;
> Runnable r = new Runnable() {
>     public void run() { System.out.println(count); }
> };
> count++;                  // ❌ neeche badal diya
> ```
> ```
> error: local variables referenced from an inner class must be final or effectively final
> ```
> **Lambda mein bhi yahi error aata hai**, bas message thoda alag: `local variables referenced from a lambda expression must be final or effectively final`.
>
> **Fix (agar value sach mein badalni hai):** variable ko array ya `AtomicInteger` mein daal do. **Reference** final rehta hai, andar ki value badal sakti hai:
> ```java
> int[] count = {0};
> Runnable r = () -> System.out.println(count[0]);
> count[0]++;               // ✅ array reference same hai, andar ka data badla
> ```
> (Yehi lecture 15 ka `final` object wala trap hai: reference lock, andar ka data nahi.)

---

## 5. Anonymous Class: bina naam ki, ek baar ke liye

Ek interface ko ek hi jagah implement karna hai. Alag class likhna bekaar. Seedha `new` ke saath body likh do:

```java
interface Greeting { void sayHi(); }

Greeting g = new Greeting() {                    // naam nahi, seedha body
    @Override
    public void sayHi() {
        System.out.println("Hello from anonymous class!");
    }
};                                               // ← end mein ";" zaroor
g.sayHi();
```

**Sirf interface hi nahi, class bhi:**
```java
abstract class Animal { abstract void sound(); }

Animal a = new Animal() {
    void sound() { System.out.println("Woof"); }     // abstract class ka anonymous subclass
};
a.sound();
```
Yeh pehchaan hai: **`new Naam() { ... };`**. `new` ke baad interface/abstract class ka naam, aur seedha `{ }`. (Lecture 17 mein `new Vehicle()` ❌ tha, yahan `{ }` ke saath ✅ kyunki tum us abhi-abhi banayi gayi subclass ka object bana rahe ho.)

**Kahan dikhti hai real code mein:** `new Thread(new Runnable() { public void run() { ... } })`, button click listeners (Android), comparators.

### Lambda ne iski jagah le li (Java 8+)

Agar interface mein **sirf ek abstract method** ho (functional interface), toh:
```java
Greeting g2 = () -> System.out.println("Hello from lambda!");
```
Chhota, saaf. Dono ka output same.

**Par ek chhota farak (interview mein kaam aata hai):** `this` ka matlab alag hai.
```java
// Anonymous class ke andar:  this = us anonymous object  (class ka naam Main$1)
// Lambda ke andar:           this = bahar wali class ka object (Main)
```
Maine chalake dekha: anonymous mein `this.getClass().getName()` = `Main$1`, lambda mein `Main`. Anonymous class ek **asli alag class** hai, lambda sirf ek chhota function.

---

## 6. Kaun kitni use hoti hai?

| Type | Outer ka object chahiye? | Outer ke instance fields dikhte hain? | Real mein kitni use |
|---|:---:|:---:|---|
| **Static Nested** | ❌ (`new Outer.B()`) | ❌ | ⭐⭐⭐⭐⭐ Builder, helpers, DTO |
| **Anonymous** | jahan likhi wahan ke hisaab se | Haan (effectively final locals) | ⭐⭐⭐ (Lambda ne bahut le li) |
| **Inner (non-static)** | ✅ (`out.new B()`) | ✅ (`Outer.this`) | ⭐⭐ (leak risk ki wajah se kam) |
| **Local** | method ke andar | Haan (effectively final) | ⭐ bahut rare |

---

## 7. Interview mein aise bolna

**Q1. Static Nested aur Inner class mein farak?**
> Static nested class ko Outer ka instance nahi chahiye (`new Outer.Nested()`), usme Outer ka chhupa reference nahi hota, aur woh Outer ke sirf static members seedha access kar sakti hai. Inner class ko Outer instance chahiye (`outer.new Inner()`), usme `Outer.this` ka chhupa reference hota hai, aur woh Outer ke private members samet sab access kar sakti hai. Yeh reference memory leak ka risk bhi laata hai agar inner object Outer se zyada jiye.

**Q2. Local/Anonymous class mein local variable `final` ya effectively final kyun hona chahiye?**
> Local variable Stack par hota hai aur method khatam hote hi chala jaata hai, jabki local/anonymous class ka object Heap par method ke baad bhi zinda reh sakta hai. Java variable ki value ki copy us object mein rakhta hai. Effectively final hone se Stack wali value aur Heap wali copy kabhi alag nahi ho sakti.

**Q3. Static Nested ko default kyun prefer karein?**
> Non-static inner class mein Outer instance ka chhupa reference (`this$0`) hota hai, jo extra memory leta hai aur jab tak inner object zinda hai Outer ko garbage collect hone se rokta hai.

**Q4. Kya Anonymous class sirf interface ke liye hoti hai?**
> Nahi, kisi concrete ya abstract class ko bhi anonymously extend kar sakte hain. Par Java 8+ mein functional interfaces ke liye Lambda ne zyada tar jagah le li hai.

**Q5. Anonymous class aur Lambda mein `this` ka farak?**
> Anonymous class ke andar `this` us anonymous object ko refer karta hai. Lambda ke andar `this` bahar wali enclosing class ke object ko refer karta hai, kyunki lambda apni alag class nahi banata.

**Q6. Java 16 se pehle inner class mein `static` members kyun nahi the?**
> Inner class ka object Outer ke instance se bandha hota hai, jabki `static` ka matlab bina instance ke maujood hona hai. Purani Java ne ise mana kiya (sirf `static final` constants allowed). Java 16+ mein yeh restriction hata di gayi.

---

## 8. Khud karke dekho (practice)

**Q1.** `Outer` mein `private int secret = 5;` rakho. `Inner` banao jo usse print kare. `main` se `Inner` ka object banake chalao. (`out.new Inner()` ka syntax yaad rakhna.)

**Q2.** Upar wale `Inner` ko `static` kar do. Ab kaunsi line toot jayegi aur kaunsa error aayega? Kaise theek karoge?

**Q3.** `Pizza` class banao jisme `size`, `cheese`, `topping` fields hon, aur ek **static nested `Builder`** jo chaining se ye set kare. `new Pizza.Builder().size("large").cheese(true).build()` chalao.

**Q4. Error batao aur do tareeke se fix karo:**
```java
int total = 0;
Runnable r = () -> System.out.println(total);
total += 5;
```

**Q5.** `interface Calc { int apply(int a, int b); }` ko pehle **anonymous class** se (`a + b`), phir **lambda** se likho. Dono ka output same dikhao.

**Q6.** `new Outer.Inner()` kab compile hoga aur kab error dega? Do line mein likho.

**Q7.** Apne folder mein ek file mein `Outer`, uske andar `Helper` (static), `Inner`, aur ek anonymous class likho. `javac` ke baad `.class` files dekho. Kitni bani aur naam kya hain?

---

## ⚡ 1-Page Revision

- **Nested class:** class ke andar class. 4 types: **Static Nested**, **Inner** (non-static), **Local**, **Anonymous**.
- Kyun: grouping, zyada encapsulation (nested `private` ho sakti hai, top-level nahi), saaf code. Har nested ki apni `.class` file (`Outer$Inner.class`).
- **Static Nested:** `new Outer.B()`, Outer ka object nahi, sirf Outer ke **static** members. **Sabse zyada use** (Builder, `Map.Entry`, Lombok `@Builder`).
- **Inner:** `outer.new Inner()`, Outer ka object zaroori, Outer ke **sab** members (private bhi), chhupa `this$0`, aur `Outer.this.x`. **Memory leak risk.** Java 16+ mein `static` members allowed.
- **Local class:** method ke andar. **Effectively final** rule: local variable ek baar set, badlo mat. Wajah: Stack ki value aur Heap ki copy alag na ho. Badalna ho toh `int[]` / `AtomicInteger`.
- **Anonymous:** `new Interface/AbstractClass() { ... };`. Interface ya class dono. **Lambda** (functional interface) ne replace kiya. `this`: anonymous = apna object, lambda = bahar wali class.
- **Errors:** `an enclosing instance that contains Outer.Inner is required`, `non-static variable y cannot be referenced from a static context`, `local variables referenced from an inner class must be final or effectively final` (lambda mein `...from a lambda expression...`).
- **Rule:** default `static` nested, non-static sirf jab `Outer.this` sach mein chahiye.
