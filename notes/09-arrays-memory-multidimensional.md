# 09. Arrays, Stack vs Heap Memory, 2D / Jagged Arrays & Strings Intro

> 📌 **Is Lecture Mein Kya Hai? (Overview & Action Plan):**  
> Yahan se **Data Structures** ki shuruat hoti hai — **1D Arrays, Stack vs Heap allocation, `.length`**, **2D Arrays (Array of Arrays), Jagged Arrays**, aur **Strings** ka chhota intro diya gaya hai.  
> **Tumhe kya karna hai:** VS Code mein 1D aur 2D array loops se fill aur print (`Arrays.toString`) karke dekho, aur `int[] b = a;` reference copy wale trap ko hamesha yaad rakho!

---

## ⚡ 1-Page Short Notes (Quick Revision)

* **Array Kya Hai:** Fixed-size, homogeneous (same type) **Object** (Heap mein contiguous store hota hai).
* **Stack vs Heap (`int[] arr = new int[5];`):** `arr` reference **Stack** par rehta hai; actual array object + default values (`0`, `0.0`, `false`, `null`) **Heap** mein bante hain.
* **Declaration & Bounds:** `int[] a = new int[5];` ya `int[] c = {10, 20, 30};`. Index `0` se `arr.length - 1` tak; galat index par **`ArrayIndexOutOfBoundsException`**.
* **Iteration:** Index `for` loop (modify/index ke liye), enhanced `for (int x : arr)` (read-only), `Arrays.toString(arr)` (quick print).
* **2D & Jagged Arrays:** Java mein 2D array = **"Array of Arrays"** (outer array mein row references pade hote hain). Har row alag length ki ho sakti hai (**Jagged Array:** `int[][] j = new int[3][];`).
* **Strings Teaser:** `String` primitive nahi, **Immutable Object** hai (`java.lang.String`).
* **Top 5 Traps:**
  * `System.out.println(arr)` prints **`[I@hashcode`** — fix: `Arrays.toString(arr)` (2D: `Arrays.deepToString(m)`).
  * **`arr.length`** (property, no `()`) vs **`str.length()`** (method) vs **`list.size()`** (method).
  * `int[] b = a;` copy nahi banata — dono same Heap array ko point karte hain (`Arrays.copyOf(a, a.length)` use karo).
  * `for (int x : arr) { x = 10; }` se original array change **nahi** hota!
  * Jagged array mein row allocate kiye bina `j[0][0]` access karne par `NullPointerException` aata hai.

---

## 1. Arrays Kya Hain? (Memory Model: Stack vs Heap)

**Array** = Same data type (`homogeneous`) ki values ka **fixed-size** container, jo memory mein **contiguous (lagatar)** store hota hai.

> 📌 **Important Fact:** Java mein array **Primitive nahi, ek Object hai!** Isliye ye hamesha **Heap Memory** mein banta hai.

```text
         STACK                              HEAP
  ┌──────────────────┐             ┌───┬───┬───┬───┬───┐
  │ arr = 0x104A     │ ──────────▶ │ 0 │ 0 │ 0 │ 0 │ 0 │  (new int[5])
  └──────────────────┘             └───┴───┴───┴───┴───┘
   (Reference Variable)              0   1   2   3   4   (Indexes)
```

* `int[] arr = new int[5];`
  * **`arr`** (Reference variable) $\rightarrow$ **Stack** mein banta hai aur Heap ka address rakhta hai.
  * **`new int[5]`** (Actual Array Object) $\rightarrow$ **Heap** mein banta hai aur saare elements ko **default values** (`0` for `int`, `0.0` for `double`, `false` for `boolean`, `null` for Objects/Strings) mil jaati hain.

---

## 2. Array Declaration, Indexing & `.length`

### Declaration Ways:
```java
int[] a = new int[5];           // ✅ Preferred Java style (default all 0)
int b[] = new int[5];           // C-style (valid, par kam use karte hain)
int[] c = {10, 20, 30, 40};     // Declaration + Initialization ek saath (size = 4)
```

### Indexing & Bounds:
* Index **`0`** se start hota hai aur **`arr.length - 1`** par khatam hota hai.
* **`arr.length`** ek **property (`final` field)** hai, method nahi (brackets `()` nahi lagte!).
* Agar valid range se bahar access kiya (e.g., `arr[5]` ya `arr[-1]` on size 5):  
  $\rightarrow$ Runtime Crash: **`ArrayIndexOutOfBoundsException`**!

---

## 3. Iterating & Printing Arrays

```java
import java.util.Arrays;

public class ArrayDemo {
    public static void main(String[] args) {
        int[] arr = {10, 20, 30};

        // 1. Standard for loop (Index chahiye ya modify karna ho)
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " ");
        }

        // 2. Enhanced for-each loop (Sirf read karna ho)
        for (int num : arr) {
            System.out.print(num + " ");
        }

        // 3. Direct Print (Quick Debug)
        System.out.println(Arrays.toString(arr)); // [10, 20, 30]
    }
}
```

---

## 4. Multi-Dimensional (2D / 3D) & Jagged Arrays

### Conceptual vs Logical (Real Heap) Representation
Paper par hum 2D array ko ek **Grid / Matrix** (`3 x 4`) maante hain, lekin Java Heap mein true contiguous 2D grid nahi banata — Java mein **2D Array = "Array of Arrays"**:

```text
  STACK                    HEAP (Outer Array)          HEAP (Inner 1D Arrays)
  matrix ──▶ [ ref0 | ref1 | ref2 ]
                │      │      └──────▶ [ 0, 0 ]        (length 2 - Jagged!)
                │      └─────────────▶ [ 0, 0, 0, 0 ]  (length 4)
                └────────────────────▶ [ 0, 0, 0 ]     (length 3)
```

### A. Regular 2D Array:
```java
int[][] matrix = {
    {1, 2, 3},
    {4, 5, 6}
};

for (int i = 0; i < matrix.length; i++) {              // matrix.length = Rows (2)
    for (int j = 0; j < matrix[i].length; j++) {       // matrix[i].length = Cols (3)
        System.out.print(matrix[i][j] + " ");
    }
    System.out.println();
}
```

### B. Jagged Array (Different Length 2D Arrays):
Kyunki har row ek alag 1D array hai, isliye har row ki length **alag-alag** ho sakti hai:
```java
int[][] jagged = new int[3][]; // Sirf rows fix ki, columns nahi!
jagged[0] = new int[2];        // Row 0 -> 2 cols
jagged[1] = new int[4];        // Row 1 -> 4 cols
jagged[2] = new int[1];        // Row 2 -> 1 col
```
*(Isi tarah **3D Array** `int[][][] cube = new int[2][3][4];` matlab array of 2D arrays).*

---

## 5. Introduction to Strings (Teaser)

* **`String`** koi primitive data type nahi hai — ye `java.lang` package ki ek **Class (Object)** hai!
* Internally ek String characters/bytes ka array wrap karke rakhti hai aur **Immutable** hoti hai (change nahi ki ja sakti).
* Double quotes mein likhte hain: `String name = "Devesh";` (Detail next lectures mein!).

---

## 6. Developer Kahan Confuse Hote Hain? (Gatekeeper vs Runtime Traps)

* **Gatekeeper (`javac`):** Array syntax, type aur `.length` vs `.length()` compile time par check karta hai.
* **Runtime Trap:** Reference aliasing, `for-each` copy behavior, aur uninitialized jagged rows runtime par unexpected output ya crash laate hain.

### ⚠️ Trap 1: `System.out.println(arr);` Prints `[I@1dbd16a6`! (Runtime Output Trap)
* **Kya hota hai:** JS mein `console.log(arr)` poora array print karta hai, par Java mein array ek Object hai aur isne `Object.toString()` override nahi kiya hai.
* **Nateeja:** Gatekeeper pass kar deta hai, par runtime par elements ki jagah class type (`[I` = 1D `int` array) + memory hashcode print hota hai!
```java
int[] arr = {10, 20, 30};
System.out.println(arr);                  // ❌ Output: [I@1dbd16a6
System.out.println(Arrays.toString(arr)); // ✅ Output: [10, 20, 30]
```
* **Fix:** 1D ke liye **`Arrays.toString(arr)`** aur 2D ke liye **`Arrays.deepToString(matrix)`** use karo.

### ⚠️ Trap 2: `.length` vs `.length()` vs `.size()` (Gatekeeper Trap)
* **Kya hota hai:** Array mein `length` ek **`final` property** hai (no `()`), `String` mein `length()` ek **method** hai, aur `ArrayList` mein `size()` ek **method** hai.
* **Nateeja:** `arr.length()` ya `str.length` likhne par Gatekeeper turant compile error dekar rok deta hai!
* **Fix:** Yaad rakho: Array = `arr.length`, String = `str.length()`, ArrayList = `list.size()`.

### ⚠️ Trap 3: `int[] b = a;` Karne Se Naya Array Nahi Banta! (Runtime Reference Trap)
* **Kya hota hai:** `int[] b = a;` likhne par Heap mein naya array allocate **nahi** hota — sirf Stack par rakha Heap address copy hota hai!
* **Nateeja:** Dono `a` aur `b` ek hi Heap array ko point karte hain, to `b[0]` badalne par `a[0]` bhi silently badal jaata hai!
```java
int[] a = {1, 2, 3};
int[] b = a;              // ❌ Sirf reference copy hua!
b[0] = 99;
System.out.println(a[0]); // Output: 99 !!
```
* **Fix:** Asli alag copy banane ke liye **`Arrays.copyOf(a, a.length)`** ya **`a.clone()`** use karo.

### ⚠️ Trap 4: Enhanced `for-each` Loop Se Array Modify Nahi Hota! (Runtime Logic Trap)
* **Kya hota hai:** `for (int x : arr)` loop mein variable `x` array ke har element ki sirf ek **local copy** leta hai, actual Heap slot ka reference nahi!
* **Nateeja:** Loop chalne ke baad bhi original array `arr` bilkul unchanged rehta hai!
```java
for (int x : arr) {
    x = x * 2; // ❌ Sirf local copy 'x' badli, original 'arr' wahi raha!
}
```
* **Fix:** Array ke elements modify karne ke liye hamesha index wala **`for (int i = 0; i < arr.length; i++)`** use karo.

### ⚠️ Trap 5: Jagged Array Mein Uninitialized Row Access (Runtime Crash Trap)
* **Kya hota hai:** `int[][] j = new int[3][];` likhne se sirf outer array banta hai jiske andar teeno row slots **`null`** hote hain.
* **Nateeja:** Gatekeeper pass kar deta hai, par runtime par `j[0][0] = 5;` chalate hi **`NullPointerException`** crash aa jaata hai!
```java
int[][] j = new int[3][];
// j[0][0] = 5;           // ❌ Runtime Crash: j[0] abhi null hai!
j[0] = new int[2];        // ✅ Pehle inner array allocate karo
j[0][0] = 5;
```
* **Fix:** Jagged array use karne se pehle har row `j[i] = new int[cols];` ko allocate karo.

---

## 7. Most Important Interview Questions (Interviewer Puche To Aise Bolna Hai)

### Q1. Are arrays primitive types or objects in Java, and where are they stored?
* **Interviewer ko aise answer dena hai:**  
  > *"In Java, arrays are **objects** (even arrays of primitives like `int[]`), so they are dynamically allocated in **Heap memory**. The array reference variable resides on the Stack (if local), pointing to the contiguous memory block on the Heap."*

---

### Q2. How are 2D arrays stored in Java, and what is a Jagged Array?
* **Interviewer ko aise answer dena hai:**  
  > *"Java does not have true rectangular multi-dimensional arrays in memory; a 2D array is actually an **array of arrays**—an outer array holding references to separate 1D arrays on the Heap. Because each inner 1D array is independent, rows can have different column lengths, which is called a **Jagged Array**."*

---

### Q3. What is the difference between `arr.length` and `str.length()`?
* **Interviewer ko aise answer dena hai:**  
  > *"`arr.length` is a **`final` instance variable (property)** on array objects that holds the fixed capacity of the array, whereas `str.length()` is a **method** of the `String` class that returns the number of characters in the string."*

---

### Q4. Can you resize an array after creating it? What if you need dynamic sizing?
* **Interviewer ko aise answer dena hai:**  
  > *"No, standard arrays in Java have a **fixed size** once allocated. If we need more space, we have to create a new larger array and copy elements (e.g., `Arrays.copyOf`), or better yet, use **`ArrayList`** from the Collections Framework, which handles dynamic resizing automatically."*

---

### Q5. Why does `System.out.println(arr)` print `[I@...` instead of array values?
* **Interviewer ko aise answer dena hai:**  
  > *"Because Java arrays inherit `Object.toString()` without overriding it. `[I` represents a 1D `int` array class descriptor followed by its hex hashcode. To print the actual contents, we use `Arrays.toString(arr)` for 1D arrays or `Arrays.deepToString(arr)` for multi-dimensional arrays."*
