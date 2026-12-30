# Practice & Deep Q&A — Lecture 19 (Nested Classes: Static, Inner, Local & Anonymous)

> 📌 **Style:** Har question ke saath **Desi Analogy + Runnable Code Example** — ek baar padhte hi dimaag mein lock!  
> *(Cross-reference: [`notes/19-nested-inner-local-anonymous-classes.md`](../notes/19-nested-inner-local-anonymous-classes.md))*

---

## Q1. Static Nested vs Inner Class Mein Kya Farak Hai?

**Desi Example (Ghar aur Kamra):**
* **Inner Class (bina `static`):** Ghar ke andar ka **Bedroom** hai — andar jaane ke liye pehle Ghar (`new Outer().new Inner()`) chahiye. Isliye isko ghar ki **`private` cheezein bhi** dikhti hain.
* **Static Nested Class (`static` ke saath):** Ghar ke bahar bana **Guest House / Garage** hai — seedha `new Outer.Nested()` se bana lo! Par isko sirf bahar ki `static` cheezein dikhti hain, andar ke `private` (non-static) fields nahi.

```java
class Ghar {
    private String wifiPass = "12345";
    static String city = "Delhi";

    // 1. Inner Class (Ghar ka object chahiye)
    class Bedroom {
        void connectWifi() {
            System.out.println("Bedroom se Wifi mila: " + wifiPass); // ✅ private bhi dikhta hai
        }
    }

    // 2. Static Nested Class (Azaad hai — Ghar ka object nahi chahiye)
    static class GuestHouse {
        void showCity() {
            System.out.println("GuestHouse city: " + city); // ✅ Sirf static dikhta hai
            // System.out.println(wifiPass); // ❌ ERROR: non-static nahi dikhega
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Ghar.Bedroom room = new Ghar().new Bedroom();
        room.connectWifi();

        Ghar.GuestHouse guest = new Ghar.GuestHouse();
        guest.showCity();
    }
}
```

---

## Q2. Local / Anonymous Class Mein Local Variable `final` (ya Effectively Final) Kyun?

**Desi Example (Photocopy Wala Scene):**
* Local variable **Stack** par hota hai — method khatam hote hi **delete** ho jaata hai.
* Andar wali class ka object **Heap** par method ke baad bhi zinda reh sakta hai.
* Isliye Java us class ko variable ki ek **Photocopy (copy)** de deta hai. Agar asli variable baad mein badal gaya toh photocopy aur asliyat mismatch ho jaayenge — isiliye `final` (ya **effectively final** = bina badle chhod do) rule hai!

```java
public class Main {
    void test() {
        int discount = 100; // Effectively final (kabhi badla nahi!)

        Runnable r = new Runnable() {
            @Override
            public void run() {
                System.out.println("Discount mila: " + discount); // ✅ Photocopy use ho gayi
            }
        };

        // discount = 200; // ❌ Ye likhte hi upar wali line par COMPILER ERROR!
        r.run();
    }
}
```

---

## Q3. Static Nested Class Ko Default Kyun Prefer Karein? (Memory Leak)

**Desi Example (Chhupa Hua Bojh):**
* Normal **Inner Class** mein Java chupke se Outer class ka ek chhupa link (`this$0`) daal deti hai.
* Jab tak woh chhota Inner object RAM mein zinda rahega, **Garbage Collector bade Outer object ko delete nahi kar payega → Memory Leak!**
* **Static Nested Class** mein koi chhupa link nahi hota → kam RAM + zero memory leak risk!

```java
class HeavyPage {
    byte[] bigData = new byte[10_000_000]; // 10 MB bhari data

    // ❌ Inner class: chhupa link (this$0) HeavyPage ko pakad kar rakhega
    class BadHelper { }

    // ✅ Static Nested: koi chhupa link nahi — HeavyPage aasani se GC ho jayega
    static class GoodHelper { }
}
```

---

## Q4. Kya Anonymous Class Sirf Interface Ke Liye Hoti Hai?

**Seedha Jawab: Bilkul nahi!** Teeno ke liye banti hai:
1. **Interface** implement karne ke liye
2. **Abstract class** extend karne ke liye
3. **Normal (Concrete) class** ke kisi method ko ek baar ke liye override karne ke liye

```java
interface I { void run(); }
abstract class Abs { abstract void fly(); }
class Car { void drive() { System.out.println("Normal Car"); } }

public class Main {
    public static void main(String[] args) {
        I obj1 = new I() {
            public void run() { System.out.println("Interface running"); }
        };

        Abs obj2 = new Abs() {
            void fly() { System.out.println("Abstract flying"); }
        };

        Car obj3 = new Car() {
            @Override
            void drive() { System.out.println("Super Fast Sports Car!"); }
        };

        obj1.run();
        obj2.fly();
        obj3.drive();
    }
}
```

*(Java 8+ ke baad Functional Interfaces ke liye log Anonymous Class ki jagah chhota **Lambda `->`** use karte hain.)*

---

## Q5. Anonymous Class aur Lambda Mein `this` Ka Kya Farak Hai?

**Desi Example (Apni Pehchan):**
* **Anonymous Class:** Ek alag class file (`Main$1.class`) banti hai → `this` khud **Anonymous class ke object** ko point karta hai.
* **Lambda (`->`):** Koi nayi class nahi banti → `this` bahar wali (**Outer**) class ke object ko point karta hai!

```java
public class OuterDemo {
    String name = "Main Outer Class";

    void checkThis() {
        // 1. Anonymous Class: 'this' -> Anonymous class ka object
        Runnable r1 = new Runnable() {
            String name = "Anonymous Class";
            @Override
            public void run() {
                System.out.println(this.name); // Output: Anonymous Class
            }
        };

        // 2. Lambda: 'this' -> OuterDemo ka object
        Runnable r2 = () -> {
            System.out.println(this.name); // Output: Main Outer Class
        };

        r1.run();
        r2.run();
    }

    public static void main(String[] args) {
        new OuterDemo().checkThis();
    }
}
```

---

## Q6. Java 16 Se Pehle Inner Class Mein `static` Members Kyun Nahi The?

**Logical Conflict:**
* **Inner class** = *"Main Outer object ke bina zinda nahi reh sakta!"*
* **`static`** = *"Mujhe kisi object ki zaroorat nahi!"*
* Purani Java (15 tak) is ulte logic par error deti thi (sirf `static final` constants allowed the). **Java 16+** ne developers ki aasani ke liye yeh rok hata di!

```java
class Outer {
    class Inner {
        static final int MAX = 10; // ✅ Java 8/11 mein bhi allowed tha (constant)

        // ⚠️ Java 15 tak ERROR; Java 16+ mein ALLOWED:
        static void greet() {
            System.out.println("Hello from static method inside Inner class!");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Outer.Inner.greet(); // Java 16+ mein seedha chalega!
    }
}
```
