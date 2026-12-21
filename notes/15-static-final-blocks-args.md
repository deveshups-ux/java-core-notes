# 15. `static`, `final`, Static Block aur `String[] args`
 
> **Bhai, pehle yeh sun:**
> `static` wahi cheez hai jo tumhe lecture 11 se confuse kar rahi thi (`public static void main` mein). Aaj uska asli, poora jawab milega. Aur `final` ko tum JS ke `const` se jod ke ek second mein samajh jaoge.
>
> `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.
 
---
 
## 🗺️ Raasta (kahani ek line mein)
 
```
Problem: 10,000 students ka college ka naam same hai, 10,000 baar store kyun?
        ↓
1. static variable          → poori class ke liye ek shared copy
        ↓
2. static method            → bina object ke call, par kuch limits
        ↓
3. main() static kyun hai   → ab tak ka sabse bada "aha!" moment
        ↓
4. static block             → class load hote hi, main se bhi pehle
        ↓
5. final                    → "lock laga do" (variable, method, class)
        ↓
6. static final             → asli constants
        ↓
7. String[] args            → main ke bracket mein jo likha hai, uska matlab
```
 
---
 
## 1. `static` variable: ek copy, sabke liye
 
Lecture 12 mein har `Student` object ke andar uske apne variables the. Ab socho:
 
```java
class Student {
    String name;
    String college = "RMLAU";    // har student ke andar ek copy
}
```
10,000 students → `"RMLAU"` 10,000 baar. RAM waste. Aur kal college ka naam badla toh 10,000 jagah badlo.
 
**Solution: `static`**
 
```java
class Student {
    String name;                       // instance: har student ka alag
    static String college = "RMLAU";   // static: poori class ki ek hi copy
    static int totalStudents = 0;
 
    Student(String name) {
        this.name = name;
        totalStudents++;               // har naye object par shared counter +1
    }
}
 
new Student("Ram");
new Student("Shyam");
System.out.println(Student.totalStudents);   // 2
```
 
**Samjho:**
- `name` har object ka **apna** hai (ID card jaisa).
- `college` aur `totalStudents` **class ke hain**, sab objects ke beech **shared** (notice board jaisa). Ek jagah badlo, sab ko dikhega.
 
> **Lecture 11 ka notice board yaad hai?** Notice board college ka tha, kisi ek student ka nahi. Wahi `static` hai: **class ka**, object ka nahi.
 
**Memory kahan?** Static variable ki ek hi copy hoti hai, class ke saath. (Textbooks ise "Method Area / Metaspace" kehte hain. Modern HotSpot mein asli storage class ke `Class` object ke andar Heap mein hota hai. Interview mein "ek hi shared copy, class-level" bolna kaafi hai.)
 
---
 
## 2. `static` method: bina object ke call
 
```java
class Student {
    static int totalStudents = 0;
 
    static void showCount() {
        System.out.println("Total: " + totalStudents);
    }
}
 
Student.showCount();    // ✅ object banaye bina, class ke naam se
```
Jaise `Math.sqrt(16)`: tumne kabhi `new Math()` nahi likha, seedha `Math.sqrt` chalaya. Wahi static method hai.
 
> **Lecture 13 se connect:** `Math` class ka constructor `private` hai, taaki koi uska object bana hi na sake. Kyunki uski zaroorat hi nahi, saare methods static hain.
 
### Static method ke 3 rules (yaad kar lo)
 
| # | Rule | Kyun |
|---|---|---|
| 1 | Call karo `ClassName.method()` se | Object chahiye hi nahi |
| 2 | Andar se **non-static variable/method seedha nahi** use kar sakte | Static ke paas `this` hi nahi hota (kaunsa object?) |
| 3 | Non-static method ke andar se static cheezein **aaram se** use kar sakte hain | Class ki cheez sabko dikhti hai |
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (rule 2):**
> ```java
> class Student {
>     String name;
>     static void show() {
>         System.out.println(name);    // ❌
>     }
> }
> ```
> **Error:**
> ```
> error: non-static variable name cannot be referenced from a static context
> ```
> **Kyun?** `show()` class ka hai, aur `name` har object ka alag. Compiler ko nahi pata kaunse student ka `name` print karna hai. Ek ID card tabhi dikhega jab student (object) saamne ho.
>
> **Fix:** `show()` ko non-static banao, ya static method ke andar object bana ke use karo: `new Student().name`.
>
> **Yeh wahi error hai** jo lecture 11 mein `main` se `sub(10, 5)` bulane par aaya tha. Same jad.
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (`static` kahan lagta hai):**
> `static` **variable** aur **method** par lagta hai. Normal (top-level) class par nahi: `static class Student { }` ❌. (Class ke andar class ke liye `static` alag topic hai, aage aayega.)
 
> **Chhoti baat:** `s1.showCount()` bhi compile ho jaata hai, par warning milti hai. Hamesha `Student.showCount()` likho, taaki saaf dikhe ki yeh class ka hai.
 
---
 
## 3. `main` `static` kyun hai? (Ab tumhara purana sawaal solve)
 
```java
public static void main(String[] args)
```
 
Program chalte waqt **koi object bana hi nahi hota**. JVM ko `main` bulana hai. Agar `main` non-static hota, toh JVM ko pehle `new Main()` karna padta. Par:
- Kaunsa constructor chalayega? Agar `Main(int x)` hota toh `x` kya dega?
- Ye "murgi pehle ya ande" jaisa ho jaata: `main` chalane ke liye object chahiye, object banane ke liye code chahiye, code `main` mein hota hai.
 
`static` hone se JVM seedha `Main.main(args)` bula leta hai, bina object ke.
 
**Ab sab connect ho gaya:**
- `public` → JVM kahin se bhi bula sake
- `static` → bina object ke
- `void` → kuch return nahi karta
- `main` → JVM isi naam ko dhoondta hai
- `String[] args` → section 7 mein
 
> **Interesting:** Bilkul naye Java (25 aur upar) mein "instance main" aur chhoti `void main()` jaisi suvidha aayi hai, jo beginners ke liye `static` aur `String[] args` hata deti hai. Par classic form `public static void main(String[] args)` hi har jagah chalta hai, interview mein bhi wahi poochha jaata hai, aur seekhne ke liye wahi rakho.
 
---
 
## 4. Static Block: class load hote hi, `main` se bhi pehle
 
```java
public class App {
    static String dbUrl;
 
    static {
        dbUrl = "jdbc:postgresql://localhost:5432/kaido";
        System.out.println("1. Static block chala");
    }
 
    public static void main(String[] args) {
        System.out.println("2. Main chala, DB: " + dbUrl);
    }
}
```
 
**Output:**
```
1. Static block chala
2. Main chala, DB: jdbc:postgresql://localhost:5432/kaido
```
 
**Matlab:** Class pehli baar use hote hi (load + initialize), static block **ek baar** chalta hai. `main` uske baad. Isko "class ka one-time setup" samjho (jaise config load karna).
 
### Poora execution order (ek example se samjho)
 
```java
public class Demo {
    static { System.out.println("static block"); }          // (A)
    { System.out.println("instance block"); }               // (B)
    Demo() { System.out.println("constructor"); }           // (C)
 
    public static void main(String[] args) {
        System.out.println("main start");
        new Demo();
        new Demo();
    }
}
```
 
**Output:**
```
static block
main start
instance block
constructor
instance block
constructor
```
 
**Order yaad rakho:**
1. **Static block** → class load par, **sirf ek baar** (sabse pehle)
2. `main` chalta hai
3. Har `new` par: **Instance block** → phir **Constructor** (har object ke liye)
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (`main` ke bina static block):**
> Purane Java (6) mein static block bina `main` ke bhi chal jaata tha. Naye Java mein launcher pehle `main` dhoondta hai, na mile toh error:
> ```
> Error: Main method not found in class App
> ```
> Toh static block se program "chalane" ki koshish mat karo.
 
---
 
## 5. `final`: lock laga do
 
> **`final` = "ab isko badal nahi sakte".** Kahan lagaya, uske hisaab se matlab alag.
 
| `final` kahan? | Matlab | Example |
|---|---|---|
| **Variable** | Dobara value assign ❌ | `final int MAX = 100;` |
| **Method** | Child class override ❌ | `final void verifyPayment() { }` |
| **Class** | Koi `extends` ❌ | `final class String` |
 
(Method aur class wale `final` ka poora maza inheritance chapter mein aayega. Abhi bas yaad rakho.)
 
### Variable wala `final`
 
```java
final int MAX = 100;
MAX = 200;       // ❌ error: cannot assign a value to final variable MAX
```
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (sabse badi galti, final ka object wala trap):**
> **`final` object ko immutable nahi banata. Sirf remote lock hota hai.**
> ```java
> final Student s = new Student("Ram");
>
> s.name = "Shyam";           // ✅ chalega! object ke andar ka data badal sakte ho
> s = new Student("Ali");     // ❌ error: cannot assign a value to final variable s
> ```
> **Kyun?** `final` `s` ke andar likhe **address** ko lock karta hai. Address ek hi object par fixed hai. Par us object ke andar ka data badalna alag cheez hai.
>
> **Tumhare JS wale experience se:** Bilkul `const` jaisa.
> ```js
> const s = { name: "Ram" };
> s.name = "Shyam";   // ✅
> s = {};             // ❌
> ```
> **Poora object lock chahiye** (immutable)? Fields `private final` rakho aur setters mat do (jaise `String` hai).
 
### Blank `final` (bina value diye)
```java
class Student {
    final int id;                    // value abhi nahi di
 
    Student(int id) {
        this.id = id;                // ✅ constructor mein sirf ek baar set
    }
}
```
Blank `final` ko **sirf ek baar** set kar sakte ho. Instance wale ko **constructor** mein, aur `static final` wale ko declaration par ya **static block** mein. Set hi nahi kiya toh compile error:
```
error: variable id not initialized in the default constructor
```
 
---
 
## 6. `static final`: asli constants
 
`static` (ek hi copy) + `final` (badal nahi sakte) = poori class ka pakka constant.
 
```java
public class Config {
    public static final int MAX_RETRIES = 3;
    public static final double TAX_RATE = 0.18;
}
 
int tax = Config.MAX_RETRIES;
```
- **Naming:** `UPPER_SNAKE_CASE` (sab bade letters, beech mein `_`).
- Tumhare backend project mein jo magic numbers aate hain (`3`, `0.18`), unko aise naam do. Code padhne mein saaf, aur badalna ho toh ek jagah.
 
---
 
## 7. `String[] args`: terminal se input
 
`main` ke bracket mein jo `String[] args` hota hai, woh terminal se bheji hui values ka array hai.
 
```bash
javac CliTool.java
java CliTool prod 8080
```
```java
public class CliTool {
    public static void main(String[] args) {
        System.out.println(args.length);   // 2
        System.out.println(args[0]);       // prod
        System.out.println(args[1]);       // 8080  (String hai!)
    }
}
```
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (args ke 2 traps):**
> 1. **Kuch na bhejo** (`java CliTool`) → `args` `null` **nahi**, **khali array** hota hai (`length == 0`). Par `args[0]` likha toh:
>    ```
>    java.lang.ArrayIndexOutOfBoundsException: Index 0 out of bounds for length 0
>    ```
>    **Fix:** pehle `if (args.length > 0)` check karo.
> 2. **Number bhi `String` hi aata hai.** `"8080" + 1` = `"80801"`, `8081` nahi. Number chahiye toh:
>    ```java
>    int port = Integer.parseInt(args[1]);
>    ```
 
Tumhare Node.js ke `process.argv` jaisa hi hai.
 
---
 
## 8. Ek aur trap: static method ka "override"
 
```java
class Parent {
    static void hello() { System.out.println("Parent"); }
}
class Child extends Parent {
    static void hello() { System.out.println("Child"); }
}
 
Parent p = new Child();
p.hello();          // Parent  (Child nahi!)
```
Static method ka **override nahi hota**, isko **Method Hiding** kehte hain. Static method ka faisla **compile time par reference ke type (`Parent`)** se hota hai, object (`Child`) se nahi. Override sirf non-static methods par hota hai (inheritance chapter mein detail aayegi).
 
---
 
## 9. Interview mein aise bolna
 
**Q1. `main` static kyun hai, aur static method instance variable seedha kyun use nahi kar sakta?**
> `main` static hai taaki JVM program shuru karne ke liye class ka object banaye bina use call kar sake. Static methods class ke hote hain, object ke nahi, unke paas `this` reference nahi hota, isliye woh bina explicit object ke instance variables ya methods ko access nahi kar sakte.
 
**Q2. `final` keyword ko variables, methods aur classes ke saath samjhao.**
> `final` variable initialize hone ke baad reassign nahi ho sakta. `final` method ko subclass override nahi kar sakti. `final` class ko extend nahi kiya ja sakta (jaise `String`).
 
**Q3. Reference `final` ho toh kya object ke fields badal sakte hain?**
> Haan, agar object mutable hai. `final` sirf reference ko kisi aur object par reassign hone se rokta hai, object ko immutable nahi banata. Immutable banane ke liye class ko aise design karna padta hai (jaise `String`).
 
**Q4. Static block kya hai aur kab chalta hai?**
> Class pehli baar load aur initialize hote waqt ek baar chalta hai, `main` ya kisi constructor se pehle. Complex static variables initialize karne ke kaam aata hai.
 
**Q5. Kya static method override ho sakta hai?**
> Nahi. Overriding runtime polymorphism hai (object ke hisaab se), jabki static methods compile time par class/reference type se resolve hote hain. Subclass mein wahi static method likhna **Method Hiding** kehlata hai.
 
---
 
## 10. Khud karke dekho (practice)
 
**Q1.** `Student` class mein `static int count` rakho jo har naya object banne par badhe. 3 students banao aur `Student.count` print karo. (Phir socho: `count` ko non-static kar do toh kya print hoga?)
 
**Q2. Error batao aur theek karo:**
```java
class Counter {
    int value = 0;
    static void increment() {
        value++;
    }
}
```
 
**Q3. Output batao:**
```java
public class T {
    static { System.out.println("A"); }
    { System.out.println("B"); }
    T() { System.out.println("C"); }
    public static void main(String[] args) {
        System.out.println("D");
        new T();
    }
}
```
 
**Q4. Kaunsi line error degi aur kyun?**
```java
final Student s = new Student("Ram");
s.name = "Amit";      // line 1
s = new Student("X"); // line 2
```
 
**Q5.** `static final double PI = 3.14;` ko `Config` class ke andar rakha. Doosri class se kaise use karoge? Aur naam `PI` bade letters mein kyun?
 
**Q6.** `java App 10 20` chalaya. `args[0] + args[1]` print karoge toh `30` aayega ya kuch aur? Sahi `30` kaise nikaloge?
 
**Q7.** `java App` (bina kuch bheje) chalaya aur code mein `args[0]` print kiya. Kaunsa exception aayega?
 
---
 
## ⚡ 1-Page Revision
 
- **`static`** = class ka, object ka nahi. **Ek hi shared copy** (notice board).
- Static variable: shared counter / common data. Static method: `ClassName.method()`.
- **Static method ke andar** non-static variable/method seedha ❌ (`this` nahi hota). **Non-static ke andar** static ✅.
- `static` variable/method par lagta hai, normal top-level class par nahi.
- **`main` static** kyunki program shuru hone par koi object nahi hota.
- **Order:** Static block (class load, ek baar) → `main` → har `new` par: Instance block → Constructor.
- **`final`:** variable (reassign ❌), method (override ❌), class (extend ❌).
- **`final` object ka trap:** reference lock hota hai, object ka data nahi (JS `const` jaisa). `s.name = ...` ✅, `s = new ...` ❌.
- **Blank final:** instance → constructor mein; static final → declaration ya static block mein.
- **`static final`** = constant, naam `UPPER_SNAKE_CASE`.
- **`String[] args`:** terminal ke inputs, hamesha `String`. Kuch na do toh **khali array** (`length 0`), `null` nahi. `args[0]` pe `ArrayIndexOutOfBoundsException`.
- **Static method override nahi hota** → **Method Hiding**.
- **Agla topic (lecture 16):** Encapsulation, jahan `private` + getters/setters aur `final` ka asli istemal dikhega.
 
