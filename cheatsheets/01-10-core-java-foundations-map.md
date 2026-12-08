# Core Java Foundations — Complete Connected Short Notes (Lectures 01–10)

> **Padhne Ka Tarika:** Ye sirf alag-alag topics ki list nahi hai — ye **Lecture 01 se 10 tak ki ek judi hui (connected) kahani** hai. Har topic pichhle topic se nikalta hai aur aage aane wale **Strings, OOPs, Collections aur Spring Boot** se judta hai!

---

## The Connected Thread (Ek Nazar Mein Poori Kahani)

```text
[1. Code Likha: Demo.java]  ──▶  [2. javac ne Bytecode (.class) banaya]
                                           │
                                           ▼
[4. RAM mein 2 Jagah Mili]  ◀──  [3. JRE/JVM (Interpreter + JIT + GC) ne Run kiya]
  ├─ Stack (Fast, Local vars, Refs)
  └─ Heap  (Objects & Arrays)
           │
           ├──▶ [5. Data Store Hua] (8 Primitives | 2's Complement | IEEE 754)
           ├──▶ [6. Rules & Math]   (Type Promotion | Operators | Bitwise/Shifts)
           ├──▶ [7. Decision & Repeat] (if-else / switch | while / for / break)
           └──▶ [8. Group Data]     (Arrays: Contiguous Memory & O(1) Access)
                     │
                     ▼
   [AAGE KYA AAYEGA]: Strings (Pool) ──▶ Methods ──▶ OOPs (Classes) ──▶ Collections (ArrayList/HashMap) ──▶ Spring Boot
```

---

## Part 1: Code Se Output Tak Ka Safar (Lectures 01 & 02)

### Poori Kahani (Connected Flow):
1. Tum ek file banate ho **`Demo.java`** jiske andar har code ek **`class`** mein band hota hai aur program **`public static void main(String[] args)`** se start hota hai.
2. **`javac Demo.java`** (Compiler) tumhara code check karke **`Demo.class` (Bytecode)** banata hai.
   * **Bytecode** universal hai (**WORA** — *Write Once, Run Anywhere*): Windows par compile kiya hua `.class` Linux/Mac par bhi chalega.
3. **`java Demo`** chalate hi **JRE** start hota hai $\rightarrow$ uske andar **JVM** hoti hai.
   * **Interpreter** bytecode ko line-by-line padhta hai, aur **JIT (Just-In-Time) Compiler** baar-baar chalne wale code (**Hotspots**) ko native machine code mein compile karke cache kar leta hai (speed ke liye!).
   * **Garbage Collector (GC)** faltu objects ko Heap se saaf karta hai (C/C++ ki tarah `free()` nahi karna padta).

### JDK vs JRE vs JVM (1-Line Clarity):
* **JVM:** Bytecode chalane wala engine (*Platform Dependent* — har OS ke liye alag!).
* **JRE:** JVM + standard libraries (sirf bani-banayi app **run** karne ke liye).
* **JDK:** JRE + `javac` compiler + tools (**code likhne aur compile** karne ke liye).

### ⚠️ Yahan Tum Phans Sakte Ho (Traps & Fixes):
* **Trap 1:** Run karte waqt **`java Demo.class`** likh dena $\rightarrow$ Error aayega! Hamesha sirf class name **`java Demo`** likho.
* **Trap 2:** Agar class `public` hai (`public class Demo`), to file ka naam **100% `Demo.java`** hona chahiye warna compile hi nahi hoga.
* **Trap 3:** *"Java 100% Pure OOP hai?"* $\rightarrow$ **Nahi!** Kyunki `int`, `char`, `boolean` jaise **8 Primitives** objects nahi hain.
* **Trap 4:** `main` mein `static` bhool gaye to code **compile ho jayega**, par run karne par **`Main method not found`** aayega (kyunki JVM bina object banaye `main` ko call karti hai).

> 🔗 **Aage Kya Aayega (Forward Bridge):**  
> Abhi tum **JSE (Core Java)** padh rahe ho. Aage jab **Methods aur OOPs** padhoge, tab samajh aayega ki `public`, `static`, `System.out` aur `class` actually kaise kaam karte hain. Aur fir isi ke upar **JEE / Spring Boot** banta hai jisse tum backend APIs banaoge!

---

## Part 2: Memory Mein Data Kaise Store Hota Hai? (Lectures 03 & 04)

### Pichhle Part Se Connection:
Jab JVM code chalati hai, to program ko data rakhne ke liye **RAM** chahiye. RAM mein sabse chhoti unit **1 Bit** (ek switch: `0` ya `1`) hoti hai, aur **8 Bits = 1 Byte**.

### 8 Primitives (Sabhi OS Par Fixed Size):

| Category | Types (Size) | Yaad Rakhne Wali Baat |
| :--- | :--- | :--- |
| **Integers** | `byte` (1B), `short` (2B), **`int` (4B)**, `long` (8B) | Default `int` hota hai; bade number ke peeche **`L`** lagao (`10_000_000_000L`) |
| **Decimals** | `float` (4B), **`double` (8B)** | Default `double` hota hai; `float` mein **`f`** lagao (`3.14f`) |
| **Character** | `char` (2B) | **Unicode (UTF-16)** (`0` to `65,535`) — single quotes `'A'` only |
| **Boolean** | `boolean` (JVM-dep) | Sirf **`true` / `false`** — JS/C++ ki tarah `1` ya `0` nahi chalta! |

### Negative Numbers & Decimal Memory Secrets:
1. **2's Complement (Negatives):** Leftmost bit (**MSB**) sign batati hai (`0` `+`, `1` `-`); Rightmost (**LSB**) odd/even. Negative number store karne ke liye bits flip karke `+1` karte hain — isse `+0` aur `-0` ki confusion khatam hoti hai aur `byte` ki range **`-128` to `+127`** banti hai.
2. **IEEE 754 (`0.1 + 0.2 != 0.3`):** Binary mein `0.1` infinite repeat hota hai (`0.000110011...`), to memory mein thoda round-off hota hai (`0.30000000000000004`). `float`/`double` 3 parts mein store hote hain: **Sign + Exponent (Bias 127/1023) + Mantissa**.

### ⚠️ Yahan Tum Phans Sakte Ho (Traps & Fixes):
* **Trap 1 (Sabse Bada Backend Bug):** Payment/Razorpay/Wallet balance mein **`double` kabhi use mat karna!** Hamesha **`BigDecimal`** ya **`long` (paise/cents)** use karo. Do doubles compare karne ke liye `==` nahi, `Math.abs(a - b) < 1e-9` use karo.
* **Trap 2:** Method ke andar bane **Local Variable** ko Java default `0` nahi deti (`int x; println(x);` $\rightarrow$ Compile Error!). Class fields ko default `0` milta hai.
* **Trap 3:** `1 / 0` (`int`) program ko **`ArithmeticException`** se crash karega, par `1.0 / 0.0` (`double`) crash nahi hota — **`Infinity`** deta hai!

> 🔗 **Aage Kya Aayega (Forward Bridge):**  
> Ye 8 primitives stack par fast hote hain, par **Collections (`ArrayList<Integer>`, `HashMap`)** primitives nahi lete — wahan aage tum **Wrapper Classes (`Integer`, `Double`)** aur **Autoboxing** padhoge!

---

## Part 3: Type Conversion, Casting & Operators (Lectures 05 & 06)

### Pichhle Part Se Connection:
Jab alag-alag size ke variables (jaise `byte`, `int`, `double`) ek saath calculate hote hain, tab Java **Conversion** aur **Operators** ke rules lagata hai.

### Conversion & Promotion Rules:
1. **Widening (Implicit — Auto):**  
   `byte -> short -> int -> long -> float -> double` *(aur `char -> int`)*  
   *Note:* `long` (8B) $\rightarrow$ `float` (4B) auto ho jaata hai kyunki **`float` ki value range** `long` se badi hai!
2. **Narrowing (Explicit — Manual `(type)`):**  
   `(int) 9.99` $\rightarrow$ **`9`** (**Truncation:** decimal round nahi hota, seedha kat jaata hai!).
3. **Type Promotion in Expressions:**  
   Calculation mein `byte`, `short`, `char` apne aap **`int`** ban jaate hain!

### Operators Quick Summary:
* **`++a` vs `a++`:** Pre (`++a`) pehle badhata hai fir use karta hai; Post (`a++`) pehle purani value deta hai fir badhata hai.
* **Logical (`&&`, `||`):** **Short-circuit** karte hain (`user != null && user.isActive()` safe hai!).
* **Bitwise (`&`, `|`, `^`, `~`):** `(n & 1) == 0` $\rightarrow$ Even check; XOR (`x ^ x = 0`, `x ^ 0 = x`); `~x = -(x + 1)`.
* **Shifts:** `<<` (`* 2^n`), `>>` (signed `/ 2^n`), **`>>>`** (unsigned right shift — left mein hamesha `0` bharta hai!).

### ⚠️ Yahan Tum Phans Sakte Ho (Traps & Fixes):
* **Trap 1:** `byte b = 5; b = b + 1;` $\rightarrow$ **Compile Error** (result `int` ban gaya)! Lekin **`b += 1;` ✅ Compile ho jaata hai** kyunki compound operators (`+=`, `-=`) internally automatic cast kar dete hain!
* **Trap 2:** `double d = 5 / 2;` $\rightarrow$ Output **`2.0`** aata hai (`2.5` nahi!), kyunki pehle integer division `5 / 2 = 2` hota hai. Fix: `5.0 / 2`.
* **Trap 3:** `10 + 20 + "Java" + 10 + 20` $\rightarrow$ Output **`"30Java1020"`**! String aate hi aage ke saare `+` concatenation ban jaate hain.
* **Trap 4:** `-10 % 3` Java mein **`-1`** hota hai (Python ki tarah `+2` nahi — remainder ka sign pehle number se aata hai).
* **Trap 5:** JS wala **`===`** Java mein nahi hota, sirf `==` hota hai.

> 🔗 **Aage Kya Aayega (Forward Bridge):**  
> Abhi `==` primitives ki value compare karta hai. Lekin aage **Strings & Objects** mein tum dekhoge ki `==` sirf **memory address** compare karta hai — asli content compare karne ke liye **`.equals()`** lagana padega!

---

## Part 4: Control Flow (`if-else`, `switch`) & Loops (Lectures 07 & 08)

### Pichhle Part Se Connection:
Relational aur Logical operators jo `true`/`false` dete hain, unhi ke base par program decision leta hai (`if`, `switch`) ya code ko repeat karta hai (`while`, `for`).

### Decision Making (`if-else` vs `switch`):
* **`if-else-if`:** Ranges (`marks >= 90`) aur complex `boolean` conditions ke liye — $O(N)$ top-to-bottom check.
* **`switch`:** Exact constant match (`byte`, `short`, `char`, `int`, **`String`**, **`enum`**) — compiler **`tableswitch` ($O(1)$)** ya **`lookupswitch` ($O(\log N)$)** jump table bana kar fast chalata hai! (`long`, `float`, `double`, `boolean` ❌ not allowed).
* **Modern Java 14+ Switch:** `case "ADMIN" -> "Full";` (`break` ki zaroorat hi nahi!).

### Loops & Jumps:
* **`while` (0+ runs):** Jab exact count pata na ho.
* **`do-while` (1+ runs):** Pehle kaam, fir condition (`;`) — menus ke liye.
* **`for (init; cond; update)`:** Fixed count / arrays ke liye.
* **Jumps:** `break` (innermost loop todo), `continue` (current iteration skip), **Labeled `break outer;`** (nested loops ek saath todne ke liye — Java mein `goto` nahi hota).

### ⚠️ Yahan Tum Phans Sakte Ho (Traps & Fixes):
* **Trap 1:** `switch` mein `break` bhoolne par **Fall-Through** ho jaata hai (neeche ke saare cases bina check kiye chal jaate hain). Aur `switch (nullString)` seedha **`NullPointerException`** fekta hai!
* **Trap 2:** `if (flag = true)` (`boolean` par single `=`) compile error **nahi** deta — silent bug! Hamesha `if (flag)` likho.
* **Trap 3:** `while` loop mein `continue` se pehle `i++` na likha to **Infinite Loop** ban jayega!
* **Trap 4:** `for (byte b = 0; b <= 127; b++)` **Infinite Loop** hai (`127++` overflow hokar `-128` ban jaata hai!).
* **Trap 5:** JS (`let`) ki tarah same method mein loop variable redeclare nahi kar sakte (`int i = 0;` ke andar `for (int i = 0; ...)` ❌ error!).

> 🔗 **Aage Kya Aayega (Forward Bridge):**  
> Loops aur nested loops abhi pattern printing aur **Arrays** traverse karne mein use honge — aur aage **DSA (Sorting, Searching, DP, Matrices)** aur **Streams API** mein sabse zyada kaam aayenge!

---

## Part 5: Arrays & Heap Memory Internals (Lectures 09 & 10)

### Pichhle Part Se Connection:
Ab tak ek variable mein 1 value rakhte the. Jab ek saath 100 values rakhni hon aur loop se chalani hon, tab **Arrays** aate hain.

### Stack vs Heap & $O(1)$ Random Access:
* Java mein Array **Object** hai — variable reference **Stack** par rehta hai aur actual block **Heap** par (`new int[5]` default `0` se bharta hai).
* **Random Access $O(1)$ Formula:**  
  `Address(arr[i]) = Base_Address + (i * Element_Size)`  
  *(Sirf 1 multiply + 1 add = $O(1)$! Aur 0-based index isliye hai taaki `arr[0]` par `i - 1` subtract na karna pade).*
* **`boolean[]` Special Case:** CPU byte-addressable hai, isliye `boolean[]` mein har element **1 full Byte** leta hai (1 bit nahi!).
* **2D Array & Jagged Array:** Java mein 2D array true grid nahi, **"Array of References (Arrays)"** hai! Har row ek alag Heap 1D array hai — isliye rows ki length alag (**Jagged Array**: `new int[3][]`) ho sakti hai.
* **`String[]` Memory:** Array mein actual Strings nahi, sirf unke **fixed-size References (pointers)** contiguous rehte hain; actual Strings alag Heap/String Pool mein rehti hain.
* **Cache Locality:** `int[]` contiguous hone ki wajah se CPU cache mein load hota hai $\rightarrow$ `LinkedList` aur `Integer[]` se bahut fast!

### ⚠️ Yahan Tum Phans Sakte Ho (Traps & Fixes):
* **Trap 1:** `System.out.println(arr);` `[10, 20]` nahi, **`[I@1dbd16a6`** print karega! Fix: `Arrays.toString(arr)` (2D ke liye `Arrays.deepToString(m)`).
* **Trap 2:** **`arr.length`** (Array property — no `()`), **`str.length()`** (String method — with `()`), **`list.size()`** (Collection method).
* **Trap 3:** `int[] b = a;` se naya array **nahi** banta — dono same Heap array ko point karte hain! Copy ke liye `Arrays.copyOf(a, a.length)` use karo.
* **Trap 4:** Enhanced `for (int x : arr) { x = 10; }` original array **change nahi karta** (`x` sirf local copy hai).
* **Trap 5:** `new int[-5]` compile ho jaata hai, par runtime par **`NegativeArraySizeException`** throw karta hai!

> 🔗 **Aage Kya Aayega (Forward Bridge):**  
> Lecture 09 ke end mein sir ne **Strings** start kiya hai — aage **String Constant Pool, Immutability, `StringBuilder`**, fir **Methods (Pass-by-Value!)**, **OOPs**, aur fir **ArrayList** (jo fixed-size array ki limit khatam karta hai) aayega!

---

## Part 6: Top 20 Interview & Deep-Knowledge Q&A (Lectures 01–10)

*(Har question mein pehle **2-line dimaag mein baithane wali samajh (Hinglish)** hai, aur neeche **exact Interview Answer (English)** hai!)*

---

### A. Architecture, JVM & Execution (L01–L02)

#### 1. Why is Java platform-independent, and is JVM also platform-independent?
* **Samajh:** Compiler OS-specific machine code nahi, universal Bytecode (`.class`) banata hai jo har jagah chalta hai. Par us Bytecode ko padhne wala JVM har OS ka apna alag hota hai.
* **Interview Answer:** *"Java compiles source code into platform-neutral **Bytecode (`.class`)**, which can run on any OS (WORA). However, the **JVM is platform-dependent**—Windows, Linux, and macOS each require their own JVM implementation to translate bytecode into native machine instructions."*

#### 2. What is the difference between JDK, JRE, and JVM?
* **Samajh:** JVM engine hai; JRE = JVM + libraries (sirf app chalane ke liye); JDK = JRE + compiler/tools (code likhne ke liye).
* **Interview Answer:** *"JVM executes bytecode and manages memory/GC. JRE includes JVM plus standard runtime libraries needed only to **run** Java apps. JDK includes JRE plus development tools like `javac` and debuggers needed to **develop and compile** Java code."*

#### 3. What is the role of the JIT (Just-In-Time) compiler?
* **Samajh:** Interpreter line-by-line slow chalta hai; JIT baar-baar chalne wale code (Hotspots) ko ek baar mein machine code bana ke save kar leta hai.
* **Interview Answer:** *"While the JVM interpreter executes bytecode line-by-line, the **JIT compiler** detects frequently executed code blocks (**Hotspots**) and compiles them directly into native machine code at runtime, caching them for near-C++ performance."*

#### 4. Difference between Stack memory and Heap memory in JVM?
* **Samajh:** Stack har thread ka personal fast desk hai (local variables, method calls); Heap shared godown hai jahan saare objects/arrays bante hain aur GC safai karta hai.
* **Interview Answer:** *"**Stack** is thread-private LIFO memory storing local primitives, object references, and method frames. **Heap** is shared across all threads, holds all dynamically allocated objects and arrays, and is managed by the Garbage Collector."*

#### 5. Why is the `main` method `public`, `static`, and `void`?
* **Samajh:** `public` taaki JVM bahar se bula sake, `static` taaki bina object banaye call ho, `void` kyunki JVM ko kuch return nahi karna.
* **Interview Answer:** *"It is `public` so the JVM can invoke it from outside the class, `static` so the JVM can call it as the entry point without instantiating the class first, and `void` because it returns no value to the JVM."*

#### 6. Can we compile a Java class without a `main` method? What about running it?
* **Samajh:** Compile (`javac`) bina `main` ke ho jayega (jaise model/helper classes), par `java ClassName` se direct run bina `main` ke nahi hoga.
* **Interview Answer:** *"Yes, we can compile a class without a `main` method because `javac` only validates syntax. However, we cannot execute it directly via `java` (in Java 7+) without a `public static void main(String[] args)` entry point."*

---

### B. Data Types, Numbers & Memory (L03–L04)

#### 7. Why is Java not a 100% pure Object-Oriented language?
* **Samajh:** Kyunki Java mein `int`, `char`, `boolean` jaise 8 primitive types objects nahi hain — wo raw values rakhte hain.
* **Interview Answer:** *"Java is not 100% pure OOP because it supports 8 **primitive data types** (`int`, `char`, `boolean`, etc.) that are stored as raw values rather than objects for performance efficiency."*

#### 8. Why is `char` 2 bytes in Java instead of 1 byte like in C/C++?
* **Samajh:** C/C++ sirf English (ASCII - 1 byte) support karta hai; Java duniya ki saari languages (Unicode UTF-16) support karne ke liye 2 bytes leta hai.
* **Interview Answer:** *"C/C++ use 1-byte ASCII (256 characters), whereas Java uses 2-byte **Unicode (UTF-16)** (`0` to `65,535`) to represent international characters and symbols globally."*

#### 9. How are negative numbers stored (`byte` range `-128` to `+127` kyun)?
* **Samajh:** 2's complement (bits flip + 1) se `+0` aur `-0` wali problem khatam hoti hai; `0` positive side ka 1 slot le leta hai isliye positive `127` par rukta hai aur negative `-128` tak jaata hai.
* **Interview Answer:** *"Java stores negative integers using **2's complement**, which ensures a single representation of zero (`00000000`) and allows addition/subtraction on the same hardware circuit. Because `0` occupies one positive slot, an 8-bit `byte` ranges from `-128` to `+127`."*

#### 10. Why is `0.1 + 0.2 == 0.3` `false` in Java, and how should you store money?
* **Samajh:** Binary mein `0.1` infinite repeat hota hai isliye finite bits mein rounding error aata hai; paison ke liye hamesha `BigDecimal` ya `long` (paise) use karo.
* **Interview Answer:** *"Under IEEE 754 binary floating-point, `0.1` and `0.2` are non-terminating binary fractions that get rounded in finite bits (`0.30000000000000004`). For financial calculations, never use `float`/`double`—always use **`BigDecimal`** or store integer cents/paise in **`long`**."*

---

### C. Type Casting & Operators (L05–L06)

#### 11. Difference between Widening (Implicit) and Narrowing (Explicit) casting?
* **Samajh:** Chhote se bada (`int -> double`) Java khud karta hai (safe); bade se chhota (`double -> int`) humein `(int)` likh ke karwana padta hai aur decimal kat jaata hai.
* **Interview Answer:** *"Widening converts a smaller data type to a larger compatible type automatically without range loss. Narrowing converts a larger type to a smaller one manually using `(type)` and may cause decimal truncation or integer overflow."*

#### 12. Why does `byte a = 10, b = 20; byte c = a + b;` fail while `b += 1` works?
* **Samajh:** Expressions mein `byte`/`short`/`char` `int` ban jaate hain, par `+=` jaise compound operators internally automatic cast kar dete hain.
* **Interview Answer:** *"In arithmetic expressions, `byte`, `short`, and `char` are automatically promoted to **`int`**, so `a + b` evaluates to an `int`. However, compound assignment operators like `+=` implicitly cast the result back (`b = (byte)(b + 1)`)."*

#### 13. How does an 8-byte `long` implicitly convert to a 4-byte `float`?
* **Samajh:** Widening byte size se nahi, number ki range se hoti hai — `float` exponent format mein `long` se bahut bade numbers store kar sakta hai.
* **Interview Answer:** *"Widening depends on **value range**, not byte size. Because `float` uses IEEE 754 exponent representation, its range ($\approx 3.4 \times 10^{38}$) is much larger than `long` ($\approx 9.2 \times 10^{18}$), though precision loss can occur for very large values."*

#### 14. Difference between `&&` and `&`, and `>>` vs `>>>`?
* **Samajh:** `&&` left false dekh ke right skip kar deta hai, `&` dono chalata hai; `>>` negative sign bachata hai, `>>>` hamesha left mein `0` bharta hai.
* **Interview Answer:** *"`&&` is a short-circuit logical operator that skips the right operand if the left is `false`, whereas `&` on booleans always evaluates both sides. `>>` is signed right shift (preserving the sign bit), while **`>>>`** is unsigned right shift (always zero-filling the leftmost bits)."*

#### 15. How do you check Even/Odd without `%`, and swap two numbers without a 3rd variable?
* **Samajh:** Last bit `0` hai to even (`(n & 1) == 0`); aur XOR (`^`) khud se kat ke `0` ban jaata hai isliye 3 line mein swap ho jaata hai.
* **Interview Answer:** *"Check even with `(n & 1) == 0` (since odd numbers have LSB = 1). Swap using XOR without overflow risk: `a = a ^ b; b = a ^ b; a = a ^ b;`."*

---

### D. Control Flow, Loops & Arrays (L07–L10)

#### 16. How does `switch` work internally (`tableswitch` vs `lookupswitch`)? Which types are allowed?
* **Samajh:** `if-else` ek-ek check karta hai ($O(N)$), par `switch` jump table banake seedha case par kood jaata hai ($O(1)$ / $O(\log N)$). `long`, `float`, `double`, `boolean` allow nahi hain.
* **Interview Answer:** *"The compiler optimizes `switch` into a **`tableswitch`** ($O(1)$ jump table for dense cases) or **`lookupswitch`** ($O(\log N)$ binary search for sparse cases). It supports `byte`, `short`, `char`, `int`, `String`, and `enum`—never `long`, `float`, `double`, or `boolean`."*

#### 17. Difference between `while` and `do-while`, and how do you exit nested loops?
* **Samajh:** `while` pehle check karta hai (0+ baar), `do-while` kam se kam 1 baar chalta hai. Nested loops ek saath todne ke liye labeled `break outer;` use hota hai (Java mein `goto` nahi chalta).
* **Interview Answer:** *"`while` is entry-controlled (0+ executions), whereas `do-while` is exit-controlled (guaranteed at least 1 execution). Since `goto` is not supported in Java, we exit nested loops using a **labeled `break`** (or extract into a helper method and `return`)."*

#### 18. Why is array access $O(1)$ and why is indexing 0-based?
* **Samajh:** Elements RAM mein chipak ke (contiguous) pade hain, to CPU ek formula `Base + (i * size)` se seedha address par jump karta hai; 0-index se `-1` karne ki mehnat bachti hai.
* **Interview Answer:** *"Because array elements occupy contiguous memory, any index is reached in one arithmetic step: `Base + (i * element_size)`, giving $O(1)$ random access. Zero-based indexing lets index `0` map directly to `Base + 0` without subtracting `1` on every lookup."*

#### 19. How are 2D arrays, Jagged arrays, and `String[]` stored in JVM Heap?
* **Samajh:** Java mein 2D array ek rectangle nahi, balki 1D arrays ke references ka array hai (isliye har row alag size ki = Jagged ho sakti hai). `String[]` mein bhi sirf pointers saath rehte hain, asli Strings Heap/Pool mein alag rehti hain.
* **Interview Answer:** *"A Java 2D array is an **array of references** pointing to separate 1D arrays on the Heap, which naturally allows **Jagged Arrays** (rows with varying lengths). Similarly, a `String[]` stores contiguous **object references**, while the actual `String` objects reside separately in Heap/String Pool."*

#### 20. Difference between `arr.length` and `str.length()`, and why is `int[]` faster than `LinkedList`?
* **Samajh:** `arr.length` property hai (no `()`), `str.length()` method hai. `int[]` ek saath CPU cache mein load hota hai jabki `LinkedList` Heap mein bikhra rehta hai.
* **Interview Answer:** *"`arr.length` is a `final` property on array objects, while `str.length()` is a `String` method. Iterating `int[]` is much faster than `LinkedList` due to **CPU spatial cache locality** (contiguous primitive storage) and zero object-boxing overhead."*
