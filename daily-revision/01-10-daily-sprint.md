# Daily 3-Minute Sprint: Core Java (Lectures 01–10)

> ☕ **How to Use:** Roz bas **3 minute** upar se neeche scan karo. Har box mein **Picture + Core Trigger + #1 Trap** hai — ek baar dekhte hi poora lecture dimaag mein hit ho jayega!

---

## Visual Flow (Code $\rightarrow$ RAM $\rightarrow$ CPU)

```text
[.java] ──(javac)──▶ [.class Bytecode] ──(java)──▶ [JVM: Interpreter + JIT + GC]
                                                          │
   ┌──────────────────────────────────────────────────────┴────────────────────────┐
   ▼                                                                               ▼
STACK (Fast, Per-Thread)                                                    HEAP (Shared + GC)
• Local vars (NO default 0!)                                                • Objects & Arrays
• Object/Array refs (0x4A) ───────────────────────────────────────────────▶ • int[3]: [10|20|30]
                                                                            • String[]: [ptr0|ptr1]
```

---

## L01–L02: Engine, Bytecode & `main()`
* **Picture:** `.java` $\xrightarrow{\text{javac}}$ `.class` (**Universal Bytecode**) $\xrightarrow{\text{java}}$ **JVM** (OS-specific translator) $\rightarrow$ CPU.
* **JDK > JRE > JVM:** **JVM** runs bytecode; **JRE** = JVM + libs (Prod run); **JDK** = JRE + `javac` (Dev).
* **Speed Secret:** **Interpreter** line-by-line start karta hai; **JIT Compiler** repeated **Hotspots** ko native code mein cache kar leta hai.
* **`public static void main(String[] args)`:** `public` (JVM bahar se call kare), `static` (bina object banaye call ho), `void` (no return), `args` (CLI inputs; empty array if none).
* **Traps:** Run `java Demo` (`java Demo.class` ❌); Java pure OOP **nahi** (8 primitives); JSE $\rightarrow$ **Spring Boot** (JEE).

---

## L03–L04: 8 Primitives, 2's Complement & `0.1 + 0.2`
* **8 Primitives (Fixed Size):**
  * Integers: `byte`(1B: `-128..127`), `short`(2B), **`int`**(4B default), `long`(8B, **`L`** lagao).
  * Decimals: `float`(4B, **`f`** lagao), **`double`**(8B default).
  * `char`(2B **Unicode UTF-16**, `'A'`), `boolean`(`true`/`false` only — `0`/`1` ❌).
* **Negatives (2's Complement):** Flip bits + `1` (`-5`: `00000101` $\rightarrow$ `11111011`). Sirf ek `0` banta hai (`MSB`=Sign, `LSB`=Odd/Even).
* **Money Rule (`0.1 + 0.2 == 0.3` is `false`!):** IEEE 754 binary mein `0.1` round-off hota hai (`0.30000000000000004`).
  * **Backend Fix:** Money/Razorpay mein **`BigDecimal("0.1")`** (String constructor + `.compareTo()`) ya **`long` paise** use karo!
* **Traps:** Local vars ko default `0` nahi milta; `1/0` crashes (`ArithmeticException`), `1.0/0.0` = `Infinity`.

---

## L05: Type Casting & Promotion
* **Widening (Auto):** `byte -> short -> int -> long -> float -> double` *(and `char -> int`)*. `long` (8B) $\rightarrow$ `float` (4B) auto hota hai kyunki **range** matter karti hai!
* **Narrowing (Manual):** `(int) 9.99` $\rightarrow$ **`9`** (decimal **truncate**, round nahi!); `(byte) 130` $\rightarrow$ **`-126`** (wrap).
* **Expression Promotion:** Calculation mein `byte, short, char` $\rightarrow$ **`int`** ban jaate hain!
* **Traps:** `byte c = a + b;` ❌ error; `b = b + 1;` ❌ error — lekin **`b += 1;` ✅ pass** (auto-cast)! `double d = 5 / 2;` = **`2.0`** (`5.0 / 2` likho).

---

## L06: Operators & Bitwise
* **Short-Circuit (`&&`, `||`) vs `&`:** `user != null && user.ok()` safe hai (left `false` to right skip); `&` dono chalata hai (NPE risk!).
* **Bitwise & Shifts (1 CPU Cycle):**
  * `(n & 1) == 0` (Even) | `x ^ x = 0`, `x ^ 0 = x` (XOR swap/unique) | `~x = -(x + 1)`.
  * `a << n` ($a \times 2^n$) | `a >> n` (signed $/ 2^n$) | **`>>>`** (left mein hamesha `0` — Binary Search `(low + high) >>> 1` overflow safe!).
* **Traps:** No `===` in Java; `-10 % 3 = -1`; `10 + 20 + "Java" + 10 + 20` = **`"30Java1020"`**; `a++ + ++a` (`5 + 7 = 12`).

---

## L07–L08: Control Flow, `switch` & Loops
* **`if-else` ($O(N)$) vs `switch`:** `switch` (`byte, short, char, int, String, enum` — no `long/double/boolean`) compiler mein **`tableswitch` ($O(1)$)** ya **`lookupswitch` ($O(\log N)$)** banata hai!
* **Java 14+ Switch:** `case "ADMIN" -> "Full";` (no `break`, no fall-through!).
* **Loops:** `while` (0+), `do-while` (1+, `;` at end), `for (init; cond; update)`. Nested exit ke liye **`break outer;`** (no `goto`).
* **Traps:** `switch(null)` = **`NullPointerException`**; `if (flag = true)` silent bug; `while` mein `continue` ke neeche `i++` = **Infinite Loop**; `for (byte b=0; b<=127; b++)` = **Infinite Loop**!

---

## L09–L10: Arrays & Heap Internals
* **Memory:** Array **Object** hai (Stack ref $\rightarrow$ Heap contiguous block).
* **$O(1)$ Random Access:** `Address = Base + (i * Size)` (0-index avoids `i - 1`).
* **Special Cases:**
  * `boolean[]` = **1 Byte/element** (byte-addressable CPU; 1-bit ke liye `BitSet`).
  * **2D Array** = Array of Row References (**Jagged Array** `new int[3][]` possible!).
  * **`String[]`** = Contiguous **4B references**; actual Strings Heap/Pool mein alag rehti hain.
  * **CPU Cache Locality:** Contiguous `int[]` `LinkedList` aur `Integer[]` se 10x–20x fast!
* **Traps:** `println(arr)` = `[I@hash` $\rightarrow$ **`Arrays.toString(arr)`**; `arr.length` vs `str.length()`; `int[] b = a;` same Heap share karta hai (**`Arrays.copyOf`** use karo); `new int[-5]` compiles, runtime par **`NegativeArraySizeException`**!

---

## ⚡ 10-Second Daily Recall Strip (Aankh Band Karke Check Karo)
1. Bytecode universal, **JVM OS-specific**.
2. `0.1 + 0.2 != 0.3` $\rightarrow$ **`BigDecimal("0.1")`** + `.compareTo()` / **`long` paise**.
3. `b = b + 1` ❌ fail, **`b += 1` ✅ pass**; `5 / 2` = `2` (`2.0`).
4. `&&` short-circuits; **`>>>`** zero-fills left; **`tableswitch`** = $O(1)$.
5. `int[]` contiguous + cache-friendly; `String[]` = contiguous pointers; `b = a` = shared ref!
