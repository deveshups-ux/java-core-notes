# Practice Solutions — Lecture 19 (Nested Classes: Static, Inner, Local & Anonymous)

> 📌 **Score:** 7/7 ✅ (Self-solved by Devesh — verified & Q4 array syntax typo fixed!)  
> *(Cross-reference: [`interview/19-nested-classes-interview.md`](../interview/19-nested-classes-interview.md))*

---

## Q1. Non-Static Inner Class Se `private` Variable Access Karna

```java
public class java2 {
    public static void main(String[] args) {
        Outer out = new Outer();           // 1. Pehle Outer (Ghar) banaya
        Outer.Inner obj = out.new Inner(); // 2. Phir uske andar Inner (Bedroom) banaya
        obj.printSecret();                 // Output: 5
    }
}

class Outer {
    private int secret = 5;

    class Inner {
        void printSecret() {
            System.out.println(secret); // ✅ Outer ke private variables bhi dikhte hain
        }
    }
}
```

* **Yaad Rakhne Ki Baat:** Non-static Inner class bina Outer ke object (`out.new Inner()`) ke nahi ban sakti.

---

## Q2. `Inner` Ko `static` Karne Par Kya Tootega aur Kaise Theek Hoga?

* **2 Lines Tootengi:**
  1. `System.out.println(secret);` → Error: `non-static variable secret cannot be referenced from a static context` *(kyunki `static` nested class ab azaad hai, uske paas Outer ka link nahi hai)*.
  2. `out.new Inner();` → Error: `qualified new of static class` *(kyunki ab Outer ke object ki zaroorat nahi hai)*.
* **Fix:** `secret` ko `static` banao aur seedha `new Outer.Inner()` likho:

```java
public class java2 {
    public static void main(String[] args) {
        Outer.Inner obj = new Outer.Inner(); // ✅ Seedha object bana
        obj.printSecret();                   // Output: 5
    }
}

class Outer {
    private static int secret = 5; // ✅ static banaya

    static class Inner {
        void printSecret() {
            System.out.println(secret);
        }
    }
}
```

---

## Q3. `Pizza` aur `static class Builder` (Chaining Logic)

* **Asli Logic:** `Builder` ko `static` isliye rakha taaki bina `Pizza` banaye seedha `new Pizza.Builder()` se order form ban sake, aur har method mein `return this;` likhne se `.size("large").cheese(true)` ek hi line mein jud jaate hain!

```java
class Pizza {
    String size;
    boolean cheese;

    private Pizza(Builder b) {
        this.size = b.size;
        this.cheese = b.cheese;
    }

    static class Builder {
        String size;
        boolean cheese;

        Builder size(String size) { this.size = size; return this; }
        Builder cheese(boolean cheese) { this.cheese = cheese; return this; }
        Pizza build() { return new Pizza(this); }
    }
}

// Main mein:
Pizza p = new Pizza.Builder().size("large").cheese(true).build();
```

---

## Q4. Local Variable `effectively final` Trap (Anonymous Class Mein)

```java
int total = 0;
Runnable r = new Runnable() {
    @Override
    public void run() {
        System.out.println(total); // ❌ Compiler Error!
    }
};
total += 5; // Kyunki yahan value badal di!
```

* **Kyun Error Aaya?** Anonymous class ke andar bahar ka local variable tabhi use ho sakta hai jab uski value kabhi change na ho (`final` ya **effectively final**), kyunki Java uski photocopy use karta hai.
* **2 Fixes:**
  1. **Naya `final` variable banao:** `total += 5;` ke baad `final int finalTotal = total;` bana kar usko andar print karo.
  2. **1-element Array use karo:**
     ```java
     int[] total = { 0 };           // ✅ Array reference fixed hai
     total[0] += 5;                 // ✅ Andar ki value badal sakti hai
     Runnable r = new Runnable() {
         @Override
         public void run() {
             System.out.println(total[0]); // Output: 5
         }
     };
     ```

---

## Q5. Anonymous Class Se `Calc` Interface Implement Karna

```java
interface Calc {
    int apply(int a, int b);
}

public class Main {
    public static void main(String[] args) {
        Calc add = new Calc() {
            @Override
            public int apply(int a, int b) {
                return a + b;
            }
        };

        System.out.println(add.apply(10, 20)); // Output: 30
    }
}
```
*(Java 8+ Lambda shortcut: `Calc add = (a, b) -> a + b;`)*

---

## Q6. `new Outer.Inner()` Kab Compile Hoga aur Kab Error Dega?

1. **Compile hoga:** Jab `Inner` ek **`static` nested class** (`static class Inner`) ho, kyunki tab usko Outer ke object ki zaroorat nahi hoti.
2. **Error dega:** Jab `Inner` ek **non-static inner class** (`class Inner`) ho, kyunki tab usko Outer ke object ke saath banana padta hai (`new Outer().new Inner()`).

---

## Q7. `javac` Ke Baad Kitni `.class` Files Banengi aur Naam Kya Honge?

Agar `Outer.java` mein `Outer`, `static class Helper`, `class Inner`, aur 1 Anonymous class hai, toh `javac Outer.java` chalane par **total 4 `.class` files** banengi:
1. `Outer.class` *(Main bahar wali class)*
2. `Outer$Helper.class` *(Static nested class — naam ke beech `$` lagta hai)*
3. `Outer$Inner.class` *(Inner class — naam ke beech `$` lagta hai)*
4. `Outer$1.class` *(Anonymous class — naam nahi hota, isliye `$1`, `$2` number milta hai)*
