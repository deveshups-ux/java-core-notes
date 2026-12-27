# Practice Solutions — Lecture 17 (Abstraction, Interfaces & Polymorphism)

> 📌 **Score:** 8/8 ✅ (Self-solved by Devesh — verified!)

---

## Q1. `Shape` Abstract Class, `Circle` & `Rectangle` (Array + Loop)

**Asli Logic:** `Shape` ek adhoori rulebook hai. Humne `Shape` (Parent) ka ek array (`Shape[]`) banaya taaki usmein `Circle` aur `Rectangle` dono baith sakein. Phir for-each loop se ek-ek karke `area()` chalaya (Runtime Polymorphism!).

```java
abstract class Shape {
    abstract double area(); // Compulsory rule: har shape apna area batayega
}

class Circle extends Shape {
    double radius;
    Circle(double radius) { this.radius = radius; }

    @Override
    double area() { return Math.PI * radius * radius; }
}

class Rectangle extends Shape {
    double length, width;
    Rectangle(double length, double width) {
        this.length = length;
        this.width = width;
    }

    @Override
    double area() { return length * width; }
}

public class Main {
    public static void main(String[] args) {
        Shape[] shapes = { new Circle(5.0), new Rectangle(4.0, 6.0) };

        for (Shape s : shapes) {
            System.out.println("Area: " + s.area());
        }
    }
}
```
* **Output:** `Area: 78.53981633974483` aur `Area: 24.0`

---

## Q2. Error Batao aur Theek Karo (`class B extends A`)

* **Error Kya Hai?** Compiler error: `B is not abstract and does not override abstract method show() in A`.
* **Kyun?** Parent (`A`) ne ek adhoora kaam (`abstract void show()`) chhoda tha, aur Child (`B`) ne `extends A` karke zimmedari toh le li, par `show()` ka code nahi likha!
* **Fix #1 (Recommended):** Child mein `show()` implement karo:
```java
abstract class A {
    abstract void show();
}

class B extends A {
    @Override
    void show() {
        System.out.println("B ne adhoora kaam poora kar diya!");
    }
}
```
* **Fix #2 (Pro-Tip):** Agar `B` ko abhi implementation nahi deni ho, toh `abstract class B extends A` mark kar do (bas `new B()` nahi banega).

---

## Q3. `Payable` Interface (`UPI` aur `Card` Ek Hi Variable Se)

**Asli Logic:** `Payable p` ek "Universal Remote" hai. Pehle `UPI` se joda toh `UPI` chala; phir usi remote ko `Card` se jod diya toh `Card` chala! *(Interface methods auto-`public` hote hain, isliye child mein `public` likhna zaroori hai.)*

```java
interface Payable {
    void pay(double amt); // Auto: public abstract
}

class UPI implements Payable {
    @Override
    public void pay(double amt) {
        System.out.println("Paid Rs." + amt + " via UPI");
    }
}

class Card implements Payable {
    @Override
    public void pay(double amt) {
        System.out.println("Paid Rs." + amt + " via Card");
    }
}

public class Main {
    public static void main(String[] args) {
        Payable p = new UPI();
        p.pay(100);            // Paid Rs.100.0 via UPI

        p = new Card();
        p.pay(100);            // Paid Rs.100.0 via Card
    }
}
```

---

## Q4. Output Batao (`P p = new C(); p.show(); p.only();`)

* **Output:** Compiler Error (`cannot find symbol: method only() in class P`).
* **Kyun?** **Mukhauta Rule!** Left side mein `P p` (Parent ka mukhauta) hai:
  * `p.show()` chal jayega (`"C"` print hoga) kyunki `show()` `P` ke paas bhi tha.
  * `p.only()` par error aayega kyunki compiler sirf **Left Side (`P`)** mein `only()` dhundhta hai, aur woh sirf Child (`C`) ka special method hai!
* **Fix (Downcasting):**
```java
((C) p).only();

// Pro-Tip (Safe Downcasting — Java 16+ pattern matching, no ClassCastException!):
if (p instanceof C c) {
    c.only();
}
```

---

## Q5. Output Batao (`A obj = new B();` — Variable Hiding)

* **Output:** `A`
* **Kyun?** Overriding sirf normal methods par chalti hai — **variables par nahi**! Jab `B` ne dobara `String name = "B"` likha, toh usne `A` ke `name` ko badla nahi, bas chhupa diya (**Variable Hiding**). Variables ka faisla hamesha **Left Side (`A obj`)** se hota hai.

---

## Q6. Error Batao aur Theek Karo (`class X implements I`)

* **Error Kya Hai?** Compiler error: `attempting to assign weaker access privileges; was public`.
* **Kyun?** Interface `I` mein `void go();` apne aap `public` hota hai. `class X` mein `void go()` default ban gaya — yaani visibility kam (weaker) kar di!
* **Fix:**
```java
interface I { void go(); }

class X implements I {
    @Override
    public void go() { } // ✅ 'public' lagana zaroori hai!
}
```

---

## Q7. `abstract final void run();` Kyun Galat Hai?

`abstract` kehta hai ki child class ko method override karna **hi padega**, jabki `final` override karne se **rokta hai** — dono ek-doosre ke ulte hain, isliye compiler error aata hai.

---

## Q8. Abstraction vs Encapsulation Mein Kya Farak Hai?

1. **Abstraction:** User se complex internal logic chhupana aur sirf zaroori buttons dikhana (e.g., car ka steering/brake dikhana, engine logic chhupana — `abstract class` aur `interface` se).
2. **Encapsulation:** Data (variables) aur methods ko ek capsule (class) mein band karke protect karna, taaki direct koi data na bigaad sake (`private` fields + `public` getters/setters).
