/*
 * @test
 * @summary JLS 14.11.1: switch compatibility accepts char, byte, short, int and
 *          their wrapper types, Character, an enum type, String, and a null
 *          literal for a reference selector.
 * @run main SwitchCompatibilityPositive
 */

public class SwitchCompatibilityPositive {
    enum E { A, B }

    static int charSwitch(char c) {
        switch (c) {
            case 'a' -> { return 1; }
            default -> { return 0; }
        }
    }

    static int byteSwitch(byte b) {
        switch (b) {
            case 1 -> { return 1; }
            default -> { return 0; }
        }
    }

    static int shortSwitch(short s) {
        switch (s) {
            case 2 -> { return 2; }
            default -> { return 0; }
        }
    }

    static int integerSwitch(Integer i) {
        switch (i) {
            case 3 -> { return 3; }
            default -> { return 0; }
        }
    }

    static int characterSwitch(Character c) {
        switch (c) {
            case 'z' -> { return 26; }
            default -> { return 0; }
        }
    }

    static int enumSwitch(E e) {
        switch (e) {
            case A -> { return 1; }
            case B -> { return 2; }
            default -> { return 0; }
        }
    }

    static int stringSwitch(String s) {
        switch (s) {
            case null -> { return -1; }
            case "x" -> { return 1; }
            default -> { return 0; }
        }
    }

    public static void main(String[] args) {
        if (charSwitch('a') != 1) throw new AssertionError("char");
        if (byteSwitch((byte) 1) != 1) throw new AssertionError("byte");
        if (shortSwitch((short) 2) != 2) throw new AssertionError("short");
        if (integerSwitch(Integer.valueOf(3)) != 3) throw new AssertionError("Integer");
        if (characterSwitch(Character.valueOf('z')) != 26) throw new AssertionError("Character");
        if (enumSwitch(E.A) != 1 || enumSwitch(E.B) != 2) throw new AssertionError("enum");
        if (stringSwitch(null) != -1) throw new AssertionError("null");
        if (stringSwitch("x") != 1) throw new AssertionError("String");
        if (stringSwitch("y") != 0) throw new AssertionError("default");
        System.out.println("PASS");
    }
}
