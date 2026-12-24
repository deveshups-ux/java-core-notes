# Daily 3-Minute Sprint: Core Java (Lectures 01–15)

> **Bhai, kaise use karna hai:** Roz 3 minute, upar se neeche ek baar padh lo. Yeh ek **kahani** hai: code likha → compile hua → RAM mein chala → data bana → decisions liye → loops chale → arrays bane → methods aur recursion chale → OOPs ke objects bane → constructors aur pass-by-value samjhe → `static`/`final` se control liya. Har part pichhle se jud ke aata hai.
>
> `⚠️` = jahan galti hoti hai. Wahan ruk ke padhna.

---

## 🗺️ Poori kahani ek picture mein

```text
[.java] ──javac──▶ [.class bytecode] ──java──▶ JVM (Interpreter + JIT + GC)
                                                      │
         ┌────────────────────────────────────────────┼─────────────────────────────────┐
         ▼                                            ▼                                 ▼
  STACK (tez, har thread ka)               HEAP (shared, GC saaf karta hai)     METASPACE (class-level)
  • local vars (default NAHI)              • arrays: int[3] = [10|20|30]        • static variables (1 copy)
  • LIFO call frames (recursion)           • objects: Empty = 16B               • static {} block (1 baar)
  • ref (0x4A..) ─────────────────────────▶  (12B Header + Fields + Padding)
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

## L11: Methods, Overloading & Recursion

**Kahani:** Saara code `main()` mein bharoge toh mess ho jaayega. Kaam ko chhote tukdon mein todna → **Methods**. Aur jab method khud ko hi bula le → **Recursion**.

- **Overloading (Compile-Time Polymorphism):** Same naam, **different parameters** (count, type, ya order). *Sirf return type badalne se overloading ❌ nahi hoti!* `main()` overload ho sakta hai, par JVM `main(String[] args)` hi chalati hai.
- **Recursion ke 2 must-have rules:** **Base Case (brake)** + **Recursive Step (`n - 1`)**.
  - Har call ko Stack par apna alag `n` milta hai; `return` sirf **1 frame upar** caller par jaata hai.
  - `print` call se **pehle** → `3 2 1` | `print` call ke **baad** → `1 2 3`.

> ⚠️ **Galtiyan:**
> 1. **`fun(n--)`** purana `n` hi pass kar deta hai → **`StackOverflowError`**. Hamesha `fun(n - 1)` likho.
> 2. `show(5, 5)` par agar `(int, double)` aur `(double, int)` dono hain → **Ambiguity Compile Error**.
> 3. `main()` (static) se non-static method direct call ❌ nahi hota (object banana padta hai).

---

## L12: OOPs Intro, Classes, Objects & 16B Size

**Kahani:** Real world mein har cheez (Student, Car, BankAccount) ka apna data aur kaam hota hai. Usse code mein dikhane ke liye **Class** = naksha (blueprint), aur **Object** (`new`) = asli cheez Heap mein.

- **`Car c1 = new Car();` ke 3 steps:** `Car c1` (Stack par remote/reference) → `new` (Heap mein jagah + defaults `0`/`null`/`false`) → `Car()` (Constructor init + address `c1` ko).
- **Object Size (64-bit JVM):** `12B Header + Fields + Padding (8B align)`. **Empty class bhi 16 Bytes** leti hai (`0B` nahi!).

> ⚠️ **Galtiyan:**
> 1. Sirf `Car c1;` likhne se object nahi banta — use karne par **`NullPointerException`**.
> 2. **`Car c2 = c1;` copy nahi hai** — 2 remotes, 1 hi TV (same Heap object).
> 3. 1 `.java` file mein maximum **1 `public class`** ho sakti hai (aur file ka naam wahi).

---

## L13: Constructors, `this` & `this(...)` Chaining

**Kahani:** Object bante hi usko valid values dena zaroori hai (`name`, `rollNo`). Yeh kaam **Constructor** karta hai — object janam lete hi apne aap chalta hai.

- **Rules:** Naam exact class jaisa, **koi return type nahi (`void` bhi nahi!)**, `static`/`final`/`abstract` ❌, aur `obj.Car()` se manual call ❌. (`private` constructor = bahar se `new` band, Singleton pattern).
- **`this` ke 2 kaam:** `this.name = name` (shadowing hatata hai) aur `this(...)` (same class ke doosre constructor ko **Line 1** par call karta hai).

> ⚠️ **Galtiyan:**
> 1. Parameterized constructor likhte hi **compiler apna default `Car()` dena band kar deta hai** (`new Car()` ❌ fail).
> 2. `public void Car()` likh diya toh woh constructor nahi, **normal method** ban jaata hai (silent bug!).
> 3. Cyclic chaining (`A -> B -> A`) → Compile Error (`recursive constructor invocation`).

---

## L14: Pass-by-Value & Shallow vs Deep Copy

**Kahani:** Method ko object bheja toh bahar original badlega ya nahi? Java ka ek hi pakka rule hai: **100% Pass-by-Value**.

- Primitive bheja → **value ki copy**. Object bheja → **Heap address (`0x4A10`) ki copy**.
  - `s.name = "Amit";` → **bahar dikhega** (dono same Heap object ko dekh rahe hain).
  - `s = new Student();` ya `swap(s1, s2)` → **bahar nahi dikhega** (sirf local Stack copy badli!).
- **Shallow vs Deep Copy:**
  - **Shallow (`clone()` / JS `{...obj}`):** Outer naya, par andar ke nested `Address`/`int[]` **shared**.
  - **Deep (Copy Constructor):** Outer + saare nested objects ki bhi bilkul nayi Heap copies.

> ⚠️ **Galtiyan:**
> 1. Interview mein kabhi mat bolna "Java pass-by-reference hai" — **reference ki value pass hoti hai** (Pass-by-Value).
> 2. `swap(a, b)` objects ke saath Java mein **kaam nahi karta**.

---

## L15: `static`, `final`, Static Blocks & `String[] args`

**Kahani:** Kuch cheezein har object ki alag nahi, poori class ki **ek hi shared** hoti hain (jaise college ka naam) → `static`. Aur kuch cheezein kabhi nahi badalni chahiye → `final`.

- **`static`:** Class-level 1 copy (Metaspace mein). `static {}` block `main()` se pehle sirf **1 baar** chalta hai.
- **`final` ke 3 kaam:** Variable = constant | Method = override ❌ | Class = `extends` ❌ (jaise `String`).
- **`String[] args`:** Terminal ke inputs (`java App prod 8080`); kuch na do toh empty array `length == 0` (`null` nahi!).

> ⚠️ **Galtiyan:**
> 1. `static` method mein **`this`/`super` ❌ nahi hote**, aur non-static field direct access ❌ nahi hota.
> 2. `final Student s = new Student();` mein `s = ...` ❌ fail, par **`s.name = "X";` ✅ pass** (reference locked hai, object ke andar ke fields nahi).
> 3. `static` method override nahi hota (**Method Hiding** hota hai).
> 4. `static final` ko constructor mein initialize ❌ nahi kar sakte (`static {}` mein ya declaration par karo).

---

## ⚡ 10-Second Recall (aankh band karke bolo — L01–L15)

1. Bytecode universal, **JVM OS-specific**. Class ka naam case-sensitive.
2. `0.1 + 0.2 != 0.3` → **`BigDecimal("0.1")`** + `.compareTo()` ya **`long` paise**.
3. `b = b + 1` ❌, **`b += 1` ✅**. `5 / 2` = `2`, `(byte)130` = `-126`.
4. `&&` short-circuit. **`>>>`** left mein `0`. `switch(null)` → NPE.
5. `int[]` continuous aur cache-friendly. `b = a` copy nahi, **shared reference**.
6. `fun(n--)` → **`StackOverflowError`**; `return` sirf **1 frame upar** jaata hai.
7. Empty object = **16 Bytes**; `Car c2 = c1;` = **2 remotes, 1 TV**.
8. Parameterized constructor likha → **default gayab**; `this(...)` = **Line 1**.
9. Java **100% Pass-by-Value** (`swap()` fails); `clone()` = **Shallow Copy**.
10. `final` ref ke fields badal sakte hain; `static` methods **hide** hote hain, override nahi!
