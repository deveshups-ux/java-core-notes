# 14. Object Memory mein Kitna Leta Hai, Pass-by-Value aur Shallow vs Deep Copy
 
> **Bhai, pehle yeh sun:**
> Is lecture mein 3 cheezein hain aur teeno ek doosre se judi hain:
> 1. Object RAM mein **kitni jagah** leta hai?
> 2. Object ko method mein bhejte hain toh **kya jaata hai**?
> 3. Object ki **copy** banani ho toh kaise?
>
> Dusra aur teesra topic **interview ke favourite** hain. Jahan `⚠️ RUK, YAHAN GALTI HOTI HAI` dikhe, wahan ruk ke padhna.
 
---
 
## 🗺️ Raasta (kahani ek line mein)
 
```
Lecture 12-13: object Heap mein bana, s1 us tak pahunchne ka remote hai
        ↓
Sawaal 1: yeh object Heap mein kitni jagah leta hai?     → Object Size
        ↓
Sawaal 2: remote (s1) ko method mein bhejo toh kya jaata? → Pass-by-Value
        ↓
Sawaal 3: object ki alag copy chahiye toh?                → Shallow vs Deep Copy
```
 
---
 
## 1. Object RAM mein kitni jagah leta hai?
 
Tumne socha hoga: `Student` mein 4 fields hain toh bas unka size. Par Java object ke saath **kuch extra** bhi rakhta hai.
 
Ek object ke **3 hisse** hote hain (64-bit HotSpot JVM mein, jo normal laptop par chalta hai):
 
```
┌──────────────────────┬────────────────────┬───────────────────┐
│ 1. Header (~12 B)    │ 2. Fields          │ 3. Padding        │
│  - Mark Word (8 B)   │  int=4B, long=8B,  │  total ko 8 ke    │
│  - Klass Ptr (4 B)   │  boolean=1B,       │  multiple tak     │
│                      │  object ref = 4B   │  round up karo    │
└──────────────────────┴────────────────────┴───────────────────┘
```
 
1. **Header (~12 bytes):** Java ka apna "ID card" har object par. Isme hashcode, GC ki info, lock, aur "yeh object kis class ka hai" ka pointer hota hai.
2. **Fields:** Primitive apni size ka (`int`=4, `long`=8, `byte`=1, `boolean`=1). Koi bhi object variable (jaise `String name`) sirf **4 bytes ka reference** leta hai, kyunki asli `String` Heap mein alag jagah rehti hai.
3. **Padding:** CPU ko memory 8-byte ke blocks mein pasand hai. Toh total size ko **8 ke multiple** (8, 16, 24, 32...) tak round up kiya jaata hai.
 
### Teen examples (khud calculate karna seekho)
 
**Example 1:**
```java
class Student { String name; int age; int rollNo; String college; }
```
`12 (header) + 4 (name ref) + 4 + 4 + 4 (college ref) = 28` → 8 ka multiple banane ke liye `+4` → **32 bytes**
 
**Example 2:**
```java
class Person { byte age; }
```
`12 + 1 = 13` → `+3` padding → **16 bytes**
 
**Example 3 (sabse mazedaar):**
```java
class Empty { }
```
`12 + 0 = 12` → `+4` padding → **16 bytes**. Khali class ka object bhi **0 byte nahi** hota.
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI:**
> 1. "Khali class ka size 0" nahi hota, kam se kam **16 bytes**.
> 2. `String name` ka size "string ki lambai" nahi hota. Object ke andar sirf **4 bytes ka reference** hota hai. Asli String alag object hai Heap mein.
> 3. Yeh numbers **64-bit HotSpot JVM** (compressed pointers on, jo default hai) ke liye hain. Alag JVM ya settings par thoda farak ho sakta hai. Interview mein bolna: *"approximately, 64-bit HotSpot ke hisaab se"*.
 
**Ab sawaal aaya:** theek hai, object Heap mein hai aur `s1` uska remote hai. Ab agar yeh remote kisi method ko do toh kya hota hai?
 
---
 
## 2. Pass-by-Value: Java mein method ko kya jaata hai?
 
Pehle do shabd samjho:
 
| | Matlab |
|---|---|
| **Call by Value** | Variable ki **copy** method ko jaati hai. Method ke andar copy badalne se original nahi badalta. |
| **Call by Reference** | Original variable ka **khud ka slot** share hota hai. Method ke andar variable ko kuch bhi assign karo, bahar wala bhi badal jaata hai (jaise C++ ka `&`). |
 
> **Java mein hamesha, 100%, Call by Value hota hai. Kabhi Call by Reference nahi.**
 
Yeh sunke confusion hota hai kyunki objects ke case mein kuch cheezein "bahar badli hui" dikhti hain. Ek-ek karke dekhte hain.
 
### Case 1: Primitive (`int`)
 
```java
static void addTen(int x, int y) {
    x = x + 10;
    y = y + 10;
}
 
public static void main(String[] args) {
    int a = 4, b = 5;
    addTen(a, b);
    System.out.println(a + " " + b);   // 4 5  (change nahi hua)
}
```
`x` aur `y` `a`, `b` ki **copy** hain. Copy badli, original safe.
 
### Case 2: Object (yahan sab confuse hote hain)
 
```java
class Point {
    int x, y;
    Point(int x, int y) { this.x = x; this.y = y; }
}
 
static void change(Point p) {
    p.x = p.x + 10;          // (1) field badla
    p = new Point(100, 200); // (2) p ko naya object de diya
}
 
public static void main(String[] args) {
    Point p1 = new Point(4, 5);
    change(p1);
    System.out.println(p1.x + " " + p1.y);   // 14 5
}
```
 
**Output `14 5` kyun aaya? Stack-Heap picture dekho:**
 
```
Step 0: main mein p1 bana
  STACK                          HEAP
  p1 = 0x4A10  ───────────────▶  Point { x=4, y=5 }  (0x4A10)
 
Step 1: change(p1) bulaya. p1 ke ADDRESS ki COPY p mein gayi
  p1 = 0x4A10  ───────────────▶  Point { x=4, y=5 }
  p  = 0x4A10  ───────────────▶  (wahi same object)
 
Step 2: p.x = p.x + 10;   → p us address par gaya, object ka x badal diya
  p1 = 0x4A10  ───────────────▶  Point { x=14, y=5 }   ✅ bahar bhi dikhega
  p  = 0x4A10  ───────────────▶
 
Step 3: p = new Point(100, 200);  → sirf p (copy) ko naya address mila
  p1 = 0x4A10  ───────────────▶  Point { x=14, y=5 }   (p1 abhi bhi yahin)
  p  = 0x99F0  ───────────────▶  Point { x=100, y=200 } (sirf method ke andar)
```
 
**Yaad rakhne ka formula:**
 
| Method ke andar tum kya karte ho | Bahar dikhta hai? | Kyun? |
|---|---|---|
| `p.x = ...` (object ke **andar** ka field badla) | ✅ Haan | Dono remote (original aur copy) same object ko point kar rahe hain |
| `p = new Point(...)` (**remote ko hi** kisi aur object par laga diya) | ❌ Nahi | Sirf copy badli, original remote wahin hai |
 
Isko TV aur remote se samjho: tumne apne remote ki **photocopy** kisi dost ko di. Dost us photocopy se TV ka volume badhaye toh tumhe bhi TV mein badla dikhega (same TV hai). Par dost apni photocopy ko kisi aur TV par laga de toh tumhara remote ab bhi purani TV hi chalaega.
 
### Proof ki Java Call by Reference nahi hai: swap trick
 
Agar Java Call by Reference hota toh `swap` kaam karta:
 
```java
static void swap(Point a, Point b) {
    Point temp = a;
    a = b;
    b = temp;
}
 
Point p1 = new Point(1, 1);
Point p2 = new Point(2, 2);
swap(p1, p2);
System.out.println(p1.x + " " + p2.x);   // 1 2  (swap nahi hua!)
```
`a` aur `b` `p1`, `p2` ke addresses ki **copies** hain. Copies swap hui, `p1` aur `p2` apni jagah.
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (Interview ki sabse bhaari galti):**
> "Method ke andar object ka field badla aur bahar dikha, toh Java objects ke liye Call by Reference hai."
> **Galat!** Sahi jawab: *"Java hamesha pass-by-value hai. Objects ke case mein **reference ki value (address) ki copy** pass hoti hai."*
> Test: Agar remote ko method ke andar reassign karne se bahar badal jaaye toh hi Call by Reference hota. Java mein nahi badalta.
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (swap):**
> Java mein do object variables ko kisi helper method se swap nahi kar sakte. Swap karna ho toh main method ke andar hi temp variable se karo.
 
### Lecture 12 se connect karo
Lecture 12 mein `Car c2 = c1;` wala trap yaad hai? Wahan bhi sirf **address copy** hua tha. Method ko pass karna bhi bilkul wahi cheez hai: `change(p1)` karna ek tarah se `Point p = p1;` likhna hi hai.
 
**Ab sawaal aaya:** agar mujhe method ke andar original object ko bacha ke rakhna hai, ya ek bilkul alag copy chahiye, toh kya karun? Yehi aata hai agle section mein.
 
---
 
## 3. Copy ke 3 tareeke: Reference, Shallow, Deep
 
Pehle ek chhota setup. `Student` ke andar ek `Address` object bhi hai:
 
```java
class Address {
    String city;
    Address(String city) { this.city = city; }
}
 
class Student {
    String name;
    Address addr;
    Student(String name, Address addr) { this.name = name; this.addr = addr; }
}
```
 
Memory mein `s1` aise dikhta hai:
```
 s1 ──▶ Student { name ──▶ "Ram",  addr ──▶ Address { city = "Ayodhya" } }
```
Dhyan do: `Student` ke andar `Address` poora nahi hai, sirf uska **remote** (reference) hai.
 
### Tareeka 1: Reference Copy (`s2 = s1`)
```java
Student s2 = s1;
```
**Koi naya object nahi bana.** Ek TV, do remote. (Lecture 12 ka trap.)
 
### Tareeka 2: Shallow Copy (upar-upar ki copy)
Naya `Student` object banaya, par andar ke `Address` ka sirf **remote copy** kiya:
 
```java
Student shallowCopy() {
    return new Student(this.name, this.addr);   // addr ka reference wahi
}
```
```
 s1 ──▶ Student { name ──▶ "Ram", addr ─┐
                                        ├──▶ Address { city = "Ayodhya" }   ← EK hi Address
 s2 ──▶ Student { name ──▶ "Ram", addr ─┘
```
Ab agar:
```java
Student s2 = s1.shallowCopy();
s2.addr.city = "Delhi";
System.out.println(s1.addr.city);   // Delhi !!! (s1 ka bhi badal gaya)
```
**Kyun?** Dono Students ka `addr` remote **ek hi Address** par laga hai.
 
### Tareeka 3: Deep Copy (poori, andar tak copy)
Andar ka `Address` bhi **naya** banaya:
 
```java
Student deepCopy() {
    return new Student(this.name, new Address(this.addr.city));   // naya Address
}
```
```
 s1 ──▶ Student { name ──▶ "Ram", addr ──▶ Address { city = "Ayodhya" } }
 s2 ──▶ Student { name ──▶ "Ram", addr ──▶ Address { city = "Ayodhya" } }   ← alag Address
```
Ab `s2.addr.city = "Delhi";` karne par `s1.addr.city` `"Ayodhya"` hi rahega. Dono 100% independent.
 
### Teeno ka comparison
 
| Copy | Outer object naya? | Andar ka `Address` naya? | Risk |
|---|---|---|---|
| **Reference** (`s2 = s1`) | ❌ | ❌ | Kuch bhi badlo, dono mein dikhega |
| **Shallow** | ✅ | ❌ (shared) | Andar ka object badlo toh dono mein dikhega |
| **Deep** | ✅ | ✅ | Koi side-effect nahi |
 
**Chhoti si baat:** `String` ko deep copy karne ki zaroorat nahi, kyunki String **immutable** hai (bana ke badal nahi sakte). `s2.name = "Amit"` karne par sirf `s2` ka remote naye String par jaata hai, `s1` ka `"Ram"` hi rehta hai. Problem sirf **mutable nested objects** (jaise `Address`, arrays, ArrayList) mein aati hai.
 
### Tumhare JavaScript wale experience se connect
JS mein `const b = {...a}` ya `Object.assign({}, a)` bhi **shallow copy** hi hai. Nested object tab bhi shared rehta hai. Wahi concept hai, bas Java mein yeh zyada saaf dikhta hai.
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (`clone()`):**
> Java ka `Object.clone()` by default **Shallow Copy** banata hai. Primitive fields copy hote hain, nested objects ka sirf reference. Isko Deep Copy mat samajhna.
> Deep copy chahiye toh ya `clone()` ko override karke nested objects ko manually clone karo, ya (zyada aasaan) **Copy Constructor** likho (lecture 13 ka concept):
> ```java
> Student(Student other) {                          // deep copy constructor
>     this.name = other.name;
>     this.addr = new Address(other.addr.city);
> }
> Student s2 = new Student(s1);
> ```
 
> ⚠️ **RUK, YAHAN GALTI HOTI HAI (arrays):**
> `int[] b = a.clone();` primitives ke liye theek hai (independent copy). Par **object ke array** par `clone()` shallow hai: array naya, par andar ke objects wahi.
 
---
 
## 4. Interview mein aise bolna
 
**Q1. Java Pass-by-Value hai ya Pass-by-Reference?**
> Java hamesha strictly pass-by-value hai. Primitives ki value ki copy jaati hai. Objects ke case mein reference (address) ki value ki copy jaati hai. Isliye method ke andar object ke fields badalna caller ko dikhta hai, par parameter ko reassign karna caller ke original reference ko nahi badalta.
 
**Q2. `swap(a, b)` Java mein objects ke liye kyun kaam nahi karta?**
> Kyunki `a` aur `b` caller ke references ki copies hain. Unko swap karne se sirf local copies swap hoti hain. Caller ke original references wahi objects ko point karte rehte hain.
 
**Q3. Shallow Copy aur Deep Copy mein farak?**
> Shallow copy mein naya outer object banta hai aur primitive fields copy hote hain, par nested mutable objects ka sirf reference copy hota hai, toh woh dono copies mein shared rehte hain. Deep copy mein nested objects ki bhi alag copies banti hain, toh dono ke beech koi shared mutable state nahi hoti.
 
**Q4. Khali object JVM mein kitni memory leta hai?**
> 64-bit HotSpot JVM (compressed OOPs ke saath) par 16 bytes: 12 bytes ka header (8 bytes mark word + 4 bytes klass pointer) aur 8-byte alignment ke liye 4 bytes padding.
 
**Q5. `Object.clone()` shallow ya deep copy karta hai?**
> By default field-by-field shallow copy. Primitives copy hote hain, nested object references shared rehte hain. Deep copy ke liye `clone()` override karna padta hai ya copy constructor use karna chahiye.
 
---
 
## 5. Khud karke dekho (practice)
 
**Q1. Size nikalo (64-bit, compressed OOPs):**
```java
class A { int x; long y; }
class B { boolean flag; String s; }
```
 
**Q2. Output batao aur Stack-Heap diagram banao:**
```java
static void f(Point p) {
    p.x = 50;
    p = new Point(7, 7);
    p.x = 99;
}
Point p1 = new Point(1, 2);
f(p1);
System.out.println(p1.x + " " + p1.y);
```
 
**Q3.** `int a = 5; modify(a);` mein `static void modify(int n) { n = 100; }` chalane ke baad `a` kitna hoga aur kyun?
 
**Q4. Output batao:**
```java
Student s1 = new Student("Ram", new Address("Ayodhya"));
Student s2 = s1.shallowCopy();
s2.name = "Amit";
s2.addr.city = "Delhi";
System.out.println(s1.name + " " + s1.addr.city);
```
(Hint: `name` aur `addr` mein se kaunsa shared hai aur kaunsa nahi? String immutable hai.)
 
**Q5.** Upar wale Q4 ko `deepCopy()` se chalaoge toh output kya aayega?
 
**Q6.** "Java Call by Reference hai, kyunki object ke fields method ke andar badal jaate hain." Isko 2 line mein galat prove karo.
 
---
 
## ⚡ 1-Page Revision
 
- **Object size** = Header (~12B) + Fields + Padding (total **8 ka multiple**). Object ref = 4B. **Khali object = 16B.**
- Calculation: `Student {String, int, int, String}` = 12+16 = 28 → **32B**. `Person {byte}` = 13 → **16B**.
- **Java hamesha Pass-by-Value.** Primitive → value ki copy. Object → **address ki copy**.
- Method ke andar `p.field = ...` → **bahar dikhega**. `p = new ...` → **bahar nahi dikhega**.
- `swap(a, b)` objects ke liye kaam nahi karta (copies swap hoti hain).
- **Reference copy** `s2 = s1` → naya object nahi. **Shallow** → outer naya, nested shared. **Deep** → sab naya.
- `String` immutable hai, uska deep copy zaroori nahi. Problem **mutable nested** (Address, array, ArrayList) mein.
- `Object.clone()` = **shallow** by default. Deep ke liye **copy constructor**.
- JS ka `{...obj}` bhi shallow copy hai.
- **Agla topic (lecture 15):** `static`, `final` aur blocks. Wahan `static` ka asli matlab (lecture 11 ke notice board wala) puri tarah clear hoga.
 
