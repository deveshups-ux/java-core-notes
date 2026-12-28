# Practice Solutions — Lecture 18 (Wrapper Classes, Autoboxing, `Integer` Cache & POJO)

> 📌 **Score:** 8/8 ✅ (Self-solved by Devesh — verified & minor typo fixed!)

---

## Q1. `Integer` Cache Trap (`==` vs `.equals()`)

```java
Integer a = 100, b = 100;
Integer c = 1000, d = 1000;
System.out.println(a == b);       // true
System.out.println(c == d);       // false
System.out.println(c.equals(d));  // true
```

* **Asli Logic:** Objects par `==` memory ka **address** check karta hai, andar ki value nahi.
  * `a == b` (`true`): Java `-128` se `127` tak ke numbers ko **Integer Cache** mein pehle se bana kar rakhta hai. `100` range mein hai, isliye `a` aur `b` dono ko **ek hi object** ka address mila.
  * `c == d` (`false`): `1000` range se bahar hai, isliye **2 alag-alag Heap objects** bane.
  * `c.equals(d)` (`true`): `.equals()` address nahi, andar ki **asli value** (`1000`) compare karta hai.
* **Rule:** Wrapper objects (`Integer`, `String`) compare karne ke liye hamesha `.equals()` lagao.

---

## Q2. `NullPointerException` Trap (Auto-Unboxing)

```java
Integer marks = null;
int total = marks + 10; // ❌ Runtime Crash: NullPointerException
```

* **Kyun Crash Hua?** `+ 10` karne ke liye Java `marks` ko unbox karta hai (peeche se `marks.intValue()` chalta hai). Jab `marks` hi `null` hai, toh `null.intValue()` chalte hi crash!
* **Fix (Null Check):**
```java
Integer marks = null;
int total = (marks != null ? marks : 0) + 10; // Output: 10
```

---

## Q3. Wrapper Object vs Primitive Comparison (`x == 500`)

```java
Integer x = 500;
System.out.println(x == 500); // Output: true
```

* **Asli Logic:** Left side `Integer` (Object) hai aur right side `500` (`int` Primitive). Jab bhi `==` ke ek taraf Object aur doosri taraf Primitive ho, Java Object ko **auto-unbox** karta hai (`x.intValue() == 500`). Ab value compare hoti hai, address nahi → `true`!
* *(Pro-Tip: Agar `x` `null` hua toh `x == 500` par **`NullPointerException`** aayega! Safe check: `Objects.equals(x, 500)`.)*

---

## Q4. `.equals()` Ka Strict Type Rule (`Long` vs `Integer`)

```java
Long l = 5L;
System.out.println(l.equals(5));   // false
System.out.println(l.equals(5L));  // true
```

* **Asli Logic:** Wrapper classes ka `.equals()` pehle check karta hai ki dono ka **Class/Type 100% same** hai ya nahi, phir value check karta hai.
  * `l.equals(5)` mein `5` bina `L` ke `Integer` ban jaata hai → `Long` vs `Integer` mismatch → `false`!
  * `l.equals(5L)` mein dono `Long` hain aur value `5` hai → `true`.

---

## Q5. `ArrayList` Overloaded `remove()` Trap

```java
List<Integer> list = new ArrayList<>(List.of(5, 10, 15, 2));
list.remove(2);
System.out.println(list); // Output: [5, 10, 2]
```

* **Asli Logic:** `ArrayList` mein `remove()` ke 2 versions hote hain: `remove(int index)` aur `remove(Object o)`.
* `list.remove(2)` mein `2` primitive `int` hai, isliye **`remove(int index)`** chala aur **index 2** (`15`) delete ho gaya!
* **Agar number `2` ko delete karna ho toh:** `list.remove(Integer.valueOf(2));` → Output: **`[5, 10, 15]`**.

---

## Q6. `User` POJO (Optional Fields ke liye Wrapper Class)

```java
class User {
    private int id;
    private String name;
    private Integer phone; // Optional field: null reh sakta hai

    public User() {} // No-arg constructor

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getPhone() { return phone; }
    public void setPhone(Integer phone) { this.phone = phone; }
}

public class Main {
    public static void main(String[] args) {
        User u = new User();
        u.setId(101);
        u.setName("Rahul");
        System.out.println(u.getPhone()); // Output: null
    }
}
```

* **Output & Logic:** `null` aayega! Optional fields ke liye Wrapper use karte hain kyunki `int` default `0` kar deta hai, jabki missing data ko `null` dikhana sahi hai.
* *(Pro-Tip: Real apps mein 10-digit phone number `Integer` ki limit `2,147,483,647` se bada hota hai — isliye production mein `String phone` ya `Long phone` use karte hain!)*

---

## Q7. Performance Trap (Loop mein Wrapper Class)

```java
// ❌ SLOW CODE (1,00,000 extra Heap objects!):
Long total = 0L;
for (int i = 0; i < 100000; i++) total += i;

// ✅ FAST CODE (10x–50x faster, zero extra objects!):
long total = 0L;
for (int i = 0; i < 100000; i++) total += i;
```

* **Slow Kyun Hai?** Har iteration mein `total` pehle **unbox** hota hai, phir addition hota hai, aur phir ek naya `Long` object **autobox** karke banta hai.

---

## Q8. `==` vs `.equals()` Mein Farak (2-Line Summary)

1. `==` primitives (`int`, `double`) ki **asli value** compare karta hai, lekin objects (`Integer`, `String`) ke case mein sirf **memory address** check karta hai.
2. `.equals()` objects ke andar ki **asli value (content)** compare karta hai, aur wrapper classes mein **exact same data type** bhi check karta hai.
