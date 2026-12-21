# 11. Methods → Overloading → Call Stack → Recursion

> **Is lecture ki kahani (ek line mein):**
> Code repeat ho raha tha → isliye **Method** bana → method ke naam ke aage `public static int` kyun lagta hai samjhe → ek hi naam ke kai methods chahiye the → **Overloading** → method ke andar se method bulaya → **Call Stack** → aur jab method ne *khud ko* bulaya → **Recursion**.
>
> Har section pichhle section se nikalta hai. Ek baar upar se neeche padho, sab jud jaayega.

---

## 🗺️ Map (pehle poora raasta dekh lo)

```
Problem: code baar-baar likhna
        ↓
1. Method (function)            ← solution
        ↓
2. Method ke parts              ← public, static, int, parameters
        ↓
3. Method ke 4 types            ← input/return ke combinations
        ↓
4. Method call + pass-by-value  ← call karte waqt andar kya hota hai
        ↓
5. Overloading                  ← same naam, alag kaam
        ↓
6. Method ke andar method       ← Call Stack
        ↓
7. Method khud ko bulaye        ← Recursion
        ↓
8. Traps + Interview + Practice
```

---

## 1. Method kyun aaya? (Problem → Solution)

Maan lo tumhe 3 jagah do numbers ka sum nikalna hai:

```java
System.out.println(5 + 10);
System.out.println(20 + 30);
System.out.println(7 + 8);
```

Kal ko sum ka logic badalna pada (jaise tax add karna), toh **3 jagah** badalna padega. Galti hone ke chance badh gaye.

**Solution:** logic ek baar likho, naam de do, jahan chahiye wahan bula lo. Isi ko **Method** kehte hain.

```java
static int add(int a, int b) {
    return a + b;
}
// ab kahin se bhi: add(5, 10), add(20, 30)
```

**Method ke 2 fayde:**
- **Reusability:** ek baar likho, kitni baar bhi use karo.
- **Modularity:** bada code chhote readable tukdon mein toot jaata hai.

> Java mein har code class ke andar hota hai, isliye class ke andar likhe function ko **Method** kehte hain.

**Ab sawaal:** `add` ke aage `static int` kyun likha? Agle section mein.

---

## 2. Method ke parts (har word ek sawaal ka jawab hai)

```java
public static int add(int a, int b) {
    return a + b;
}
```

| Part | Kaun sa sawaal solve karta hai? |
|---|---|
| `public` | **Kaun** is method ko use kar sakta hai? |
| `static` | Is method ko call karne ke liye **object chahiye ya nahi**? |
| `int` | Method **kya wapas dega**? (return type) |
| `add` | Method ka **naam** |
| `(int a, int b)` | Method ko **kya input chahiye**? (parameters) |
| `return a + b;` | Wapas dene wali **value** |

### `public` = access (darwaza)
- `public` → darwaza khula, **kisi bhi class se** call ho sakta hai.
- `private` → darwaza band, **sirf usi class ke andar** se call ho sakta hai.

Abhi ke liye `public` likhte raho.

### `static` = object chahiye ya nahi
Socho college ka **notice board** aur **ID card**:
- Notice board college ka hota hai, ek hi, kisi student ke bina bhi hai → **static**.
- ID card har student ka alag hota hai, student ke bina matlab nahi → **non-static** (object chahiye).

```java
public class Demo {
    static int add(int a, int b) { return a + b; }   // static
    int sub(int a, int b) { return a - b; }          // non-static

    public static void main(String[] args) {
        System.out.println(add(5, 10));      // ✅ seedha call

        // sub(10, 5);                        // ❌ ERROR
        Demo d = new Demo();                  // pehle object banao
        System.out.println(d.sub(10, 5));     // ✅ ab chalega
    }
}
```

**Error jo `sub(10, 5)` seedha call karne par aata hai:**
```
non-static method sub(int,int) cannot be referenced from a static context
```

**`main` hi static kyun hai?** Program chalte waqt JVM `main` ko bulata hai, aur tab tak koi object bana hi nahi hota. Isliye `main` static hai. Aur isi wajah se **`main` ke andar seedha call hone wale helper methods bhi static hone chahiye.**

> **Thumb rule (abhi ke liye):** jab tak OOPs nahi padhte, har method `public static` likho.

### Return type: `int` vs `void`
- Kuch wapas dena hai → uska **data type** likho (`int`, `double`, `String`...) aur `return` karo.
- Kuch wapas nahi dena → **`void`** likho.

### Parameter vs Argument
- **Parameter** = method definition ke variables → `int a, int b`
- **Argument** = call karte waqt di gayi values → `add(5, 10)` mein `5` aur `10`

**Ab sawaal:** return aur input ke combinations kitne ho sakte hain? Agle section mein.

---

## 3. Method ke 4 types

Method ke paas 2 choices hain: **input lena ya nahi**, **kuch wapas dena ya nahi**. 2 × 2 = 4 types:

| # | Input? | Return? | Example |
|---|---|---|---|
| 1 | ❌ | ❌ | `static void greet() { System.out.println("Hi"); }` |
| 2 | ✅ | ❌ | `static void printSum(int a, int b) { System.out.println(a + b); }` |
| 3 | ❌ | ✅ | `static int getRandom() { return 42; }` |
| 4 | ✅ | ✅ | `static int add(int a, int b) { return a + b; }` |

**Kab kaunsa?**
- Sirf kuch dikhana hai → `void`.
- Result aage kisi aur kaam mein use karna hai → value `return` karo.

**Common compile error:** return type `int` likha par `return` nahi kiya:
```
error: missing return statement
```

**Ab sawaal:** jab hum `add(5, 10)` bulate hain, toh andar actually hota kya hai? Agle section.

---

## 4. Method call karne par andar kya hota hai? (Pass-by-Value)

```java
static void change(int x) {
    x = 100;                       // sirf andar ki copy badli
}

public static void main(String[] args) {
    int num = 5;
    change(num);
    System.out.println(num);       // 5  (100 nahi!)
}
```

**Kyun?** Java mein **hamesha value ki copy** method ko jaati hai (**pass-by-value**). `x` ek alag dabba hai, `num` alag. `x` badalne se `num` nahi badalta.

> Interview line: *"Java is strictly pass-by-value."*

(Array/object ke case mein copy "address" ki jaati hai, uska detail objects chapter mein aayega.)

**Ab sawaal:** agar do alag kaam hain par naam same rakhna ho (jaise `add` dono ints aur doubles ke liye) toh?

---

## 5. Method Overloading (same naam, alag parameters)

Socho tumhe `add` chahiye: 2 numbers ke liye, 3 numbers ke liye, aur decimals ke liye. Alag naam (`add2`, `add3`, `addDouble`) yaad rakhna jhanjhat hai. Java kehta hai: **naam same rakho, bas parameters alag rakho.**

### Valid tareeke (3)
```java
static int add(int a, int b)             { return a + b; }       // base
static int add(int a, int b, int c)      { return a + b + c; }   // 1) count alag
static double add(double a, double b)    { return a + b; }       // 2) type alag
static void print(String s, int n)  { }                          // 3) order alag
static void print(int n, String s)  { }
```

### ❌ Invalid (compile error)
```java
static int add(int a, int b)    { return a + b; }
static double add(int a, int b) { return a + b; }   // sirf return type alag
```
**Kyun?** `add(2, 3)` likhne par compiler ko nahi pata kaunsa chalana hai, kyunki compiler **arguments** dekh kar decide karta hai, return type dekh kar nahi.

Isi tarah **sirf parameter ke naam** badalne se bhi overloading nahi hoti: `add(int a)` vs `add(int b)` ❌.

> **Overloading = Compile-Time Polymorphism**, kyunki kaunsa method chalega yeh compiler compile time par hi tay kar leta hai.

### Ambiguity trap
```java
static void show(int a, double b) { }
static void show(double a, int b) { }

// show(5, 5);   // ❌ reference to show is ambiguous
show(5, 5.0);    // ✅ explicit type do
```
`show(5, 5)` mein dono methods ek argument ko widen karke fit ho jaate hain, compiler confuse ho jaata hai.

### Kya `main` overload ho sakta hai?
Haan, `main(int a)` likh sakte ho. Par JVM hamesha **`public static void main(String[] args)`** hi chalata hai.

**Ab sawaal:** ek method ke andar se doosra method bulaye, aur doosre ke andar se teesra, toh Java yaad kaise rakhta hai kaun kahan se aaya tha?

---

## 6. Method ke andar method → Call Stack

Jab `main` → `A` ko bulaye, aur `A` → `B` ko, toh Java ek **Stack** (plates ka dhera) banata hai. Har call ke liye ek **Stack Frame** (ek plate) upar rakhi jaati hai. Rule: **LIFO (Last In, First Out)** → jo aakhir mein aaya, woh pehle nikalta hai.

```java
public static void main(String[] args) {
    A();
    System.out.println("Bye");
}
static void A() { B(); System.out.println("Hi"); }
static void B() { System.out.println("Hello"); }
```

**Output:** `Hello` → `Hi` → `Bye`

**Stack ka khel:**
```
Step 1: main chala        Step 2: main ne A bulaya    Step 3: A ne B bulaya
┌────────┐                ┌────────┐                  ┌────────┐ ← upar (running)
│ main() │                │  A()   │                  │  B()   │
└────────┘                ├────────┤                  ├────────┤
                          │ main() │                  │  A()   │ (paused)
                          └────────┘                  ├────────┤
                                                      │ main() │ (paused)
                                                      └────────┘

Step 4: B ne "Hello" print kiya, khatam → plate hati
Step 5: A wahin se resume hua jahan ruka tha → "Hi" print → plate hati
Step 6: main resume → "Bye"
```

**Yaad rakho:** jab koi method khatam hota hai, **caller wahin se aage chalta hai jahan se usne bulaya tha.**

> Note: Is concept ko **"method chaining"** nahi kehte. Java mein *method chaining* ka matlab alag hai (`sb.append("a").append("b")`). Yeh topic **nested method calls / call stack** hai.

**Ab sawaal:** agar method apne aap ko hi bula le toh? Stack mein ek ke upar ek apni hi plates lagti jaayengi. Yehi hai recursion.

---

## 7. Recursion (method khud ko bulaye)

**Idea:** bada problem → usi type ka chhota problem → aur chhota → jab tak itna chhota na ho jaaye ki jawab seedha pata ho.

Har recursion ke **2 zaroori hisse:**
1. **Base Case (Brake):** kab rukna hai. Yeh nahi lagaya toh `StackOverflowError`.
2. **Recursive Case:** khud ko **chhote input** (`n - 1`) ke saath bulana.

### Example 1: Print before vs after (sabse zyada confusion yahin)

```java
// A: pehle print, phir neeche jao  → 3 2 1
static void printDesc(int n) {
    if (n == 0) return;            // base case
    System.out.print(n + " ");
    printDesc(n - 1);
}

// B: pehle neeche jao, wapas aate waqt print → 1 2 3
static void printAsc(int n) {
    if (n == 0) return;            // base case
    printAsc(n - 1);
    System.out.print(n + " ");
}
```

**`printAsc(3)` ka dry-run (Call Stack se connect karo):**
```
Neeche jaate waqt (calls):            Wapas aate waqt (returns + print):
printAsc(3) → bulata hai printAsc(2)   printAsc(0) → base case, return
 printAsc(2) → bulata hai printAsc(1)  printAsc(1) resume → print 1
  printAsc(1) → bulata hai printAsc(0) printAsc(2) resume → print 2
   printAsc(0) → n==0 → return         printAsc(3) resume → print 3

Output: 1 2 3
```

**Secret:** `printAsc(3)` khatam nahi hua tha, woh `printAsc(2)` ki line par **paused** tha. Neeche se return aate hi har paused plate apni bachi hui line chalati hai.

### Example 2: Factorial

```java
static int fact(int n) {
    if (n <= 1) return 1;          // base case
    return n * fact(n - 1);
}
```
`fact(3)` → `3 * fact(2)` → `2 * fact(1)` → `fact(1)=1` → `2*1=2` → `3*2=6`

> `int` mein `fact(13)` overflow ho jaata hai. Bade factorial ke liye `long` use karo.

### Example 3: Fibonacci

```java
static int fib(int n) {
    if (n == 0 || n == 1) return 1;   // class convention: 1, 1, 2, 3, 5, 8...
    int x = fib(n - 1);
    int y = fib(n - 2);
    return x + y;
}
```

`fib(4)` ka tree (class convention ke hisaab se, `fib(4) = 5`):
```
                fib(4) = 5
              /            \
        fib(3) = 3        fib(2) = 2
        /        \         /      \
   fib(2)=2    fib(1)=1  fib(1)=1  fib(0)=1
   /     \
fib(1)=1 fib(0)=1
```

**Do dhyan dene wali baatein:**
1. Interview/LeetCode mein Fibonacci **`0, 1, 1, 2, 3, 5...`** se shuru hoti hai (`if (n <= 1) return n;`). Hamesha base case confirm kar lena.
2. `fib(2)`, `fib(1)` baar-baar calculate ho rahe hain, isliye naive recursion ki time complexity lagbhag **O(2^N)** hai (exact ~1.6^N). Aage **Memoization (DP)** isse O(N) bana dega.

---

## 8. Traps (jahan galti hoti hai)

### Trap 1: "Recursion mein `n` overwrite ho jaata hai?" ❌
Har recursive call ko **naya Stack Frame** milta hai, aur uska `n` uska **apna private variable** hota hai. `fun(3)` ka `n=3` safe rehta hai, `fun(2)` ka apna `n=2` hota hai.
**Fix:** hamesha stack boxes vertically draw karke dry-run karo.

### Trap 2: `fun(n--)` → StackOverflowError
`n--` **purani value pass karta hai**, phir decrement karta hai. Toh har call mein wahi `n` jaata hai, base case kabhi nahi aata.
```java
printDesc(n--);    // ❌ hamesha wahi n pass hoga
printDesc(n - 1);  // ✅
```
**Error:** `Exception in thread "main" java.lang.StackOverflowError`
(Yeh `Error` hai, `Exception` nahi.)

### Trap 3: "`return;` se poora recursion ek jhatke mein band?" ❌
`return` sirf **ek step upar apne caller** ke paas jaata hai, seedha `main` par nahi. Caller apni bachi hui lines chalata hai.

### Trap 4: Overloading ambiguity
`show(int, double)` aur `show(double, int)` par `show(5, 5)` → **ambiguous error**.
**Fix:** `show(5, 5.0)`.

### Trap 5: `main` se non-static method seedha call
```java
void hello() { System.out.println("Hi"); }
public static void main(String[] args) {
    // hello();            // ❌ non-static method hello() cannot be referenced from a static context
    new Demo().hello();    // ✅ ya hello() ko static banao
}
```

### Trap 6: Class aur file ka naam
Ek file mein **sirf ek `public class`** ho sakti hai, aur **file ka naam usi class ke jaisa** (case ke saath) hona chahiye.
`public class Demo` → file `Demo.java`, run: `java Demo`.
Galat case par error: `NoClassDefFoundError: demo (wrong name: Demo)`.

### Trap 7: Bracket kam
Ek `}` kam hone par: `error: reached end of file while parsing`.

### Trap 8: Lossy conversion
```java
int x = 5.5;   // ❌ error: incompatible types: possible lossy conversion from double to int
```

---

## 9. Interview Questions

**Q1. Method Overloading kya hai? Sirf return type badal kar overload kar sakte hain?**
> Overloading (compile-time polymorphism) mein ek class ke multiple methods ka naam same hota hai par parameter list alag hoti hai (count, type ya order). Return type se overload nahi hota, kyunki compiler method calls arguments dekh kar resolve karta hai.

**Q2. Kya `main` ko overload kar sakte hain?**
> Haan, par JVM entry point ke liye hamesha `public static void main(String[] args)` hi call karta hai.

**Q3. Recursion mein base case na ho toh?**
> Har call Call Stack par naya frame push karti hai. Base case nahi hoga toh stack memory khatam ho jaayegi aur `StackOverflowError` aayega.

**Q4. `main` se call hone wale helper methods `static` kyun hone chahiye?**
> `main` static hai, yaani bina object ke chalta hai. Static context se non-static method seedha nahi bula sakte, kyunki non-static method object se belong karta hai.

**Q5. Java pass-by-value hai ya pass-by-reference?**
> Strictly pass-by-value. Primitives ki value ki copy jaati hai, objects ke case mein reference ki copy jaati hai.

**Q6. Iteration vs Recursion kab?**
> Simple linear kaam (array traverse, counting) mein loop better hai: O(1) extra stack space. Tree, Graph, Divide & Conquer, Backtracking jaise branching problems mein recursion code ko saaf rakhta hai, bhale hi O(N) stack space lage.

---

## 10. Practice Questions (khud solve karo, phir run karke check karo)

**Q1. Output batao:**
```java
static void f(int n) {
    if (n == 0) return;
    f(n - 1);
    System.out.print(n + " ");
    f(n - 1);
}
// f(2) ka output?
```

**Q2. Error dhoondo aur theek karo:**
```java
static int square(int x) {
    int r = x * x;
}
```

**Q3.** `add` ko overload karo taaki yeh teeno chalein: `add(1, 2)`, `add(1, 2, 3)`, `add(1.5, 2.5)`.

**Q4.** Recursion se `sum(n)` likho jo `1 + 2 + ... + n` return kare. Base case aur recursive case alag-alag likhna.

**Q5.** Yeh kyun crash hoga?
```java
static void count(int n) {
    System.out.println(n);
    count(n--);
}
```

**Q6.** `Practice.java` file mein `public class Test` likh diya. Kaunsa error aayega aur kaise theek karoge?

---

## ⚡ 1-Page Revision (exam/interview se pehle sirf yeh padho)

- **Method** = reusable logic ka naam. Parts: `public static returnType name(parameters)`.
- **public** = kaun use kare. **static** = object chahiye ya nahi. **void** = kuch return nahi.
- **Parameter** = definition ka variable, **Argument** = call ki value. Java **pass-by-value**.
- **4 types:** (input?) × (return?).
- **Overloading:** same naam, alag parameters (count / type / order). Sirf return type ya parameter naam alag ❌. Ambiguity: `show(5, 5)`.
- **Call Stack:** LIFO, har call ka apna frame, khatam hone par caller wahin se resume.
- **Recursion = Base Case + Recursive Case (`n - 1`).** `n--` ❌ → `StackOverflowError`.
- Print **pehle** = descending (3 2 1), print **baad mein** = ascending (1 2 3).
- **Naive Fibonacci = ~O(2^N)**, DP se O(N).
- **File rule:** ek public class, file naam = class naam.
