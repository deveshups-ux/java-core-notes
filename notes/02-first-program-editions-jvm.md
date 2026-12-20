# 02. First Java Program, Execution Pipeline & Java Editions (JSE vs JEE vs JME)

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Yahan tumne apna pehla **Hello World (`Demo.java`)** likha aur dekha ki `javac` se `.class` banne ke baad **JRE/JVM/CPU** tak output kaise aata hai, saath hi **JSE, JEE, JME** editions ka difference.  
> **Tumhe kya karna hai:** `public static void main(String[] args)` ke har word ka matlab samjho aur terminal mein `javac Demo.java` + `java Demo` (bina `.class` lagaye!) run karne ki aadat daalo.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Full Pipeline:** `Demo.java` $\xrightarrow{\text{javac Demo.java}}$ `Demo.class` (Bytecode) $\xrightarrow{\text{java Demo}}$ **JRE** $\rightarrow$ **JVM** (Interpreter + JIT) $\rightarrow$ Machine Code $\rightarrow$ **CPU** $\rightarrow$ Output.
* **IDE Magic:** VS Code / IntelliJ IDEA "Run" dabane par background mein yahi `javac` aur `java` chalate hain.
* **3 Java Editions:**
  * **JSE (Java SE):** Core Java foundation (OOP, Collections, Threads) — *abhi yahi padh rahe hain*.
  * **JEE (Jakarta EE):** Enterprise Web / Microservices / Banking APIs (*Spring Boot* isi ecosystem par hai).
  * **JME (Java ME):** Chhote IoT / embedded devices.
* **Hello World Anatomy:** `class Demo { public static void main(String[] args) { System.out.println("Hello World!"); } }`
  * **`public`:** JVM kahin se bhi call kar sake.
  * **`static`:** Bina object banaye JVM seedha `main()` call kar sake.
  * **`void`:** JVM ko kuch return nahi karta.
  * **`String[] args`:** Command-line arguments lene ke liye.
  * **`System.out.println()`:** `System` (class) $\rightarrow$ `out` (static `PrintStream` object) $\rightarrow$ `println()` (print + new line).
* **Must-Know Rules & Traps:**
  * Run karte time **`java Demo`** likho (`java Demo.class` ❌ error deta hai!).
  * `public class` ka naam aur `.java` file ka naam **100% same** hona zaroori hai.
  * `main` mein `static` bhoolne par code **compile ho jayega**, par run karne par `Main method not found` error aayega!

---

## 1. Complete Execution Flow (Code Se Output Tak Ka Safar)

Lecture 01 mein humne overview dekha tha; aaj exact flow dekhte hain jab tum `Demo.java` chalate ho:

```text
[ Demo.java ]  ──(javac Demo.java)──▶  [ Demo.class (Bytecode) ]
 (Source Code)       Compiler                 │
                                              │  (java Demo)
                                              ▼
                                       ┌─────────────┐
                                       │     JRE     │
                                       │  ┌───────┐  │
                                       │  │  JVM  │  │  ──▶ Interpreter + JIT
                                       │  └───────┘  │
                                       └──────┬──────┘
                                              ▼
                                      [ Machine Code ] ──▶ [ CPU ] ──▶ [ Output ]
```

* **Step 1 (`javac Demo.java`):** JDK ke andar ka compiler (`javac`) syntax check karta hai aur `.class` file (Bytecode) banata hai.
* **Step 2 (`java Demo`):** JRE start hota hai $\rightarrow$ uske andar **JVM** bytecode load karti hai $\rightarrow$ **Interpreter + JIT** milkar use CPU ke Machine Code (0/1) mein convert karte hain $\rightarrow$ CPU output print karta hai.
* **IDE (VS Code / IntelliJ IDEA):** Ye koi magic nahi karte — jab tum **"Run ▶"** button dabate ho, to IDE background mein yahi `javac` aur `java` commands chalata hai.

---

## 2. JVM, JRE & JDK (Quick Recap + Real Role)

| Term | Asli Kaam (1-Line Revision) |
| :--- | :--- |
| **JVM** | Bytecode ko Machine Code mein convert karke execute karta hai (Interpreter + JIT + GC isi mein hote hain). |
| **JRE** | **JVM + Pre-built Class Libraries** (jaise `System`, `String`, `Math`). Bina JRE ke JVM akeli program nahi chala sakti. |
| **JDK** | **JRE + Development Tools** (`javac`, `jdb` debugger). Code likhne aur compile karne ke liye mandatory hai. |

---

## 3. Java Editions: JSE vs JEE vs JME

Java alag-alag devices aur use-cases ke hisaab se 3 editions mein aati hai:

| Edition | Full Name | Kis Cheez Ke Liye Use Hota Hai? | Examples / Tech |
| :--- | :--- | :--- | :--- |
| **JSE / Java SE** | **Java Standard Edition** | Core Java foundation (Desktop apps, CLI tools, Core OOPs, Collections, Threads). | `Core Java`, Swing, JavaFX, JDBC |
| **JEE / Jakarta EE** | **Java Enterprise Edition** | Bade-bade scalable Web Apps, Distributed Systems, Banking Servers, APIs. *(JSE ke upar build hota hai)* | Servlets, JSP, JPA, **Spring Boot** (Enterprise ecosystem) |
| **JME / Java ME** | **Java Micro Edition** | Chhote embedded devices, IoT, sensors, purane feature phones (kam RAM/CPU wale devices). | Smart Cards, Set-top boxes, IoT |

> 📌 **Tumhare Career Ke Liye Rule:**  
> Abhi hum **JSE (Core Java)** padh rahe hain. Jab ye strong ho jayega, tab hum **Spring Boot** (Enterprise Backend / JEE world) pe jayenge!

---

## 4. Writing & Running First Java Program (`Demo.java`)

### Code:
```java
class Demo {
    public static void main(String[] args) {
        System.out.println("Hello World!");
    }
}
```

### Terminal Commands:
```bash
javac Demo.java   # Compile: Demo.class file banegi
java Demo         # Run: Output aayega -> Hello World!
```

### Har Word Ka Matlab (Anatomy of `main`):
1. `class Demo`: Java mein har code ek `class` ke andar hi likhna padta hai (bina class ke program nahi ban sakta).
2. `public`: Access modifier — taaki JVM kahin se bhi is `main` method ko access/call kar sake.
3. `static`: Bina `Demo` class ka object banaye JVM direct `Demo.main()` ko call kar sakti hai (program start hote waqt koi object bana hi nahi hota!).
4. `void`: Return type — `main` method JVM ko kuch return nahi karta.
5. `main`: Fixed method name — JVM yahin se execution start karti hai (program ka **entry point**).
6. `String[] args`: Command-line arguments accept karne ke liye array (e.g., `java Demo arg1 arg2`).
7. `System.out.println(...)`:
   * `System` = Ek built-in class (`java.lang` package mein).
   * `out` = `System` class ka static variable (`PrintStream` type ka, jo console/screen ko point karta hai).
   * `println()` = Method jo text print karke cursor ko **next line** par le jaata hai (`print()` same line par rakhta hai).

---

## 5. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac` Compiler):** Compile time par file name, class rules aur syntax check karta hai.
* **Runtime Trap (`java` / JVM):** Code compile hone ke baad execution ke time entry point ya command galat hone par crash aata hai.

### ⚠️ Trap 1: Run Karte Waqt `java Demo.class` Likhna (Runtime Trap)
* **Kya hota hai:** `javac Demo.java` chalane ke baad developer `Demo.class` file dekh kar run karne ke liye `java Demo.class` type kar deta hai.
* **Nateeja:** JVM `Demo` naam ke package ke andar `class` naam ki class dhundhne lagti hai aur Runtime Error phenkti hai: `Error: Could not find or load main class Demo.class`.
```bash
javac Demo.java   # ✅ Compile: file name + .java
java Demo.class   # ❌ Runtime Error!
java Demo         # ✅ Run: SIRF class name (no extension)
```
* **Fix:** Compile mein `.java` lagao, aur run mein sirf class ka naam (`java Demo`) likho.

### ⚠️ Trap 2: File Name aur `public class` Name Mismatch (Gatekeeper Trap)
* **Kya hota hai:** File ka naam `First.java` rakha aur andar `public class Demo` likh diya.
* **Nateeja:** Gatekeeper (`javac`) code compile hi nahi hone dega (`class Demo is public, should be declared in a file named Demo.java`). *(Agar class `public` nahi hai to compile ho jayega, par `.class` file `Demo.class` hi banegi aur run `java Demo` se hoga, `First` se nahi).*
```java
// File: First.java
public class Demo { } // ❌ Gatekeeper Error: file name 'Demo.java' hona chahiye!
```
* **Fix:** Hamesha `public class` ka naam aur `.java` file ka naam exact same (`PascalCase`) rakho.

### ⚠️ Trap 3: `main()` Mein `static` Ya `String[] args` Bhool Jaana (Runtime Trap)
* **Kya hota hai:** Tumne `public void main(String[] args)` (bina `static` ke) ya `public static void main()` (bina `String[] args` ke) likh diya.
* **Nateeja:** **Gatekeeper (`javac`) ise PASS kar dega!** Kyunki syntax valid hai (Java use ek normal method samjhega). Lekin **`java Demo`** run karne par **Runtime Error** aayega: `Main method not found` ya `Main method is not static`.
```java
public class Demo {
    public void main(String[] args) { // ❌ Compiles fine, crashes at Runtime!
        System.out.println("Hi");
    }
}
```
* **Fix:** Entry point signature hamesha exact rakho: `public static void main(String[] args)`.

### ⚠️ Trap 4: "Spring Boot Padhne Ke Liye Pehle JEE (Servlets/JSP) Master Karna Padega?" (Conceptual Trap)
* **Kya hota hai:** Naye devs sochte hain JEE aur Spring Boot do alag competing cheezein hain ya purana JSP ratna zaroori hai.
* **Nateeja:** Faltu mein 2 mahine purani legacy tech par time waste ho jaata hai.
* **Asli Logic:** **JEE (Jakarta EE)** official enterprise specification hai (Servlets, JPA), aur **Spring Boot** usi ke standards (Tomcat Servlet container, JPA) ko wrap karke 10x fast backend banata hai.
* **Fix:** Seedha **JSE (Core Java) $\rightarrow$ Spring Boot** jao (Servlets ka bas basic request-response idea kaafi hai).

---

## 6. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Why is the `main` method `public`, `static`, and `void` in Java?
* **Interviewer ko aise answer dena hai:**
  > *"The `main` method is **`public`** so that the JVM can access and invoke it from outside the class. It is **`static`** because the JVM needs to call it as the program's entry point without creating an instance/object of the class first. It is **`void`** because the `main` method doesn't return any value back to the JVM once execution finishes."*

---

### Q2. What is the difference between JSE, JEE, and JME?
* **Interviewer ko aise answer dena hai:**
  > *"**JSE (Java Standard Edition)** provides the core Java libraries and APIs used for basic and desktop applications. **JEE (Java Enterprise Edition / Jakarta EE)** builds on top of JSE to provide APIs for large-scale, distributed web and enterprise applications like Servlets and JPA. **JME (Java Micro Edition)** is a lightweight version designed for resource-constrained embedded and IoT devices."*

---

### Q3. Can we compile and run a Java program without a `main` method?
* **Interviewer ko aise answer dena hai:**
  > *"Yes, we can **compile** a class without a `main` method (for example, utility or model classes), because `javac` only checks syntax. However, we **cannot directly execute** that class using the `java` command without a `main` method (in Java 7+), as the JVM requires `public static void main(String[] args)` as the entry point."*

---

### Q4. Can a `.java` file have a different name from the class inside it?
* **Interviewer ko aise answer dena hai:**
  > *"If the class is declared as **`public`**, the `.java` file name must exactly match the public class name; otherwise, it causes a compilation error. However, if the class is not `public` (package-private), the file can have a different name—though the generated `.class` file will still carry the class's name, not the source file's name."*

---

### Q5. What happens behind the scenes when you run `javac Demo.java` and `java Demo`?
* **Interviewer ko aise answer dena hai:**
  > *"`javac Demo.java` invokes the Java compiler, which checks syntax and compiles the source code into platform-independent bytecode (`Demo.class`). Then `java Demo` starts the JRE and JVM, which loads `Demo.class`, verifies the bytecode, and uses the Interpreter and JIT compiler to translate it into native machine code for the CPU to execute."*
