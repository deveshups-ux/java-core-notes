# Java Core Notes

Concise, high-yield engineering notes on Core Java internals, JVM architecture, memory representation, and language mechanics — documented in Roman Hinglish for rapid revision and interview preparation.

---

## Daily 3-Minute Sprint revision (`daily-revision/`)

| Range | Sheet | Purpose | Link |
| :-: | :--- | :--- | :--- |
| 01–15 | **Daily 3-Minute Visual Sprint (L01–L15)** | Complete story-flow sprint, traps & 10-sec recall for Lectures 01–15 | [01-15-daily-sprint.md](./daily-revision/01-15-daily-sprint.md) |

---

## Deep Revision & Interview Guides (`revision-guides/`)

| Range | Guide | Focus | Link |
| :-: | :--- | :--- | :--- |
| 01–05 | **Engine, Memory & Type Rules Guide** | 4 Mindset Lenses, WH breakdown, Interview Radar & Cross-Questions | [01-05-engine-memory-types-interview-guide.md](./revision-guides/01-05-engine-memory-types-interview-guide.md) |
| 06–10 | **Operators, Flow & Array Internals Guide** | `tableswitch`, `>>>`, Cache Locality, 4 Lenses & Knockout Q&A | [06-10-operators-flow-arrays-interview-guide.md](./revision-guides/06-10-operators-flow-arrays-interview-guide.md) |
| 11–15 | **Methods, Recursion & OOPs Core Guide** | Call stack, 16B objects, `this(...)`, Pass-by-Value proof, Shallow/Deep, `static`/`final` | [11-15-methods-recursion-oops-interview-guide.md](./revision-guides/11-15-methods-recursion-oops-interview-guide.md) |

---

## Quick-Revision Maps

| Range | Module | Format | Link |
| :-: | :--- | :--- | :--- |
| 01–10 | **Core Java Foundations Master Notes** | Connected story-flow revision, traps, forward bridges & 20 Interview Q&A | [01-10-core-java-foundations-map.md](./cheatsheets/01-10-core-java-foundations-map.md) |
| All | **Java Syntax Master Pattern & Decoder** | 6-slot formula, 3-step decoder, complete modifier matrix, `<T>` & `throws` | [java-syntax-master-pattern.md](./cheatsheets/java-syntax-master-pattern.md) |

---

## Live Code Examples (`examples/`)

| File | Covers | Purpose | Link |
| :--- | :--- | :--- | :--- |
| `Main.java` | L01–L18 | All-in-one visual syntax identifier (`interface`, `abstract class`, `class`, constructors, methods, `static`/`override`/`overload`, POJO getters/setters) | [Main.java](./examples/Main.java) |

---

## Self-Practice Solutions (`practice/`)

| # | Topic | Questions | Link |
| :-: | :--- | :--- | :--- |
| 17 | **Abstraction, Interfaces & Polymorphism** | Q1–Q8 (Shape array, Payable remote, Variable hiding, Mukhauta rule, weaker access) | [17-abstraction-polymorphism-practice.md](./practice/17-abstraction-polymorphism-practice.md) |
| 18 | **Wrapper Classes, Autoboxing & POJO** | Q1–Q8 (`Integer` cache, unboxing NPE, `Long.equals(5)`, `remove(2)` trap, loop speed) | [18-wrapper-classes-autoboxing-practice.md](./practice/18-wrapper-classes-autoboxing-practice.md) |
| 19 | **Nested Classes (Static, Inner, Local, Anonymous)** | Q1–Q7 (`out.new Inner()`, `Pizza.Builder`, effectively final, `Calc`, 4 `.class` files) | [19-nested-classes-practice.md](./practice/19-nested-classes-practice.md) |

---

## Interview Q&A (`interview/`)

| # | Topic | Questions | Link |
| :-: | :--- | :--- | :--- |
| 19 | **Nested Classes (Static, Inner, Local, Anonymous)** | Q1–Q6 (Ghar/Bedroom, photocopy final, 10MB leak, `this` in Lambda vs Anon, Java 16+) | [19-nested-classes-interview.md](./interview/19-nested-classes-interview.md) |

---

## Contents

| # | Topic | Key Concepts | Notes |
| :-: | :--- | :--- | :--- |
| 01 | **Java Architecture & JVM** | WORA, Bytecode, JDK vs JRE vs JVM, Interpreter vs JIT | [01-intro-to-java.md](./notes/01-intro-to-java.md) |
| 02 | **Execution Pipeline & Editions** | `javac` / `java` flow, `main` anatomy, JSE vs JEE vs JME | [02-first-program-editions-jvm.md](./notes/02-first-program-editions-jvm.md) |
| 03 | **Variables, Data Types & Literals** | Identifiers, 8 primitives, fixed sizes, Unicode `char` | [03-variables-datatypes-keywords.md](./notes/03-variables-datatypes-keywords.md) |
| 04 | **Number & Floating-Point Internals** | MSB/LSB, 2's complement, IEEE 754, `0.1 + 0.2 != 0.3` | [04-number-representation-floating-point.md](./notes/04-number-representation-floating-point.md) |
| 05 | **Type Conversion & Promotion** | Widening vs Narrowing, truncation, expression promotion, `+=` cast | [05-type-conversion-casting-promotion.md](./notes/05-type-conversion-casting-promotion.md) |
| 06 | **Operators in Java** | Arithmetic, short-circuit `&&`/`\|\|`, bitwise `& \| ^ ~`, `<< >> >>>` | [06-operators-in-java.md](./notes/06-operators-in-java.md) |
| 07 | **Control Flow & `switch` Internals** | Conditionals, `tableswitch` vs `lookupswitch`, fall-through, Java 14+ `->` | [07-control-flow-conditionals-switch.md](./notes/07-control-flow-conditionals-switch.md) |
| 08 | **Loops, Jump Statements & Scope** | `while` / `do-while` / `for`, labeled `break`/`continue`, block scope | [08-loops-jump-statements-labels.md](./notes/08-loops-jump-statements-labels.md) |
| 09 | **Arrays, Memory Model & 2D / Jagged Arrays** | Stack vs Heap, `.length`, `Arrays.toString`, jagged arrays, String intro | [09-arrays-memory-multidimensional.md](./notes/09-arrays-memory-multidimensional.md) |
| 10 | **Array Internals & Random Access $O(1)$** | Base address math, `boolean[]` size, 2D hops, `String[]` references, cache locality | [10-array-internals-random-access.md](./notes/10-array-internals-random-access.md) |
| 11 | **Methods, Overloading, Chaining & Recursion** | 4 method types, compile-time polymorphism, call stack frames, recursion traps | [11-methods-overloading-chaining-recursion.md](./notes/11-methods-overloading-chaining-recursion.md) |
| 12 | **OOPs Intro: Classes, Objects & Runtime Memory** | Procedural vs OOP, blueprint vs instance, `new` Heap allocation, `Main` class | [12-oops-classes-objects-basics.md](./notes/12-oops-classes-objects-basics.md) |
| 13 | **Constructors, `this` & Chaining** | Default vs parameterized, constructor overloading, `this(...)` chaining rules | [13-constructors-this-chaining.md](./notes/13-constructors-this-chaining.md) |
| 14 | **Object Size, Pass-by-Value & Copy** | Header + padding, strictly pass-by-value proof, shallow vs deep copy | [14-object-size-call-by-value-copy.md](./notes/14-object-size-call-by-value-copy.md) |
| 15 | **`static` & `final`, Static Blocks & `args`** | Class-level memory, `static` rules, `final` 3 uses, `String[] args` | [15-static-final-blocks-args.md](./notes/15-static-final-blocks-args.md) |
| 16 | **Encapsulation, Modifiers, Packages & Inheritance** | Data hiding, 4 access modifiers, Diamond problem, `super(...)` | [16-encapsulation-modifiers-packages-inheritance.md](./notes/16-encapsulation-modifiers-packages-inheritance.md) |
| 17 | **Abstraction, Interfaces & Polymorphism** | Abstract class vs Interface, overloading vs overriding, `static`/`final` hiding | [17-abstraction-interfaces-polymorphism.md](./notes/17-abstraction-interfaces-polymorphism.md) |
| 18 | **Wrapper Classes, Autoboxing, `Integer` Cache & POJO** | 1 public class rule, boxing/unboxing NPE, `==` vs `.equals()`, `-128..127` cache, POJOs | [18-wrapper-classes-autoboxing-integer-cache-pojo.md](./notes/18-wrapper-classes-autoboxing-integer-cache-pojo.md) |
| 19 | **Nested Classes: Static, Inner, Local & Anonymous** | `Outer.this` memory link, effectively final rule, Java 16+ static, Builder use case | [19-nested-inner-local-anonymous-classes.md](./notes/19-nested-inner-local-anonymous-classes.md) |
| 20 | **Standard I/O, Streams, `BufferedReader` & `Scanner`** | `System.out.println()` anatomy, byte vs char streams, `nextLine()` trap, speed | [20-standard-io-streams-bufferedreader-scanner.md](./notes/20-standard-io-streams-bufferedreader-scanner.md) |
| 21 | **Immutable Classes & Defensive Copying** | 5 golden rules, `final` class + fields, shallow vs deep copy, `List.copyOf()`, `record` | [21-immutable-classes-defensive-copy.md](./notes/21-immutable-classes-defensive-copy.md) |
| 22 | **`Object` Class (`equals`, `hashCode`, `toString`)** | Root class, `equals`/`hashCode` contract, `HashMap` buckets, `clone()`, `wait`/`notify`, `finalize()` | [22-object-class-equals-hashcode-tostring.md](./notes/22-object-class-equals-hashcode-tostring.md) |

---

## Note Structure

Each module follows a consistent layout:
1. **Overview & Action Plan** — 3–4 line summary at the top explaining what is covered and what to focus on.
2. **1-Page Short Notes** — ultra-crisp 60-second revision right below the overview.
3. **Core Concepts & Internals** — diagrams, memory/execution models, and minimal code snippets.
4. **Common Pitfalls & Traps** — compiler vs. runtime surprises, overflow edge cases, and JS/C++ transition gotchas.
5. **Interview Q&A** — concise, interview-ready explanations for high-frequency Core Java questions.

---

## Reference & Environment

- **Runtime:** Java (JDK 17 / 21 LTS)
- **Curriculum Reference:** *Java Full Course* by Coder Army
