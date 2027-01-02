/*
 * @test
 * @summary JLS 15.27.3: a checked exception thrown in the body of a lambda
 *          expression may cause a compile-time error as specified in 11.2.3;
 *          here the function type of Runnable declares no checked exceptions.
 * @compile/fail/ref=LambdaBodyThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaBodyThrowsChecked.java
 */

class LambdaBodyThrowsChecked {
    Runnable r = () -> { throw new Exception(); };
}
