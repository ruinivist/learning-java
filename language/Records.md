# Records

equivalent of `@dataclass` from python

Gives you all this

- immutable fields
- contructor => canonical contructor only
- `toString()`, `equals()`, `hashCode()`

```java
public record Point(int x, int y) {}

// NONE of this is possible
// no additional fields possible
public record Person(String name, int age) {
    private String address; // Compilation error
}
public class Person {
    private int age = 18;
}
// no "instance initializer blocks"
public record Person(String name, int age) {
    {
        System.out.println("Object created");
    } // Compilation error
}
```

- the class `record` creates if `final`, you can't extend
- accessors for each field are same as the field name ( exacly same )
- static fields and initializer blocks ARE allowed
- other contructors are possible, you just call the canonical ctor within them
- compactor ctor
  - for validation you can do something like this

```java
public record Range(int start, int end) {
    public Range { // NO BLOCK of params needed
        if (end <= start) {
            throw new IllegalArgumentException("End cannot be lesser or equal than start");
        }

        if(start < 0)
            start = 0; // such assignment is valid
    }
}
```

REM: IIB ( instance initialiser block )

- defined in class outside any function or ctor
- executed every time an object is made
- main use is initialising vars commong to all ctors
- what if it's static?
  - runs only once when the class is loaded by the JVM ( even if no objects are created )
