# 20. Standard I/O, Byte/Char Streams, `BufferedReader` & `Scanner`

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Is class mein Java ka poora **Console Input/Output engine** open hota hai: **`System.out.println()` ke andar kya hai**, **`System.err`**, **Byte vs Character Streams**, **`System.in.read()`**, **`InputStreamReader` + `BufferedReader`**, aur **`Scanner` vs `BufferedReader`**.  
> **Tumhe kya karna hai:** **`System.out.println()` ka 3-piece anatomy**, **`Scanner` ka `nextInt()` → `nextLine()` newline trap**, aur **`Scanner` vs `BufferedReader` table** lock kar lo — interviews + DSA competitive coding mein yahi 3 cheezein sabse zyada kaam aati hain!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **3 Standard Streams (inside `java.lang.System`):**
  * `System.in` → `InputStream` (keyboard se **bytes** leta hai)
  * `System.out` → `PrintStream` (screen par normal output)
  * `System.err` → `PrintStream` (screen par **errors** — unbuffered/alag channel, redirect alag hota hai!)
* **`System.out.println("Hi");` Anatomy:**
  * `System` = `final class` (`java.lang`) | `out` = `public static final PrintStream` field | `println()` = instance method of `PrintStream`.
* **Streams of Data (2 Families):**
  * **Byte Streams (8-bit raw bytes — images, video, binary):** `InputStream` / `OutputStream`
  * **Character Streams (16-bit Unicode chars — text files):** `Reader` / `Writer`
* **User Input ke 3 Ways:**
  1. `System.in.read()` → sirf **1 byte** (ASCII `int`) read karta hai (`'A'` → `65`). Impractical!
  2. `new BufferedReader(new InputStreamReader(System.in))` → **fast**, 8KB buffer, **sirf `String` (`readLine()`)** deta hai, manually `Integer.parseInt()` karna padta hai, `throws IOException` zaroori!
  3. `new Scanner(System.in)` → **easy**, `nextInt()`, `nextDouble()`, `nextLine()`, **regex parsing**, **slower** (small 1KB buffer), unchecked exceptions.
* **Classic Trap:** `sc.nextInt(); sc.nextLine();` → `nextInt()` **Enter (`\n`) buffer mein chhod deta hai**, `nextLine()` usi empty `\n` ko read karke skip ho jaata hai!
* **Kab kya use karein?** DSA / large input (10⁵+ lines) → **`BufferedReader`** | Small input / quick parsing / beginners → **`Scanner`**.

---

## 1. Standard I/O & `System.out.println()` Anatomy

Java mein **3 types ke I/O** common hain: **Console I/O** (keyboard/terminal), **File I/O** (disk read/write), aur **Network I/O** (sockets/APIs — Spring Boot isi par chalta hai!).

```java
System.out.println("Hello");
//  ↑    ↑     ↑
//  │    │     └── Instance method of PrintStream class
//  │    └──────── `public static final PrintStream out;` (field in System)
//  └───────────── `public final class System` (in java.lang, auto-imported!)
```

* **`System` class:** `private System() {}` constructor hota hai — isliye `new System()` ❌ nahi kar sakte. Saare members `static` hain!
* **`System.err.println("Error!");`:** Alag output stream (`stderr`) par likhta hai — IDE mein red dikhta hai aur OS/Docker logs mein normal output (`stdout`) se alag redirect (`2> error.log`) kiya ja sakta hai!

---

## 2. Streams of Data & Hierarchy

**Stream** = bytes ya characters ka lagataar flow (paani ke pipe jaisa: ek side se daalo, doosri side se nikalo).

```text
                           JAVA I/O STREAMS
                                  │
           ┌──────────────────────┴──────────────────────┐
           ▼                                             ▼
    BYTE STREAMS (1 Byte / 8-bit)            CHARACTER STREAMS (2 Bytes / 16-bit Unicode)
    (Images, Audio, PDF, Binary)             (Text, Hindi/Emoji, Source files)
    • InputStream  (read)                    • Reader  (read)
    • OutputStream (write)                   • Writer  (write)
```

---

## 3. Taking User Input — Step-by-Step Evolution

### A. `System.in.read()` (Raw Byte — Sabse Basic)
```java
int ch = System.in.read();   // Checked IOException!
System.out.println(ch);      // Agar 'A' type kiya -> 65 print hoga!
```
* **Problem:** Ek baar mein sirf **1 byte** read karta hai — multi-digit number ya poora sentence padhna mushkil.

### B. `InputStreamReader` + `BufferedReader` (Fast Pipeline!)

```text
  Keyboard ──bytes──▶ System.in (InputStream)
                          │
                          ▼
               InputStreamReader (Bridge: Byte -> Char)
                          │
                          ▼
               BufferedReader (8KB Buffer -> fast readLine()!)
```

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String name = br.readLine();                    // Full line as String
        int age = Integer.parseInt(br.readLine());      // Manual parsing!
        System.out.println(name + " is " + age);
    }
}
```
* **Limitations of `BufferedReader`:**
  1. Sirf **`String`** (`readLine()`) deta hai — `int`/`double` ke liye khud `Integer.parseInt()` / `split(" ")` likhna padta hai.
  2. **`IOException`** (checked exception) handle ya `throws` karna zaroori hai.
  3. Built-in regex/token parsing nahi hota.

### C. `Scanner` Class (Easy & Feature-Rich)
```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int age = sc.nextInt();
        sc.nextLine();                  // ✅ Leftover '\n' consume karne ke liye!
        String name = sc.nextLine();
        System.out.println(name + " is " + age);
        sc.close();
    }
}
```

---

## 4. `Scanner` vs `BufferedReader` (Interview Favorite Table!)

| Feature | `Scanner` | `BufferedReader` |
| :--- | :--- | :--- |
| **Package** | `java.util` | `java.io` |
| **Speed** | Slower *(regex parsing + 1KB buffer)* | **Much Faster** *(no regex + 8KB buffer)* |
| **Data Types** | Direct (`nextInt()`, `nextDouble()`, `nextLine()`) | Sirf **`String`** (`readLine()`) — manual parse |
| **Checked Exception** | ❌ Nahi *(unchecked `InputMismatchException`)* | ✅ **`IOException`** handle/`throws` zaroori |
| **Thread Safety** | ❌ Not synchronized | ✅ **Synchronized** (thread-safe) |
| **Best Use Case** | Small input, interactive apps, quick coding | **DSA / CP (10⁵+ inputs)**, large text files |

---

## Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

### 1. Trap 1: `nextInt()` Ke Baad `nextLine()` Skip Ho Jaata Hai! (Runtime Logic Trap)
* **Kya hota hai:** User `25` likh kar **Enter** dabata hai → buffer mein `"25\n"` jaata hai. `nextInt()` sirf `25` leta hai aur **`\n` buffer mein chhod deta hai**.
* **Nateeja:** Agla `sc.nextLine()` usi leftover `\n` ko padh kar empty string `""` return kar deta hai — user se input hi nahi maangta!
```java
int age = sc.nextInt();
String name = sc.nextLine();    // ❌ Gets "" (skipped!)

// ✅ Fix: beech mein ek extra sc.nextLine() lagao:
int safeAge = sc.nextInt();
sc.nextLine();                  // consumes leftover '\n'
String safeName = sc.nextLine();
```
* **Fix:** `nextInt()` / `nextDouble()` / `next()` ke baad agar `nextLine()` lena ho, toh pehle ek extra `sc.nextLine();` se newline clear karo *(ya hamesha `Integer.parseInt(sc.nextLine())` use karo!)*.

### 2. Trap 2: Missing `throws IOException` with `BufferedReader` / `System.in.read()` (Gatekeeper Trap)
* **Kya hota hai:** `read()` aur `readLine()` **checked exception (`IOException`)** fekte hain.
* **Nateeja:** Agar method signature mein `throws IOException` (ya `try-catch`) nahi likha, toh **`javac` compile error** deta hai (`unreported exception IOException; must be caught or declared to be thrown`).
* **Fix:** `public static void main(String[] args) throws IOException` likho ya `try-catch` block use karo.

### 3. Trap 3: `sc.close()` On `System.in` Closes It Permanently! (Runtime Trap)
* **Kya hota hai:** Agar tumne ek method mein `Scanner sc = new Scanner(System.in); sc.close();` kar diya, toh woh peeche **`System.in` stream ko bhi band** kar deta hai.
* **Nateeja:** Uske baad app mein kahin bhi doosra `Scanner(System.in)` ya `BufferedReader` input padhne ki koshish karega toh **`NoSuchElementException` / `IOException: Stream closed`** crash!
* **Fix:** `System.in` ke liye poore app mein **1 hi `Scanner`** banao aur bilkul end mein close karo (file streams ko `try-with-resources` se hamesha close karo!).

### 4. Trap 4: `Integer.parseInt("25 ")` Space Trap (Runtime Trap)
* **Kya hota hai:** `BufferedReader.readLine()` user ka trailing space bhi string mein le leta hai (`"25 "`).
* **Nateeja:** `Integer.parseInt("25 ")` par **`NumberFormatException`** crash!
* **Fix:** `Integer.parseInt(br.readLine().trim())` — `.trim()` aadat bana lo!

---

## Most Important Interview Questions

1. **Explain `System.out.println()` in detail.**
   > "`System` is a `final` class in the `java.lang` package with a `private` constructor. `out` is a `public static final` reference field of type `PrintStream` inside `System`, initialized by the JVM to point to standard output (`stdout`). `println()` is an overloaded instance method on `PrintStream` that prints data followed by a newline."

2. **Why is `BufferedReader` faster than `Scanner`?**
   > "`BufferedReader` uses a larger internal buffer (`8 KB` vs `Scanner`'s `1 KB`), simply reads raw character sequences via `readLine()`, and is synchronized for simple streaming. `Scanner` performs regex-based tokenization and type parsing on every token, which adds noticeable CPU overhead on large inputs."

3. **What is the role of `InputStreamReader` in `new BufferedReader(new InputStreamReader(System.in))`?**
   > "`System.in` is a byte-oriented `InputStream`, whereas `BufferedReader` expects a character-oriented `Reader`. `InputStreamReader` acts as the bridge/adapter that decodes raw bytes into characters using a charset (like UTF-8)."

4. **Why does `sc.nextLine()` get skipped after `sc.nextInt()`?**
   > "`nextInt()` reads only the numeric digits and leaves the trailing newline (`\n`) in the input buffer. The subsequent `nextLine()` immediately consumes that leftover newline and returns an empty string. Calling an extra `sc.nextLine()` (or reading everything via `nextLine()` and parsing) fixes it."
