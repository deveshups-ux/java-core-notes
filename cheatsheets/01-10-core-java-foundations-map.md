# Core Java Foundations — Visual Master Map (Lectures 01–10)

> **Purpose:** Lectures 01 se 10 tak ke saare concepts ek **connected visual graph** ke roop mein — taaki 5 minute mein poora mental map revise ho jaye, doubts zero rahein, aur interview Q&A tip-of-the-tongue par rahein.

---

## 1. The Big Picture: Complete Connected Mind Map (L01–L10)

```mermaid
flowchart TD
    Root["Core Java Foundations (L01 - L10)"]

    Root --> Arch["1. Architecture and Pipeline (L01-L02)"]
    Root --> Data["2. Data, Bits and Memory (L03-L04)"]
    Root --> Ops["3. Conversions and Operators (L05-L06)"]
    Root --> Flow["4. Control Flow and Loops (L07-L08)"]
    Root --> Arr["5. Arrays and Heap Layout (L09-L10)"]

    Arch --> Arch1["javac to Bytecode (.class) to JVM (JIT and GC)"]
    Arch --> Arch2["JDK wraps JRE wraps JVM - JSE to Spring Boot"]

    Data --> Data1["8 Primitives (Fixed Size) vs Reference Objects"]
    Data --> Data2["Negatives: 2s Complement - Decimals: IEEE 754"]

    Ops --> Ops1["Widening (Auto) vs Narrowing (Manual Cast)"]
    Ops --> Ops2["Expression Promotion: byte, short, char to int"]
    Ops --> Ops3["Short-Circuit, Bitwise AND-OR-XOR-NOT, Shifts"]

    Flow --> Flow1["if-else O(N) vs switch Jump Table O(1)"]
    Flow --> Flow2["while, do-while, for and Labeled break or continue"]

    Arr --> Arr1["Stack Reference to Heap Contiguous Block"]
    Arr --> Arr2["O(1) Access: Base plus i times size - 2D Array of Arrays"]
```

---

## 2. Java Architecture & Execution Pipeline (Lectures 01–02)

### Code Likhnay Se Output Aane Tak Ka Safar

```mermaid
flowchart LR
    Src["Demo.java (Source)"] -->|"javac Demo.java"| Byte["Demo.class (Universal Bytecode)"]
    Byte -->|"java Demo"| JRE["JRE (JVM + Core Libraries)"]
    JRE --> CL["ClassLoader"]
    CL --> Exec["Execution Engine (Interpreter + JIT + GC)"]
    Exec --> CPU["Native Machine Code to CPU Output"]
```

### Quick Comparison Tables

| Layer | Kya Hota Hai? | Platform Independent? | Kisko Chahiye? |
| :--- | :--- | :---: | :--- |
| **Bytecode (`.class`)** | Intermediate compiled instructions | **YES** (WORA) | Sab OS par same chalti hai |
| **JVM** | Bytecode $\rightarrow$ Machine code + Memory/GC | **NO** (OS-specific) | Runtime engine |
| **JRE** | JVM + Standard Class Libraries (`java.lang`) | **NO** | Sirf app **run** karne ke liye |
| **JDK** | JRE + `javac` compiler, debugger (`jdb`) | **NO** | Developers (code + compile) |

* **Editions:** **JSE** (Core Java — abhi ye chal raha hai) $\rightarrow$ **JEE / Jakarta EE** (Enterprise Web / Spring Boot world) $\rightarrow$ **JME** (IoT / Embedded).
* **Interpreter vs JIT:** Interpreter line-by-line run karta hai (slow on loops); **JIT Compiler** repeatedly chalne wale code (**Hotspots**) ko native machine code mein compile karke cache kar leta hai.

> 💡 **Doubt Buster (L01–L02):**  
> 1. **Kya Java 100% Pure OOP hai?** Nahi! Kyunki `int`, `char`, `boolean` jaise **primitives** objects nahi hain.  
> 2. **`main` `public static void` kyun hai?** `public` (JVM bahar se call kare), `static` (bina object banaye call ho), `void` (kuch return nahi).  
> 3. **Run command trap:** Compile `javac Demo.java`, Run **`java Demo`** (`java Demo.class` ❌ error deta hai!).

---

## 3. Variables, 8 Primitives, 2's Complement & IEEE 754 (Lectures 03–04)

### Type System Tree

```mermaid
flowchart TD
    Types["Java Data Types"]
    Types --> Prim["Primitive Types (8) - Stack or Direct Value"]
    Types --> NonPrim["Non-Primitive (Reference) - Heap Objects"]

    Prim --> Int["Integers: byte(1B), short(2B), int(4B), long(8B)"]
    Prim --> Float["Decimals: float(4B), double(8B)"]
    Prim --> Char["Character: char(2B Unicode UTF-16)"]
    Prim --> Bool["Boolean: boolean (true or false only)"]

    NonPrim --> RefEx["String, Arrays, Classes, Interfaces"]
```

### All 8 Primitives Cheat Table

| Type | Size | Range / Values | Suffix / Default | Must-Know Rule |
| :--- | :---: | :--- | :---: | :--- |
| **`byte`** | 1B (8b) | `-128` to `127` | `0` | Overflow wraps around (`127 + 1 = -128`) |
| **`short`** | 2B (16b) | `-32,768` to `32,767` | `0` | `short` $\leftrightarrow$ `char` auto-convert nahi hote |
| **`int`** | 4B (32b) | $\approx \pm 2.14 \times 10^9$ | `0` (**Default Int**) | Loop counters & general math |
| **`long`** | 8B (64b) | $\approx \pm 9.22 \times 10^{18}$ | **`L` lagao** (`0L`) | Big IDs, timestamps (`10000000000L`) |
| **`float`** | 4B | ~6–7 decimal digits | **`f` compulsory** | `float pi = 3.14f;` (bina `f` error!) |
| **`double`** | 8B | ~15 decimal digits | `0.0d` (**Default**) | Scientific math (Money ke liye ❌) |
| **`char`** | 2B | `0` to `65,535` (Unsigned) | `'\u0000'` | UTF-16 Unicode (`'A'`, Hindi, symbols) |
| **`boolean`** | JVM-dep | `true` / `false` | `false` | **`0` / `1` NOT allowed!** |

### Binary Memory Secrets (Short Intuition)
* **1 Bit** = 1 light switch (`0` or `1`); **1 Byte** = 8 switches (`8 bits`).
* **Negative Integers (2's Complement):** Bits flip karo + `1` add karo (`-5`: `00000101` $\rightarrow$ `11111010` + `1` = `11111011`). Isse sirf **ek hi `0`** (`00000000`) banta hai aur `-128` extra milta hai.
* **MSB vs LSB:** Leftmost (**MSB**) = Sign (`0` `+`, `1` `-`); Rightmost (**LSB**) = Even (`0`) / Odd (`1`).
* **Why `0.1 + 0.2 != 0.3` (IEEE 754):** Binary mein `0.1` infinite repeat hota hai (`0.000110011...`). Finite 32/64 bits mein round-off error aata hai (`0.30000000000000004`).
  * **Production Rule:** Payments / Money mein kabhi `double` use mat karo — **`BigDecimal`** ya **`long` (paise/cents)** use karo! Compare karne ke liye `Math.abs(a - b) < 1e-9`.

---

## 4. Type Conversion, Promotion & Operators (Lectures 05–06)

### Widening & Expression Promotion Flow

```mermaid
flowchart LR
    B["byte (1B)"] --> S["short (2B)"]
    S --> I["int (4B)"]
    C["char (2B)"] --> I
    I --> L["long (8B)"]
    L --> F["float (4B)"]
    F --> D["double (8B)"]
```

* **Implicit (Widening):** Left $\rightarrow$ Right automatic hota hai (safe range). *Note: `long` (8B) $\rightarrow$ `float` (4B) allowed hai kyunki `float` ki **range** ($3.4 \times 10^{38}$) `long` se badi hai!*
* **Explicit (Narrowing):** Right $\rightarrow$ Left ke liye manual `(type)` zaroori. `(int) 9.99` $\rightarrow$ **`9`** (**Truncation:** decimal kat jaata hai, round nahi hota).
* **Type Promotion in Expressions:**
  1. Calculation mein `byte`, `short`, `char` automatic **`int`** ban jaate hain (`byte c = a + b;` ❌ error!).
  2. `long`/`float`/`double` ho to sabse bada type jeet-ta hai.
  3. **Magic Trap:** `b = b + 1;` ❌ fails, lekin **`b += 1;` ✅ compiles** (compound operators implicit cast kar dete hain!).

### High-Yield Operators Map

| Category | Operators | Key Concept / Shortcut |
| :--- | :--- | :--- |
| **Unary & Modulo** | `++a`, `a++`, `%` | `++a` pehle badhao fir use; `a++` pehle use fir badhao. `-10 % 3 = -1` (numerator ka sign) |
| **Logical** | `&&`, `\|\|`, `!` | **Short-circuit:** `user != null && user.isActive()` safe hai; single `&` dono side chalata hai! |
| **Bitwise** | `&`, `\|`, `^`, `~` | `(n & 1) == 0` $\rightarrow$ Even; `x ^ x = 0`, `x ^ 0 = x`; `~x = -(x + 1)` |
| **Shifts** | `<<`, `>>`, `>>>` | `a << n` = $a \times 2^n$; `a >> n` = $a / 2^n$ (keeps sign); **`>>>`** left mein hamesha `0` bharta hai! |
| **String `+`** | `+` | `10 + 20 + "Java" + 10 + 20` $\rightarrow$ **`"30Java1020"`** (String ke baad sab String!) |

---

## 5. Control Flow, `switch` & Loops (Lectures 07–08)

```mermaid
flowchart TD
    Flow["Control Flow"]
    Flow --> Sel["Selection (Decision)"]
    Flow --> Iter["Iteration (Loops)"]

    Sel --> IfElse["if-else-if: O(N) Linear for Ranges and booleans"]
    Sel --> Switch["switch: O(1) tableswitch or O(log N) lookupswitch"]

    Iter --> While["while: Entry-controlled (0 or more runs)"]
    Iter --> DoWhile["do-while: Exit-controlled (1 or more runs)"]
    Iter --> For["for loop: Fixed iterations (init, cond, update)"]
    Iter --> Jump["break (exit), continue (skip), outer (labeled)"]
```

* **`switch` Allowed Types:** `byte`, `short`, `char`, `int`, **`String`**, **`enum`**. *(❌ `long`, `float`, `double`, `boolean` not allowed)*.
* **Modern Java 14+ Switch:** `case "ADMIN" -> "Full";` (no `break` needed, zero accidental fall-through!).
* **Loop Traps:**
  1. `while` mein `continue` ke baad `i++` likhne se **Infinite Loop**!
  2. `for (byte b = 0; b <= 127; b++)` $\rightarrow$ `127++` becomes `-128` $\rightarrow$ **Infinite Loop**!
  3. `if (flag = true)` compiles silently on `boolean`! Use `if (flag)` only.
  4. `switch (nullString)` throws **`NullPointerException`** (does not hit `default`).

---

## 6. Arrays & JVM Stack-vs-Heap Memory Layout (Lectures 09–10)

```mermaid
flowchart LR
    subgraph Stack["Stack Memory (References)"]
        S1["arr (ref)"]
        S2["matrix (ref)"]
        S3["names (ref)"]
    end

    subgraph Heap["Heap Memory (Actual Objects)"]
        H1["int array: 10, 20, 30 (Contiguous Primitives)"]
        H2["2D int array: ref0, ref1 (Array of Refs)"]
        R0["Row 0: 1, 2"]
        R1["Row 1: 3, 4, 5, 6 (Jagged)"]
        H3["String array: ptr0, ptr1 (Contiguous Refs)"]
        Str0["Ram (Heap or Pool)"]
        Str1["Devesh (Heap or Pool)"]
    end

    S1 --> H1
    S2 --> H2
    H2 --> R0
    H2 --> R1
    S3 --> H3
    H3 --> Str0
    H3 --> Str1
```

* **Random Access $O(1)$ Formula:** $\text{Address}(\text{arr}[i]) = \text{Base\_Address} + (i \times \text{Element\_Size})$. (0-based indexing avoids `i - 1` subtraction).
* **`boolean[]` Size:** **1 full byte per element** (byte-addressable hardware ke liye; 1-bit packing chahiye to `BitSet` use karo).
* **CPU Cache Locality:** `int[]` contiguous hone ki wajah se CPU cache line mein load hota hai $\rightarrow$ `LinkedList` ya `Integer[]` se bahut fast!
* **Must-Know Syntax:**
  * Length: `arr.length` (Array property) vs `str.length()` (String method) vs `list.size()` (Collection method).
  * Printing: `Arrays.toString(arr)` (1D) / `Arrays.deepToString(matrix)` (2D) — direct `println(arr)` prints `[I@hashcode`.
  * Copying: `int[] b = a;` sirf reference copy karta hai! Real copy ke liye `Arrays.copyOf(a, a.length)`.

---

## 7. Master Doubt-Buster Table (10 Deadliest Traps)

| # | Trap / Mistake | Kya Hoga? | Exact Fix / Reason |
| :-: | :--- | :--- | :--- |
| 1 | `float f = 3.14;` | Compile Error | `3.14` default `double` hai $\rightarrow$ **`3.14f`** likho |
| 2 | `long x = 10000000000;` | Compile Error | Literal default `int` hai $\rightarrow$ **`10000000000L`** likho |
| 3 | `double d = 5 / 2;` | `2.0` (not `2.5`) | Pehle int division `5/2 = 2`, fir widen $\rightarrow$ **`5.0 / 2`** |
| 4 | `byte b = 5; b = b + 1;` | Compile Error | `b + 1` promotes to `int` $\rightarrow$ **`b += 1;`** works |
| 5 | `0.1 + 0.2 == 0.3` | **`false`** | IEEE 754 rounding $\rightarrow$ Money ke liye **`BigDecimal` / `long`** |
| 6 | `if (obj != null & obj.ok())` | `NullPointerException` | `&` short-circuit nahi karta $\rightarrow$ **`&&`** use karo |
| 7 | `System.out.println(arr);` | Prints `[I@1dbd16a6` | Array Object hashcode $\rightarrow$ **`Arrays.toString(arr)`** |
| 8 | `int[] b = a; b[0] = 9;` | `a[0]` bhi `9` ho gaya | Same Heap reference $\rightarrow$ **`Arrays.copyOf`** use karo |
| 9 | `for (int x : arr) x = 5;` | Original array unchanged | `x` local copy hai $\rightarrow$ index `for (int i=0; ...)` use karo |
| 10 | `new int[-5]` | Compiles, Runtime Crash | Throws **`NegativeArraySizeException`** |

---

## 8. Top 18 Most-Asked Interview Questions (Curated Q&A Bank)

### A. JVM & Architecture (L01–L02)

1. **Why is Java platform-independent, and is the JVM also platform-independent?**  
   **Ans:** Java compiles to universal **Bytecode (`.class`)**, which runs anywhere (WORA). However, the **JVM is platform-dependent** — Windows, Linux, and macOS each need their own native JVM to translate bytecode into OS-specific machine code.

2. **Explain the 3 main components of the JVM Architecture.**  
   **Ans:** (1) **ClassLoader Subsystem** (loads/links `.class` files), (2) **Runtime Data Area** (Heap, Stack, Method Area/Metaspace, PC Register), and (3) **Execution Engine** (Interpreter, JIT Compiler, Garbage Collector).

3. **Difference between Stack memory and Heap memory?**  
   **Ans:** **Stack** is thread-private (LIFO) storing local variables, primitive values, and method call frames. **Heap** is shared across all threads, storing all objects and arrays dynamically, and is managed by the **Garbage Collector**.

4. **What is the role of the JIT (Just-In-Time) compiler?**  
   **Ans:** The JVM interpreter executes bytecode line-by-line. JIT detects frequently executed code blocks (**Hotspots**) and compiles them into native machine code at runtime, caching them for near-C++ performance.

5. **Difference between JDK, JRE, and JVM? Why is `main` `public static void`?**  
   **Ans:** JVM runs bytecode; JRE = JVM + runtime libraries (to run apps); JDK = JRE + `javac`/tools (to develop apps). `main` is `public` so JVM can access it from outside, `static` so JVM can call it without creating an object, and `void` because it returns nothing to JVM.

---

### B. Data Types, Numbers & IEEE 754 (L03–L04)

6. **Why is Java not considered 100% pure Object-Oriented?**  
   **Ans:** Because it supports 8 **Primitive Data Types** (`int`, `char`, `boolean`, etc.) which are raw values, not objects—kept for memory and CPU performance.

7. **Why is `char` 2 bytes in Java instead of 1 byte like in C/C++?**  
   **Ans:** C/C++ use 1-byte ASCII (256 characters). Java uses 2-byte **Unicode (UTF-16)** (`0` to `65,535`) to support international scripts and symbols globally.

8. **Why is `byte` range `-128` to `+127`? How are negative numbers stored?**  
   **Ans:** Java uses **2's complement** (invert bits + add 1). It eliminates duplicate zeros (`+0` and `-0`), leaving one extra negative slot (`-128`), while `0` occupies one slot on the positive side (`0` to `127`).

9. **Why is `0.1 + 0.2 == 0.3` `false` in Java, and how do you handle money?**  
   **Ans:** Under IEEE 754 binary floating-point, `0.1` and `0.2` are infinite repeating binary fractions that get rounded in finite bits. Never use `float`/`double` for currency; use **`BigDecimal`** or store amounts as **`long` paise/cents**.

---

### C. Type Casting & Operators (L05–L06)

10. **Difference between Implicit (Widening) and Explicit (Narrowing) casting?**  
    **Ans:** Widening (`int` $\rightarrow$ `double`) happens automatically when moving to a larger range type. Narrowing (`double` $\rightarrow$ `int`) requires a manual `(type)` cast because decimal truncation or modulo overflow can occur.

11. **Why does `byte c = a + b` fail while `b += 1` compiles on a `byte`?**  
    **Ans:** Arithmetic expressions promote `byte`, `short`, and `char` operands to **`int`**, so `a + b` returns an `int`. Compound operators like `+=` perform an **implicit cast** (`b = (byte)(b + 1)`) automatically.

12. **How can an 8-byte `long` fit implicitly into a 4-byte `float`?**  
    **Ans:** Widening depends on **numeric range**, not byte size. Because `float` uses IEEE 754 exponent notation, its range ($\approx 3.4 \times 10^{38}$) exceeds `long` ($\approx 9.2 \times 10^{18}$), though precision loss may occur.

13. **Difference between `&&` and `&`, and `>>` vs `>>>`?**  
    **Ans:** `&&` short-circuits (skips right side if left is `false`), while `&` on booleans evaluates both sides. `>>` preserves the sign bit when shifting right; **`>>>`** always fills leftmost bits with `0`.

14. **How do you check Even/Odd without `%`, and swap two numbers without a 3rd variable?**  
    **Ans:** Even/Odd: `(n & 1) == 0` is even. Swap: `a = a ^ b; b = a ^ b; a = a ^ b;` (using XOR properties `x ^ x = 0` and `x ^ 0 = x`).

---

### D. Control Flow, Loops & Arrays (L07–L10)

15. **How does `switch` work internally (`tableswitch` vs `lookupswitch`)?**  
    **Ans:** Unlike `if-else-if` ($O(N)$ sequential checks), `switch` compiles into a **`tableswitch`** ($O(1)$ jump table for dense cases) or **`lookupswitch`** ($O(\log N)$ binary search for sparse cases). Only `byte`, `short`, `char`, `int`, `String`, and `enum` are allowed (not `long`, `float`, `double`, `boolean`).

16. **How do you exit nested loops in Java without `goto`?**  
    **Ans:** Java reserves `goto` but does not support it. Instead, use **labeled `break` / `continue`** (e.g., `break outer;`) or extract the loops into a helper method and `return`.

17. **Why is array access $O(1)$, and how are 2D & `String[]` arrays stored in Heap?**  
    **Ans:** Primitives in an array sit contiguously, so address lookup is a single calculation: `Base + (i * size)`. A 2D array is an **array of references** to separate 1D row arrays (enabling **Jagged Arrays**). A `String[]` stores contiguous **references**, while actual `String` objects live separately in Heap/String Pool.

18. **Why is `arr` faster to iterate than `LinkedList`, and what is `arr.length` vs `str.length()`?**  
    **Ans:** `int[]` benefits from **CPU Spatial Cache Locality** (contiguous blocks load together into L1/L2 cache) without object-boxing overhead. `arr.length` is a `final` array property, whereas `str.length()` is a `String` class method.
