/*
 * @test
 * @summary JLS 15.9.1/15.9.3: a class instance creation expression cannot
 *          supply explicit constructor type arguments together with the
 *          diamond <>; it is a compile-time error.
 * @compile/fail/ref=ConstructorTypeArgsWithDiamond.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorTypeArgsWithDiamond.java
 */

import java.util.ArrayList;

class ConstructorTypeArgsWithDiamond {
    Object o = new <String>ArrayList<>();
}
