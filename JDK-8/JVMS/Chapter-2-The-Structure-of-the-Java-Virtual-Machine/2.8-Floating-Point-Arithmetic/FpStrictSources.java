// Helper classes compiled by FpStrictFlagTest to inspect ACC_STRICT flags.
strictfp class StrictClass {
    StrictClass() { }
    double strictClassMethod(double a, double b) { return a + b; }
    static double strictClassStatic(double a, double b) { return a * b; }
}

class StrictMethodClass {
    StrictMethodClass() { }
    strictfp double strictMethod(double a, double b) { return a / b; }
    double plainMethod(double a, double b) { return a - b; }
    static strictfp float strictStatic(float a, float b) { return a + b; }
    static float plainStatic(float a, float b) { return a * b; }
}

class PlainClass {
    PlainClass() { }
    double plainMethod(double a, double b) { return a + b; }
    static float plainStatic(float a, float b) { return a * b; }
}
