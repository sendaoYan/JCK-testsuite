package a;

public sealed class S permits A {}
final class A extends S {}
