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
  * `<<` (Left Shift): $a \times 2^n$ (right mein `0` bharo).
  * `>>` (Signed Right Shift): $a / 2^n$ (left mein sign bit bharo, negative sign safe).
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

---

## 6. Assignment & Ternary Operators

* **Assignment:** `=`, `+=`, `-=`, `*=`, `/=`, `%=`  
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
2. **Unary:** `++`, `--`, `~`, `!`
3. **Multiplicative:** `*`, `/`, `%`
4. **Additive:** `+`, `-`
5. **Shift:** `<<`, `>>`, `>>>`
6. **Relational:** `<`, `>`, `<=`, `>=`, `==`, `!=`
7. **Bitwise:** `&` $\rightarrow$ `^` $\rightarrow$ `|`
8. **Logical:** `&&` $\rightarrow$ `||`
9. **Ternary & Assignment:** `?:` $\rightarrow$ `=`, `+=` (Sabse last, **Right-to-Left** associativity)

> 💡 **Pro Coding Tip:** Precedence table ratne se behtar hai **hamesha brackets `()` lagao** — code clean dikhta hai aur bugs bhi nahi aate!

---

## 8. Developer Kahan Confuse Hote Hain? (Common Mistakes & Traps)

### ⚠️ Trap 1: `&` vs `&&` (Aur `|` vs `||`) — Sirf Bitwise Nahi Hai!
* **Confusion:** `&` sirf numbers par chalta hai aur `&&` sirf booleans par?
* **Reality / Solution:** `&` aur `|` **booleans par bhi chal jaate hain!** Lekin:
  * `&&` **short-circuit** karta hai (left false hua to right nahi chalega).
  * `&` **dono sides run karega**! Isliye `if (str != null & str.length() > 0)` likhne par `NullPointerException` aa jayega, jabki `&&` safe hai!

### ⚠️ Trap 2: `System.out.println(10 + 20 + "Java" + 10 + 20);`
* **Confusion:** Output `30Java30` aayega?
* **Reality / Solution:** **Nahi! Output `30Java1020` aayega!**  
  `+` left-to-right chalta hai:
  * Pehle `10 + 20` $\rightarrow$ `30` (math addition).
  * Fir `30 + "Java"` $\rightarrow$ `"30Java"` (String ban gaya!).
  * Ab String ke baad `+ 10` aur `+ 20` bhi **String concatenation** ban jaate hain $\rightarrow$ `"30Java1020"`.

### ⚠️ Trap 3: Negative Modulo (`-10 % 3` vs `10 % -3`)
* **Confusion:** Python mein `-10 % 3 = 2` hota hai. Java mein?
* **Reality / Solution:** Java mein remainder ka sign hamesha **pehle number (dividend)** se decide hota hai:
  * `-10 % 3` = **`-1`**
  * `10 % -3` = **`+1`**

### ⚠️ Trap 4: `a++ + ++a` Jaise Confusing Expressions
* **Confusion:** Exams/MCQs mein aate hain (`int a = 5; int res = a++ + ++a;`).
* **Reality / Solution:** Left-to-right chalo:
  1. `a++` ne purani value **`5`** di, fir `a` ban gaya `6`.
  2. `++a` ne pehle `a` ko **`7`** banaya, fir **`7`** diya.
  3. `res = 5 + 7 = 12` (aur final `a = 7`).  
  *(Real projects mein aisa code kabhi mat likhna — readability kharab hoti hai!)*

### ⚠️ Trap 5: `>>` vs `>>>` Kab Use Hota Hai?
* **Confusion:** `>>>` ka real coding mein kya kaam?
* **Reality / Solution:** DSA mein Binary Search likhte waqt agar `low + high` `int` range overflow kar jaye, to `(low + high) >>> 1` use karne se positive middle index mil jaata hai bina overflow bug ke!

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
