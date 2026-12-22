# Daily 3-Minute Sprint: Core Java (Lectures 01–10)

> **Bhai, kaise use karna hai:** Roz 3 minute, upar se neeche ek baar padh lo. Yeh ek **kahani** hai: code likha → compile hua → RAM mein chala → data bana → decisions liye → loops chale → arrays mein data rakha. Har part pichhle se jud ke aata hai.
>
> `⚠️` = jahan galti hoti hai. Wahan ruk ke padhna.

---

## 🗺️ Poori kahani ek picture mein

```
[.java] ──javac──▶ [.class bytecode] ──java──▶ JVM (Interpreter + JIT + GC)
                                                      │
                  ┌───────────────────────────────────┴─────────────────────┐
                  ▼                                                         ▼
          STACK (tez, har thread ka)                                 HEAP (shared, GC saaf karta hai)
          • local variables (default value NAHI)                    • objects aur arrays
          • reference (0x4A..) ───────────────────────────────────▶ • int[3] = [10|20|30]
```

---

## L01–L02: Code chalta kaise hai? (Engine)

**Kahani:** Tum `.java` likhte ho → `javac` use **bytecode** (`.class`) bana deta hai → `java` command **JVM** ko chalati hai → JVM bytecode ko CPU ki bhasha mein badalta hai.

- **Bytecode universal hai, JVM OS-specific.** Isiliye "ek baar likho, kahin bhi chalao."
- **JDK > JRE > JVM:** JVM = chalata hai. JRE = JVM + libraries. JDK = JRE + `javac` (developer ke liye). *(Java 11 ke baad alag JRE download kam hi milta hai, ab JDK hi install karte hain.)*
- **Speed ka raaz:** Interpreter line-by-line shuru karta hai. **JIT** baar-baar chalne wale "hotspot" code ko native code bana ke cache kar leta hai.
- **`public static void main(String[] args)`:** `public` (JVM bula sake), `static` (bina object ke), `void` (kuch return nahi), `args` (terminal ke inputs, kuch na do toh khali array).

> ⚠️ **Galtiyan:**
> 1. **Class ka naam case-sensitive hai.** `class Demo` hai toh `java Demo` likho, `java demo` nahi (`NoClassDefFoundError: demo (wrong name: Demo)`). File ka naam bhi `Demo.java`.
> 2. Run karte waqt `java Demo` likho, `java Demo.class` ❌. *(Java 11+ mein `java Demo.java` se seedha source file bhi chal jaati hai.)*
> 3. Java pure OOP **nahi** hai (8 primitives hain).
> 4. Ek `}` kam hua toh `reached end of file while parsing`.
> 5. Aage ka raasta: **Java SE → Spring Boot** (framework jo Java ke upar chalta hai).

---

## L03–L04: Data kaise rakhte hain? (Primitives)

**Kahani:** Program chala, ab data chahiye. Java ke paas **8 fixed-size primitives** hain.

| Type | Size | Yaad rakho |
|---|---|---|
| `byte` | 1B | `-128..127` |
| `short` | 2B | |
| **`int`** | 4B | integer ka default |
| `long` | 8B | value ke end mein **`L`** (`5L`) |
| `float` | 4B | value ke end mein **`f`** (`1.5f`) |
| **`double`** | 8B | decimal ka default |
| `char` | 2B | Unicode (UTF-16), `'A'` |
| `boolean` | – | sirf `true`/`false` (`0`/`1` ❌) |

**Negative number kaise rakhte hain? (2's Complement):** bits ulto, phir `+1`.
`-5`: `00000101` → `11111010` → `11111011`. Sirf ek `0` banta hai. Sabse left bit = sign, sabse right bit = odd/even.

**Paison ka rule:** `0.1 + 0.2 == 0.3` → **`false`** (IEEE 754 mein `0.1` exact nahi banta, result `0.30000000000000004`).
Backend mein (Razorpay jaise): **`BigDecimal("0.1")`** (String wala constructor) + `.compareTo()`, ya **`long` mein paise** rakho.

> ⚠️ **Galtiyan:**
> 1. **Local variable** ko default `0` nahi milta (error: `might not have been initialized`).
> 2. `1/0` → `ArithmeticException`. `1.0/0.0` → `Infinity`. `0.0/0.0` → `NaN`.
> 3. `long x = 5000000000;` ❌ (int ki range paar). `5000000000L` ✅.

---

## L05: Types badalna (Casting)

**Kahani:** Alag-alag types ko mix karna pada. Do raaste.

- **Widening (apne aap, safe):** `byte → short → int → long → float → double` (aur `char → int`).
- **Narrowing (khud likho, data ja sakta hai):** `(int) 9.99` → **`9`** (decimal **kaat** deta hai, round nahi). `(byte) 130` → **`-126`** (wrap ho jaata hai).
- **Promotion rule:** Calculation mein `byte`, `short`, `char` pehle **`int`** ban jaate hain.

> ⚠️ **Galtiyan (yeh interview mein khoob poochhe jaate hain):**
> 1. `byte c = a + b;` ❌ (a+b `int` ban gaya). 
> 2. `b = b + 1;` ❌ lekin **`b += 1;` ✅** (compound operator khud cast kar deta hai).
> 3. `double d = 5 / 2;` → **`2.0`** (pehle int division hua). Sahi: `5.0 / 2` → `2.5`.

---

## L06: Operators aur Bits

**Kahani:** Data hai, ab uspar kaam. Operators.

- **`&&` / `||` short-circuit:** `user != null && user.ok()` safe hai, kyunki left `false` hote hi right chalta hi nahi. Single `&` dono chalata hai (NPE ka risk).
- **Bitwise (CPU ke liye sabse tez):**
  - `(n & 1) == 0` → even.
  - `x ^ x = 0`, `x ^ 0 = x` (unique number, swap).
  - `~x = -(x + 1)`.
  - `a << n` = `a × 2ⁿ`. `a >> n` ≈ `a / 2ⁿ` (sign bachata hai). **`>>>`** left mein hamesha `0` bharta hai.
  - Binary search mein `(low + high) >>> 1` overflow se bachata hai.

> ⚠️ **Galtiyan:**
> 1. Java mein **`===` nahi hota**.
> 2. `-10 % 3` = **`-1`** (sign pehle number ka).
> 3. `10 + 20 + "Java" + 10 + 20` = **`"30Java1020"`** (left se right: pehle `30`, phir String ban gaya).
> 4. `a++ + ++a` (a=5) = `5 + 7` = **12**.

---

## L07–L08: Decisions aur Loops

**Kahani:** Ab program ko "agar yeh toh woh" aur "baar-baar karo" sikhaya.

- **`if-else` vs `switch`:** `switch` mein types allowed hain: `byte, short, char, int, String, enum`. `long`, `double`, `boolean` ❌. Compiler jump table (**`tableswitch`**, O(1)) ya **`lookupswitch`** (O(log N)) bana deta hai.
- **Naya `switch` (Java 14+):** `case "ADMIN" -> "Full";` (na `break`, na fall-through).
- **Loops:** `while` (0 ya zyada baar), `do-while` (kam se kam 1 baar, **end mein `;`**), `for (init; cond; update)`.
- **Nested loop se nikalna:** `break outer;` (label ke saath). Java mein `goto` nahi.

> ⚠️ **Galtiyan:**
> 1. `switch(null)` → **`NullPointerException`** *(Java 21+ mein `case null` likh sakte ho)*.
> 2. `if (flag = true)` → `=` (assign) likh diya, `==` nahi. Compile ho jaata hai, silent bug.
> 3. `while` mein `continue` ke **neeche** `i++` likha → `continue` use skip kar deta hai → **infinite loop**.
> 4. `for (byte b = 0; b <= 127; b++)` → **infinite loop** (`127` ke baad `b` wapas `-128` ho jaata hai).

---

## L09–L10: Arrays (aur Heap ka asli roop)

**Kahani:** Ek-ek variable kitne banaoge? Ek jagah bahut saara data → **Array**.

- **Array ek object hai.** Stack par reference, Heap par ek **continuous block**. (Yehi lecture 12 ka "remote aur TV" wala idea.)
- **O(1) access ka raaz:** `Address = Base + (i × size)`. Isliye index **0 se** shuru hota hai.
- **Kuch khaas cases:**
  - `boolean[]` aam taur par **1 byte/element** (HotSpot JVM mein; spec ki guarantee nahi). 1 bit chahiye toh `BitSet`.
  - **2D array** = rows ke references ka array. **Jagged** (`new int[3][]`) possible.
  - **`String[]`** = continuous **references** (4B). Asli Strings Heap/Pool mein alag.
  - **CPU cache:** `int[]` continuous hone se `LinkedList` ya `Integer[]` se **kaafi tez** chalta hai (cache-friendly).
- **Default values:** Array ke elements ko default value **milti hai** (`0`, `false`, `null`), local variable ko nahi.

> ⚠️ **Galtiyan:**
> 1. `System.out.println(arr)` → `[I@1b6d3586`. Sahi: **`Arrays.toString(arr)`**.
> 2. Array ki lambai `arr.length` (bina `()`), String ki `str.length()` (`()` ke saath).
> 3. **`int[] b = a;` copy nahi hai**, dono same Heap array ko pakadte hain. Copy ke liye **`Arrays.copyOf(a, a.length)`**.
> 4. `new int[-5]` compile ho jaata hai, run par **`NegativeArraySizeException`**.
> 5. `arr[arr.length]` → **`ArrayIndexOutOfBoundsException`** (last index `length - 1` hai).

---

## ⚡ 10-Second Recall (aankh band karke bolo)

1. Bytecode universal, **JVM OS-specific**. Class ka naam case-sensitive.
2. `0.1 + 0.2 != 0.3` → **`BigDecimal("0.1")`** + `.compareTo()` ya **`long` paise**.
3. `b = b + 1` ❌, **`b += 1` ✅**. `5 / 2` = `2`, `(byte)130` = `-126`.
4. `&&` short-circuit. **`>>>`** left mein `0`. `switch(null)` → NPE.
5. `int[]` continuous aur cache-friendly. `b = a` copy nahi, **shared reference**.
