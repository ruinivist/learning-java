# Inheritance

- every java class has ONE direct superclass only -- the `Object` ( except `java.lang.Object` itself )
- you can ONLY extend ( `extends` ) ONE but IMPLEMENT ( `implements` ) many
- contructors are NEVER inherited
- super is implicitly added at the beignning.
- abstract classes can stil have ctors called via `super()`

### overriding vs hiding vs overloading

- overriding
  - non private, non final, non static methods, default methods
  - RUNTIME binding
  - covariant return type allowed
    - covariant? when you use a more specific type when overriding a parent's method
    - example if you have an `Animal` class which has methods that return animals but when you override you make them return more specific `Dog` that's atleast an `Animal`
    - `? extends T` => covariant
    - `? super T` => contravariance
  - CANNOT narrow visibility ( else you break types )
  - use of `@Override` is cosmetic in the sense that it'll work without but adding it adds compile time checks
- hiding
  - static ( methods or fields )
  - compile time
- overloading
  - compile time
  - rem: only func name and ordered param types are taken into account
  - autoboxing and varags can make this resolution hard to understand
    - primitive widening is preferred over autoboxing
    - `int` vs `long` vs `Integer` vs `null` in args, which is picked
  - varargs `T...` is treated as `T[]` for method signature
    - case of 0 args can be ambiguous ( `int... a` and `String... a` and you call with no args )
- `final` will prevent both overriding and hiding

### multiple inheritance

- default methods
  - if you use an interface and want to provide an impl, you MUST use the `default` keyword. Having a func implemented but not default is invalid. OR the functions you are making MUST be private.
- disambiguating overrides
  - `class D implements B, C` and both B and C have a `foo` as a default method.
  - you MUST override `foo` in D to specify like `B.super.foo();` else it'll fail to compile
- diamond problem
  - duplicate base-class inheritance
    - A defines `foo`, B and C both inhertif from `A`. D inherits both B and C, which `foo` is D's `foo`
    - one way java fixes is two rules
      - class wins over interface
      - more specific interface wins
        - `class D implements A, B` and `B extends A` so B is A but more specific
        - in this case B's foo will win
      - you can ONLY extend one
      - at interface level tie you must override like previous example

### initialization order

- static fields and static blocks ( parent to child )
- parent to child ( down the heirarchy )
  - first instance fields and initliazer blocks
  - then ctor
- note that this applies to "fields" not methods. methods are already in the bytecode

note that superclass ctors run before subclass fields are initialised.

```java
class Base {
    Base() { init(); }
    void init() {}
}

class Child extends Base {
    String token = "hello";

    @Override
    void init() {
        System.out.println(token.length()); // NullPointerException
    }
}

// Execute
new Child();
```

- `new Child()` goes top down, when you call init, JVM knows the type is still `Child` for the object so it picks the overriden func which does not have the token initialised yet
  - with java 25, it'll follow your order if you explicity add super, for example if you init a token an then call super, the above example will work.
- what if base init printed base and child init printed child. Func resolution is same, so child is printed. no error.

### covariance issues

```java
Integer[] integers = new Integer[3];
Number[] numbers = integers;
number[0] = 3.14
```

this will not fail compile time but will fail runtime.

Problem is using a generic type but at runtime it WILL have the covariant specialised type, so even though compiler can't catch it ( since type is Number ) at runtime it will be int and it'll break with an `java.lang.ArrayStoreException`.

This is more so a problem with "arrays", generic in general do support this type of determination, or rather it'll reject both equally since it can't select one.

```java
List<Number> a = new ArrayList<>();
a.add(10);   // Allowed
a.add(3.14); // Allowed

List<? extends Number> b = new ArrayList<>();
b.add(10);   // Rejected
b.add(3.14); // Rejected
```

Here, the arg MUST be compatible with anything that can be replaced here in ?, for a double it fails as Integer cannot be double hence rejected.

So why use it? You can have generic functions that way, for example a print that works with "Number".

TODO: generics, PECS, not for this note

### `equals` trap

TODO: properties of equal in java

TODO: **TODO:** Understand the fundamental `equals()` inheritance problem described in _Effective Java_, Item 10. Explain why adding a new value component to a subclass of an instantiable value class creates a conflict between superclass and subclass equality semantics. Demonstrate how `instanceof` can violate symmetry or transitivity, why `getClass()` preserves the equality contract but can violate Liskov Substitution Principle, and how composition with an `asPoint()` view resolves the underlying conflict. Use concrete Java examples involving `Point`, `ColorPoint`, and `CounterPoint`. Focus on the fundamental design problem rather than just implementation details.

### sealed classes

- non-sealed is the default behavior

| Keyword      | Meaning                                               |
| ------------ | ----------------------------------------------------- |
| `final`      | Nobody can inherit from me.                           |
| `sealed`     | Only approved types can directly inherit from me.     |
| `non-sealed` | Anyone can inherit from me, subject to accessibility. |
| `permits`    | Here is my list of approved direct subtypes.          |

```java
// ONLY FOR THE SAME FILE, you can skip the permits clause here so this'll work too
// sealed interface Shape {}
sealed interface Shape permits Circle, Square {}

final class Circle implements Shape {}
// final is MANDATORY else compile fail
final class Square implements Shape {}

// if you want it non-sealed again add as suhc
non-sealed class Circle implements Shape {}
```

why use sealed?

- exhaustive pattern matching so issues are flagged at compile time
- cleaner logic as all states are known
- controlling extension bloat
