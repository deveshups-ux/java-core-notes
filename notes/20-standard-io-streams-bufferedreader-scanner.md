# 20. Input/Output: `System.out`, Streams, `Scanner` aur `BufferedReader`

> **Bhai, pehle yeh sun:**
> Ab tak tumhare programs sirf **output** dete the aur data code ke andar likha hota tha. Aaj seekhoge **user se input kaise lete hain**, aur `System.out.println()` ke andar actually hota kya hai.
>
> Do cheezein yaad rakhna: (1) `Scanner` mein `nextInt()` ke baad `nextLine()` skip ho jaata hai, (2) DSA/competitive coding mein `BufferedReader` isliye use hota hai kyunki woh kaafi tez hai.
>
> Maine saare examples **piped input ke saath chalake** check kiye hain, outputs aur errors asli hain. `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Ab tak sirf output diya (System.out.println)
        ↓
1. println ke andar kya hai?       → System + out + println (3 tukde)
        ↓
2. Data ka flow kaisa hota hai?    → Stream (byte family, char family)
        ↓
3. User se input kaise lein?       → read() → BufferedReader → Scanner
        ↓
4. Scanner vs BufferedReader       → kaun kab, aur kitna tez
        ↓
5. Traps (newline skip, close, parseInt)
```

---

## 1. `System.out.println("Hello");` ke andar kya hai?

Yeh line tum 20 lectures se likh rahe ho. Ab isko **teen tukdon** mein todte hain, aur dekho tumhe sab pehchaan aayega:

```java
System . out . println("Hello");
//  ↑      ↑       ↑
//  │      │       └── method (PrintStream ka)
//  │      └────────── variable (System class ke andar)
//  └───────────────── class
```

| Tukda | Kya hai | Purane lecture se connect |
|---|---|---|
| **`System`** | `java.lang` ki ek `final` class (isiliye import nahi karna padta, lecture 16). Constructor `private` hai, toh `new System()` ❌ (lecture 13) | `Math` jaisi, sab kuch `static` |
| **`out`** | `System` ke andar ek `public static final PrintStream out;` variable | Static variable (lecture 15), isiliye `System.out` class ke naam se |
| **`println()`** | `PrintStream` ka **instance method** | Overloaded (lecture 11): `println(int)`, `println(String)`, `println(double)`... |

**Ek line mein:** `ClassName.staticVariable.instanceMethod()`. Tum lecture 15 mein jo `static` seekha tha, wahi yahan chal raha hai.

### `print`, `println`, `printf`
```java
System.out.print("A");              // newline nahi
System.out.println("B");            // newline ke saath
System.out.printf("%d items, avg %.2f%n", 3, 20.0);   // 3 items, avg 20.00
```
`%d` = int, `%.2f` = 2 decimal wala double, `%n` = newline, `%s` = String.

### Teen standard streams (`System` ke andar)

| | Type | Kaam |
|---|---|---|
| `System.in` | `InputStream` | Keyboard se **bytes** leta hai |
| `System.out` | `PrintStream` | Screen par normal output |
| `System.err` | `PrintStream` | Screen par **errors** (alag channel) |

**`System.err` alag kyun?** Terminal mein dono screen par aate hain, par OS ke liye yeh **do alag channel** hain, toh alag file mein bheje ja sakte hain:
```
java Main > output.txt 2> error.txt
```
Normal output `output.txt` mein, errors `error.txt` mein. Maine yeh test kiya, `System.err.println(...)` ka text sirf error file mein gaya. Docker aur server logs mein yeh bahut kaam aata hai.

> **Tumhare terminal ki ek line yaad hai?** `Picked up JAVA_TOOL_OPTIONS: -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8`. Yeh message JVM **stderr** par chhapta hai (isliye alag dikhta hai). Lagta hai tumhare system mein output ko UTF-8 mein set kiya gaya hai, jisse Hindi/emoji terminal mein sahi dikhein.

---

## 2. Stream kya hota hai? (do families)

> **Stream = data ka lagataar flow, paani ke pipe jaisa.** Ek taraf se daalo, doosri taraf se nikalo.

```
                          JAVA I/O STREAMS
                                 │
          ┌──────────────────────┴──────────────────────┐
          ▼                                             ▼
   BYTE STREAMS (1 byte / 8-bit)             CHARACTER STREAMS (2 byte / 16-bit)
   Image, audio, PDF, binary                 Text, Hindi, emoji, source files
   • InputStream  (padhna)                   • Reader  (padhna)
   • OutputStream (likhna)                   • Writer  (likhna)
```

**Yaad rakhne ka formula:** Text hai → `Reader/Writer`. Kuch aur (image, video, file copy) → `InputStream/OutputStream`.

`System.in` ek **byte** stream hai (`InputStream`). Keyboard se bytes aate hain. Aur ab hume text chahiye, toh bytes ko characters mein badalna padega. Yahi input ke teen tareeke ki kahani hai.

---

## 3. User se input lene ke 3 tareeke (kam se zyada kaam ke)

### Tareeka A: `System.in.read()`: sirf ek byte

```java
int ch = System.in.read();
System.out.println(ch);       // 'A' type kiya toh 65 aaya
```
(Maine chalaya: `A` ke liye `65` aaya.) Yeh sirf **ek byte (ek letter)** padhta hai. Number `125` ya poori line padhni ho toh bekaar.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (Enter ka chhupa character):**
> Tum `A` type karke **Enter** dabate ho. Toh keyboard se do cheezein jaati hain: `A` aur **newline (`\n`)**. (Windows par Enter `\r\n` bhejta hai, yaani 13 aur 10.) `read()` ne sirf `A` liya, **newline buffer mein bacha rehta hai.**
> Agar uske baad `readLine()` ya `Scanner` lagao toh woh **bacha hua newline** pehle padh leta hai.
>
> Maine yeh khud pakda: `read()` ke baad `Integer.parseInt(br.readLine())` ne crash kiya:
> ```
> java.lang.NumberFormatException: For input string: ""
> ```
> (Khali string, kyunki `readLine()` ko pehle sirf bacha hua `\n` mila.) Isliye `read()` ko `BufferedReader`/`Scanner` ke saath mix mat karo.

**`IOException` ka lafda:** `read()` **checked exception** fenkta hai. Bina handle kiye:
```
error: unreported exception IOException; must be caught or declared to be thrown
```
**Fix:** `public static void main(String[] args) throws IOException` (ya `try-catch`). `import java.io.IOException;` bhi.

### Tareeka B: `BufferedReader`: tez, par thoda lamba

Hume bytes ko characters mein badalna hai, aur poori line ek saath chahiye. Teen cheezein jodte hain, **pipe ke tukdon** ki tarah:

```
  Keyboard ──bytes──▶ System.in  (InputStream)
                         │
                         ▼
              InputStreamReader      ← pul (bridge): bytes → characters
                         │
                         ▼
               BufferedReader        ← buffer (8KB): poori line ek saath, tez
```

```java
import java.io.*;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        String name = br.readLine();                        // poori line, String
        int age = Integer.parseInt(br.readLine().trim());   // number chahiye toh khud badlo
        System.out.println(name + " is " + age);
    }
}
```
**Samjho:**
- `InputStreamReader` = **bridge** (byte stream ko char stream banata hai).
- `BufferedReader` = **buffer** (thoda-thoda nahi, bada chunk ek saath laata hai, isliye tez).
- `readLine()` sirf **`String`** deta hai. Number chahiye toh `Integer.parseInt(...)`. (Lecture 18 mein `parseInt` seekha tha.)
- `.trim()` hamesha lagao (neeche trap hai).

### Tareeka C: `Scanner`: aasaan

```java
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int age = sc.nextInt();            // seedha int
        sc.nextLine();                     // ✅ bacha hua '\n' saaf karo (neeche trap dekho)
        String name = sc.nextLine();
        System.out.println(name + " is " + age);
    }
}
```
`nextInt()`, `nextDouble()`, `next()` (ek word), `nextLine()` (poori line). Koi `IOException` ka jhanjhat nahi, koi `parseInt` nahi.

---

## 4. `Scanner` vs `BufferedReader`

| | `Scanner` | `BufferedReader` |
|---|---|---|
| **Package** | `java.util` | `java.io` |
| **Speed** | Dheema (regex se tokens todta hai, chhota buffer) | **Kaafi tez** (bada buffer, seedha padhta hai) |
| **Data types** | Seedha: `nextInt()`, `nextDouble()`, `nextLine()` | Sirf **`String`** (`readLine()`), khud `parseInt` |
| **Exception** | Unchecked (`InputMismatchException`), `throws` nahi chahiye | **`IOException`** (checked), `throws` zaroori |
| **Thread-safe** | ❌ | ✅ (synchronized) |
| **Kab use karein** | Chhota input, seekhna, quick kaam | **DSA / competitive coding (lakhon numbers)**, badi files |

### Kitna tez? (maine naap ke dekha)
10 lakh (1,000,000) numbers padhe, same kaam, dono tareeke se:
```
Scanner         → ~700 ms
BufferedReader  → ~180 ms
```
Lagbhag **4 guna** farak. (Exact numbers machine par depend karte hain, par yeh farak har jagah aata hai.) Isliye jab input lakhon mein ho toh `BufferedReader`.

### DSA ka standard pattern: "pehli line mein `n`, doosri mein `n` numbers"

**`BufferedReader` se (tez):**
```java
BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
int n = Integer.parseInt(br.readLine().trim());
StringTokenizer st = new StringTokenizer(br.readLine());   // line ko words mein todo
long sum = 0;
for (int i = 0; i < n; i++) {
    sum += Integer.parseInt(st.nextToken());
}
System.out.println(sum);
```
(`import java.io.*; import java.util.*;`.)

**`Scanner` se (aasan):**
```java
Scanner sc = new Scanner(System.in);
int n = sc.nextInt();
long sum = 0;
for (int i = 0; i < n; i++) sum += sc.nextInt();
System.out.println(sum);
```
Input `3` aur `10 20 30` dene par dono ka output `60` (maine chalaya).

`StringTokenizer` ek line ko spaces par tod ke ek-ek token deta hai. (`line.split(" ")` bhi chalta hai.)

---

## 5. Traps (jahan galti hoti hai)

### ⚠️ Trap 1: `nextInt()` ke baad `nextLine()` skip ho jaata hai

```java
int age = sc.nextInt();
String name = sc.nextLine();      // ❌ khali "" aata hai
```
Input `25` + Enter + `Devesh` + Enter dene par maine chalaya:
```
age=25 name=[]
next nextLine=[Devesh]
```
`name` khali aaya aur `Devesh` agle `nextLine()` ko mila.

**Kyun?** Tumne `25` aur Enter dabaya, toh buffer mein `25\n` gaya. `nextInt()` ne sirf `25` liya, **`\n` bacha rehta hai**. `nextLine()` ne wohi bacha hua `\n` padhke "poori line" maan li (jo khali hai).
```
Buffer:  [ 2 | 5 | \n | D | e | v | e | s | h | \n ]
nextInt()   → "25" le gaya          Buffer: [ \n | D | e ...]
nextLine()  → "\n" tak padha = ""   ← yahi skip hua
```

**Fix 1:** beech mein ek extra `sc.nextLine();` (bacha `\n` saaf).
**Fix 2 (sabse safe):** sab kuch `nextLine()` se lo aur khud badlo:
```java
int age = Integer.parseInt(sc.nextLine().trim());
String name = sc.nextLine();
```
Yeh trap sirf `nextInt()`, `nextDouble()`, `next()` ke baad `nextLine()` par aata hai.

### ⚠️ Trap 2: galat type ka input (Scanner)

Input `abc` aur code `sc.nextInt()`:
```
java.util.InputMismatchException
```
**Fix:** `if (sc.hasNextInt()) { ... }` pehle check karo.

### ⚠️ Trap 3: `sc.close()` poora `System.in` band kar deta hai

```java
Scanner s1 = new Scanner(System.in);
String x = s1.nextLine();
s1.close();                       // ← System.in bhi band!

Scanner s2 = new Scanner(System.in);
s2.nextLine();                    // ❌
```
Maine chalaya:
```
second scanner -> java.util.NoSuchElementException: No line found
System.in.read -> java.io.IOException: Stream closed
```
Ek baar `System.in` band toh poore program mein kisi se bhi input nahi padh sakte.
**Fix:** `System.in` ke liye **poore program mein ek hi `Scanner`** banao, aur sabse end mein hi close karo (ya program khatam hone do). Files ko `try-with-resources` se close karna sahi hai, par `System.in` ko nahi.

### ⚠️ Trap 4: `Integer.parseInt("25 ")` (space)

```java
Integer.parseInt("25 ");
```
```
java.lang.NumberFormatException: For input string: "25 "
```
Input mein ek extra space bhi crash karwa deta hai. **Fix:** `Integer.parseInt(br.readLine().trim())`. Aadat bana lo.

### ⚠️ Trap 5: `readLine()` / `read()` par `throws IOException` bhoolna

Upar ke Tareeka A mein dekha: `unreported exception IOException; must be caught or declared to be thrown`. `main` ke aage `throws IOException` likho.

---

## 6. Interview mein aise bolna

**Q1. `System.out.println()` ko detail mein samjhao.**
> `System` `java.lang` package ki ek `final` class hai jiska constructor private hai. `out` uske andar ek `public static final PrintStream` variable hai jo standard output (stdout) se juda hota hai. `println()` `PrintStream` ka overloaded instance method hai jo data print karke newline lagata hai.

**Q2. `BufferedReader` `Scanner` se tez kyun hai?**
> `BufferedReader` bada internal buffer (8 KB) use karta hai aur sidhe characters/lines padhta hai. `Scanner` har token par regex-based parsing aur type conversion karta hai aur uska buffer chhota (1 KB) hota hai, jisse badi input par CPU overhead zyada hota hai.

**Q3. `new BufferedReader(new InputStreamReader(System.in))` mein `InputStreamReader` ka kya kaam hai?**
> `System.in` byte-oriented `InputStream` hai jabki `BufferedReader` character-oriented `Reader` maangta hai. `InputStreamReader` ek bridge hai jo bytes ko charset (jaise UTF-8) ke hisaab se characters mein decode karta hai.

**Q4. `nextInt()` ke baad `nextLine()` kyun skip hota hai?**
> `nextInt()` sirf digits padhta hai aur Enter wala newline (`\n`) buffer mein chhod deta hai. Agla `nextLine()` wahi bacha hua newline padh leta hai aur khali string return karta hai. Beech mein ek extra `nextLine()` lagane se, ya poora input `nextLine()` se lekar parse karne se, yeh theek hota hai.

**Q5. Byte stream aur Character stream mein farak?**
> Byte streams (`InputStream`/`OutputStream`) raw 8-bit bytes ke liye hain (image, audio, binary files). Character streams (`Reader`/`Writer`) 16-bit Unicode characters ke liye hain, text files ke liye.

**Q6. `System.out` aur `System.err` mein farak?**
> Dono `PrintStream` hain par alag output channels (stdout aur stderr) par likhte hain, toh OS level par alag-alag files mein redirect kiye ja sakte hain, jaise logs mein errors ko normal output se alag karna.

---

## 7. Khud karke dekho (practice)

**Q1.** `Scanner` se user ka **naam** aur **age** lo (pehle age, phir naam), bina skip hue. Pehle bug dekho, phir Fix 1 aur Fix 2 dono se theek karo.

**Q2.** `BufferedReader` se do numbers (ek line mein, space se alag) padho aur unka sum print karo. (`StringTokenizer` ya `split(" ")` use karo.)

**Q3. Output batao (input: `10` Enter, `Ram` Enter):**
```java
Scanner sc = new Scanner(System.in);
int a = sc.nextInt();
String b = sc.nextLine();
String c = sc.nextLine();
System.out.println("[" + b + "][" + c + "]");
```

**Q4.** `System.err.println("Oops");` aur `System.out.println("OK");` ek program mein likho. Terminal mein `java Main > out.txt 2> err.txt` chalao. Dono files mein kya aaya?

**Q5.** Yeh compile kyun nahi hoga? Fix karo:
```java
public class Main {
    public static void main(String[] args) {
        int c = System.in.read();
    }
}
```

**Q6.** `Integer.parseInt(br.readLine())` par input `"42 "` (peeche space) aaya toh kya hoga? Fix kya hai?

**Q7.** Ek method mein `Scanner sc = new Scanner(System.in); ... sc.close();` hai, aur doosre method mein dobara `new Scanner(System.in).nextLine()`. Kya hoga aur kyun?

**Q8.** 10 numbers padhne ke liye `Scanner` aur `BufferedReader` dono se code likho. Dono ka output same dikhao.

---

## ⚡ 1-Page Revision

- **`System.out.println`** = `System` (final class, private constructor) `.` `out` (`public static final PrintStream`) `.` `println()` (overloaded instance method). `printf("%d %.2f %s%n")` formatted output ke liye.
- **3 standard streams:** `System.in` (`InputStream`, bytes), `System.out` (`PrintStream`), `System.err` (`PrintStream`, alag channel, `2> file` se alag redirect).
- **Streams:** Byte (`InputStream`/`OutputStream`, binary) vs Character (`Reader`/`Writer`, text, 16-bit Unicode).
- **Input ke 3 tareeke:** `System.in.read()` (sirf 1 byte, `'A'` → `65`), `BufferedReader` (tez, sirf `String`, `IOException`), `Scanner` (aasan, `nextInt/nextLine`, dheema).
- **Bridge:** `new BufferedReader(new InputStreamReader(System.in))`. `InputStreamReader` bytes → characters, `BufferedReader` buffer + `readLine()`.
- **Scanner vs BufferedReader:** Scanner aasan/dheema/unchecked, BufferedReader tez (~4x maine naapa)/`String`/`IOException`/thread-safe. **DSA = BufferedReader.**
- **Traps:**
  1. `nextInt()` ke baad `nextLine()` skip → extra `nextLine()` ya sab `nextLine()` + `parseInt`.
  2. Galat type → `InputMismatchException` (`hasNextInt()` se check).
  3. `sc.close()` = `System.in` band → ek hi `Scanner`, end mein close.
  4. `parseInt("25 ")` → `NumberFormatException` → `.trim()`.
  5. `read()` ke baad `readLine()` mix mat karo (bacha `\n`), aur `throws IOException` likho.
