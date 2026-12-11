# 04. Negative Numbers (2's Complement) & Floating-Point Memory (IEEE 754)

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is lecture mein sir computer memory ke kaafi deep level mein gaye hain — **MSB/LSB, 2's Complement** (negative integers), aur **IEEE 754** (`float`/`double` memory layout + Bias).  
> **Tumhe kya karna hai:** Haath se binary Bias calculation ratne par dimaag mat khapao! Bas **2's complement** ka logic samjho aur ye golden rule yaad rakho ki **`0.1 + 0.2 != 0.3`**, isliye payments/money mein kabhi `double` use nahi karna!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **MSB vs LSB:** Leftmost bit (**MSB**) = Sign (`0` `+`, `1` `-`); Rightmost bit (**LSB**) = Even (`0`) / Odd (`1`).
* **Negative Numbers (2's Complement):** Positive binary likho $\rightarrow$ saari bits flip karo (`1's`) $\rightarrow$ **`+ 1`** add karo (`-5`: `0000 0101` $\rightarrow$ `1111 1011`).
  * **Fayda:** `+0` aur `-0` ki confusion khatam (sirf ek `0000 0000`), aur `-128` extra milta hai (`byte`: `-128` to `127`).
* **Why `0.1 + 0.2 != 0.3`:** Binary mein `0.1` aur `0.2` infinite repeat hote hain (`0.000110011...`), to finite 32/64 bits mein rounding error aata hai (`0.30000000000000004`).
* **IEEE 754 Memory Layout:** Number 3 dabbon mein store hota hai: **Sign (1 bit) + Exponent (Bias `127` for float / `1023` for double) + Mantissa (precision digits)**.
* **Coding & Interview Golden Rules:**
  * Payments / Money mein **`float`/`double` kabhi use mat karo** $\rightarrow$ **`BigDecimal`** ya **`long` (paise/cents)** use karo!
  * Do doubles compare karne ke liye `==` nahi, **`Math.abs(a - b) < 1e-9`** lagao.
  * `1 / 0` (`int`) = **`ArithmeticException`** (Crash), lekin `1.0 / 0.0` (`double`) = **`Infinity`** (`0.0 / 0.0` = `NaN`).
  * Manual IEEE 754 bias math interviews mein nahi puchte — sirf precision loss ka reason yaad rakho!

---

## 🎯 80/20 Filter: Coding & Interview Mein Sach Mein Kya Kaam Aayega?

| Topic | Coding / Interview Importance | Kya Yaad Rakhna Hai? |
| :--- | :---: | :--- |
| **`0.1 + 0.2 != 0.3` (Precision Loss)** | 🔥 **VERY HIGH** | Floating numbers exact nahi hote. Money/Payments ke liye `double` kabhi use nahi karna (`BigDecimal` ya `long` paise use karo). |
| **2's Complement & MSB/LSB** | ⭐ **Medium-High** | Negative numbers 2's complement mein store hote hain; MSB sign batata hai, LSB odd/even. |
| **IEEE 754 (Sign, Exponent, Mantissa)** | 🟡 **Concept Only** | Bas itna jaano ki `float`/`double` 3 parts mein toot kar store hote hain. **Haath se binary convert karna ratne ki zaroorat nahi!** |
| **Bias (`127` / `1023`) Math** | ⚪ **Low (Theory)** | Sirf college exams/GATE mein puchte hain, Java/Spring Boot backend interviews mein manual bias calculation nahi puchte. |

---

## 1. MSB, LSB & Negative Numbers Kaise Store Hote Hain?

Computer sirf `0` aur `1` samajhta hai. To wo `-5` jaise negative number kaise store karega?

### MSB vs LSB (Bas 2 Terms):
```text
  [1] 1 1 1   1 0 1 [1]
   ▲                 ▲
  MSB               LSB
(Sign Bit)       (Odd/Even)
```
* **MSB (Most Significant Bit):** Sabse **left** wali bit. Ye **Sign** batati hai (`0` = Positive, `1` = Negative).
* **LSB (Least Significant Bit):** Sabse **right** wali bit. Ye batati hai number **Even (`0`)** hai ya **Odd (`1`)**.

### Problem: "Case of 0's" (2's Complement Kyun Aaya?)
Pehle agar sirf MSB ko sign banate (Sign-Magnitude ya 1's Complement), to **do alag Zero** ban jaate the:
* `+0` = `0000 0000`
* `-0` = `1000 0000` (ya `1111 1111`)

CPU confuse hota tha ki zero do-do kaise ho sakte hain!

### Solution: 2's Complement (Java Yahi Use Karti Hai)
Negative number nikalne ka simple 2-step formula:
1. Positive binary likho, fir saari bits **invert (flip)** kar do (`0` $\rightarrow$ `1`, `1` $\rightarrow$ `0`). *(Isse 1's complement kehte hain)*
2. Usme **`+ 1`** add kar do.

**Example (`-5` in 8-bit `byte`):**
```text
+5 in binary      : 0000 0101
1's Complement    : 1111 1010  (saari bits ulta kar di)
Add +1            : 1111 1011  ──▶ Yahi memory mein -5 hai!
```
**2's Complement ke 2 bade fayde:**
1. Sirf **ek hi Zero** bachta hai (`0000 0000`) — koi `-0` nahi.
2. Jo extra slot bachta hai, usse ek extra negative number (`-128`) mil jaata hai! (Isliye `byte` range `-128` se `+127` hoti hai).

---

## 2. Floating-Point Numbers Ki Sabse Badi Problem (`0.1 + 0.2 != 0.3`)

Java mein ye code chalao aur shock dekho:
```java
double a = 0.1;
double b = 0.2;
System.out.println(a + b);          // Output: 0.30000000000000004
System.out.println(a + b == 0.3);   // Output: false !!
```

### Aisa Kyun Hua? (Non-Exact Conversion)
* Decimal system (base-10) mein **`1 / 3 = 0.3333333...`** kabhi khatam nahi hota.
* Bilkul waise hi, **Binary system (base-2)** mein **`0.1` (`1/10`)** aur **`0.2` (`1/5`)** kabhi khatam nahi hote!
  * `0.1` in binary = `0.000110011001100110011...` (infinite loop!)
* Kyunki memory finite hai (32-bit `float` ya 64-bit `double`), JVM is infinite binary ko beech mein hi **cut / round-off** kar deti hai.
* Jab dono rounded numbers (`0.1` aur `0.2`) add hote hain, to chhota sa rounding error jud kar `0.30000000000000004` ban jaata hai!

> 💡 Ye bug Java ka nahi hai — JavaScript, Python, C++ sab mein exact same output aata hai kyunki sab **IEEE 754** use karte hain.

---

## 3. Memory Mein `float` aur `double` Kaise Store Hote Hain? (IEEE 754 Simple Model)

Jaise hum bade numbers ko scientific notation mein likhte hain ($6.022 \times 10^{23}$), computer binary numbers ko **Binary Scientific Notation** mein tod ke 3 dabbon mein rakhta hai:

$$\text{Number} = (-1)^{\text{Sign}} \times (1.\text{Mantissa}) \times 2^{\text{Actual Exponent}}$$

```text
32-bit float:   [ Sign: 1 bit ] [ Exponent: 8 bits ]  [ Mantissa: 23 bits ]
64-bit double:  [ Sign: 1 bit ] [ Exponent: 11 bits ] [ Mantissa: 52 bits ]
```

1. **Sign Bit (1 bit):** `0` = Positive, `1` = Negative.
2. **Exponent:** Number kitna bada ya chhota hai (scale / power of 2).
3. **Mantissa (Fraction):** Point ke baad ke exact digits (precision). `double` mein 52 bits hote hain, isliye wo `float` (23 bits) se zyada accurate hota hai.

### Bias Kya Hota Hai? (Jo Sir Ne Last Mein Bataya)
* Power of 2 **negative** bhi ho sakti hai (jaise $0.25 = 2^{-2}$).
* Exponent box mein negative sign aur 2's complement ka jhanjhat hatane ke liye IEEE 754 ne ek jugad lagaya: **actual exponent mein ek fixed positive number (Bias) add kar do!**
  * **`float` ka Bias = `127`** $\rightarrow$ `Stored Exponent = Actual Exponent + 127`
  * **`double` ka Bias = `1023`** $\rightarrow$ `Stored Exponent = Actual Exponent + 1023`
* Bas isliye `0` se `255` ke beech positive numbers store hoke negative aur positive dono powers cover ho jaati hain!

---

## 4. Developer Kahan Confuse Hote Hain? (Common Mistakes & Traps)

### ⚠️ Trap 1: Payment / Money / E-Commerce App Mein `double` Use Karna
* **Mistake:** Tumhare Razorpay/OneCart jaise backend mein price ya wallet balance ko `double` mein calculate karke `if (walletBalance == 100.0)` check karna.
* **Confusion:** User ke ₹0.10 + ₹0.20 check karne par `false` aa jayega aur transaction fail ho jayega!
* **Solution (Production Rule):**
  1. Ya to **`BigDecimal`** class use karo (Banking/FinTech standard).
  2. Ya fir amount ko smallest unit (**Paise / Cents**) mein convert karke **`long`** mein store karo (e.g., ₹10.50 $\rightarrow$ `1050L` paise — Razorpay API bhi yahi karti hai!).

### ⚠️ Trap 2: Do `double` Values Ko `==` Se Compare Karna
* **Mistake:** `if (result == 0.3)` likhna.
* **Solution:** Hamesha ek chhota tolerance (**Epsilon**) check lagao:
  ```java
  double eps = 1e-9; // 0.000000001
  if (Math.abs(result - 0.3) < eps) {
      System.out.println("Equal hain!");
  }
  ```

### ⚠️ Trap 3: `1 / 0` vs `1.0 / 0.0` (Integer vs Float Division)
* **Confusion:** Dono mein zero se divide kar rahe hain, to kya dono crash honge?
* **Reality / Solution:**
  * `1 / 0` (integers) $\rightarrow$ **`ArithmeticException: / by zero`** (Program crash!).
  * `1.0 / 0.0` (floating point) $\rightarrow$ Crash **nahi** hoga! IEEE 754 ke hisaab se **`Infinity`** return karega (aur `0.0 / 0.0` return karega **`NaN`** — Not a Number).

### ⚠️ Trap 4: "Kya mujhe har number ka Bias aur Mantissa haath se nikalna aana chahiye?"
* **Confusion:** Lecture dekh ke lagta hai ki agar `127` bias wala math bhool gaye to Java nahi aayegi.
* **Reality / Solution:** Bilkul nahi! Backend & DSA coding mein tumhe **kabhi haath se IEEE 754 bits nahi nikalni hoti**. Sirf is concept ka **use-case** yaad rakho: *floating numbers approximate hote hain, exact nahi.*

---

## 5. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Why does `0.1 + 0.2 == 0.3` return `false` in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"Because Java uses the **IEEE 754** binary floating-point standard. Fractions like `0.1` and `0.2` have exact representations in base-10, but in base-2 (binary), they become infinite repeating fractions—just like `1/3` in decimal. Since `float` and `double` have finite bits, they round off these numbers, introducing tiny precision errors (`0.30000000000000004`), which causes `==` to return `false`."*

---

### Q2. Which data type should we use for financial/currency calculations in Java, and why?
* **Interviewer ko aise answer dena hai:**  
  > *"We should **never** use `float` or `double` for money because of binary rounding errors. Instead, we use **`BigDecimal`** for exact decimal arithmetic, or store the currency in its smallest integer unit (like paise or cents) using **`long`**."*

---

### Q3. How does Java represent negative numbers in memory, and why?
* **Interviewer ko aise answer dena hai:**  
  > *"Java represents negative integers using **2's complement** (invert all bits and add 1). It solves two major issues: first, it avoids having two representations of zero (`+0` and `-0`); second, it allows the CPU to perform addition and subtraction using the exact same hardware circuitry."*

---

### Q4. How do you safely compare two `double` or `float` values in Java?
* **Interviewer ko aise answer dena hai:**  
  > *"Instead of using the `==` operator directly, we check whether the absolute difference between the two numbers is smaller than a tiny tolerance threshold (epsilon), like `Math.abs(a - b) < 1e-9`."*

---

### Q5. Briefly explain how a `float` is stored in memory (IEEE 754).
* **Interviewer ko aise answer dena hai:**  
  > *"A 32-bit `float` follows IEEE 754 single-precision format and is split into three parts: **1 bit for Sign** (positive/negative), **8 bits for Exponent** (stored with a bias of 127 to represent both very large and very small scales without a separate sign bit), and **23 bits for Mantissa/Fraction** (storing the significant precision digits)."*
