/*
 * @test
 * @summary JLS 8.10.1: it is a compile-time error for a record component to have
 *          one of the restricted names finalize, getClass, hashCode, notify,
 *          notifyAll, toString, or wait (clone is covered separately).
 * @compile/fail/ref=RecordComponentRestrictedNames.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordComponentRestrictedNames.java
 */
record RestrictedFinalize(int finalize) {}
record RestrictedGetClass(int getClass) {}
record RestrictedHashCode(int hashCode) {}
record RestrictedNotify(int notify) {}
record RestrictedNotifyAll(int notifyAll) {}
record RestrictedToString(int toString) {}
record RestrictedWait(int wait) {}
