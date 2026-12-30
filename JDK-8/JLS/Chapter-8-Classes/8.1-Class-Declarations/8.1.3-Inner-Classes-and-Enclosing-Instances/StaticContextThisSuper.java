/*
 * @test
 * @summary JLS 8.1.3: a static context prohibits unqualified this and super;
 *          instance members of the enclosing class are not available there.
 * @compile/fail/ref=StaticContextThisSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticContextThisSuper.java
 */
class StaticContextThisSuper {
    int x = 1;
    static int f() {
        return this.x;   // error: non-static variable this cannot be referenced from a static context
    }
    static int g() {
        return super.hashCode();   // error: super cannot be used in a static context
    }
}
