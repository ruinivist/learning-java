# Memory Layout

> all of this is for HotSpot JVM ( the oracle one )

## Object Header

```text
STANDARD 64-BIT (DEFAULT) — 16 bytes
+-------------------------------+---------------+---------------+
|        Mark Word (8B)         | Klass Ptr(4B) | Padding (4B)  |
|    lock, GC age, hashCode     | type metadata | arr len/field |
+-------------------------------+---------------+---------------+
0                               8              12              16
<-------------- 12B object header -------------->


COMPACT HEADERS (JAVA 25+) — 8 bytes
+-------------------------------+ . . . . . . . . . . . . . . . +
|   Mark Word + Klass Ptr (8B)  :         8 bytes saved         :
|  Klass folded into Mark Word  :            (-50%)             :
+-------------------------------+ . . . . . . . . . . . . . . . +
0                               8
```

- Mark Word
  - hashcode ( lazily built ), lock bits, GC stuff
- Klass word -> ptr to the Klass struct in "metaspace"
  - Klass is the struct that points to the class blueprint, otherwise an object is just a blob of bytes and does not know it's own type
- Array length
  - stored if the object is an array
  - if not JVM still pads it anyway to align

So minimums size of an object is 16 bytes.

> note that it'll ALWAYS be padded to be multiple of 8 bytes

Compact headers?

- JVM update in Java25+
  - the mark work and class get packed to 8 bytes so 8 bytes it he new min object size
  - if it's an empty array? 4 bytes are added = 12, rounded to 16 so back to original
    - note that if you a `new int[1]`, 1 sized array, that too is 16 bytes ( no wasted padding in this case )
