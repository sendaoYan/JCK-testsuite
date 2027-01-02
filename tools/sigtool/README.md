# SigTest engine (W3-A)

A reusable "signature test" gate: given a class, verify that its full public
API signature matches a golden description, and — crucially — flag a JDK that
*added* a public/protected member to a standard class.

## Layout

| File | Role |
|------|------|
| `JDK-27/lib/sigtool/SigTestEngine.java` | The reusable core (package `sigtool`). Compiled on demand by jtreg via `@library /lib`. |
| `JDK-27/lib/sigtool/GoldenSignatures.java` | Embedded golden signatures for ~10 core `java.*` classes (GENERATED — do not edit by hand). |
| `tools/sigtool/SigDumper.java` | Generator that (re)produces `GoldenSignatures.java` from a reference JDK. |
| `JDK-27/API/sigtest/SigTestContractTest.java` | The jtreg test: positive check + negative self-check. |

## What the engine checks

For a class `C`:

- class modifiers (`public`/`final`/`abstract`/`interface`/`enum`/…);
- the generic superclass and the (sorted) set of generic interfaces;
- `serialVersionUID` of every `Serializable` class — read via
  `ObjectStreamClass.lookup(...)` so no `setAccessible` (and therefore no
  module-opening) is needed;
- every declared `public`/`protected` field: modifiers, generic type, and the
  constant value;
- every declared `public`/`protected` method: modifiers, generic return type,
  generic parameter types, and the (sorted) erased `throws` clause;
- every declared `public`/`protected` constructor: modifiers, generic parameter
  types, and the (sorted) erased `throws` clause.

`private` and package-private members, synthetic members, and bridge methods
are ignored — they are not source-level public API.

The comparison is strict in **both** directions:

- a member in the golden record but absent from the class → `missing …`;
- a member on the class but absent from the golden record → `extra …`.

The `extra …` direction is the point of a signature test: it detects a JDK that
silently grew the public surface of a standard class.

## Constant-value policy

For `public static final` fields the engine distinguishes three cases:

| Value code | Meaning |
|------------|---------|
| a literal (`42`, `-9223372036854775808`, `true`, …) | portable compile-time constant; the value is pinned and compared exactly. |
| `@object`   | object-typed constant (e.g. `Integer.TYPE`, `String.CASE_INSENSITIVE_ORDER`); checked for non-null only. |
| `@constant` | platform/runtime-dependent constant (e.g. `java.io.File.separatorChar`); compared by modifiers/type/name only. |
| `@instance` | non-`static` field; no value compared. |

The platform-dependent list is `PLATFORM_VARIABLE_CONSTANTS` in
`SigTestEngine.java`. Extend it if another class with a platform-dependent
constant is added to the golden set.

## Golden format

A golden blob is one section per class, introduced by `## <binary-name>`.
Fields are `|`-separated (type names never contain `|`, so the split is
unambiguous). Members are emitted sorted for determinism and diff-friendliness:

```
## java.lang.String
class|public final
super|java.lang.Object
implements|java.io.Serializable
suid|-6849794470754667710
F|public static final|java.util.Comparator<java.lang.String>|CASE_INSENSITIVE_ORDER|@object
M|public native|java.lang.String|intern||
R|public|String|(byte[])
```

## Regenerating the golden record

Run the dumper against the **reference** JDK only (never against a suspect JDK,
or an unauthorized addition would be silently absorbed into the golden record):

```bash
JDK=/data/yansendao/JDK/binary/temurin/jdk-27.0.1.0.2+1
$JDK/bin/javac -d /tmp/sigdump \
    JDK-27/lib/sigtool/SigTestEngine.java tools/sigtool/SigDumper.java
$JDK/bin/java -cp /tmp/sigdump sigtool.SigDumper \
    > JDK-27/lib/sigtool/GoldenSignatures.java
```

Edit the `CLASSES` list in `SigDumper.java` to change the covered set.

## Running the test

```bash
cd JDK-27
jtreg -jdk:$JAVA_HOME -dir:$PWD API/sigtest
```

## Negative self-check

`SigTestContractTest` deliberately corrupts golden records (drops a method,
changes a `serialVersionUID`, flips a constant, widens a superclass, …) and
asserts the engine reports the expected class of difference. This proves the
comparison is not vacuous: a wrong reference *must* fail.
