/*
 * @test
 * @summary JLS 14.11 (Java SE 8): the type of the switch Expression must be
 *          char, byte, short, int, Character, Byte, Short, Integer, String, or
 *          an enum type; a long selector is a compile-time error.
 * @compile/fail/ref=SwitchLongSelectorFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchLongSelectorFail.java
 */

class SwitchLongSelectorFail {
    void m() {
        switch (1L) {   // error: long is not an allowed switch selector type
        }
    }
}
