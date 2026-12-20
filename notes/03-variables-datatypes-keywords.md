# 03. Variables, Identifiers, Data Types, Literals & Keywords

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein Java ke **Variables, Identifiers, Keywords, Literals** aur saare **8 Primitive Data Types** (`byte` se `boolean` tak) unki memory size aur range ke saath padhaye gaye hain.  
> **Tumhe kya karna hai:** Har data type ki exact byte range ratne ki zaroorat nahi — bas **`int` vs `long` (`L`), `double` vs `float` (`f`), Unicode `char` (2B), aur `boolean`** ke rules code mein try karke pakke kar lo!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Variable:** RAM mein named dabba (`int age;` = Declaration; `int age = 21;` = Declaration + Initialization).
* **Identifiers & Conventions:** Letters, digits, `_`, `$` allowed; digit se start ❌; keywords (`class`, `int`) ❌. Style: `camelCase` (vars/methods), `PascalCase` (classes), `UPPER_SNAKE_CASE` (constants).
* **Keywords vs Literals:** Keywords = reserved compiler words (`int`, `final`); Literals = fixed constant values (`10`, `3.14f`, `'A'`, `true`, `1_00_000`, `0b1010`, `0xFF`).
* **8 Primitives (Sabhi OS Par Fixed Size):**
  * **Integers (Range $-2^{n-1}$ to $2^{n-1}-1$):** `byte` (1B: `-128` to `127`), `short` (2B), **`int` (4B — Default)**, `long` (8B — **`L` lagao**, e.g. `10000000000L`).
  * **Decimals (IEEE 754):** `float` (4B — **`f` compulsory**, `3.14f`), **`double` (8B — Default)**.
  * **Char & Boolean:** `char` (2B **Unicode UTF-16**, `0` to `65,535`, single quotes `'A'`), `boolean` (sirf `true`/`false` — `0`/`1` ❌).
* **Non-Primitive (Reference):** `String`, Arrays, Classes, Interfaces (Heap address store karte hain).
* **Top Traps:**
  * `float f = 3.14;` ❌ error (`3.14` default `double` hai $\rightarrow$ `3.14f`).
  * `long x = 10000000000;` ❌ error (literal default `int` hai $\rightarrow$ `L` lagao).
  * Local variables ko default `0` nahi milta (use se pehle initialize karo).
  * `byte b = 127; b++;` crash nahi hota — wrap hoke **`-128`** ban jaata hai (Overflow)!

---

## 1. Variables, Declaration & Definition

* **Variable kya hai?** RAM (memory) ke andar ek **named container**, jisme hum data store karte hain taaki baad mein use ya update kar sakein.
* **Java Strongly-Typed hai:** Har variable ko use karne se pehle uska **data type** batana compulsory hai (JS/Python ki tarah `let x = 10` nahi chalta).

### Declaration vs Definition (Initialization)
```java
int age;        // 1. Declaration: sirf bataya ki 'age' naam ka int box banao
age = 21;       // 2. Assignment / Initialization: box mein value daali

int score = 95; // 3. Declaration + Initialization (Definition) ek saath
```

### Alternative Ways to Declare Variables
```java
int a = 10, b = 20, c = 30;  // Same type ke multiple variables ek line mein
int x, y;                    // Multiple declaration, values baad mein de sakte hain
x = y = 50;                  // Chained assignment (x aur y dono 50)
```

> 💡 **Black Box Model of Learning (Lecture Tip):**  
> Shuruat mein har cheez ki deep internal implementation (jaise `System.out` andar se kaise bana hai) jaan-ne ki zaroorat nahi hoti — use ek **Black Box** maan ke input/output samjho. Jaise-jaise OOPs aur Classes aage padhoge, box khulta jayega!

---

## 2. Identifiers & Naming Conventions

**Identifier** = Wo naam jo tum kisi **Variable, Class, Method, ya Package** ko dete ho.

### Rules (Compiler Todne Nahi Dega):
1. Allowed characters: `A-Z`, `a-z`, `0-9`, `_` (underscore), `$` (dollar).
2. Digit (`0-9`) se **start nahi** ho sakta (`int 1num` ❌, `int num1` ✅).
3. Space ya special characters (`@`, `#`, `-`) allowed **nahi** hain.
4. **Case-sensitive:** `age` aur `Age` do alag variables hain.
5. Java **Keywords** ko identifier nahi bana sakte (`int class = 5;` ❌).

### Industry Naming Conventions (Best Practice):
* **Variables & Methods:** `camelCase` $\rightarrow$ `userAge`, `calculateTotal()`
* **Classes & Interfaces:** `PascalCase` $\rightarrow$ `BankAccount`, `Demo`
* **Constants (`final`):** `UPPER_SNAKE_CASE` $\rightarrow$ `MAX_RETRIES`, `PI`

---

## 3. Keywords & Literals

* **Keywords (Reserved Words):** Wo predefined words jinka Java compiler ke liye pehle se fixed matlab hai (e.g., `class`, `public`, `static`, `void`, `int`, `if`, `else`, `return`, `final`). Total ~50+ keywords hain — inhe variable naam nahi rakh sakte.
* **Literals:** Wo **actual fixed constant value** jo tum kisi variable mein assign karte ho.
  ```java
  int count = 100;         // 100 -> Integer literal
  int money = 1_00_000;    // Underscore allowed for readability (output: 100000)
  int bin = 0b1010;        // Binary literal (10)
  int hex = 0xFF;          // Hexadecimal literal (255)
  float pi = 3.14f;        // 3.14f -> Float literal
  char grade = 'A';        // 'A' -> Char literal (single quotes)
  String name = "Devesh";  // "Devesh" -> String literal (double quotes)
  boolean isDone = true;   // true/false -> Boolean literal
  ```
  *(Note: `true`, `false`, aur `null` technically **literals** hain, keywords nahi — par inhe bhi identifier nahi bana sakte!)*

---

## 4. Data Types in Java (Overview)

```text
                        Data Types in Java
                                │
          ┌─────────────────────┴─────────────────────┐
          ▼                                           ▼
  Primitive (8 Types)                     Non-Primitive (Reference)
  (Fixed size, direct value)              (Stores memory address/reference)
   ├── Integer: byte, short, int, long     ├── String
   ├── Floating: float, double             ├── Arrays
   ├── Character: char                     ├── Classes & Objects
   └── Boolean: boolean                    └── Interfaces
```

---

## 5. All 8 Primitive Data Types (Size, Range & Binary Logic)

### A. Integer Types (Whole Numbers)
Memory mein numbers **Binary (0 aur 1)** mein store hote hain. Negative numbers store karne ke liye Java **2's Complement** use karti hai (leftmost bit = **Sign Bit**: `0` matlab positive, `1` matlab negative).

* **Range Formula ($n$ bits ke liye):** **$-2^{n-1}$ to $2^{n-1} - 1$**  
  *(Negative side mein 1 number zyada kyun hota hai? Kyunki `0` positive side ka ek slot le leta hai!)*

| Data Type | Size | Bits ($n$) | Range | Default Value (Class field) | Use Case |
| :--- | :---: | :---: | :--- | :---: | :--- |
| **`byte`** | 1 byte | 8 | `-128` to `127` | `0` | File streams, raw bytes, chhote numbers |
| **`short`** | 2 bytes | 16 | `-32,768` to `32,767` | `0` | Memory-constrained legacy arrays |
| **`int`** | 4 bytes | 32 | ~ `-2.14 Billion` to `+2.14 Billion` ($-2^{31}$ to $2^{31}-1$) | `0` | **Default choice** for integers |
| **`long`** | 8 bytes | 64 | ~ $-9.22 \times 10^{18}$ to $+9.22 \times 10^{18}$ | `0L` | Timestamps, IDs, bade numbers (`L` suffix zaroori) |

#### Binary & 2's Complement (Quick Check):
* `+5` in 8-bit `byte` = `0000 0101`
* `-5` nikalne ke liye **2's Complement** lo:
  1. Bits flip karo (1's complement): `1111 1010`
  2. `+1` add karo: `1111 1011` $\rightarrow$ Yahi `-5` hai!

---

### B. Floating-Point Types (Decimal / Real Numbers)
Ye **IEEE 754 standard** follow karte hain (approximate values store karte hain).

| Data Type | Size | Precision | Suffix | Default Value | Note |
| :--- | :---: | :--- | :---: | :---: | :--- |
| **`float`** | 4 bytes | ~6–7 decimal digits | **`f` / `F` compulsory** | `0.0f` | Kam precision, kam memory |
| **`double`** | 8 bytes | ~15 decimal digits | optional (`d`) | `0.0d` | **Default choice** for decimals |

---

### C. Character & Boolean Types

| Data Type | Size | Range / Values | Encoding / Note |
| :--- | :---: | :--- | :--- |
| **`char`** | **2 bytes** (16 bits) | `0` to `65,535` (Unsigned) | **Unicode (UTF-16)** use karta hai — isliye sirf English nahi, Hindi/emojis/Chinese chars bhi store kar sakta hai! |
| **`boolean`** | JVM-dependent (~1 byte in memory, logically 1 bit) | Sirf `true` ya `false` | `0` ya `1` numbers allow **nahi** hain. |

---

## 6. Code Example: All 8 Primitives Together

```java
public class DataTypesDemo {
    public static void main(String[] args) {
        byte age = 21;
        short year = 2026;
        int salary = 85000;
        long worldPop = 8_100_000_000L; // 'L' lagana zaroori hai

        float pi = 3.14159f;            // 'f' lagana zaroori hai
        double preciseVal = 99.987654321;

        char grade = 'A';               // Single quotes only
        boolean isJavaFun = true;       // Only true / false

        System.out.println("Age: " + age + ", Pop: " + worldPop);
        System.out.println("Pi: " + pi + ", Grade: " + grade + ", Fun: " + isJavaFun);
    }
}
```

---

## 7. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac` Compiler):** Variable types, literal limits aur initialization rules compile time par check karke galat code wahin rok deta hai.
* **Runtime Trap:** Jab code compile pass ho jaaye, lekin execution mein integer wrap-around (overflow) galat value bana de.

### ⚠️ Trap 1: `float pi = 3.14;` Likhne Par Error (Gatekeeper Trap)
* **Kya hota hai:** Java mein koi bhi bina-suffix decimal number (jaise `3.14`) by default 8-byte **`double`** maana jaata hai.
* **Nateeja:** Gatekeeper 8-byte `double` ko bina permission 4-byte `float` mein nahi daalne deta aur compile error deta hai (`possible lossy conversion from double to float`).
```java
float pi = 3.14;  // ❌ Gatekeeper Error: 3.14 is double!
float pi = 3.14f; // ✅ 'f' suffix lagane se float literal ban gaya
```
* **Fix:** `float` ke har decimal literal ke end mein `f` ya `F` lagao.

### ⚠️ Trap 2: `long big = 10000000000;` Likhne Par Error (Gatekeeper Trap)
* **Kya hota hai:** Variable chahe 8-byte `long` ho, par right-hand side ka literal `10000000000` by default **`int`** samjha jaata hai — jo `int` ki 2.14 Billion limit cross kar gaya!
* **Nateeja:** Gatekeeper `long` mein assign karne se pehle hi right-side literal par compile error de deta hai (`integer number too large`).
```java
long phone = 9580919677;  // ❌ Gatekeeper Error: int limit cross!
long phone = 9580919677L; // ✅ 'L' suffix zaroori hai
```
* **Fix:** Bade integer literals ke end mein capital **`L`** lagao.

### ⚠️ Trap 3: JS / C++ Ki Aadat — `if (1)` Ya `boolean b = 1;` (Gatekeeper Trap)
* **Kya hota hai:** JS mein `1` truthy hota hai aur C/C++ mein non-zero `true` hota hai, par Java mein `boolean` aur `int` ka koi rishta nahi hai.
* **Nateeja:** Gatekeeper turant compile error dega (`int cannot be converted to boolean`).
```java
boolean ok = 1; // ❌ Gatekeeper Error!
if (1) { }      // ❌ Gatekeeper Error!
```
* **Fix:** Sirf `true`, `false`, ya boolean condition (`if (count > 0)`) use karo.

### ⚠️ Trap 4: Local Variable Bina Initialize Kiye Print Karna (Gatekeeper Trap)
* **Kya hota hai:** Log padhte hain ki `int` ki default value `0` hoti hai, lekin default values (`0`, `false`, `null`) sirf **Class/Instance fields** ko milti hain — method ke andar ke **Local Variables** ko Java default value **nahi** deti!
* **Nateeja:** Gatekeeper compile error dekar code rok dega (`variable x might not have been initialized`).
```java
public static void main(String[] args) {
    int x;
    System.out.println(x); // ❌ Gatekeeper Error: x initialized nahi hai!
}
```
* **Fix:** Local variable ko use karne se pehle explicit value (`int x = 0;`) zaroor do.

### ⚠️ Trap 5: Integer Overflow — Silent Wrap-Around (Runtime Trap)
* **Kya hota hai:** `byte` ki range `-128` se `+127` tak hoti hai. Jab `b = 127` mein `b++` chalega, to `128` store karne ki jagah bits ghoom kar negative side par chali jaati hain.
* **Nateeja:** Koi crash/error **nahi** aata — value silently **`-128`** ban jaati hai (aur loop ya calculation galat ho sakti hai)!
```java
byte b = 127;
b++;                   // ✅ Gatekeeper pass (runtime par silent overflow!)
System.out.println(b); // Output: -128 !!
```
* **Fix:** Agar value range ke paas pahunch sakti hai, to `int` ya `long` use karo.

### ⚠️ Trap 6: `char` aur `String` Quotes Mix Karna (Gatekeeper Trap)
* **Kya hota hai:** JS mein `'A'` aur `"A"` dono String hain, par Java mein `'A'` ek 2-byte primitive `char` hai aur `"A"` ek `String` object hai.
* **Nateeja:** Gatekeeper `char c = "A";` par compile error dega (`String cannot be converted to char`).
* **Fix:** `char` ke liye single quotes `'A'` aur `String` ke liye double quotes `"A"` use karo.

---

## 8. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Why is `char` 2 bytes in Java instead of 1 byte like in C/C++?
* **Interviewer ko aise answer dena hai:**  
  > *"C and C++ use **ASCII**, which only represents 256 characters and fits in 1 byte. Java uses **Unicode (UTF-16)** to support global languages, symbols, and characters across the world (over 65,000 characters), which requires **2 bytes (16 bits)**, making `char` an unsigned type ranging from `0` to `65,535`."*

---

### Q2. Why are the sizes of primitive data types fixed in Java (unlike C/C++)?
* **Interviewer ko aise answer dena hai:**  
  > *"In C/C++, `int` size depends on the OS/CPU architecture (2 bytes on 16-bit, 4 bytes on 32/64-bit). In Java, primitive sizes are strictly **fixed by the language specification** (e.g., `int` is always 4 bytes everywhere) to guarantee **platform independence**—so the same bytecode behaves identically on Windows, Linux, and macOS."*

---

### Q3. Why does `float f = 3.14;` cause a compilation error?
* **Interviewer ko aise answer dena hai:**  
  > *"In Java, any floating-point literal without a suffix is treated as a **`double`** (64-bit) by default. Assigning a 64-bit `double` directly to a 32-bit `float` risks losing precision, so the compiler throws a 'possible lossy conversion' error unless we explicitly append **`f`** (`3.14f`) or cast it."*

---

### Q4. Why is the range of `byte` `-128` to `+127` instead of `-127` to `+127`?
* **Interviewer ko aise answer dena hai:**  
  > *"Java stores signed integers using **2's complement** representation. With 8 bits, there are $2^8 = 256$ possible combinations. Half are negative (`-128` to `-1`, i.e., 128 values), and the other half start from `0` (`0` to `127`, also 128 values). Since `0` occupies one slot on the positive side, the max positive value stops at `127` while the negative side goes down to `-128`."*

---

### Q5. What is the difference between a Keyword, an Identifier, and a Literal?
* **Interviewer ko aise answer dena hai:**  
  > *"A **Keyword** is a reserved word with a predefined meaning to the compiler (like `int` or `class`). An **Identifier** is a user-defined name given to variables, methods, or classes (like `userAge`). A **Literal** is the actual constant value assigned to a variable (like `21`, `'A'`, or `true`)."*

---

### Q6. What is the size of `boolean` in Java, and can we assign `0` or `1` to it?
* **Interviewer ko aise answer dena hai:**  
  > *"No, Java does not allow `0` or `1` for booleans—only `true` or `false`. Logically, a boolean represents 1 bit of information, though its exact memory size is **JVM-dependent** (typically 1 byte for standalone variables, or 1 byte per element in a `boolean[]` array in HotSpot JVM)."*
