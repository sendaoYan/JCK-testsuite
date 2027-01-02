/*
 * @test
 * @summary JLS 8.8.7.1 (Example 8.8.7.1-1): an explicit constructor invocation
 *          statement may not refer to an instance variable declared in the class.
 * @compile/fail/ref=ConstructorCannotUseInstanceFieldInInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorCannotUseInstanceFieldInInvocation.java
 */

class PointCs {
    int x, y;
    PointCs(int x, int y) { this.x = x; this.y = y; }
}

class ConstructorCannotUseInstanceFieldInInvocation extends PointCs {
    static final int WHITE = 0;
    int color;
    ConstructorCannotUseInstanceFieldInInvocation(int x, int y) {
        this(x, y, color);   // error: cannot reference color before supertype constructor has been called
    }
    ConstructorCannotUseInstanceFieldInInvocation(int x, int y, int color) {
        super(x, y);
        this.color = color;
    }
}
