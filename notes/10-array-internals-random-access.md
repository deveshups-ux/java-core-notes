# 10. Array ke Andar ka Asli Khel: Memory, O(1) Access aur Cache

> **Bhai, pehle yeh sun:**
> Lecture 9 mein tumne array banana aur chalana seekha. Aaj dekhenge ki **andar RAM mein actually hota kya hai**. Yeh sabse "engineering" wala lecture hai, aur yahi Stack/Heap, reference aur "address copy" wala dimaag banata hai jo aage lecture 12, 14 mein kaam aaya (tum already woh padh chuke ho, ab unki jad dekhoge).
>
> Ek sawaal se shuru karte hain, aur poora lecture isi ka jawab hai:
> **`arr[3]` itni jaldi kaise milta hai, chahe array mein 5 element hon ya 5 crore?**
>
> Maine har example aur har error Java par chalake check kiya hai. `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Sawaal: arr[3] ek jhatke mein kaise milta hai?
        ↓
1. new int[5] likhte hi JVM ne kya kiya      → Heap mein ek lamba block
        ↓
2. Address ka formula                        → Base + (i × size)  = O(1)
        ↓
3. Index 0 se kyun shuru                     → formula ko aasaan rakhne ke liye
        ↓
4. boolean[] ka size                         → 1 byte, 1 bit nahi
        ↓
5. Index galat ho toh                        → Java rok leta hai (C nahi)
        ↓
6. 2D array                                  → array ke andar array ke addresses
        ↓
7. String[] / Object array                   → sirf pointers saath rehte hain
        ↓
8. Isse fayda                                → Binary Search + CPU Cache
        ↓
9. Traps → Interview → Practice
```

---

## 1. `new int[5]` likhte hi JVM kya karta hai?

```java
int[] arr = new int[5];
```

Teen kaam hote hain:

1. JVM **Heap** mein ek **lagataar (contiguous)** block dhundhta hai:
   ```
   [ Header (~12B) | length = 5 (4B) | 5 × 4B = 20B data ]
   ```
2. Saare 5 slots ko default **`0`** se bhar deta hai. (Maine chalake dekha: `[0, 0, 0, 0, 0]`.)
3. Us block ka **address** Stack ke variable `arr` mein daal deta hai.

**Picture (lecture 12 ka remote aur TV yaad karo):**
```
  STACK                     HEAP
┌─────────────┐        ┌───────────────────────────────┐
│ arr = 0x100 │ ─────▶ │ header | len=5 | 0 | 0 | 0 | 0 | 0 │
└─────────────┘        └───────────────────────────────┘
```
`arr` khud array nahi hai, array tak pahunchne ka remote hai. Array ek **object** hai, Heap mein rehta hai.

**Total size kitna?** Header + length = 16B, data 20B, total 36B → **8 ke multiple tak round up (lecture 14)** → **40 bytes** (lagbhag, 64-bit HotSpot mein).

**Default values (lecture 12 ke saath jodo):** Array ke elements ko default value **milti hai**, local variable ko nahi.

| Array | Default |
|---|---|
| `int[]` | `0` |
| `boolean[]` | `false` |
| `String[]`, `Integer[]`, kisi bhi object ka array | **`null`** |

**Ab sawaal aaya:** theek hai, 5 slot ek line mein rakhe hain. Par `arr[3]` seedha kaise milta hai?

---

## 2. Address ka formula: yahi O(1) ka raaz hai

Array ka sabse bada fayda: saare elements **ek ke baad ek**, barabar size ke dabbon mein rakhe hote hain. Toh kisi bhi index ka address **hisaab se** nikal sakte ho.

> **Address(arr[i]) = Base Address + (i × Element Size)**

**Example (`int` = 4 bytes, Base = 100):**
```
Index:     0      1      2      3      4
        ┌──────┬──────┬──────┬──────┬──────┐
Value:  │  10  │  20  │  30  │  40  │  50  │
        └──────┴──────┴──────┴──────┴──────┘
Address: 100    104    108    112    116
```
- `arr[3]` chahiye? `100 + (4 × 3) = 112` → seedha **40** ✅
- `arr[4]` chahiye? `100 + (4 × 4) = 116` → seedha **50** ✅

**Dhyan do:** Koi loop nahi chala. Bas **ek multiply aur ek add**. Array mein 5 element hon ya 5 crore, kaam utna hi. Isi ko **O(1)** (constant time) aur **Random Access** kehte hain.

> **Ek chhoti sachchai:** Yeh textbook model hai. Asli JVM mein data header ke baad shuru hota hai, aur tum asli address dekh nahi sakte (Java chhupa leta hai). Par idea bilkul yahi hai, aur interview mein yahi poochha jaata hai.

**Ab sawaal aaya:** formula mein `i × size` hai. Toh pehla element `i = 0` se kyun? 

---

## 3. Index 0 se kyun shuru hota hai?

Agar index 1 se shuru hota, toh formula banta: `Base + ((i - 1) × size)`. **Har access par ek extra subtract.** 0 se shuru karoge toh `arr[0]` = `Base + 0` = seedha Base, koi extra kaam nahi.

**Ek line mein:** Index asal mein "Base se kitne dabbe aage" hai. Pehla dabba Base par hi hai, toh uska index 0.

---

## 4. `boolean[]` 1 bit nahi, 1 byte leta hai

Logic se `boolean` ko sirf 1 bit chahiye (`true`/`false`). Par:

- Java spec `boolean` ka size fix nahi karti.
- **HotSpot JVM mein `boolean[]` ka har element 1 pura byte (8 bits)** leta hai.
- **Kyun?** CPU **byte-addressable** hai (har byte ka address hota hai), bit-addressable nahi. 1 bit nikalne ke liye alag se bit-masking karni padti, jo formula ko dheema karta.

Formula wahi chalta hai: `Base = 100`, `boolean[]` mein `arr[2]` = `100 + (1 × 2) = 102`.

1-bit-per-flag chahiye (bahut saare true/false) toh **`BitSet`** class use karo.

---

## 5. Index galat ho toh? Java rok leta hai

**C/C++ mein:** `arr[100]` likho (array 5 ka hai) toh koi rok nahi. Kuch bhi kachra data milta hai, ya chupchap doosri memory kharab (security ka bada khatra).

**Java mein:** har `arr[i]` par JVM check karta hai:
```java
if (i < 0 || i >= arr.length) {          // '>=' zaroori hai, '>' nahi
    throw new ArrayIndexOutOfBoundsException(...);
}
```
(Maine chalaya):
```
arr[5]   →  java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
arr[-1]  →  java.lang.ArrayIndexOutOfBoundsException: Index -1 out of bounds for length 5
```

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (last index):**
> `length 5` hai toh valid index `0` se **`4`** tak. `arr[arr.length]` (yaani `arr[5]`) hamesha crash. Loop mein `i <= arr.length` likhna sabse common galti hai, sahi `i < arr.length`.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (length ke brackets):**
> Array ki lambai `arr.length` (bina `()`), String ki `str.length()` (`()` ke saath). Alag cheezein hain.

---

## 6. 2D Array: array ke andar arrays ke addresses

C/C++ mein 2D array ek hi lamba rectangle hota hai. **Java mein aisa nahi hai.**

> **Java ka 2D array = "array jisme har slot mein ek doosre array ka address hai."**

```java
int[][] arr = {{4,3,5,7}, {1,10,6,3}, {0,5,9,3}};
```
```
STACK              HEAP
arr ──▶ [ 200 | 300 | 400 ]        ← bahar wala array (addresses ka array)
          │     │     │
          ▼     ▼     ▼
        [4,3,5,7] [1,10,6,3] [0,5,9,3]
         row 0     row 1      row 2
         @200      @300       @400
```
Har row Heap mein **alag object** hai, aur door-door bhi ho sakti hai.

### `arr[i][j]` ka 2-step formula (phir bhi O(1))

**Example: `arr[1][2]`** (bahar wala array `Base = 100`, reference size = 4B)

**Step 1: Row ka address nikalo** (bahar wale array mein index `i`)
```
slot = 100 + (4 × 1) = 104
us slot mein likha hai → 300     (yehi row 1 ka address)
```
**Step 2: Us row mein element nikalo** (index `j`)
```
300 + (4 × 2) = 308  →  value 6   ✅
```
(Maine `arr[1][2]` chalake dekha: `6` hi aata hai.) Do memory hops, dono O(1), toh total O(1).

### Jagged array (har row ki lambai alag)

Kyunki rows alag objects hain, har row ki lambai alag ho sakti hai:
```java
int[][] jag = new int[3][];       // pehle sirf 3 slots (abhi sab null)
jag[0] = new int[1];
jag[1] = new int[3];
jag[2] = new int[2];
```
Lambai: `1, 3, 2` (maine chalaya).

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (rows ko continuous samajhna):**
> ```java
> int[][] m = new int[3][4];
> m[0][4];     // ❌ "agle row ka pehla element mil jayega"? NAHI
> ```
> ```
> java.lang.ArrayIndexOutOfBoundsException: Index 4 out of bounds for length 4
> ```
> Har row alag array hai, apni lambai (4) par bounds check hota hai.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (khali row):**
> ```java
> int[][] bad = new int[3][];
> bad[0][0];     // ❌ row 0 abhi banayi hi nahi, null hai
> ```
> ```
> java.lang.NullPointerException: Cannot load from int array because "...[0]" is null
> ```
> (Lecture 12 ka `NullPointerException`: remote hai, TV nahi.)

---

## 7. `String[]`: asli Strings nahi, sirf pointers saath rehte hain

Ab ek sawaal: `"Aditya"` (6 letter), `"Abhay"` (5), `"Rohit"` (5). Alag lambai ki Strings ek barabar-dabbe wale array mein kaise?

> **Raaz: `String[]` ke andar Strings hoti hi nahi. Sirf unke addresses (references, 4 bytes ke) lagataar rakhe hote hain.**

```java
String[] names = {"Aditya", "Abhay", "Rohit"};
```
```
names (array, Base = 400)               Alag jagah (Heap / String Pool)
┌─────┬─────┬─────┐
│ 100 │ 200 │ 300 │
└──┬──┴──┬──┴──┬──┘
   │     │     └──────────────▶ "Rohit"   (@300)
   │     └────────────────────▶ "Abhay"   (@200)
   └──────────────────────────▶ "Aditya"  (@100)
```
**`names[1]` kaise milta hai?** `400 + (4 × 1) = 404` → us slot mein `200` likha hai → `200` par jaao → **`"Abhay"`** ✅. Yahan bhi O(1).

**Isi wajah se:**
- Nayi lambi String daalo (`"Antigravity"`), toh baaki array shift nahi karna padta. Sirf us slot ka pointer badalta hai.
- `new String[3]` ke sabhi slot **`null`** hote hain (kisi String ka address abhi nahi).

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (null slot par method):**
> ```java
> String[] names = new String[2];
> names[0].length();       // ❌
> ```
> ```
> java.lang.NullPointerException: Cannot invoke "String.length()" because "...[0]" is null
> ```
> Array bana, par uske andar ki Strings abhi bani nahi. Pehle `names[0] = "Ram";` do.

**Yehi baat har object array ke liye sach hai:** `Student[]`, `Integer[]`, sabme sirf addresses (references) hote hain. (Lecture 12 ka remote wala idea: array mein remotes ki line hai, TV alag-alag jagah.)

### Bonus: Compact Strings (JDK 9+)
JDK 9 se pehle `String` andar `char[]` (har letter 2 bytes) rakhta tha. **JDK 9+** mein andar `byte[]` hota hai (ASCII/Latin-1 letters ke liye 1 byte). Isse aam English strings mein memory **lagbhag aadhi** ho gayi. (Hindi jaise non-Latin1 text mein yeh bachat nahi milti.)

---

## 8. Isse fayda kya? (Yeh sab kisliye padha)

### Fayda 1: Binary Search chalta hai
Binary Search ko **beech wala element `arr[mid]` turant** chahiye hota hai. Array mein O(1) mein mil jaata hai. LinkedList mein beech tak ginte-ginte pahunchna padta, toh binary search ka fayda hi khatam. (Lecture 6 ka `(low + high) >>> 1` yaad hai? Yahin kaam aata hai.)

### Fayda 2: CPU Cache
CPU jab `arr[0]` RAM se laata hai, toh uske **aas-paas ke elements bhi ek saath** apni tez cache mein utha laata hai (kyunki wo saath-saath rakhe hain). Toh `arr[1]`, `arr[2]`, `arr[3]` already cache mein milte hain, RAM tak jaana hi nahi padta.

LinkedList ke nodes Heap mein idhar-udhar bikhre hote hain, har step par naya RAM trip. Isliye `int[]` loop **LinkedList se kai guna tez** chalta hai, chahe dono O(N) hon. (Kitna tez, yeh machine par depend karta hai.)

---

## 9. Traps (jahan galti hoti hai)

### ⚠️ Trap 1: `new int[-5]` compile hota hai, run par crash

```java
int[] arr = new int[-5];      // ✅ javac pass kar deta hai
```
`javac` sirf dekhta hai ki size `int` hai ya nahi. `-5` valid `int` hai. Crash **run time par**:
```
java.lang.NegativeArraySizeException: -5
```
**Fix:** user se size liya ho toh pehle `if (n < 0)` check karo.

### ⚠️ Trap 2: `int[] b = a;` copy nahi hai

```java
int[] a = {1, 2, 3};
int[] b = a;
b[0] = 99;
System.out.println(a[0]);       // 99 !!
```
Wahi lecture 12 ka `Car c2 = c1;`. Array object hai, `b = a` sirf **address copy** hai. Dono ek hi array ko pakadte hain. (Maine chalaya: `99`.)
**Fix:** `Arrays.copyOf(a, a.length)` ya `a.clone()`.

### ⚠️ Trap 3: `println(arr)` kachra dikhata hai

```java
System.out.println(arr);        // [I@1b6d3586
```
`[I@...` ka matlab: "int array, aur yeh uska hash/address". **Fix:** `Arrays.toString(arr)`. (2D ke liye `Arrays.deepToString(arr)`.)

### ⚠️ Trap 4: `int[]` vs `Integer[]`

Dono mein numbers hain, par:
- `int[5]` → 5 raw numbers saath-saath (~40 bytes).
- `Integer[5]` → 5 **pointers**, aur har pointer ke peeche ek alag `Integer` object (~16 bytes har ek).

Toh `Integer[]` **kai guna zyada RAM** leta hai, cache bhi kharab (har baar pointer ke peeche jaana padta hai), aur Garbage Collector par load. (Chhote numbers `-128..127` cache wale objects share karte hain, par woh bhi pointer hi hain; lecture 18.)
**Fix:** DSA aur heavy loops mein `int[]`. `Integer`/`ArrayList` tab jab size badalta rahe ya `null` chahiye.

### ⚠️ Trap 5: Array ka size badal nahi sakte

Ek baar `new int[5]` bana, toh hamesha 5. Barhana ho toh **naya bada array** banao aur purana copy karo (`Arrays.copyOf(arr, 10)`). Isi ka asli roop `ArrayList` hai (andar array hi hai, jo bhar jaane par khud bada ho jaata hai).

---

## 10. Interview mein aise bolna

**Q1. Array access O(1) kyun hai, aur index 0 se kyun?**
> Array memory mein lagataar (contiguous) hota hai. Base address aur fixed element size pata ho toh `Base + (index × size)` se kisi bhi element ka address ek hi multiply aur add mein nikal aata hai, toh O(1). Index 0 se isliye ki `arr[0]` seedha `Base + 0` par mile, har baar `index - 1` karna na pade.

**Q2. `String[]` aur `int[]` memory mein kaise alag?**
> `int[]` mein asli values seedha array ke block ke andar lagataar hoti hain. `String[]` ya kisi bhi object array mein sirf fixed-size references (pointers) lagataar hote hain, aur asli `String` objects Heap ya String Pool mein alag rehte hain.

**Q3. HotSpot mein `boolean[]` har element 1 byte kyun leta hai, 1 bit nahi?**
> Modern CPUs byte-addressable hote hain, bit-addressable nahi. Har element ko 1 byte dene se address seedha O(1) mein nikalta hai, bina bit-masking ke. 1-bit packing chahiye toh `BitSet` hai.

**Q4. `int[]` ka loop `LinkedList<Integer>` se tez kyun, jabki dono O(N)?**
> CPU cache locality aur boxing na hone ki wajah se. `int[]` primitives lagataar rakhta hai, toh ek element laane par padosi elements bhi cache line mein aa jaate hain. LinkedList ke nodes Heap mein bikhre hote hain aur har `int` `Integer` object mein lipta hota hai, jisse cache misses aur pointer chasing hoti hai.

**Q5. `int[] arr = new int[-3];` kya karega?**
> Compile ho jaayega, kyunki compiler sirf check karta hai ki size `int` expression hai. Run time par JVM `NegativeArraySizeException` throw karta hai.

**Q6. Java mein 2D array continuous hota hai?**
> Nahi. Java mein 2D array "array of arrays" hai: bahar wala array inner arrays ke references rakhta hai, aur har inner array Heap mein alag object hai. Isliye rows alag lambai ki (jagged) ho sakti hain aur har row par alag bounds check hota hai.

---

## 11. Khud karke dekho (practice)

**Q1.** `int[] arr = {10, 20, 30, 40, 50}` ka Base `100` maano (`int` = 4B). `arr[3]` aur `arr[4]` ka address hisaab se nikalo. Phir `boolean[]` (1B) mein `arr[2]` ka address nikalo.

**Q2. Output batao:**
```java
int[] a = {1, 2, 3};
int[] b = a;
b[1] = 50;
System.out.println(a[1]);
int[] c = Arrays.copyOf(a, a.length);
c[1] = 7;
System.out.println(a[1]);
```

**Q3. Error batao, aur kaunsa run time par aayega:**
```java
int[] arr = new int[5];
arr[5] = 10;
```

**Q4. Yeh kyun crash hoga? Fix karo:**
```java
String[] names = new String[3];
System.out.println(names[0].toUpperCase());
```

**Q5.** `int[][] m = new int[3][4];` ke liye `m[2][3]` ka 2-step address formula likho (Bahar wala Base = 100, ref = 4B, row 2 ka address maan lo 400).

**Q6.** Jagged array banao jisme row 0 mein 1 element, row 1 mein 2, row 2 mein 3 hon (Pascal jaisa triangle). Loop se print karo.

**Q7.** Neeche wale loop mein kaunsi line crash karegi?
```java
int[] arr = new int[4];
for (int i = 0; i <= arr.length; i++) {
    arr[i] = i * 2;
}
```

**Q8.** Apne shabdon mein 2 line: `int[]` aur `Integer[]` mein memory ka farak.

---

## ⚡ 1-Page Revision

- **Array = object.** Stack mein remote (reference), Heap mein lagataar block: `[header | length | data]`. `new int[5]` ≈ 40 bytes. Elements ko default value (`0`, `false`, `null`).
- **Formula:** `Address = Base + (i × size)` → ek multiply, ek add → **O(1) Random Access** (array chhota ho ya 5 crore).
- **Index 0 se:** taaki `arr[0]` = `Base + 0` mile, `i - 1` na karna pade.
- **`boolean[]`** HotSpot mein **1 byte/element** (CPU byte-addressable). 1-bit ke liye `BitSet`.
- **Bounds check:** Java har access par check karta hai (`0 <= i < length`), nahi toh `ArrayIndexOutOfBoundsException` (C mein chupchap kachra).
- **2D array = array of references.** `arr[i][j]` = 2 hops: `x = Base + 4×i`, phir `x + size×j`. Rows alag objects, **jagged** possible. `m[0][4]` agle row mein nahi jaata, AIOOBE aata hai.
- **`String[]` / object array:** sirf **pointers** saath, asli objects alag. Naye array ke slot **`null`**, un par method → NPE.
- **JDK 9+ Compact Strings:** `String` andar `byte[]`, English text mein lagbhag aadhi memory.
- **Fayda:** Binary Search (O(1) `arr[mid]`), aur **CPU cache locality** (`int[]` LinkedList se kai guna tez).
- **Traps:** `new int[-5]` compile OK, run par `NegativeArraySizeException`. `b = a` copy nahi. `println(arr)` = `[I@hash` → `Arrays.toString`. `int[]` vs `Integer[]` (RAM aur cache). Size badal nahi sakta (`ArrayList` andar naya array banata hai).
