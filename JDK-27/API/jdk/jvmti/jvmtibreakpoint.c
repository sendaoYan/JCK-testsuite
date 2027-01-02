/*
 * JVMTI agent: breakpoint, single-step and local-variable read/write
 * observations.
 *
 * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe
 * class BreakProbe declares a native method install() implemented here; it
 * sets a breakpoint at the entry of BreakProbe.target(int).  When the
 * breakpoint is hit the agent records (every key is emitted exactly once):
 *
 *   onload=yes                    Agent_OnLoad entered and returned JNI_OK
 *   addcaps.rc=<jvmtiError>       AddCapabilities return code (expect NONE=0)
 *   setbp.rc=<jvmtiError>         SetBreakpoint(target, 0) return code
 *   breakpoint=yes                the Breakpoint event fired for target()
 *   local.read.rc=<jvmtiError>    GetLocalInt(thread, depth=0, slot=0) return code
 *   local.read.value=<jint>       the parameter x read at the breakpoint (expect 41)
 *   local.write.rc=<jvmtiError>   SetLocalInt(thread, 0, 0, 42) return code
 *   local.after.value=<jint>      GetLocalInt after the write (expect 42)
 *   clearbp.rc=<jvmtiError>       ClearBreakpoint(target, 0) return code
 *   step.enable.rc=<jvmtiError>   SetEventNotificationMode(ENABLE, SINGLE_STEP, thread)
 *   singlestep=yes                the SingleStep event fired
 *   step.disable.rc=<jvmtiError>  SetEventNotificationMode(DISABLE, SINGLE_STEP, thread)
 *   unload=yes                    Agent_OnUnload entered at VM shutdown
 *
 * target(int) is static, so its parameter occupies local-variable slot 0.  The
 * breakpoint suspends the thread, making GetLocalInt/SetLocalInt legal inside
 * the Breakpoint callback; SetLocalInt rewrites x to 42 so that target()
 * returns 43, which the probe prints as result=43.
 *
 * Compiled at run time against the JDK under test's own jvmti.h; see
 * JvmtiBreakpointTest.java for the Java side.
 */
#include <jvmti.h>
#include <stdio.h>
#include <string.h>

static char g_outpath[4096];
static jvmtiEnv* g_jvmti;

static void emit(const char* key, const char* value) {
    FILE* f = fopen(g_outpath, "a");
    if (f == NULL) return;
    fprintf(f, "%s=%s\n", key, value);
    fclose(f);
}

static void emitint(const char* key, jint value) {
    char number[64];
    snprintf(number, sizeof number, "%d", (int)value);
    emit(key, number);
}

static void JNICALL onBreakpoint(jvmtiEnv* jvmti, JNIEnv* env,
                                 jthread thread, jmethodID method, jlocation location) {
    jint value = 0;
    jint rc;
    (void)env;

    emit("breakpoint", "yes");

    rc = (*jvmti)->GetLocalInt(jvmti, thread, 0, 0, &value);
    emitint("local.read.rc", rc);
    emitint("local.read.value", value);

    rc = (*jvmti)->SetLocalInt(jvmti, thread, 0, 0, 42);
    emitint("local.write.rc", rc);

    value = 0;
    if ((*jvmti)->GetLocalInt(jvmti, thread, 0, 0, &value) == JVMTI_ERROR_NONE)
        emitint("local.after.value", value);

    rc = (*jvmti)->ClearBreakpoint(jvmti, method, location);
    emitint("clearbp.rc", rc);

    rc = (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,
                                            JVMTI_EVENT_SINGLE_STEP, thread);
    emitint("step.enable.rc", rc);
}

static void JNICALL onSingleStep(jvmtiEnv* jvmti, JNIEnv* env,
                                 jthread thread, jmethodID method, jlocation location) {
    jint rc;
    (void)env; (void)method; (void)location;

    emit("singlestep", "yes");
    rc = (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_DISABLE,
                                            JVMTI_EVENT_SINGLE_STEP, thread);
    emitint("step.disable.rc", rc);
}

JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {
    jvmtiEnv* jvmti = NULL;
    jvmtiCapabilities caps;
    jvmtiEventCallbacks callbacks;
    jint rc;
    (void)reserved;

    if (options != NULL && options[0] != '\0') {
        strncpy(g_outpath, options, sizeof g_outpath - 1);
        g_outpath[sizeof g_outpath - 1] = '\0';
    } else {
        strcpy(g_outpath, "agent.out");
    }
    if ((*vm)->GetEnv(vm, (void**)&jvmti, JVMTI_VERSION_1_2) != JNI_OK)
        return JNI_ERR;
    g_jvmti = jvmti;
    emit("onload", "yes");

    memset(&caps, 0, sizeof caps);
    caps.can_generate_breakpoint_events = 1;
    caps.can_generate_single_step_events = 1;
    caps.can_access_local_variables = 1;
    rc = (*jvmti)->AddCapabilities(jvmti, &caps);
    emitint("addcaps.rc", rc);

    memset(&callbacks, 0, sizeof callbacks);
    callbacks.Breakpoint = onBreakpoint;
    callbacks.SingleStep = onSingleStep;
    (*jvmti)->SetEventCallbacks(jvmti, &callbacks, sizeof callbacks);
    (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,
                                       JVMTI_EVENT_BREAKPOINT, NULL);

    return JNI_OK;
}

JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {
    (void)vm;
    emit("unload", "yes");
}

JNIEXPORT void JNICALL Java_BreakProbe_install(JNIEnv* env, jclass klass) {
    jvmtiEnv* jvmti = g_jvmti;
    jmethodID mid;
    jint rc;

    if (jvmti == NULL) return;
    mid = (*env)->GetStaticMethodID(env, klass, "target", "(I)I");
    if (mid == NULL)
        return;
    rc = (*jvmti)->SetBreakpoint(jvmti, mid, 0);
    emitint("setbp.rc", rc);
}
