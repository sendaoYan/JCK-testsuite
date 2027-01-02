/*
 * @test
 * @summary JLS 15.25.3 (Java SE 8): a reference conditional expression in an
 *          assignment context is a poly expression whose type is the target
 *          type; each operand must be compatible with the target type, so
 *          lub(Dog, Cat) = Animal is not assignable to Dog.
 * @compile/fail/ref=ConditionalTypePolyTargetFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalTypePolyTargetFail.java
 */

class ConditionalTypePolyTargetFail {
    static class Animal { }
    static class Dog extends Animal { }
    static class Cat extends Animal { }

    void m(boolean flag) {
        Dog dog = new Dog();
        Cat cat = new Cat();
        Dog bad = flag ? dog : cat;   // error: bad type in conditional expression
    }
}
