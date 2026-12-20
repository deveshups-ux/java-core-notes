# 08. Loops (Iteration), Jump Statements, Labels & Code Blocks

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is lecture mein ek kaam ko repeat karne wale saare tools — **`while`, `do-while`, `for` loops**, **Nested Loops (Pattern printing)**, **Jump statements (`break`, `continue`, Labels)**, aur **Code Block scope** padhaye gaye hain.  
> **Tumhe kya karna hai:** 3–4 star/number patterns khud code karke dry-run karo, aur `while` loop mein `continue` ke saath infinite loop trap se bachna seekho!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **3 Loops:**
  * **`while` (Entry-Controlled, 0+ runs):** Pehle condition check, fir body (unknown iterations).
  * **`do-while` (Exit-Controlled, 1+ runs):** Pehle body, fir condition (`;`) — menus/retry ke liye.
  * **`for (init; cond; update)` (0+ runs):** Fixed iterations. **Order:** `init` (1 baar) $\rightarrow$ `cond` $\rightarrow$ `body` $\rightarrow$ `update` $\rightarrow$ `cond`...
* **Loop Variations:** Multiple vars (`for (int i=0, j=10; i<j; i++, j--)`), infinite (`for (;;)` / `while (true)`).
* **Nested Loops (Patterns):** Outer loop = **Rows**, Inner loop = **Columns**.
* **Jump Statements & Labels:**
  * **`break`:** Sirf innermost loop/switch todta hai.
  * **`continue`:** Sirf current iteration skip karta hai.
  * **Labels (`outer:`):** Java mein `goto` nahi chalta, par **`break outer;`** / **`continue outer;`** se poora nested loop control kar sakte hain.
* **Block Scope (`{ }`):** Curly braces ke andar bana variable bahar access nahi ho sakta.
* **Top 4 Traps:**
  * `while` mein `continue` ke baad `i++` likhne se **Infinite Loop**! (`for` mein `continue` seedha `i++` par jaata hai).
  * `for (byte b = 0; b <= 127; b++)` **Infinite Loop** hai (`127++` overflow hoke `-128` ban jaata hai!).
  * `for (int i = 0; i < 5; i++);` extra `;` se loop khali chal ke khatam ho jaata hai.
  * Same method mein loop variable redeclare/shadow nahi kar sakte (`int i=0;` ke andar `for (int i=0...)` ❌ error!).

---

## 1. Loops Kyun Chahiye? (Iteration Statements)

Same kaam ko 100 baar likhne ki jagah (**DRY: Don't Repeat Yourself**), jab tak koi condition `true` hai tab tak code ko repeat karne ke liye **Loops** use hote hain.

Java mein 3 main loops hain:

| Loop | Type | Kab Use Karna Hai? | Minimum Runs |
| :--- | :--- | :--- | :---: |
| **`while`** | Entry-Controlled | Jab pehle se pata na ho loop kitni baar chalega (e.g., user input / queue empty hone tak). | **0 baar** (agar pehle hi false ho) |
| **`do-while`** | Exit-Controlled | Jab code **kam se kam 1 baar** chalana hi ho condition check karne se pehle (e.g., CLI menu / retry). | **1 baar** |
| **`for`** | Entry-Controlled | Jab iterations ki ginti pehle se pata ho (e.g., `1` se `N`, arrays traverse karna). | **0 baar** |

---

## 2. Syntax & Execution Order

### A. `while` & `do-while`
```java
// while (Pehle check, fir kaam)
int i = 1;
while (i <= 5) {
    System.out.println(i);
    i++;
}

// do-while (Pehle kaam, fir check — last mein semicolon ';' zaroori!)
int j = 10;
do {
    System.out.println("Runs once even if false!");
} while (j < 5);
```

### B. `for` Loop (Exact Flow Yaad Rakho)
```java
for (int i = 1; i <= 5; i++) {
    System.out.println(i);
}
```
**Execution Order:**  
1. `int i = 1` (**Sirf 1 baar** sabse start mein)  
2. `i <= 5` (Condition check) $\rightarrow$ `true` hai to body chalegi  
3. `System.out.println(i)` (Body execute)  
4. `i++` (Update) $\rightarrow$ Fir se Step 2 par jao!

### C. Variations in `for` Loop
* **Multiple variables:** `for (int i = 0, j = 10; i < j; i++, j--)` *(init aur update mein comma `,` allowed hai; condition mein `&&`/`||` lagta hai)*.
* **Infinite Loops:** `for (;;)` ya `while (true)` *(jab tak andar se `break` ya `return` na ho)*.

---

## 3. Type Promotions Inside Loops

Agar loop variable `byte` ya `short` ho:
* `b = b + 1;` likhoge to **Compile Error** aayega (Type Promotion se `b + 1` `int` ban jaata hai).
* Lekin `b++` ya `b += 1` **compile ho jaata hai**, kyunki Java internally `(byte)(b + 1)` cast kar deti hai!

---

## 4. Nested Loops & Pattern Printing Rule

Loop ke andar doosra loop = **Nested Loop**.
* **Outer Loop (`i`):** **Rows** control karta hai (kitni lines print karni hain).
* **Inner Loop (`j`):** **Columns** control karta hai (har row mein kitne elements/stars print karne hain).

```java
for (int i = 1; i <= 4; i++) {       // 4 Rows
    for (int j = 1; j <= i; j++) {   // Har row mein 'i' stars
        System.out.print("* ");
    }
    System.out.println();            // Row khatam -> New line
}
/* Output:
*
* *
* * *
* * * *
*/
```

---

## 5. Jump Statements (`break`, `continue`) & Labels

| Statement | Asli Kaam |
| :--- | :--- |
| **`break`** | Loop ko **yahin khatam** karke seedha loop ke bahar nikal jaata hai. |
| **`continue`** | Sirf **current iteration ko skip** karke agle iteration par jump karta hai. |

### Labels in Java (`outer:`):
Java mein C/C++ jaisa `goto` nahi hota (unsafe maana jaata hai), lekin nested loops ke liye **Labeled `break` aur Labeled `continue`** hota hai:
```java
outer: // Label ka naam
for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
        if (i == 2 && j == 2) {
            break outer; // Sirf inner nahi, seedha OUTER loop tod dega!
        }
        System.out.println(i + ", " + j);
    }
}
```
*(Same tarah `continue outer;` likhne par seedha outer loop ke next `i++` par jump hota hai).*

---

## 6. Code Blocks (`{ ... }`) & Variable Scope

Curly braces `{ ... }` ek **Code Block** banate hain.
* **Block Scope Rule:** Kisi `{ }` block ke andar banaya gaya variable sirf usi block (aur uske inner blocks) ke andar accessible hota hai — block khatam hote hi memory se khatam!
```java
{
    int secret = 42;
}
// System.out.println(secret); // ❌ Compile Error: cannot find symbol 'secret'
```

---

## 7. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (Compiler / `javac`):** Code run hone se pehle syntax aur scope rules check karta hai. Rule toota, to yahin Error dekar code rok deta hai.
* **Runtime Trap:** Jab code syntax ke hisaab se sahi hota hai (Gatekeeper pass kar deta hai), lekin run hone par logic ki galti se **Infinite Loop** ya galat output mein phans jaata hai.

### ⚠️ Trap 1: `while` + `continue` = Infinite Loop (Runtime Trap)
* **Kya hota hai:** `while` loop mein `continue` chalne par control neeche ki lines (`i++`) ko skip karke seedha upar `while` condition par chala jaata hai.
* **Nateeja:** `i` ki value badhti hi nahi (`3` par atak jaati hai) aur loop hamesha ke liye chalta rehta hai (`for` loop mein `continue` seedha update `i++` par jaata hai — safe; `while` mein condition par jaata hai — trap!).
```java
int i = 1;
while (i <= 5) {
    if (i == 3) continue; // ❌ i++ skip ho jayega, loop 3 par atak jayega!
    System.out.println(i);
    i++;
}
```
* **Fix:** `continue` se pehle `i++` likhein, ya `for` loop use karein.

### ⚠️ Trap 2: `byte` Overflow = Infinite Loop (Runtime Trap)
* **Kya hota hai:** Java mein `byte` ki limit sirf `-128` se `+127` tak hoti hai — isme `128` store nahi ho sakta.
* **Nateeja:** Jab `b` ki value `127` hoti hai, to `b++` karne par number aage badhne ke bajay ghadi ki tarah ghoom kar (wrap-around) **`-128`** ban jaata hai. Kyunki `-128 <= 127` hamesha `true` hota hai, loop kabhi nahi rukta! *(Gatekeeper note: agar `b = b + 1` likhte to error aata, par `b++` implicit cast `(byte)(b + 1)` khud kar leta hai isliye Gatekeeper pass kar deta hai!)*
```java
for (byte b = 0; b <= 127; b++) {
    // ❌ 127 ke baad b = -128 ho jayega, loop kabhi nahi rukega!
}
```
* **Fix:** `byte` ki jagah `int b = 0` use karein.

### ⚠️ Trap 3: `for (...);` Ya `while (...);` — Galti Se Semicolon `;` (Runtime Trap)
* **Kya hota hai:** Loop header ke turant baad `;` lagane se loop ki body khali (`;`) ho jaati hai.
* **Nateeja:** Gatekeeper pass kar dega, par `for (int i = 0; i < 5; i++);` bina kuch print kiye 5 baar khali chal kar khatam ho jaata hai — aur `while (x < 5);` mein `x` kabhi badhta hi nahi, to program wahin hang (Infinite Loop) ho jaata hai!
```java
int x = 0;
while (x < 5); { // ❌ ';' ki wajah se body loop ke bahar chali gayi -> Infinite Hang!
    x++;
}
```
* **Fix:** `for` ya `while` ke turant baad `;` mat lagao (`do-while` ke end mein lagta hai).

### ⚠️ Trap 4: Variable Shadowing = Compile Error (Gatekeeper Trap)
* **Kya hota hai:** JavaScript (`let`) ki tarah Java ek hi method/scope ke andar same naam ka local variable dobara declare karne ki ijazat nahi deta.
* **Nateeja:** Code run hi nahi hoga. Gatekeeper (`javac`) turant Error de dega: `variable i is already defined`.
```java
void myMethod() {
    int i = 0;
    for (int i = 0; i < 5; i++) { // ❌ Gatekeeper Error: 'i' pehle se bana hai!
        System.out.println(i);
    }
}
```
* **Fix:** Loop mein `int` hata kar purana `i` use karein (`for (i = 0; ...)`), ya naya naam (`int j = 0`) rakhein.

### ⚠️ Trap 5: Nested Loop Mein Normal `break;` (Runtime Logic Trap)
* **Kya hota hai:** Normal `break;` sirf sabse andar wale (**innermost**) loop ko todta hai, outer loop ko nahi!
* **Nateeja:** Inner loop rukne ke baad bhi outer loop agle iteration mein inner loop ko fir se shuru kar deta hai.
```java
outer:
for (int i = 1; i <= 3; i++) {
    for (int j = 1; j <= 3; j++) {
        if (j == 2) break outer; // ✅ Labeled break poora nested loop tod dega
    }
}
```
* **Fix:** Saare nested loops ek saath todne ke liye **`break outer;`** (label) ya helper method se **`return;`** use karein.

---

## 8. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. What is the difference between `while` and `do-while` loops?
* **Interviewer ko aise answer dena hai:**  
  > *"`while` is an **entry-controlled** loop—it checks the condition before executing the body, so if the condition is initially `false`, the body executes zero times. `do-while` is an **exit-controlled** loop—it executes the body first and checks the condition afterward, guaranteeing that the loop runs **at least once**."*

---

### Q2. What is the difference between `break` and `continue`?
* **Interviewer ko aise answer dena hai:**  
  > *"`break` immediately terminates the innermost enclosing loop (or `switch`) and transfers control to the statement right after the loop. `continue` only skips the remaining code in the **current iteration** and jumps directly to the next iteration check (running the update step first in a `for` loop)."*

---

### Q3. Does Java support `goto`? How do you exit multiple nested loops at once?
* **Interviewer ko aise answer dena hai:**  
  > *"Although `goto` is a reserved keyword in Java, it is **not supported/implemented** because unstructured jumps make code hard to read and maintain. To exit multiple nested loops cleanly, Java provides **labeled `break` (and labeled `continue`)**—or in clean production code, we extract the nested loops into a helper method and use `return`."*

---

### Q4. Why can `continue` inside a `while` loop easily cause an infinite loop compared to a `for` loop?
* **Interviewer ko aise answer dena hai:**  
  > *"In a `for` loop, `continue` automatically executes the loop's update expression (`i++`) before re-checking the condition. In a `while` loop, `continue` jumps straight back to the condition check—so if the increment statement is placed after `continue`, it gets skipped on every match, causing an infinite loop."*

---

### Q5. What happens if you write `for (byte b = 0; b <= 127; b++)`?
* **Interviewer ko aise answer dena hai:**  
  > *"It creates an **infinite loop**. First, `b++` compiles without error because increment operators perform an implicit cast back to `byte`. Second, when `b` reaches `127` and increments, it overflows and wraps around to `-128`, which still satisfies `b <= 127`, repeating forever."*
