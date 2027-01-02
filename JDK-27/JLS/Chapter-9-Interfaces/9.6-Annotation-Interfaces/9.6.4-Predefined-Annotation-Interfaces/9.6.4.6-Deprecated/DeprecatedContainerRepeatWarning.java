/*
 * @test
 * @summary JLS 9.6.4.6: the only implicit declaration that can cause a
 *          deprecation warning is a container annotation; if a containing
 *          annotation interface TC is deprecated, repeating the repeatable
 *          annotation T causes a deprecation warning due to the implicit container
 *          annotation TC.
 * @compile/ref=DeprecatedContainerRepeatWarning.out -XDrawDiagnostics -Xlint:deprecation,removal -J-Duser.language=en -J-Duser.country=US DeprecatedContainerRepeatWarning.java
 */

import java.lang.annotation.Repeatable;

@Deprecated
@interface TC {
    T[] value();
}

@Repeatable(TC.class)
@interface T {}

@T @T
class DeprecatedContainerRepeatWarning {}
