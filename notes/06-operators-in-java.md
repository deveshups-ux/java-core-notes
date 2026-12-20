# 06. Operators in Java (Arithmetic, Bitwise, Shifts, Logical & Precedence)

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is 2+ ghante ke lecture mein Java ke saare operators — **Arithmetic, Unary (`++`/`--`), Relational, Logical (`&&`/`||`), Bitwise (`& | ^ ~`), Shift (`<< >> >>>`), Ternary**, aur **Precedence** cover hue hain.  
> **Tumhe kya karna hai:** Precedence table ratne ke bajaye `()` brackets lagao, **Short-Circuit (`&&`)** ko null-safety ke liye samjho, aur **XOR (`^`) + Shift (`<<`, `>>`, `>>>`)** ki tricks DSA ke liye dimaag mein rakho!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Arithmetic & Modulo:** `+`, `-`, `*`, `/` (`int/int` gives `int`), `%` (sign hamesha dividend ka: `-10 % 3 = -1`).
* **Unary (`++` / `--`):** Pre (`++a`) = pehle badhao fir use; Post (`a++`) = pehle purani value do fir badhao.
* **Relational:** `==`, `!=`, `<`, `>`, `<=`, `>=` $\rightarrow$ sirf `boolean` dete hain (**Java mein `===` nahi hota!**).
* **Logical (`&&`, `||`, `!`) vs `&` / `|`:** `&&` aur `||` **short-circuit** karte hain (`user != null && user.ok()` safe hai), jabki single `&` / `|` booleans par dono sides chalata hai!
* **Bitwise (`&`, `|`, `^`, `~`):**
  * `&` (AND): `(n & 1) == 0` $\rightarrow$ Even check!
  * `^` (XOR): `x ^ x = 0`, `x ^ 0 = x` (unique element & swap without 3rd var).
  * `~` (NOT): `~x = -(x + 1)` (`~5 = -6`).
* **Shift Operators:**
  * `<<` (Left Shift): $a \times 2^n$ (right mein `0` bharo — isliye **`<<<` exist nahi karta!**).
  * `>>` (Signed Right Shift): $a / 2^n$ (left mein sign bit bharo; **`(-128) >> 8` = `-1` hamesha!**).
  * `>>>` (Unsigned Right Shift): Left mein **hamesha `0`** bharo (`-8 >>> 1` = huge positive!).
* **Precedence & String Trap:** `()` sabse upar, `=` sabse neeche; brackets lagana best hai. `10 + 20 + "Java" + 10 + 20` $\rightarrow$ **`"30Java1020"`**!

---

## 1. Arithmetic & Unary (`++` / `--`) Operators

| Operator | Kaam | Example (`a = 10, b = 3`) | Result |
| :---: | :--- | :--- | :---: |
| `+`, `-`, `*` | Add, Subtract, Multiply | `a + b`, `a - b`, `a * b` | `13`, `7`, `30` |
| `/` | Division (`int / int` gives `int`) | `10 / 3` | **`3`** (`3.33` nahi!) |
| `%` | **Modulo (Remainder)** | `10 % 3` / **`-10 % 3`** | `1` / **`-1`** |

* **Unary Increment / Decrement (`++`, `--`):**
  * **Pre-increment (`++a`):** **Pehle badhao**, fir value use karo.
  * **Post-increment (`a++`):** **Pehle purani value use karo**, fir badhao.
  ```java
  int a = 5;
  System.out.println(a++); // Prints 5 (fir a = 6 ho gaya)
  System.out.println(++a); // Pehle a = 7 hua, fir Prints 7
  ```

---

## 2. Relational (Comparison) Operators

Ye hamesha **`boolean` (`true` ya `false`)** return karte hain (`1`/`0` nahi):
* `==` (Equal to), `!=` (Not equal)
* `>`, `<`, `>=`, `<=`

> 📌 **JS Developers Note:** Java mein **`===` (strict equality) nahi hota**, kyunki Java pehle se strongly-typed hai!

---

## 3. Logical Operators & Short-Circuiting

| Operator | Naam | Rule |
| :---: | :--- | :--- |
| **`&&`** | Logical AND | Dono `true` hon to hi `true` |
| **`\|\|`** | Logical OR | Koi bhi ek `true` ho to `true` |
| **`!`** | Logical NOT | Value ulta kar deta hai (`!true` $\rightarrow$ `false`) |

### ⚡ Short-Circuiting (Backend Coding Mein Bahut Kaam Aata Hai):
* **`A && B`:** Agar `A` **`false`** nikla, to Java **`B` ko check hi nahi karega** (kyunki result pakka `false` hai).
* **`A || B`:** Agar `A` **`true`** nikla, to Java **`B` ko check hi nahi karega** (kyunki result pakka `true` hai).
```java
if (user != null && user.isActive()) { // Agar user null hai, to user.isActive() chalega hi nahi -> No Crash!
}
```

---

## 4. Bitwise Operators (`&`, `|`, `^`, `~`)

Ye numbers ke **binary bits (`0` aur `1`)** par bit-by-bit kaam karte hain.  
Example: `a = 5` (`0101`), `b = 3` (`0011`):

| Operator | Naam | Bit Rule | `5 (0101)` & `3 (0011)` | Result |
| :---: | :--- | :--- | :--- | :---: |
| **`&`** | Bitwise AND | Dono `1` to `1` | `0101 & 0011` = `0001` | `1` |
| **`\|`** | Bitwise OR | Ek bhi `1` to `1` | `0101 \| 0011` = `0111` | `7` |
| **`^`** | Bitwise XOR | **Different** bits to `1`, same to `0` | `0101 ^ 0011` = `0110` | `6` |
| **`~`** | Bitwise NOT | Har bit flip (`0`$\leftrightarrow$`1`) | `~5` $\rightarrow$ **`-(x + 1)`** | **`-6`** |

### Bitwise Truth Table (Class Example: `byte a = 2 (00000010), b = 3 (00000011)`):
| A | B | `A & B` | `A \| B` | `A ^ B` | `~A` | `~B` |
| :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| 0 | 0 | 0 | 0 | 0 | 1 | 1 |
| 0 | 1 | 0 | 1 | 1 | 1 | 0 |
| 1 | 0 | 0 | 1 | 1 | 0 | 1 |
| 1 | 1 | 1 | 1 | 0 | 0 | 0 |

*(Bitwise compound operators bhi available hain: **`&=`, `|=`, `^=`, `>>=`, `<<=`, `>>>=`**).*

### 🔥 DSA Magic Properties of XOR (`^`):
* `x ^ x = 0` (Same number XOR karne par `0` ban jaata hai)
* `x ^ 0 = x` (`0` ke saath XOR karne par number wahi rehta hai)
* **Use-Case:** Bina 3rd variable liye 2 numbers swap karna, ya array mein single unique element dhundhna!

---

## 5. Bitwise Shift Operators (`<<`, `>>`, `>>>`) — Very Important!

| Operator | Naam | Kaise Kaam Karta Hai? | Shortcut Formula | Example |
| :---: | :--- | :--- | :--- | :--- |
| **`<<`** | **Left Shift** | Bits ko left khiskao, right mein `0` bharo | **`a * 2ⁿ`** | `5 << 2` = `5 * 4` = **`20`** |
| **`>>`** | **Signed Right Shift** | Bits ko right khiskao, left mein **Sign bit (MSB)** bharo (`0` for `+`, `1` for `-`) | **`a / 2ⁿ`** | `20 >> 2` = `20 / 4` = **`5`**<br>`-8 >> 1` = **`-4`** |
| **`>>>`** | **Unsigned Right Shift** *(Java Special)* | Bits ko right khiskao, left mein **hamesha `0`** bharo (sign bit ki parwah nahi!) | Positive numbers ke liye `a / 2ⁿ` | `-8 >>> 1` = **`2147483644`** (huge positive!) |

### 🔥 Class PDF Shift Gems (Interview GOLD!):
1. **`1 << (bits - 1)` = Minimum Negative Value:**
   * `byte`: `(byte)(1 << 7)` = `1000 0000` = **`-128`** *(note: `(1 << 7) - 1 = 127`)*.
   * `int`: `1 << 31` = **`Integer.MIN_VALUE`** (`-2147483648`) *(Board typo note: `Integer.MAX_VALUE` is `(1 << 31) - 1`!)*.
   * `byte` par 8-bit se zyada shift: `(byte)(1 << 8)` = **`0`**, `(byte)(1 << 9)` = **`0`** (saari bits bahar nikal jaati hain!).
2. **Negative Right Shift Chain (`-128 >> n`):**
   ```text
   -128 (10000000) >> 1 = -64 (11000000) >> 1 = -32 >> 1 = -16 >> 1 = -8 >> 1 = -4 >> 1 = -2 >> 1 = -1 (11111111)
   (-128) >> 8, >> 9, >> 10 ... hamesha -1 hi rehta hai! (Kyunki left mein '1' hi bharta rehta hai)
   ```
3. **Java Mein `<<<` (Unsigned Left Shift) Kyun Nahi Hota?**  
   Kyunki left shift (`<<`) pehle se hi right side mein **hamesha `0`** bharta hai (right side par koi sign bit nahi hoti!) — isliye `<<<` banana bekaar hota!

---

## 6. Assignment & Ternary Operators

* **Assignment & Chaining:** `=`, `+=`, `-=`, `*=`, `/=`, `%=`, aur chained **`int a = b = c = 10;`** (Right-to-Left!).  
  *(Yaad hai Lecture 05? Compound operators `+=` automatically implicit type cast kar dete hain!)*
* **Ternary Operator (`? :`):** 1-line `if-else`:
  ```java
  int age = 20;
  String status = (age >= 18) ? "Adult" : "Minor"; // Output: "Adult"
  ```

---

## 7. Operator Precedence (Kaun Pehle Chalega?)

Agar ek line mein bahut saare operators aa jayein:
1. **`()`** (Parentheses — Sabse upar!)
2. **Postfix Unary:** `a++`, `a--`
3. **Prefix Unary:** `++a`, `--a`, `~`, `!`, `(type)` cast
4. **Multiplicative:** `*`, `/`, `%`
5. **Additive:** `+`, `-`
6. **Shift:** `<<`, `>>`, `>>>`
7. **Relational:** `<`, `>`, `<=`, `>=`, **`instanceof`** $\rightarrow$ `==`, `!=`
8. **Bitwise:** `&` $\rightarrow$ `^` $\rightarrow$ `|`
9. **Logical:** `&&` $\rightarrow$ `||`
10. **Ternary, Lambda & Assignment:** `?:` $\rightarrow$ `->` $\rightarrow$ `=`, `op=` (`+=`, `&=`, etc. — **Right-to-Left**)

> 💡 **Pro Coding Tip:** Precedence table ratne se behtar hai **hamesha brackets `()` lagao** — code clean dikhta hai aur bugs bhi nahi aate!

---

## 8. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Operator types valid hone par code pass kar deta hai.
* **Runtime Trap:** Execution order, short-circuiting aur integer overflow runtime par crash ya ajeeb output dete hain.

### ⚠️ Trap 1: `&` vs `&&` (Booleans Par `&` Lagane Se Crash!) (Runtime Trap)
* **Kya hota hai:** `&` sirf bitwise nahi, booleans par bhi chalta hai! Lekin `&&` left side `false` hone par right side **skip (short-circuit)** kar deta hai, jabki single `&` **dono sides run** karta hai!
* **Nateeja:** Gatekeeper pass kar dega, par agar `str == null` hua to `if (str != null & str.length() > 0)` runtime par **`NullPointerException`** se crash ho jayega!
```java
String str = null;
if (str != null & str.length() > 0) { }   // ❌ Runtime Crash (NPE): right side bhi chal gayi!
if (str != null && str.length() > 0) { }  // ✅ Safe: left false -> right skip!
```
* **Fix:** Boolean conditions mein hamesha `&&` aur `||` (double operators) use karo.

### ⚠️ Trap 2: `System.out.println(10 + 20 + "Java" + 10 + 20);` (Runtime Output Trap)
* **Kya hota hai:** `+` operator **left-to-right** evaluate hota hai. Jab tak numbers milte hain math addition hoti hai, par ek baar `String` mil gayi to uske baad ke saare `+` **String concatenation** ban jaate hain!
* **Nateeja:** Log `30Java30` expect karte hain, par output **`30Java1020`** aata hai!
```java
System.out.println(10 + 20 + "Java" + 10 + 20);   // Output: 30Java1020
System.out.println(10 + 20 + "Java" + (10 + 20)); // ✅ Output: 30Java30
```
* **Fix:** Agar String ke baad math add karna ho to brackets `(10 + 20)` lagao.

### ⚠️ Trap 3: Negative Modulo (`-10 % 3` vs `10 % -3`) (Runtime Output Trap)
* **Kya hota hai:** Python mein `-10 % 3 = +2` aata hai, lekin Java mein remainder ka sign hamesha **pehle number (numerator/dividend)** se decide hota hai!
* **Nateeja:** Circular array index `(idx - 1) % n` negative ban jaata hai aur `ArrayIndexOutOfBoundsException` de deta hai!
```java
System.out.println(-10 % 3); // Output: -1 (Python jaisa +2 nahi!)
System.out.println(10 % -3); // Output: 1
```
* **Fix:** DSA circular indexing mein positive remainder ke liye `((idx - 1) % n + n) % n` likho.

### ⚠️ Trap 4: `a++ + ++a` Jaise Confusing Expressions (Runtime Evaluation Trap)
* **Kya hota hai:** Java mein expressions strict **left-to-right** evaluate hote hain: `a++` purani value deta hai fir badhata hai; `++a` pehle badhata hai fir nayi value deta hai.
* **Nateeja:** `int a = 5; int res = a++ + ++a;` mein log `11` ya `12` mein confuse ho jaate hain (Asli output: `5 + 7 = 12`, aur final `a = 7`).
* **Fix:** MCQs ke liye left-to-right trace karo; real projects mein ek line mein ek variable par 2 increment kabhi mat likho.

### ⚠️ Trap 5: Binary Search Mein `>>` Ki Jagah `>>>` (Runtime Overflow Trap)
* **Kya hota hai:** Agar `low = 1_500_000_000` aur `high = 1_500_000_000` ho, to `low + high` **`int` limit cross karke negative** ho jaata hai! Signed `>> 1` negative sign ko bachaye rakhta hai (`mid` negative aayega), jabki unsigned **`>>> 1`** left mein **`0`** bhar kar sahi positive index de deta hai.
* **Nateeja:** Bade arrays mein `(low + high) / 2` ya `(low + high) >> 1` se **`ArrayIndexOutOfBoundsException`** (negative index) aa jaata hai!
* **Fix:** Binary search mein hamesha `low + (high - low) / 2` ya `(low + high) >>> 1` use karo.

---

## 9. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is the difference between `&&` (Logical AND) and `&` (Bitwise AND)?
* **Interviewer ko aise answer dena hai:**  
  > *"`&&` works only on booleans and uses **short-circuit evaluation**—if the left operand is `false`, it skips evaluating the right operand. `&` works on both integers (bit-by-bit AND) and booleans, and when used on booleans, it does **not** short-circuit—it always evaluates both sides."*

---

### Q2. What is the difference between `>>` and `>>>` in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"`>>` is the **signed right shift** operator; it shifts bits right and fills the leftmost bits with the sign bit (preserving negative numbers). `>>>` is the **unsigned right shift** operator; it always fills the leftmost bits with `0`, regardless of the sign bit—turning negative numbers into large positive numbers."*

---

### Q3. How do you check if a number is Even or Odd without using the `%` operator?
* **Interviewer ko aise answer dena hai:**  
  > *"Using the Bitwise AND operator with `1`: `(n & 1) == 0` means the number is even, and `(n & 1) == 1` means it's odd—because the least significant bit (LSB) of any odd binary number is always `1`."*

---

### Q4. How can you swap two numbers without using a third variable?
* **Interviewer ko aise answer dena hai:**  
  > *"Using Bitwise XOR (`^`), which avoids integer overflow issues that `+`/`-` swapping can cause:*  
  > ```java
  > a = a ^ b;
  > b = a ^ b;
  > a = a ^ b;
  > ```
  > *This works because `x ^ x = 0` and `x ^ 0 = x`."*

---

### Q5. Why does `~5` equal `-6` in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"Because Java stores integers in **2's complement** form. Bitwise NOT (`~`) flips all 32 bits (including the sign bit). Due to 2's complement arithmetic, inverting every bit of any integer `x` always evaluates to `-(x + 1)`, so `~5` becomes `-6`."*
