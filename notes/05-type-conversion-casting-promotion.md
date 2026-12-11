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

## 7. Developer Kahan Confuse Hote Hain? (Common Mistakes & Traps)

### ⚠️ Trap 1: `byte c = a + b;` Error deta hai, par `byte c = 10 + 20;` Chal Jaata Hai!
* **Confusion:** Dono mein do `byte` add ho rahe hain, to ek error aur ek pass kyun?
* **Reality / Solution:**  
  * `10 + 20` **compile-time constants** hain — compiler ko pehle hi pata hai result `30` hai jo `byte` (`-128` to `127`) mein fit ho jayega.
  * `a + b` mein `a` aur `b` **variables** hain (runtime values), isliye Java Type Promotion Rule lagata hai aur result ko `int` bana deta hai!

### ⚠️ Trap 2: `b = b + 1;` Fails, Lekin `b += 1;` Works!
* **Confusion:**
  ```java
  byte b = 5;
  b = b + 1;  // ❌ Compile Error! (possible lossy conversion from int to byte)
  b += 1;     // ✅ Compiles & runs! (b = 6)
  ```
* **Reality / Solution:** Java mein compound assignment operators (**`+=`, `-=`, `*=`, `/=`**) internally **automatic explicit casting** kar dete hain (`b = (byte)(b + 1)`). Ye interviews aur Java MCQs ka sabse favourite trap hai!

### ⚠️ Trap 3: `long` (8 bytes) $\rightarrow$ `float` (4 bytes) Bina Cast Ke Kaise Convert Ho Jaata Hai?
* **Confusion:** `long` 8 bytes ka hai aur `float` sirf 4 bytes ka! Bada dabba chhote dabbe mein bina cast ke kaise ja raha hai?
* **Reality / Solution:** Widening **memory size** se nahi, **value range** se decide hoti hai! `float` IEEE 754 exponent format use karta hai jiski max range ($\approx 3.4 \times 10^{38}$) `long` ($\approx 9.2 \times 10^{18}$) se bahut badi hai — isliye `float f = 1000L;` valid widening hai *(halanki bade numbers mein precision loss ho sakta hai)*.

### ⚠️ Trap 4: `short` aur `char` Dono 2 Bytes Ke Hain, Fir Bhi Implicit Conversion Nahi Hoti!
* **Confusion:** Dono 16-bit (2 bytes) ke hain, to `char c = myShort;` kyun fail hota hai?
* **Reality / Solution:**  
  * `short` **signed** hai (`-32,768` to `32,767` — negative values hain).
  * `char` **unsigned** hai (`0` to `65,535` — negative nahi hai, par upper range double hai).  
  Kyunki dono ek doosre ki poori range cover nahi karte, isliye **`short` $\leftrightarrow$ `char` mein hamesha explicit cast** lagana padta hai!

### ⚠️ Trap 5: `double d = 5 / 2;` Ka Output `2.0` Aata Hai (`2.5` Nahi)!
* **Confusion:** Variable to `double` banaya hai, fir bhi `2.5` kyun nahi aaya?
* **Reality / Solution:** Right side par `5` aur `2` dono `int` hain! Pehle integer division hokar **`5 / 2 = 2`** (int) banta hai, fir wo `2` widening hokar `double d = 2.0` banta hai!  
  **Fix:** Kam se kam ek operand ko double banao $\rightarrow$ `5.0 / 2` ya `(double) 5 / 2`.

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
