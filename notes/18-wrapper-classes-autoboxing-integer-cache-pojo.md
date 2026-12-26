# 18. Wrapper Classes, Autoboxing, `Integer` Cache aur POJO

> **Bhai, pehle yeh sun:**
> Is lecture ka sabse mazedaar (aur sabse khatarnak) hissa hai: `Integer a = 127, b = 127;` par `a == b` **true**, aur `128` par **false**. Interview mein yeh pakka poochha jaata hai, aur production mein bug banta hai.
>
> Aur end mein **POJO** aayega, jo Spring Boot ki har `User`, `Order`, `Payment` class ki neev hai. Tumhare Kaido/Razorpay wale models isi type ke hain.
>
> Maine har cheez Java par chalake check ki hai, outputs asli hain. `⚠️ RUK, YAHAN GALTI HOTI HAI` wale blocks pe ruk ke padhna.

---

## 🗺️ Raasta (kahani ek line mein)

```
Java ke primitives (int, char...) object nahi hain, par Collections ko object chahiye
        ↓
1. Wrapper Classes            → primitive ko object ka libaas pehnao (int → Integer)
        ↓
2. Autoboxing / Unboxing      → compiler yeh libaas khud pehnata/utaarta hai
        ↓
3. == vs .equals()            → ab do Integer compare karein toh kya?
        ↓
4. Integer Cache (-128..127)  → kyun 127 true aur 128 false
        ↓
5. Unboxing ka NullPointerException (Integer null ho toh)
        ↓
6. POJO                       → wrappers ka asli istemal: data wali class
```

---

## 0. Chhota recap: ek file mein ek `public class`

Lecture 12 aur 16 mein dekha tha, ek baar phir:
```java
// File: Demo.java
public class Demo { }        // ✅ file ka naam = public class ka naam
class Helper { }             // ✅ bina public ke, kitni bhi
// public class Extra { }    // ❌ class Extra is public, should be declared in Extra.java
```
Rule: **ek file mein sirf ek `public class`, aur file ka naam usi ka.** Baaki (bina `public`) kitni bhi.

---

## 1. Wrapper Classes: primitive ko object bana do

**Problem:** Java ke 8 primitives (`int`, `char`, `double`...) sirf raw value hain, Stack par rehte hain, object nahi hain. Par kai jagah **object hi chalta hai**:

```java
ArrayList<int> list = new ArrayList<>();       // ❌ error: unexpected type
ArrayList<Integer> list = new ArrayList<>();   // ✅
```
**Solution:** Har primitive ka ek **Wrapper class** hai (primitive ko object mein "lapet" deta hai):

| Primitive | Wrapper |
|---|---|
| `byte` | `Byte` |
| `short` | `Short` |
| **`int`** | **`Integer`** |
| `long` | `Long` |
| `float` | `Float` |
| `double` | `Double` |
| **`char`** | **`Character`** |
| `boolean` | `Boolean` |

(Yaad rakhne ka tareeka: sirf `int` → `Integer` aur `char` → `Character` ka spelling alag hai, baaki sab sirf bade letter se shuru.)

**Wrapper kyun chahiye? 4 wajah:**
1. **Collections aur Generics:** `ArrayList<Integer>`, `Map<String, Double>`. Yeh sirf objects ke saath chalte hain.
2. **`null` rakhne ke liye:** Database ya JSON mein age/score missing ho sakta hai. `Integer age = null;` ✅, `int age = null;` ❌.
3. **Utility methods:** `Integer.parseInt("123")`, `Integer.MAX_VALUE`, `Integer.toBinaryString(5)`.
4. **Framework (Spring, Jackson, Hibernate)** objects ke saath kaam karte hain.

**Ek khaas baat:** Saari wrapper classes **immutable** hain (ek baar bana, value badal nahi sakti), bilkul `String` ki tarah.

---

## 2. Autoboxing aur Unboxing: compiler khud libaas badalta hai

Pehle Java mein haath se likhna padta tha. Java 5 se compiler khud kar deta hai:

```java
Integer a = 10;         // Autoboxing: int → Integer
int b = a;              // Unboxing:   Integer → int
```

**Compiler ko yeh asli mein aise dikhta hai:**
```
Integer a = 10;   →   Integer a = Integer.valueOf(10);
int b = a;        →   int b = a.intValue();
```
Yeh chhupa hua `.valueOf()` aur `.intValue()` hi agle do sections (cache aur NPE) ki jad hai.

**Kahan-kahan apne aap hota hai:**
1. **Assignment:** `Integer a = 5;` / `int x = a;`
2. **Method call:** `list.add(10);` (`int` pass kiya, `Integer` ban gaya)
3. **Arithmetic:** `Integer sum = a + b;` (pehle dono **unbox**, jod, phir wapas **box**)
4. **Condition / switch:** `if (boolWrapper)` mein `Boolean` → `boolean`.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (slow loop):**
> ```java
> Integer sum = 0;
> for (int i = 0; i < 1000000; i++) {
>     sum += i;        // har baar: unbox + jodo + NAYA Integer object (box)
> }
> ```
> Har iteration mein naya object banta hai (jo 128 se bade hain). **Fix:** `int sum = 0;`. Jab `null` ya Collection ki zaroorat nahi, primitive hi use karo.

**Ab sawaal aaya:** `Integer` object hai. Do `Integer` ko `==` se compare karein toh kya hoga?

---

## 3. `==` vs `.equals()`

| | Primitives (`int`) | Objects (`Integer`, `String`) |
|---|---|---|
| **`==`** | **Value** compare | **Address (reference)** compare |
| **`.equals()`** | ❌ call hi nahi hota | **Content (value)** compare |

Lecture 12 ka **remote aur TV** yaad karo: `==` poochhta hai "kya dono remote **ek hi TV** se jude hain?" `.equals()` poochhta hai "kya dono TV ke **andar ka data** same hai?"

```java
Integer x = 200;
Integer y = 200;
System.out.println(x == y);        // false   (alag-alag TV)
System.out.println(x.equals(y));   // true    (data same: 200)
```
Par ruko... isi code mein `200` ki jagah `127` likho toh `x == y` **true** aa jaata hai. Kyun? Agla section.

---

## 4. Integer Cache: 127 true, 128 false

```java
Integer a = 127, b = 127;
System.out.println(a == b);    // true

Integer c = 128, d = 128;
System.out.println(c == d);    // false
```
(Maine yeh chalake dekha, yahi output aata hai.)

**Raaz:** Autoboxing ke andar `Integer.valueOf(...)` chalta hai. Woh yeh karta hai:

```java
public static Integer valueOf(int i) {
    if (i >= -128 && i <= 127) {
        return cache[i + 128];     // ✅ pehle se bana hua, SAME object wapas
    }
    return new Integer(i);         // ❌ har baar NAYA object
}
```
(Yeh asli code ka simple roop hai, andar ka idea yahi hai.)

**Picture:**
```
Integer a = 127;  ──▶ cache wala object (0x100) ◀── Integer b = 127;    a == b → true ✅

Integer c = 128;  ──▶ naya object (0x240)
Integer d = 128;  ──▶ naya object (0x380)                                 c == d → false ❌
```

**JVM ne cache kyun banaya?** Chhote numbers (`-128` se `127`) loops aur counters mein sabse zyada aate hain. Baar-baar naya object banane ke bajay 256 objects pehle se rakh liye, memory aur time bachta hai.

**Cache kaun-kaun si classes mein hai?**

| Wrapper | Cache? |
|---|---|
| `Integer`, `Short`, `Byte`, `Long` | ✅ `-128..127` |
| `Character` | ✅ `0..127` |
| `Boolean` | ✅ sirf `TRUE` aur `FALSE` |
| `Float`, `Double` | ❌ nahi (maine check kiya: `Double 1.0 == 1.0` → `false`) |

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (sabse badi galti):**
> Tumne test kiya `Integer` ko `==` se, chhote numbers (jaise `10`, `50`) ke saath, `true` aaya. Tum soch loge "`==` theek chalta hai." Phir production mein kisi ka order ID `5000` aaya, aur condition `false` ho gayi. **Bug sirf bade numbers par dikhta hai**, isliye pakadna mushkil hai.
>
> **Fix (ek hi rule):** Wrapper objects ko **hamesha `.equals()`** se compare karo. `==` kabhi nahi.

> `new Integer(10)` purana tareeka hai (Java 9 se deprecated, ab removal ke liye marked). Woh cache ko bypass karke hamesha naya object banata tha. Use mat karo, `Integer.valueOf(10)` ya seedha `Integer a = 10;` likho.

---

## 5. Unboxing ka NullPointerException

Yaad hai `int b = a;` compiler ke liye `a.intValue()` hai? Ab socho agar `a` **`null`** ho:

```java
Integer count = null;      // ✅ chalega, Integer object hai
int c = count;             // ❌ runtime crash
```
**Error (asli, maine chalaya):**
```
java.lang.NullPointerException: Cannot invoke "java.lang.Integer.intValue()" because "count" is null
```
(Variable ka naam tab dikhta hai jab code debug info ke saath compile ho. Normal `javac` mein kabhi `"<local6>"` jaisa dikhega, matlab wahi hai.)

**Dhyan do:** `javac` ne koi error nahi diya, kyunki compile ke time sab sahi dikhta hai. Crash **run time par** aata hai. Aur code mein tumhe `.intValue()` dikhta hi nahi, isliye samajh nahi aata ki kahan se NPE aaya (lecture 12 ka `NullPointerException` hi hai, bas chhupa hua).

**Fix:**
```java
if (count != null) {
    int safe = count;
}
```

### Ek aur chhupa hua rup: `Integer == int`

```java
Integer x = 200;
System.out.println(x == 200);      // true  (x unbox hoke int ban gaya, value compare hui)

Integer y = null;
System.out.println(y == 200);      // ❌ NullPointerException (y unbox nahi ho sakta)
```
**Seekh:** Agar ek taraf `int` (primitive) hai aur doosri taraf `Integer`, toh Java `Integer` ko **unbox** karke value compare karta hai (reference nahi). Isliye `x == 200` bade number par bhi `true` aaya. Par `null` ho toh NPE.

**Null-safe compare:**
```java
Objects.equals(y, 200);                 // false, crash nahi
Integer.valueOf(200).equals(y);         // false, crash nahi
```

---

## 6. Do aur chhupe hue traps (wrapper wale)

### ⚠️ Trap A: `Long.equals(1)` hamesha `false`

```java
Long l = 1L;
System.out.println(l.equals(1));     // false !
System.out.println(l.equals(1L));    // true
```
**Kyun?** `1` (bina `L`) autobox hoke `Integer` ban jaata hai, aur `Long.equals()` check karta hai "kya doosra bhi `Long` hai?" Type alag hai toh `false`. **Same wrapper type** se hi `.equals()` karo.

### ⚠️ Trap B: `list.remove(1)` kya hataega?

```java
List<Integer> list = new ArrayList<>(List.of(10, 20, 30, 1));

list.remove(1);                       // index 1 hataya → [10, 30, 1]
list.remove(Integer.valueOf(1));      // value 1 hataya → [10, 30]
```
`remove` ke do roop hain: `remove(int index)` aur `remove(Object o)`. `1` primitive hai toh **index** wala chalta hai. Value hatani ho toh `Integer.valueOf(1)` (object) do. (Lecture 11 ke overloading ka asli khel.)

### ⚠️ Trap C: Text ko number banana

```java
int n = Integer.parseInt("123");      // 123 ✅
int m = Integer.parseInt("abc");      // ❌
```
```
java.lang.NumberFormatException: For input string: "abc"
```
`parseInt` text se **primitive `int`** deta hai. `Integer.valueOf("123")` **`Integer` object** deta hai. (Lecture 15 ke `args` mein numbers `String` hi aate the, unko `parseInt` se hi badalte the.)

---

## 7. Abstract Class: interview ke 4 sawaal (lecture 17 ka revision)

1. **Abstract class mein constructor?** ✅ Haan. `new Car()` par `super()` se Parent ka constructor chalta hai, fields initialize karne ke liye.
2. **Bina abstract method ke class `abstract` ho sakti hai?** ✅ Haan, jab sirf seedha object banana rokna ho.
3. **`abstract` ke saath ❌:** `private`, `static`, `final` (`illegal combination of modifiers`). Teeno override ko rokte hain, aur `abstract` override maangta hai.
4. **Abstract class mein `main()`?** ✅ Haan, kyunki `main` `static` hai, JVM bina object ke chala leti hai.

---

## 8. POJO: Plain Old Java Object

Wrappers ka sabse asli kaam aata hai yahan. Pehle samjho POJO hai kya.

> **POJO = ek simple Java class jo sirf data rakhti hai.** Koi framework ki class `extend` ya interface `implement` karna zaroori nahi.

```java
public class User {
    private int id;                 // 🔒 private fields (lecture 16: encapsulation)
    private String name;
    private Integer age;            // Integer (wrapper) kyun? Kyunki age missing (null) ho sakti hai

    public User() { }               // no-arg constructor (frameworks ko yeh chahiye)

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
}
```

**Is code mein sab purane lectures ek saath dikh rahe hain:** `private` fields + getters/setters (16), constructor (13), `this.name = name` (13), aur wrapper `Integer` (aaj).

**`Integer age` ya `int age`?** Agar database column mein age optional hai (NULL ho sakta hai), toh `Integer`. `int` mein `null` aa hi nahi sakta, toh `null` aane par Hibernate/Jackson error dete.

**Spring Boot, Jackson, Hibernate POJO ko kyun pasand karte hain?**
- **JSON ↔ Object (Jackson):** woh no-arg constructor se object banata hai, setters se JSON ka data bharta hai. Tumhare Express mein `req.body` ka Java wala roop yahi hai.
- **DB row ↔ Object (Hibernate):** tumhare Mongoose model ke Java version jaisa. Row ka data setters se object mein aata hai.
- **Loose coupling:** class kisi framework se bandhi nahi, kal ko framework badal do, class wahi rahegi.

**Tumhare Razorpay billing wale kaam se:** `Payment` model (amount, status, orderId) Java mein ek POJO hi hoti.

**Chhoti sachchai:** Strict POJO par koi rule nahi (sirf "simple" ho). Jab hum `private` fields + getters/setters + no-arg constructor wali convention follow karte hain, usko **JavaBean** kehte hain. Interview mein dono ko aksar ek hi maana jaata hai, par farak pata ho toh achha lagta hai. (Java 16+ mein `record` bhi hai, jo ek line mein aisi data class bana deta hai, par woh baad ka topic hai.)

---

## 9. Interview mein aise bolna

**Q1. Wrapper classes kyun, jab primitives hain?**
> Java Collections aur Generics sirf objects ke saath kaam karte hain (`ArrayList<Integer>` chalta hai, `ArrayList<int>` nahi). Wrappers `null` bhi represent kar sakte hain, `Integer.parseInt()` jaisi utility methods dete hain, aur frameworks ke object-based APIs ke saath kaam aate hain.

**Q2. `Integer a=127,b=127; a==b` aur `Integer c=128,d=128; c==d` ka output?**
> `a == b` `true`, `c == d` `false`. Autoboxing `Integer.valueOf()` call karta hai jo `-128` se `127` tak ke Integer objects cache se deta hai. Us range ke bahar har baar naya Heap object banta hai, toh `==` alag references compare karta hai. Value compare ke liye hamesha `.equals()`.

**Q3. `int x = wrapper;` mein NPE kyun aa sakta hai?**
> Unboxing mein compiler chupchap `wrapper.intValue()` likh deta hai. `wrapper` `null` ho toh us par method call se runtime par `NullPointerException` aata hai.

**Q4. Autoboxing aur Unboxing kya hain?**
> Autoboxing primitive ko uske wrapper object mein automatically badalna hai (`Integer.valueOf()`), Unboxing wrapper ko primitive mein (`intValue()`). Java 5 se compiler yeh khud karta hai.

**Q5. `Integer x = 200; x == 200` aur `Integer y = null; y == 200` ka kya hoga?**
> Pehla `true` (Integer unbox hoke int ke saath value compare hoti hai). Doosra `NullPointerException`, kyunki `null` ko unbox nahi kar sakte.

**Q6. POJO kya hai aur Spring Boot / Hibernate ko kyun pasand?**
> POJO ek simple Java object hai jo kisi framework-specific class se bandha nahi hota, aam taur par private fields, public getters/setters aur no-arg constructor ke saath. Jackson aur Hibernate reflection se no-arg constructor aur setters ke zariye JSON ya DB rows ko objects mein bharte hain, bina tight coupling ke.

---

## 10. Khud karke dekho (practice)

**Q1. Output batao, phir run karke check karo:**
```java
Integer a = 100, b = 100;
Integer c = 1000, d = 1000;
System.out.println(a == b);
System.out.println(c == d);
System.out.println(c.equals(d));
```

**Q2. Yeh kyun crash hoga? Fix karo:**
```java
Integer marks = null;
int total = marks + 10;
```

**Q3.** `Integer x = 500; System.out.println(x == 500);` ka output kya hoga aur kyun? (Hint: dono taraf same type hai?)

**Q4. Output batao:**
```java
Long l = 5L;
System.out.println(l.equals(5));
System.out.println(l.equals(5L));
```

**Q5. Dono ka output batao:**
```java
List<Integer> list = new ArrayList<>(List.of(5, 10, 15, 2));
list.remove(2);
System.out.println(list);
```
Phir `list.remove(Integer.valueOf(2));` karke dekho.

**Q6.** `User` POJO banao: `id` (int), `name` (String), `phone` (Integer, optional). No-arg constructor, getters/setters. Ek `User` banake `phone` set mat karo, aur `getPhone()` print karo (kya aayega?).

**Q7.** Yeh code slow kyun hai aur kaise fast karoge?
```java
Long total = 0L;
for (int i = 0; i < 100000; i++) total += i;
```

**Q8.** Apne shabdon mein: `==` aur `.equals()` mein farak, 2 line mein.

---

## ⚡ 1-Page Revision

- **Ek file = ek `public class`**, file ka naam usi ka.
- **Wrapper classes (8):** `Byte, Short, Integer, Long, Float, Double, Character, Boolean`. Kyun: Collections/Generics, `null`, utility methods, frameworks. Sab **immutable**.
- **Autoboxing:** `int → Integer` (`Integer.valueOf()`). **Unboxing:** `Integer → int` (`intValue()`). Compiler khud likhta hai.
- **Loop mein wrapper accumulator slow** (`Integer sum += i`) → `int` use karo.
- **`==`** objects par **address** compare karta hai, **`.equals()`** **value**.
- **Integer cache:** `-128..127` same object → `==` true. Bahar naya object → `==` false. `Short`, `Byte`, `Long` same. `Character` `0..127`. `Boolean` do. **`Float`/`Double` ka cache nahi.**
- **Rule:** wrappers ko hamesha `.equals()` se compare karo.
- **Unboxing `null` → `NullPointerException`** (`intValue()` on null). Pehle `!= null` check.
- **`Integer == int`** → Integer unbox hoke value compare. `null` ho toh NPE. Null-safe: `Objects.equals(a, b)`.
- **`Long.equals(1)` → false** (type alag). **`list.remove(1)`** = index, **`remove(Integer.valueOf(1))`** = value.
- **`Integer.parseInt("abc")`** → `NumberFormatException`. `parseInt` → `int`, `valueOf` → `Integer`.
- **Abstract class:** constructor ✅, bina abstract method ke bhi abstract ✅, `abstract` + `private/static/final` ❌, `main()` ✅.
- **POJO:** private fields + getters/setters + no-arg constructor, framework se bandha nahi. Nullable fields ke liye wrapper (`Integer age`). Jackson/Hibernate isi par chalte hain.
