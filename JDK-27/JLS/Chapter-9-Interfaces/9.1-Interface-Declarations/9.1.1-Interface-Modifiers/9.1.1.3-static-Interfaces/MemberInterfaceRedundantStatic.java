/*
 * @test
 * @summary JLS 9.1.1.3: a nested interface is implicitly static, and it is
 *          permitted for the declaration of a member interface to redundantly
 *          specify the static modifier.
 * @compile MemberInterfaceRedundantStatic.java
 */

class MemberInterfaceRedundantStatic {
    static interface InClass {
        static interface InInterface {}
    }

    interface Outer {
        static interface Member {}
    }
}
