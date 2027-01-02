# 21. Immutable Class aur Defensive Copy

> **Bhai, pehle yeh sun:**
> Lecture 15 mein tumne seekha tha ki `final` object ko lock nahi karta, sirf reference ko. Lecture 14 mein dekha tha ki copy shallow bhi hoti hai, deep bhi. Aaj in dono ko jodke ek asli design sawaal hal karenge:
> **"Aisi class kaise banayein jiska object ek baar ban jaaye toh kabhi badal hi na sake?"**
>
> Yeh backend aur system design interviews ka favourite sawaal hai. Aur tumhare kaam ka bhi hai: Spring Boot mein config, user context, DTO sab aise hi hone chahiye.
>
> **Is baar ek naya tareeka:** 5 rules ek saath dene ke bajay, main ek class banaunga, use **todunga**, phir har tootne par ek rule jodunga. Aise rules ratne nahi padenge, wajah samajh aayegi. Maine yeh saare "attacks" Java par chalaye hain, outputs asli hain.

---

## 🗺️ Raasta (kahani ek line mein)

```
Immutable kya hai? (String jaisa: ek baar bana, badla nahi)
        ↓
Kyun chahiye? (thread-safe, HashMap key, cache, security)
        ↓
Ek class banao (sirf private final) → TODO
        ↓
Attack 1: subclass  →  Rule 1: class final
Attack 2: constructor se leak  →  Rule 4: constructor mein copy
Attack 3: getter se leak       →  Rule 5: getter mein copy
Attack 4: list.add()           →  List.copyOf
Attack 5: array badalna        →  .clone()
        ↓
Record (Java 16+) ka shortcut, aur uski limit
        ↓
Traps → Interview → Practice
```

---

## 1. Immutable matlab kya?

> **Immutable = object ban gaya toh uski state kabhi nahi badalti.** Badlav chahiye toh **naya object** milta hai.

Tum roz yeh use karte ho:
```java
String s = "hello";
s.toUpperCase();              // naya object bana, s abhi bhi "hello"
System.out.println(s);        // hello   (HELLO nahi!)

s = s.toUpperCase();          // naya object s mein rakha
System.out.println(s);        // HELLO
```
(Maine chalaya: `hello`, phir `HELLO`.)

**Java ke immutable classes:** `String`, saare wrappers (`Integer`, `Long`... lecture 18), `BigDecimal`, `LocalDate`/`LocalDateTime`.

| | Mutable (`StringBuilder`, `Date`, `ArrayList`) | Immutable (`String`, `Integer`, `LocalDate`) |
|---|---|---|
| State ban ke baad | badal sakti hai | **kabhi nahi** |
| Setters | hote hain | **nahi** |
| Thread-safe | ❌ (lock chahiye) | ✅ **apne aap** |
| `HashMap` key | risky | **best** |
| Badlav par | wahi object edit | **naya object** |

---

## 2. Kyun chahiye? (4 wajah, ek demo ke saath)

1. **Thread-safety (free):** State badalti hi nahi, toh kai threads ek saath padh sakte hain bina `synchronized` ke. Race condition ka sawaal hi nahi.
2. **Caching:** `String` Pool aur `Integer` Cache (lecture 18) sirf isliye safe hain ki objects badalte nahi. Warna ek jagah badlo toh sab jagah badal jaata.
3. **Security:** DB URL, token, file path ko beech mein koi badal nahi sakta.
4. **`HashMap` key:** yeh sabse dilchasp hai, dekho.

### Mutable key ka haal (maine chalaya)

```java
class MutKey {
    int id;
    MutKey(int id) { this.id = id; }
    @Override public boolean equals(Object o) { return o instanceof MutKey k && k.id == id; }
    @Override public int hashCode() { return id; }
}

Map<MutKey, String> map = new HashMap<>();
MutKey k = new MutKey(1);
map.put(k, "value");
System.out.println(map.get(k));              // value

k.id = 2;                                    // key ko badal diya
System.out.println(map.get(k));              // null !
System.out.println(map.get(new MutKey(1)));  // null !
System.out.println(map.size());              // 1  (entry andar hai, par mil nahi rahi)
```
**Kyun?** `HashMap` ne key ko uske `hashCode()` (1) ke bucket mein rakha tha. Key badalne par hash 2 ho gaya, toh `get` bucket 2 mein dhoondta hai (wahan kuch nahi), aur asli bucket 1 mein dekhta hi nahi. Entry **kho gayi**, par memory mein pad hai (ek chhota memory leak).
**Isliye keys hamesha immutable** (`String`, `Integer`...).

**Ab sawaal aaya:** apni class immutable kaise banayein? Chalo banate hain, aur har baar todte hain.

---

## 3. Banao, todo, theek karo (yahi asli seekh hai)

### Pehla version: "sirf `private final` laga diya"

```java
class BrokenEmployee {
    private final String name;
    private final Date joiningDate;          // Date mutable hai
    private final List<String> skills;       // List mutable hai

    BrokenEmployee(String name, Date d, List<String> skills) {
        this.name = name;
        this.joiningDate = d;
        this.skills = skills;
    }

    String getName()           { return name; }
    Date getJoiningDate()      { return joiningDate; }
    List<String> getSkills()   { return skills; }
}
```
Lagta hai sab lock hai: `private`, `final`, koi setter nahi. Ab todte hain.

### 💥 Attack 1: Caller apni `Date` badal de (constructor se leak)

```java
Date d = new Date(1_000_000_000_000L);
BrokenEmployee b = new BrokenEmployee("Devesh", d, skills);

d.setTime(0);                                 // caller ne apni Date badli
System.out.println(b.getJoiningDate().getTime());     // 0 !!  (pehle 1000000000000 tha)
```
**Kyun?** Constructor ne `this.joiningDate = d;` kiya, yaani **address copy** (lecture 12, 14 ka `c2 = c1`). Caller aur `Employee` ek hi `Date` pakadte hain. `final` sirf yeh rokta hai ki `joiningDate` ko kisi aur `Date` par laga do, par us `Date` ke **andar** ka data badalne se nahi rokta (lecture 15 ka `final` trap).

**Fix (Rule 4: constructor mein defensive copy):**
```java
this.joiningDate = new Date(d.getTime());     // apni alag copy
```

### 💥 Attack 2: Getter se leak

```java
b.getJoiningDate().setTime(0);                // getter ne andar ki Date hi de di
```
Getter ne **asli `Date`** ka address diya, aur caller ne use badal diya. Constructor mein copy ki, par bahar nikalte waqt bhi copy chahiye.

**Fix (Rule 5: getter mein defensive copy):**
```java
public Date getJoiningDate() {
    return new Date(joiningDate.getTime());   // copy bhejo, asli nahi
}
```
**Yaad rakhne ka tareeka:** andar aate waqt copy (constructor), bahar jaate waqt copy (getter). **Dono darwaze band karne padte hain.**

### 💥 Attack 3: `List` mein `add()`

```java
b.getSkills().add("HACK");
System.out.println(b.getSkills());            // [Java, HACK]
```
`final List` ka matlab "`skills` ko doosri list par mat lagao", par **us list ke andar `add`, `remove` chalta hai** (lecture 15 ka same trap).

**Fix:** constructor mein `List.copyOf(skills)` (Java 10+). Yeh list ki **alag, badalne layak nahi** copy banata hai:
```java
this.skills = List.copyOf(skills);
```
Ab `getSkills().add("x")` par:
```
java.lang.UnsupportedOperationException
```
(Maine chalaya.) Caller apni original list mein baad mein `add` kare, tab bhi `Employee` ki list wahi rehti hai.

> ⚠️ **Dhyan:** `List.copyOf(...)` mein **`null` element ho toh `NullPointerException`** (maine chalake dekha). Null wali list ke liye `Collections.unmodifiableList(new ArrayList<>(list))` alag tareeka hai.

### 💥 Attack 4: Array ka element badalna

Agar field `private final int[] marks;` ho, toh sirf `final` se kuch nahi hota. Array bhi mutable hai (lecture 10).
```java
this.marks = marks.clone();                   // constructor mein
public int[] getMarks() { return marks.clone(); }   // getter mein
```
Maine dono taraf se attack kiya (`marks[0] = 0` aur `getMarks()[1] = 0`), dono baar `[80, 90]` hi bacha.
(`clone()` primitive array ke liye poori copy deta hai. Object array par yeh **shallow** hoga, lecture 14.)

### 💥 Attack 5: Subclass se chaal

```java
class FakeEmployee extends BrokenEmployee {
    FakeEmployee(String n, Date d, List<String> s) { super(n, d, s); }
    @Override String getName() { return "HACKED"; }      // getter ka jhootha version
}

BrokenEmployee e = new FakeEmployee("Devesh", new Date(), new ArrayList<>());
System.out.println(e.getName());             // HACKED
```
Ek `BrokenEmployee` reference ke peeche koi bhi subclass baith sakti hai (lecture 17 ka polymorphism), aur woh methods ko apne tareeke se badal sakti hai. Tumhari "immutable" class ka naam hi chala jaata hai.

**Fix (Rule 1: class `final`):** lecture 15 ka `final class`, koi `extends` nahi kar sakta.
```java
public final class Employee { ... }
```
(Doosra tareeka: saare constructors `private` rakho aur `static` factory method do.)

---

## 4. Ab poori sahi class (5 rules ek saath)

```java
public final class Employee {                              // Rule 1: final class

    private final String name;                             // Rule 2: private final fields
    private final Date joiningDate;
    private final List<String> skills;
    private final int[] marks;

    public Employee(String name, Date joiningDate, List<String> skills, int[] marks) {
        this.name = name;                                  // String immutable hai, seedha theek
        this.joiningDate = new Date(joiningDate.getTime()); // Rule 4: andar aate waqt copy
        this.skills = List.copyOf(skills);
        this.marks = marks.clone();
    }

    // Rule 3: koi setter nahi

    public String getName() { return name; }

    public Date getJoiningDate() {                         // Rule 5: bahar jaate waqt copy
        return new Date(joiningDate.getTime());
    }

    public List<String> getSkills() { return skills; }     // copyOf wali list already badal nahi sakti

    public int[] getMarks() { return marks.clone(); }
}
```

**5 Golden Rules (ab wajah ke saath):**

| # | Rule | Kis attack se bachata hai |
|---|---|---|
| 1 | Class **`final`** | Subclass se chaal (Attack 5) |
| 2 | Saare fields **`private final`** | Seedha access / reassign |
| 3 | **Koi setter nahi** | Badlav ka rasta |
| 4 | **Constructor** mein defensive copy | Caller ka baad mein badalna (Attack 1, 3, 4) |
| 5 | **Getter** se copy (ya unmodifiable) return | Getter se andar ko badalna (Attack 2, 3, 4) |

**Safe class par sab attack ek saath (maine chalaya):**
```
date=1000000000000 skills=[Java] marks=[80, 90]
```
Caller ne `d2.setTime(0)`, original list mein `add`, `marks[0]=0`, `getJoiningDate().setTime(0)`, `getMarks()[1]=0` sab kiya. Asli data wahi raha.

### Agar badlav chahiye ho toh?
Immutable ka matlab "kabhi badal nahi sakta", par naya object bana sakte ho (`String` ki tarah):
```java
public Employee withName(String newName) {
    return new Employee(newName, joiningDate, skills, marks);   // naya Employee
}
Employee e2 = e1.withName("Rohit");      // e1 waisa hi, e2 naya
```
Bahut saare fields hon toh lecture 19 ka **Builder** aur immutable class ki jodi bahut achhi chalti hai.

---

## 5. Shallow vs Deep, immutable ke nazariye se (lecture 14 se jodo)

- **Shallow copy:** upar ka container naya, andar ke mutable objects wahi shared → immutability toot jaati hai.
- **Deep copy:** andar ke mutable objects ki bhi nayi copies → safe.

> ⚠️ **RUK, YAHAN GALTI HOTI HAI (`List.copyOf` bhi shallow hai):**
> ```java
> List<Address> addrs = List.copyOf(input);
> ```
> Yeh sirf **list** ko lock karta hai. Andar ke `Address` objects agar mutable hain, toh `addrs.get(0).setCity("X")` ab bhi chalega. **Fix:** ya toh `Address` ko bhi immutable banao (sabse achha), ya har `Address` ki copy banao.

### Date ki jagah naye types use karo
`Date` purani aur mutable hai, isliye itni jhanjhat. Aajkal `LocalDate`, `Instant` jaise **immutable** types hain. Unhe field banao toh defensive copy ki zaroorat hi nahi padti. Bas jab kisi mutable type (`Date`, `ArrayList`, array) se pala pade, tab yeh rules.

---

## 6. `Collections.unmodifiableList` vs `List.copyOf`: view aur copy ka farak

```java
List<String> orig = new ArrayList<>(List.of("A"));
List<String> view = Collections.unmodifiableList(orig);   // sirf "dekhne ka parda"
List<String> copy = List.copyOf(orig);                    // asli alag copy

orig.add("B");
System.out.println(view);    // [A, B]   ← badal gayi!
System.out.println(copy);    // [A]      ← safe
```
(Maine chalaya.) `unmodifiableList(orig)` **original list ka view** hai: tum us se badal nahi sakte, par original badalta rahe toh view mein dikhta hai. Safe banana ho toh ya `List.copyOf(orig)` ya `unmodifiableList(new ArrayList<>(orig))` (pehle copy, phir lock).

---

## 7. `record` (Java 16+): shortcut, par ek limit

```java
record User(int id, String name) { }
```
Yeh ek line compiler ko bol deti hai: `final` class, `private final` fields, constructor, getters (`id()`, `name()`), aur `equals`/`hashCode`/`toString`. Lecture 18 ke POJO ka chhota roop.

**Limit:** record sirf **shallow immutable** hai. Andar mutable cheez ho toh khud copy karni padti hai:

```java
record Weak(String name, List<String> tags) { }

List<String> tags = new ArrayList<>(List.of("a"));
Weak w = new Weak("x", tags);
tags.add("b");                // caller ne badla
w.tags().add("c");            // getter se badla
System.out.println(w.tags()); // [a, b, c]   ← immutable nahi tha!
```
**Fix (compact constructor + accessor override):**
```java
record Person(String name, List<String> tags, Date born) {
    Person {                                    // compact constructor (parameters likhne nahi padte)
        tags = List.copyOf(tags);
        born = new Date(born.getTime());
    }
    public Date born() { return new Date(born.getTime()); }   // accessor mein bhi copy
}
```
Ab `Person` par wahi attacks ke baad `tags=[a]`, `born=5000` bacha, aur `tags().add("z")` par `UnsupportedOperationException` (maine chalaya). Record mein bhi wahi rule: **andar aate waqt copy, bahar jaate waqt copy.**

---

## 8. Traps (ek jagah, exact behavior ke saath)

1. **Sirf `private final` = immutable? Nahi.** `final` sirf reference lock karta hai, object ke andar ka data nahi.
2. **Class `final` nahi** → subclass getter override karke jhooth bol sakti hai.
3. **`final List` par `add()` chalta hai.** Fix: `List.copyOf`.
4. **`s.toUpperCase();` ka result save nahi kiya** → `s` wahi rahi. `s = s.toUpperCase();`.
5. **Mutable `HashMap` key** → entry kho jaati hai (`get` → `null`, `size` phir bhi 1).
6. **`unmodifiableList(orig)` view hai**, copy nahi.
7. **`List.copyOf` mein `null`** → `NullPointerException`.
8. **Getter mein copy bhool gaye** (sirf constructor mein ki) → ek darwaza khula reh gaya.
9. **Record ko deeply immutable samajhna** → andar `List`/`Date` ho toh compact constructor aur accessor mein copy.

---

## 9. Interview mein aise bolna

**Q1. Immutable class kaise banate hain?**
> Paanch rules: class `final` karo taaki subclass na ban sake, saare fields `private final`, koi setter nahi, constructor mein mutable fields ki defensive deep copy, aur getters mein bhi mutable fields ki copy (ya unmodifiable version) return karo, asli internal reference nahi.

**Q2. `String` immutable kyun hai?**
> Teen wajah: String Pool mein literals safely share ho sakte hain (memory bachti hai), immutable hone se multiple threads bina synchronization ke use kar sakte hain, aur security/HashMap key safety (class names, DB URLs, aur cached `hashCode()` ke saath koi tamper nahi kar sakta).

**Q3. `private final List<String> items;` wali class immutable hai?**
> Nahi. `final` sirf reference ko reassign hone se rokta hai. Agar underlying list constructor ya getter se leak hui, toh caller `add`/`clear` kar sakta hai. `List.copyOf()` ya `Collections.unmodifiableList(new ArrayList<>(items))` use karna chahiye.

**Q4. Kya `record` hamesha deeply immutable hota hai?**
> Nahi, record shallowly immutable hota hai: class aur fields `final` hote hain aur setters nahi hote. Agar record mein `Date` ya `ArrayList` jaisa mutable field ho, toh compact constructor aur accessor mein defensive copy khud karni padti hai.

**Q5. Mutable object `HashMap` key ban jaye toh kya hoga?**
> Key ka `hashCode()` badal jaata hai, toh lookup galat bucket mein dhoondta hai aur entry mil nahi paati, jabki woh map mein rehti hai (memory leak aur galat `null` results). Isliye keys immutable honi chahiye.

**Q6. `Collections.unmodifiableList` aur `List.copyOf` mein farak?**
> `unmodifiableList` original list ka read-only view hai, original badalne par view mein bhi dikhta hai. `List.copyOf` ek alag, immutable copy banata hai, toh baad mein original ke badlav usme nahi aate.

---

## 10. Khud karke dekho (practice)

**Q1.** `Student` immutable class banao: `String name`, `Date dob`, `List<String> subjects`. Phir 3 attacks khud karo (constructor se, getter se, list `add`), pehle **broken** version mein, phir safe mein. Outputs compare karo.

**Q2. Yeh kaunsa rule todta hai?**
```java
public class P {
    private final int[] data;
    public P(int[] data) { this.data = data; }
    public int[] getData() { return data; }
}
```
Kitne leak hain? (Hint: 2, aur class `final` bhi nahi.)

**Q3. Output batao:**
```java
List<String> a = new ArrayList<>(List.of("X"));
List<String> v = Collections.unmodifiableList(a);
List<String> c = List.copyOf(a);
a.add("Y");
System.out.println(v + " " + c);
```

**Q4.** `record Order(int id, List<String> items) { }` ko deeply immutable banao (compact constructor).

**Q5.** `LocalDate` ka ek field rakho toh kya defensive copy chahiye? Kyun ya kyun nahi?

**Q6.** Ek `MutKey` ko `HashMap` ka key bana ke, key badalke, `get` ka result dekho. Phir `String` key ke saath same try karo (badal hi nahi sakte, kyun?).

**Q7.** `e.withName("Rohit")` wala method `Employee` mein likho, aur check karo ki purana `e` badla nahi.

**Q8.** Apne shabdon mein 2 line: `final` aur immutable mein kya farak hai?

---

## ⚡ 1-Page Revision

- **Immutable** = ban ke state kabhi nahi badalti; badlav = naya object (`String`, wrappers, `BigDecimal`, `LocalDate`).
- **Kyun:** thread-safe (free), caching safe, security, **`HashMap` key** (mutable key badli toh entry kho jaati hai).
- **5 rules:** (1) class `final`, (2) fields `private final`, (3) koi setter nahi, (4) **constructor** mein defensive copy, (5) **getter** mein defensive copy.
- **`final` ≠ immutable:** reference lock hota hai, object ke andar ka data nahi (lecture 15).
- **Attacks aur fix:** subclass → `final` class | constructor leak → copy | getter leak → copy | `list.add` → `List.copyOf` | array → `.clone()`.
- **Shallow vs deep:** `List.copyOf` sirf list lock karta hai, andar ke mutable elements nahi. Elements bhi immutable banao.
- **View vs copy:** `unmodifiableList(orig)` = view (orig badle toh dikhta hai), `List.copyOf` = asli copy. `copyOf` mein `null` → NPE.
- **Record:** `final` class + fields + getters + `equals/hashCode/toString`, par **shallow** immutable. Mutable field ho toh compact constructor + accessor mein copy.
- **Badlav chahiye:** `withX()` method jo naya object deta hai, ya Builder (lecture 19).
- **Naye types (`LocalDate`, `Instant`)** use karo, toh copy ki jhanjhat kam.
