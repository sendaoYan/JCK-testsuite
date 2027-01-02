/*
 * @test
 * @summary JLS 8.1.5 (Java SE 8): unless the class is abstract, all abstract
 *          member methods of each direct superinterface must be implemented;
 *          javac reports the first unimplemented method.
 * @compile/fail/ref=MissingSuperinterfaceImplementation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MissingSuperinterfaceImplementation.java
 */
interface Colorable {
    void setColor(int color);
    int getColor();
}
class ColoredPoint implements Colorable { }   // error: does not override getColor()
