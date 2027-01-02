# SigTestContractTest design (W3-A)

## Intent

Gate "does the JDK under test match the standard public API of ~10 core
`java.*` classes?" The reusable comparison lives in `sigtool.SigTestEngine`
(`JDK-27/lib/sigtool/`); this test is a thin driver plus a negative self-check.

## Structure

- `testGoldenMatches()` — for each of the 10 classes in
  `GoldenSignatures.CLASS_NAMES`, `verify(Class, goldenSection)` must return an
  empty diff list. This is the positive gate.
- `testLocalSampleSelfMatch()` — a controlled local `Sample` class (with
  generics, `throws`, a pinned constant, protected members and a declared
  `serialVersionUID`) self-matches its own dump; confirms the engine round-trips.
- `testLocalSampleNegatives()` — corrupts the `Sample` golden in one dimension
  at a time and asserts the engine reports the expected difference
  (extra field / extra method / extra constructor / missing method /
  `serialVersionUID` / constant / return type / `throws` / superclass /
  protected member). The `extra …` cases are the key value: they simulate a JDK
  that added a public/protected member.
- `testStandardApiNegatives()` — corrupts the *real* golden record (drops
  `String.intern()`, changes `String` SUID and a `throws`, changes
  `Integer.MIN_VALUE`, drops `Integer`'s `Constable` interface) and asserts the
  corresponding diff.

## Non-vacuousness

Every assertion either requires a real reflection comparison to be empty
(positive) or requires `verify` to return a diff containing an exact member
name / value (negative). There is no assertion that could pass with a no-op
engine: the negative checks would fail if the engine stopped comparing.

## Coverage classes

`java.lang.String`, `java.lang.Integer`, `java.lang.Long`,
`java.lang.Throwable`, `java.util.ArrayList`, `java.util.HashMap`,
`java.util.TreeMap`, `java.io.File`, `java.util.Date`, `java.net.URI`.
All are `Serializable`; all live in `java.base` exported packages.
