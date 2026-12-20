# 05. Type Conversion, Type Casting & Type Promotion

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein bataya gaya hai ki ek data type doosre mein kaise badalta hai — **Implicit (Widening)**, **Explicit (Narrowing/Truncation)**, aur expressions mein **Type Promotion** (`byte`/`short`/`char` $\rightarrow$ `int`).  
> **Tumhe kya karna hai:** Ye lecture daily coding aur MCQs ke liye **super important** hai! Khas kar `double d = 5 / 2` (`2.0`) aur `b = b + 1` vs `b += 1` wala rule zaroor code mein run karke dekhna.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Implicit (Widening — Auto):** Chhota $\rightarrow$ Bada compatible type (no range loss):  
  `byte` $\rightarrow$ `short` $\rightarrow$ `int` $\rightarrow$ `long` $\rightarrow$ `float` $\rightarrow$ `double` *(and `char` $\rightarrow$ `int`)*.
* **Explicit (Narrowing — Manual `(type)`):** Bada $\rightarrow$ Chhota (`double d = 9.99; int x = (int) d;` $\rightarrow$ **`9`**).
* **Truncating Conversion:** `(int) 9.99` round-off nahi hota, decimal ke baad ka hissa **seedha kat** jaata hai (`9`)! Narrowing overflow wrap hota hai (`(byte) 130` = `-126`).
* **Boolean Rule:** `boolean` kisi bhi numeric type mein cast **nahi** ho sakta (`(int) true` ❌).
* **Type Promotion (Expressions Mein):**
  1. `byte`, `short`, `char` operands arithmetic mein automatic **`int`** ban jaate hain (`byte c = a + b;` ❌ error!).
  2. Agar `long`, `float`, `double` ho to sabse bada type jeet-ta hai.
* **Top 5 Traps:**
  * `b = b + 1;` ❌ fails on `byte`, lekin **`b += 1;` ✅ compiles** (compound operators implicit cast kar dete hain!).
  * `long` (8B) $\rightarrow$ `float` (4B) auto hota hai kyunki `float` ki **value range** badi hai.
  * `short` $\leftrightarrow$ `char` auto convert **nahi** hote (ek signed hai, ek unsigned).
  * `double d = 5 / 2;` gives **`2.0`** (`2.5` ke liye `5.0 / 2` likho).
  * `byte c = 10 + 20;` ✅ chal jaata hai (compile-time constant literals), `a + b` ❌ fail hota hai.

---

## 1. Type Conversion Kya Hai?

Ek data type ki value ko doosre **compatible** data type mein badalna **Type Conversion** kehlata hai. Java mein ye 2 tarah se hota hai:

```text
               Type Conversion in Java
                          │
        ┌─────────────────┴─────────────────┐
        ▼                                   ▼
  1. Implicit (Widening)             2. Explicit (Narrowing / Casting)
  - Automatic (Java khud karega)     - Manual (Developer ko likhna padega)
  - Small ──▶ Big data type          - Big ──▶ Small data type
  - Safe (No data loss)              - Risky (Data loss / truncation ho sakta hai)
```

---

## 2. Implicit / Widening Conversion (Automatic)

Jab tum **chhote dabbe** ki value ko **bade dabbe** mein rakhte ho, to Java bina kisi error ke automatic convert kar deta hai.

### Widening Order (Yaad Kar Lo):
```text
byte ──▶ short ──▶ int ──▶ long ──▶ float ──▶ double
                    ▲
                   char
```

### Rules of Implicit Conversion:
1. Dono data types **compatible** hone chahiye (numbers $\leftrightarrow$ numbers; `boolean` kisi se compatible nahi).
2. Destination data type ka size/range source type se **bada** hona chahiye.

```java
int num = 100;
long bigNum = num;     // ✅ int -> long (automatic)
double d = bigNum;     // ✅ long -> double (automatic)

char ch = 'A';
int ascii = ch;        // ✅ char -> int (ascii = 65)
```

---

## 3. Explicit / Narrowing Casting & Truncating Conversion

Jab tum **bade dabbe** ki value ko **chhote dabbe** mein zabardasti daalte ho, to compiler ruk jaata hai kyunki data loss ho sakta hai. Tumhe **`(targetType)`** likh kar permission deni padti hai.

### Syntax:
```java
double price = 99.99;
int roundedDown = (int) price;   // Explicit cast zaroori hai
System.out.println(roundedDown); // Output: 99 (100 nahi!)
```

### Truncating Conversion Kya Hota Hai?
* Jab `float` ya `double` ko `int`/`long` mein explicitly cast karte hain, to decimal (`.` ke baad wala hissa) **round-off nahi hota — seedha kaat (truncate) diya jaata hai!**
  * `(int) 9.99` $\rightarrow$ **`9`**
  * `(int) -3.9` $\rightarrow$ **`-3`**

### Narrowing Overflow (Modulo Wrap-Around):
Agar bada number chhote type ki range se bahar ho, to error nahi aata — bits cut hone ki wajah se value ghoom (wrap) jaati hai:
```java
int a = 130;
byte b = (byte) a; // byte range is -128 to 127
System.out.println(b); // Output: -126  (130 - 256 = -126)
```

---

## 4. Boolean Conversion Rule

* Java mein **`boolean` ko kisi bhi type mein convert nahi kar sakte**, aur na hi kisi number ko `boolean` mein cast kar sakte hain!
```java
boolean flag = true;
// int x = (int) flag;     // ❌ Compile Error: incompatible types
// boolean b = (boolean) 1; // ❌ Compile Error
```

---

## 5. Type Promotion in Expressions (Super Important!)

Jab kisi mathematical expression (`+`, `-`, `*`, `/`) mein alag-alag data types aapas mein calculate hote hain, to Java calculations se pehle types ko automatically **promote (upgrade)** kar deta hai.

### Type Promotion Ke 2 Pakke Rules:

1. **Rule 1 (Small Types $\rightarrow$ `int`):**  
   Expression mein koi bhi **`byte`, `short`, ya `char`** aaye, to calculation ke time Java unhe automatically **`int`** bana deta hai (taaki intermediate calculation overflow na ho).
   ```java
   byte a = 10;
   byte b = 20;
   // byte c = a + b;        // ❌ Compile Error! Kyunki (a + b) ka result 'int' ban gaya!
   int c = a + b;            // ✅ Valid (c = 30)
   byte d = (byte) (a + b);  // ✅ Valid with explicit cast
   ```

2. **Rule 2 (Largest Type Wins):**  
   Agar expression mein **`long`, `float`, ya `double`** mein se kuch hai, to poori expression sabse bade type mein promote ho jaati hai:
   * `int + long` $\rightarrow$ **`long`**
   * `long + float` $\rightarrow$ **`float`**
   * `int + float + double` $\rightarrow$ **`double`**

```java
int i = 10;
float f = 5.5f;
double d = 2.5;
double ans = i + f + d; // i -> double, f -> double => final result is double (18.0)
```

---

## 6. Code Example: All Conversions & Promotions Together

```java
public class TypeConversionDemo {
    public static void main(String[] args) {
        // 1. Implicit (Widening)
        int x = 50;
        double y = x; // 50.0

        // 2. Explicit (Narrowing + Truncation)
        double pi = 3.99;
        int intPi = (int) pi; // 3 (decimal truncated)

        // 3. Char <-> Int
        char letter = 'a';
        int code = letter;           // 97
        char next = (char) (letter + 1); // 'b' (letter + 1 became int, so cast needed)

        // 4. Type Promotion
        byte b1 = 40, b2 = 50;
        int product = b1 * b2; // 2000 (byte limit 127 cross ho gayi, par int promotion ne bacha liya!)

        System.out.println("Widened: " + y + ", Truncated: " + intPi);
        System.out.println("Next Char: " + next + ", Product: " + product);
    }
}
```

---

## 7. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Expressions mein `byte`/`short`/`char` ko `int` mein promote kar deta hai — isliye chhote type mein result wapas assign karne par compile error deta hai.
* **Runtime Trap:** Compound operators aur integer division Gatekeeper se pass ho jaate hain, par runtime par truncation/overflow kar dete hain.

### ⚠️ Trap 1: `byte c = a + b;` Error Deta Hai, Par `byte c = 10 + 20;` Chal Jaata Hai! (Gatekeeper Trap)
* **Kya hota hai:** `10 + 20` **compile-time constants** hain — Gatekeeper ko compile time par hi pata hai ki `30` `byte` (`-128` to `127`) mein fit hota hai. Lekin `a + b` runtime variables hain, to Type Promotion Rule unhe **`int`** bana deta hai!
* **Nateeja:** `byte c = a + b;` par Gatekeeper compile error dekar code rok deta hai (`possible lossy conversion from int to byte`).
```java
byte a = 10, b = 20;
byte c1 = 10 + 20;       // ✅ Gatekeeper knows 30 fits in byte
// byte c2 = a + b;      // ❌ Gatekeeper Error: a + b became int!
byte c2 = (byte)(a + b); // ✅ Explicit cast se pass hoga
```
* **Fix:** Result ko `int` mein lo ya `(byte)` cast lagao.

### ⚠️ Trap 2: `b = b + 1;` Fails, Lekin `b += 1;` Works! (Gatekeeper vs Implicit Cast Trap)
* **Kya hota hai:** `b + 1` expression mein `b` promote hokar **`int`** ban jaata hai, isliye `b = b + 1` Gatekeeper rok deta hai. Lekin compound assignment operators (`+=`, `-=`, `*=`, `/=`) internally **automatic explicit cast** `b = (byte)(b + 1)` khud laga dete hain!
* **Nateeja:** `b = b + 1` compile error deta hai, jabki `b += 1` Gatekeeper pass kar deta hai (aur agar value `127` se upar gayi to runtime par silent wrap-around ho jaata hai!).
```java
byte b = 5;
// b = b + 1; // ❌ Gatekeeper Error: int cannot fit in byte
b += 1;       // ✅ Passes! Internally does: b = (byte)(b + 1)
```
* **Fix:** Overflow se bachne ke liye normal counters ke liye `int` use karo.

### ⚠️ Trap 3: `long` (8 Bytes) $\rightarrow$ `float` (4 Bytes) Bina Cast Ke Kaise Convert Ho Jaata Hai? (Conceptual Trap)
* **Kya hota hai:** Log sochte hain 8-byte `long` bada hai aur 4-byte `float` chhota hai, to error aana chahiye.
* **Nateeja:** Interview mein galat jawab nikal jaata hai jabki `float f = 100L;` bina cast ke compile hota hai.
* **Asli Logic:** Widening **memory size** se nahi, **numeric value range** se decide hoti hai! `float` IEEE 754 exponent format use karta hai jiski max range ($\approx 3.4 \times 10^{38}$) `long` ($\approx 9.2 \times 10^{18}$) se bahut badi hai *(bas bahut bade numbers mein thoda precision lose ho sakta hai)*.
* **Fix:** Yaad rakho: Widening = Range-based (`long -> float` valid hai).

### ⚠️ Trap 4: `short` Aur `char` Dono 2 Bytes Ke Hain, Fir Bhi Auto Convert Nahi Hote! (Gatekeeper Trap)
* **Kya hota hai:** `short` signed (`-32,768` to `32,767`) hai aur `char` unsigned (`0` to `65,535`) hai — dono ek doosre ki poori range cover nahi karte!
* **Nateeja:** Gatekeeper `char c = myShort;` ya `short s = myChar;` par compile error de deta hai.
```java
short s = 65;
// char c = s;       // ❌ Gatekeeper Error! (negative short char mein nahi aa sakta)
char c = (char) s;   // ✅ Manual cast zaroori hai
```
* **Fix:** `short` $\leftrightarrow$ `char` conversion mein hamesha explicit cast `(char)` / `(short)` lagao.

### ⚠️ Trap 5: `double d = 5 / 2;` Ka Output `2.0` Aata Hai (`2.5` Nahi)! (Runtime Truncation Trap)
* **Kya hota hai:** Right side par `5` aur `2` dono `int` literals hain! Pehle integer division hokar **`5 / 2 = 2`** (decimal kat gaya) banta hai, fir wo `2` widening hokar `double d = 2.0` banta hai!
* **Nateeja:** Gatekeeper pass kar dega, par runtime par `2.5` ki jagah **`2.0`** aayega (percentage/average calculations mein silent bug!).
```java
double d = 5 / 2;   // ❌ Output: 2.0 (int division pehle hua!)
double d = 5.0 / 2; // ✅ Output: 2.5
```
* **Fix:** Kam se kam ek operand ko decimal banao (`5.0 / 2` ya `(double) 5 / 2`).

---

## 8. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is the difference between Implicit (Widening) and Explicit (Narrowing) type conversion?
* **Interviewer ko aise answer dena hai:**  
  > *"Implicit conversion (Widening) happens automatically when assigning a smaller data type to a larger compatible data type (like `int` to `long` or `double`), with no risk of losing range. Explicit conversion (Narrowing/Type Casting) is done manually by the developer using `(targetType)` when converting a larger type to a smaller type (like `double` to `int`), because data truncation or overflow may occur."*

---

### Q2. Why does `byte a = 10, b = 20; byte c = a + b;` throw a compilation error?
* **Interviewer ko aise answer dena hai:**  
  > *"Because of **Type Promotion** in Java expressions. Whenever arithmetic operations are performed on `byte`, `short`, or `char` variables, Java automatically promotes them to **`int`** before evaluating the expression. So `a + b` produces an `int` result, which cannot be assigned directly back to a `byte` without an explicit cast."*

---

### Q3. Why does `b += 1` compile for a `byte b`, whereas `b = b + 1` gives an error?
* **Interviewer ko aise answer dena hai:**  
  > *"In `b = b + 1`, `b` is promoted to `int`, making the result an `int`, which fails to assign to `byte`. However, Java's compound assignment operators like `+=`, `-=`, and `*=` automatically perform an **implicit cast** under the hood—effectively treating `b += 1` as `b = (byte) (b + 1)`."*

---

### Q4. How is a `long` (8 bytes) implicitly converted to a `float` (4 bytes)?
* **Interviewer ko aise answer dena hai:**  
  > *"Widening conversion in Java is based on **numeric range**, not just byte size. Because `float` uses IEEE 754 exponent representation, its value range (up to ~$3.4 \times 10^{38}$) is much wider than `long` (up to ~$9.2 \times 10^{18}$), so `long` to `float` is allowed implicitly—though precision loss can happen for very large integers."*

---

### Q5. Why is `double result = 5 / 2;` equal to `2.0` instead of `2.5`?
* **Interviewer ko aise answer dena hai:**  
  > *"Because `5` and `2` are both `int` literals, Java performs **integer division** first, which truncates the decimal and evaluates to `2`. Only after that does widening happen when assigning `2` to the `double` variable, giving `2.0`. To get `2.5`, at least one operand must be a floating-point type, like `5.0 / 2`."*
