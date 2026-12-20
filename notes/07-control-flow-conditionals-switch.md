# 07. Flow of Control, Conditionals (`if-else`) & `switch` Internals

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Yahan code ka rasta modna sikhaya gaya hai — **`if`, `if-else`, Nested `if`, `if-else-if` ladder**, aur **`switch` statement** (plus **Java `tableswitch` vs `lookupswitch`** performance internals).  
> **Tumhe kya karna hai:** Conditionals ke andar hamesha `{ }` braces lagane ki aadat daalo, `switch` mein `break` bhoolne (Fall-through) se bacho, aur modern Java `->` arrow switch syntax practice karo.

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **3 Flow Types:** Sequential (top-to-bottom), Selection (`if`, `if-else`, `if-else-if`, `switch`), Iteration (Loops).
* **`if-else-if` Ladder:** Mutually exclusive choices — pehli `true` condition milte hi neeche wale skip ho jaate hain ($O(N)$ linear check). `if (...)` sirf **`boolean`** leta hai!
* **`switch` Allowed Types:** `byte`, `short`, `char`, `int`, **`String`**, **`enum`** (*`long`, `float`, `double`, `boolean` ❌ NOT allowed!*).
* **`switch` Internals ($O(1)$ vs $O(\log N)$):** Compiler dense cases ke liye **`tableswitch`** ($O(1)$ Jump Table) aur sparse cases ke liye **`lookupswitch`** ($O(\log N)$ Binary Search) banata hai — isliye badi branches mein `switch` `if-else-if` se fast hota hai!
* **Modern Java 14+ Switch:** `case "ADMIN" -> "Full";` (no `break` needed, zero fall-through!).
* **Top 5 Traps:**
  * `break` bhoolne par **Fall-Through** hota hai (neeche ke cases bina check kiye chalte hain).
  * `switch (nullString)` `default` par nahi jaata — seedha **`NullPointerException`** deta hai!
  * `if (flag = true)` (`boolean` par single `=`) silent bug hai — hamesha `if (flag)` likho!
  * `if (age > 18); { ... }` semicolon `if` ko wahin khatam kar deta hai.
  * Bina `{}` ke **Dangling `else`** hamesha sabse nazdeeki `if` se judta hai; `case` labels `final`/literal constant hone zaroori hain.

---

## 1. Flow of Control Kya Hai?

By default, Java program **top-to-bottom** (ek ke baad ek line) chalta hai. Isi execution order ko control karne ko **Flow of Control** kehte hain.

### 3 Types of Flow:
1. **Sequential Flow:** Normal line-by-line execution (default).
2. **Selection / Decision-Making:** Condition check karke rasta chunna (`if`, `if-else`, `if-else-if`, `switch`).
3. **Iteration / Loops:** Ek hi kaam ko baar-baar chalana (`for`, `while`, `do-while` — aage ke lectures mein).

---

## 2. `if`, `if-else`, Nested `if` & `if-else-if` Ladder

Java mein `if (...)` ke andar **sirf `boolean` (`true`/`false`)** expression hi aa sakti hai (`if (1)` ❌ allowed nahi hai).

### A. `if-else` & `if-else-if` Ladder (Mutually Exclusive Choices)
Jaise hi ladder mein **pehli `true` condition** milti hai, uska block chalta hai aur baaki saari conditions **skip** ho jaati hain:
```java
int marks = 82;

if (marks >= 90) {
    System.out.println("Grade A");
} else if (marks >= 75) {
    System.out.println("Grade B"); // Ye chalega, neeche wala check hi nahi hoga
} else if (marks >= 50) {
    System.out.println("Grade C");
} else {
    System.out.println("Fail");
}
```

### B. Nested `if` (`if` ke andar `if`)
Jab ek condition pass hone ke baad **doosri dependent condition** check karni ho:
```java
boolean hasTicket = true;
int age = 20;

if (hasTicket) {
    if (age >= 18) {
        System.out.println("Entry Allowed");
    } else {
        System.out.println("Underage");
    }
}
```

---

## 3. `switch` Statement & Nested `switch`

Jab ek hi variable ko **exact fixed values** se match karna ho, to `if-else-if` ki jagah `switch` cleaner aur faster hota hai.

```java
String role = "ADMIN";

switch (role) {
    case "ADMIN":
        System.out.println("Full Access");
        break; // Switch se bahar nikalne ke liye zaroori!
    case "USER":
        System.out.println("Read/Write Access");
        break;
    default:
        System.out.println("Guest Access");
}
```

### `switch` Mein Kaunse Data Types Allowed Hain?
* **Allowed ✅:** `byte`, `short`, `char`, `int` (aur inke Wrapper classes), **`String`** (Java 7+), **`enum`** (Java 5+).
* **NOT Allowed ❌:** `long`, `float`, `double`, `boolean`.

### Nested `switch`:
Switch ke kisi `case` ke andar ek aur `switch` likh sakte hain (e.g., pehle `department` switch, fir uske andar `year` switch). *(Real projects mein nested switch avoid karke helper methods banate hain taaki code clean rahe).*

### Modern Java (14+) Switch Expression (Pro Tip for Spring Boot):
Ab `break` likhne ki zaroorat nahi padti — arrow syntax **`->`** use karo aur direct value return kar lo:
```java
String access = switch (role) {
    case "ADMIN" -> "Full Access";
    case "USER"  -> "Read/Write Access";
    default      -> "Guest Access";
};
```

---

## 4. `switch` vs `if-else-if` Ladder (Performance & JVM Internals)

| Feature | `if-else-if` Ladder | `switch` Statement |
| :--- | :--- | :--- |
| **Speed / Complexity** | **$O(N)$ Linear Check** (upar se neeche har condition check hoti hai) | **$O(1)$ (`tableswitch`)** ya **$O(\log N)$ (`lookupswitch`)** — JVM Jump Table banati hai! |
| **Conditions** | Ranges (`x > 10 && x < 50`), multiple variables, `boolean`, `double` | Sirf **single variable ki exact equality** (`==`) |
| **Case Values** | Runtime variables / expressions allowed | Sirf **compile-time constants** (`10`, `'A'`, `"PAID"`, `final`) |
| **Readability** | 2–4 conditions ke liye best | 4+ fixed options (menus, HTTP status, roles) ke liye best |

> 🧠 **JVM Secret (`tableswitch` vs `lookupswitch`):**  
> Jab cases continuous hote hain (e.g., `1, 2, 3, 4`), to Java compiler bytecode mein **`tableswitch`** (array index jump — **$O(1)$**) bana deta hai — `case 4` par jaane ke liye `1, 2, 3` check hi nahi karne padte! Agar cases bikhre hue hon (e.g., `1, 100, 5000`), to compiler **`lookupswitch`** (sorted binary search — **$O(\log N)$**) banata hai!

---

## 5. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** `switch` case constants aur `if` ke `boolean` type ko compile time par check karta hai.
* **Runtime Trap:** Syntax valid hone par bhi missing `break`, `null` string, ya extra `;` runtime par silent bugs ya crash laate hain.

### ⚠️ Trap 1: `break` Bhool Jaana — Switch Fall-Through (Runtime Logic Trap)
* **Kya hota hai:** Jab `case 1` match hota hai aur uske baad `break;` nahi likha hota, to JVM neeche ke saare cases bina unki condition check kiye line se chala deti hai.
* **Nateeja:** `day = 1` hone par `"Mon"`, `"Tue"`, `"Default"` sab print ho jaate hain!
```java
switch (day) {
    case 1: System.out.println("Mon"); // ❌ break missing -> Mon & Tue dono print honge!
    case 2: System.out.println("Tue");
}
```
* **Fix:** Har `case` ke end mein `break;` lagao, ya modern Java 14+ ka **`case 1 -> System.out.println("Mon");`** use karo.

### ⚠️ Trap 2: `if (flag = true)` — Silent Boolean Bug! (Runtime Logic Trap)
* **Kya hota hai:** `if (x = 5)` par Gatekeeper error deta hai (kyunki `5` `int` hai, `boolean` nahi). Lekin agar `flag` khud ek **`boolean`** hai, to `flag = true` assignment ek `boolean` value (`true`) return karta hai — isliye Gatekeeper ise **PASS** kar deta hai!
* **Nateeja:** Chahe `flag` pehle `false` tha, `if (flag = true)` use `true` set karke hamesha `if` block chala deta hai!
```java
boolean isAdmin = false;
if (isAdmin = true) { // ❌ Gatekeeper PASS! isAdmin true ho gaya aur andar ghus gaya!
    System.out.println("Access Granted!");
}
```
* **Fix:** Kabhi `== true` ya `= true` mat likho — hamesha sirf `if (isAdmin)` ya `if (!isAdmin)` likho.

### ⚠️ Trap 3: `if (age > 18);` — Extra Semicolon Trap (Runtime Logic Trap)
* **Kya hota hai:** `if (...)` ke turant baad `;` lagate hi `if` ka statement ek khali (empty) statement ban kar wahin khatam ho jaata hai.
* **Nateeja:** Gatekeeper pass kar dega, aur neeche `{ System.out.println("Adult"); }` ek normal block ban kar **hamesha chalega** — chahe `age = 5` ho!
```java
if (age > 18); {                   // ❌ ';' ne if ko yahin band kar diya!
    System.out.println("Adult");   // Hamesha chalega!
}
```
* **Fix:** `if (...)` ya `for (...)` ke turant baad kabhi semicolon `;` mat lagao.

### ⚠️ Trap 4: `switch (null)` Par `NullPointerException` (Runtime Crash Trap)
* **Kya hota hai:** Traditional `switch (role)` internally `String` par `.hashCode()` aur `.equals()` call karta hai.
* **Nateeja:** Agar `role` `null` hua, to execution `default:` par **nahi** jaayega — seedha **`NullPointerException`** crash aayega!
```java
String role = null;
switch (role) { // ❌ Runtime Crash (NPE), default bhi nahi chalega!
    default: System.out.println("Guest");
}
```
* **Fix:** Switch se pehle `if (role == null)` check lagao (ya Java 21+ mein `case null ->` use karo).

### ⚠️ Trap 5: Bina Braces `{}` Ke Dangling `else` (Runtime Logic Trap)
* **Kya hota hai:** Java indentation (spaces) nahi dekhta — bina `{}` ke `else` hamesha **sabse nazdeeki (nearest) unmatched `if`** se judta hai, outer `if` se nahi!
* **Nateeja:** Code dekhne mein lagta hai `else` outer `if` ka hai, par runtime par wo inner `if` ke false hone par chal jaata hai.
```java
if (a > 0)
    if (b > 0) System.out.println("Both +ve");
else
    System.out.println("a <= 0?"); // ❌ Galat! Ye inner 'if (b > 0)' ka else hai!
```
* **Fix:** Chahe `if`/`else` mein sirf 1 line ho, hamesha `{ }` curly braces lagao.

### ⚠️ Trap 6: `switch` Case Mein Non-Constant Variable (Gatekeeper Trap)
* **Kya hota hai:** `switch` jump table banane ke liye compiler ko saari `case` values compile time par hi fixed chahiye hoti hain.
* **Nateeja:** Gatekeeper compile error dega (`constant expression required`).
```java
int target = 10;
switch (x) {
    case target: System.out.println("Match"); // ❌ Gatekeeper Error: target final nahi hai!
}
```
* **Fix:** Literal (`case 10:`) use karo ya variable ko `final int target = 10;` banao (ya dynamic checks ke liye `if-else` lagao).

---

## 6. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. How does a `switch` statement work internally, and when is it faster than `if-else-if`?
* **Interviewer ko aise answer dena hai:**  
  > *"In an `if-else-if` ladder, the JVM evaluates conditions sequentially from top to bottom, which takes $O(N)$ time in the worst case. For a `switch` statement, the Java compiler generates either a **`tableswitch`** (an $O(1)$ jump table when case values are dense/contiguous) or a **`lookupswitch`** ($O(\log N)$ binary search when case values are sparse). Because of this jump table optimization, `switch` is faster than a long `if-else-if` ladder."*

---

### Q2. Which data types are supported in Java's `switch` statement?
* **Interviewer ko aise answer dena hai:**  
  > *"Java `switch` supports `byte`, `short`, `char`, `int` (along with their wrapper classes), **`enum`** (since Java 5), and **`String`** (since Java 7). It does **not** support `long`, `float`, `double`, or `boolean`."*

---

### Q3. What is Fall-Through in a `switch` statement?
* **Interviewer ko aise answer dena hai:**  
  > *"Fall-through happens when a `case` block omits the `break` statement—after matching a case, execution continues sequentially into the next `case` blocks until a `break` or the end of the `switch` is reached. In Java 14+, modern **switch expressions (`case X -> ...`)** eliminate accidental fall-through completely."*

---

### Q4. When should you prefer `if-else-if` over `switch`?
* **Interviewer ko aise answer dena hai:**  
  > *"We should use `if-else-if` when checking **ranges** (e.g., `marks >= 90`), complex boolean expressions combining multiple variables (`age > 18 && hasId`), or unsupported types like `double`, `long`, and `boolean`. `switch` is best only when branching on exact equality of a single variable against compile-time constants."*

---

### Q5. What happens if you pass `null` into a `switch (str)` statement?
* **Interviewer ko aise answer dena hai:**  
  > *"In traditional Java `switch` statements, passing a `null` `String` (or `enum`) throws a **`NullPointerException`** immediately—it does not fall into the `default` block—because internally `switch` calls `.hashCode()` and `.equals()` on the string."*
