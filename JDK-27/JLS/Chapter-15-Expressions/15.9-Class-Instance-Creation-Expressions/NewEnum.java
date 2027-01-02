/*
 * @test
 * @summary JLS 15.9.1: the class denoted by a class instance creation
 *          expression must not be an enum class; new on an enum is a
 *          compile-time error.
 * @compile/fail/ref=NewEnum.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NewEnum.java
 */

enum Day { MON }

class NewEnum {
    Object o = new Day();
}
