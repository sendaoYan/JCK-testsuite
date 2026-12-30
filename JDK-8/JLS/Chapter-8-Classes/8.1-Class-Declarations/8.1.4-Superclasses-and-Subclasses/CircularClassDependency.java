/*
 * @test
 * @summary JLS 8.1.4 (Java SE 8): it is a compile-time error if a class depends on itself
 *          through a circular superclass relationship.
 * @compile/fail/ref=CircularClassDependency.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CircularClassDependency.java
 */

class Point extends ColoredPoint { int x, y; }
class ColoredPoint extends Point { int color; }
