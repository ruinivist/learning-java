# Streams

While collections and arrays have some operations to do this like `removeIf`, `forEach` etc, the idiomatic and general purpose way to handle the usual map-filter-reduce like ops. One benefit being that none of the intermediate steps are materialised in full. Another is JVM level optim and parallelisation support out of the box.

Stream = pipeline of computation over elements.

Technically they could've made the api different like have the funcs on the iterator level or define a "view" ( which is kind of just a different name of stream maybe ), but this is what it is.

- terminal op: one that DOES NOT return a stream and triggers processing of all stream ops.
  - more than one terminal op = `IllegalStateException`

## Boxing for primitives

Generics ( `Stream<T>` ) only work with objects ( you can't do `Stream<int>` at all ), so numeric ops on primitives have special streams which also have some more numeric ops.

- perf reasons: no boxing unboxing
- numeric api extensions: `IntStream`, `LongStream`, `DoubleStream` have `sum`, `min`, `max` etc which do not make sense ofr objects in general

## Making a stream

`.stream()` is define on `Collection` interface.
few more

- `Optional` -> `opt.stream()`
- `Map` -> `map.(what set).stream()` as the `entrySet` etc give you collection
- Arrays -> `Arrays.stream(arr)`
- Iterator -> there's no clean way, apparently they wanted this iterable to stream thing as something that's low leve
  - `StreamSupport.stream(myIterable.spliterator(), false)`
  - false = sequential stream, true = parallel
  - note that it's NOT `split-ITERATOR`
- `Stream.empty()`
- `Stream.of(1, 2, 3)`
- infinite streams => `Stream.generate(() -> "hello")`
  - you must use limit when consuming else it'll be inf loop
  - with args `(seed, accumulator lambda)`
    - `Stream.iterate("+", s -> s + "+");`
- range based => `IntStream.range(0, 10)`
- randoms => `Random random = new Random(314L); random.ints(10, 1, 5)`, count, from, to
- chars of a string => `str.chars()` ( gives you an `IntStream` ) of the chars
- a lot more like files, regex, builders, http sources etc are possible too

## Common ops

Non-terminal = make a stream

- `.map` -> `map(String::length)`, this is the functional reference operator
  - `mapToInt` will make an int stream, as opposed to `Integer` stream in above case
  - you similarly have other `mapTo{NumericType}` functions
- `filter`
- `flatMap` -> maps to another stream ( you return a stream in the lambda you make ) and flattens it so it's not a nested stream
  - a common patter is to "flatten" even one element streams as then you have an "optional" like chaining possible. Example, map to a single element stream if a string is a valid number and otherwise get an empty stream.
  - this above pattern can also be done with a `mapMulti`
- `distinct()`
- `sorted()`
- `skip(k)`
- `limit(k)`
- `peek(k)`
  - just for quick debugging, avoid using in general and espcially for side effects as then might as well do a for loop.

Concat ops on streams

- `Stream.concat(a, b)`
  - will create intermediate streams for each arg that it throws away later
  - MAY make a SIZED stream if the args are sizes
- `Stream.of(a, b).flatMap(Function.identity())`
  - will always be UNSIZED but does not make intermediate streams
  - PREFER this

Terminal = consume stream

- `toList()` -> make a list collection
- `reduce`
- `count`
- `forEach`
- `collect`
  - `collect(Collectors.toSet());`
  - `collect(Collectors.toUnmodifiableList());`
- `toArray(String[]::new);` for plain arrays
- `max`, `min`
- `findFirst`, `findLast`
- `anyMatch`, `allMatch`, `noneMatch`
  - these find, any, all etc are SHORT-CIRCUITING ops where possible, another reason to not depend on side effects

## Reduce op

you naturally need a binary operator, one can be define as

```java
BinaryOperator<Integer> sum = (a, b) -> a + b;

int result = 0;
for (int i: ints) {
    // invoke with apply(agg, elem)
    result = sum.apply(result, i);
}
```

The `reduce` op ALWAYS expects an associative operation where an identity exists as well ( to represent a 0 ). The idea being that parallel application MUST not produce different results based on the split or if the split ends up with 0 elements.

What if I don't use it parallel? It'll work if you CAN ensure it's not reduced in parallel but ideally it's not a good practice as there are no safeguards around it in case you make it parallel. Non-existence of an identity is somewhat easier as you can always wrap it in an `Optional` and then handle accordingly.

How to quickly check if associative? Just apply the bin op on shuffled data and check if results are same.

Reduce usage, note that it is a terminal op

- `ints.reduce(0, (a, b) -> a + b);`
- the overload form which combines a map reduce is a little non-intuitive
  - `strings.reduce(0, (sum, s) -> sum + s.length(), Integer::sum));` for sum of lengths of each
  - first func is AGG + ELEM
  - second is AGG + AGG

## Characteristics of a stream

These are like low level meta properties of a stream that are used ( mostly internally, you don't generall touch them directly ) to optimise processing.

- ORDERED -> for example file lines NEED to be ordered
- DISTINCT
- NONNULL
- SORTED -> if it's from a tree set, a superflous sorted op can be made skipped internally
- SIZED
- SUBSIZED ( does splitting make two SIZED streams )
- IMMUTABLE
- CONCURRENT

not every detail on these need to be known, just that they exist.

## Collectors ( `collect` ) in detail

- to a collection
  - `toList`, `toSet`
  - you can specify the impl too `.collect(Collectors.toCollection(LinkedList::new));`
- counting
  - `collect(Collectors.counting());`
  - though you can always use `count` at the stream level
- joining ( say for strings ), `.collect(Collectors.joining(optional separator));`
- partition ( predicate based so true or false )

```java
Map<Boolean, List<String>> map = strings.stream().collect(Collectors.partitioningBy(s -> s.length() > 4));
```

- grouping

```java
Map<Integer, List<String>> map = strings.stream().collect(Collectors.groupingBy(String::length));
```

A lot [many](https://dev.java/learn/api/collections-and-streams/streams/using-collectors/) are skipped in here for this is no substitute for documentation.

TODO: [Custom collectors](https://dev.java/learn/api/collections-and-streams/streams/custom-collectors/)

# Optional

- final class with private contrutor so can only be made with the factory methods
  - `Optional.empty()`
  - `Optional.of(NON NULL VALUE)`, will raise `NullPointerException`
  - if you need possible null ^, use `Optional.ofNullable`
- checking? `isEmpty()` ( PREFER ), `isPresent()` is same
- getting value => `orElseThrow()` ( PREFER ), `.get()` ( throws as well but AVOID as naming isn't great )
  - `orElse(default)`
- usual `map`, `flatMap`, `filter` will run IF some value is present, else skip it.

[Good practices on optionals](https://dev.java/learn/api/collections-and-streams/streams/optionals/#good-practices)

# Parallel streams

usually all you need is `parallel` but skipping [internal details](https://dev.java/learn/api/collections-and-streams/streams/parallel-streams/) for now. TODO.

# Gatherer API

TODO: skipping for now, allows more extensibility on intermediate stream ops ( with mcuh cleaner parallel stream handling ). ( Just like collectors allow the same for terminal stream ops ). [Docs](https://dev.java/learn/api/collections-and-streams/streams/gatherers/)
