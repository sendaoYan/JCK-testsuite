/*
 * JVMTI agent: dynamic attach (Agent_OnAttach) observations.
 *
 * Loaded into a running JVM through com.sun.tools.attach.VirtualMachine.loadAgentPath
 * (i.e. -agentlib is NOT used).  The agent exports only Agent_OnAttach; dynamic
 * agents run entirely in the live phase, so GetVersionNumber, GetPhase and
 * GetCurrentThread are all callable.  Observations are written to <outfile> as
 * key=value lines (one per call):
 *
 *   attach=yes                Agent_OnAttach was entered
 *   getenv.rc=<jint>          GetEnv return code (expect JNI_OK=0)
 *   version=<jint>            GetVersionNumber (non-zero, kind byte 0x30)
 *   phase=<jint>              GetPhase (expect JVMTI_PHASE_LIVE=4)
 *   currentthread=yes         GetCurrentThread succeeded (live phase only)
 *
 * Compiled at run time against the JDK under test's own jvmti.h; see
 * JvmtiAttachTest.java for the Java side.  C89/C99-portable, no JVM link
 * dependency (jvmti symbols resolve at load time).
 */
#include <jvmti.h>
#include <stdio.h>
#include <string.h>

static char g_outpath[4096];

static void emit(const char* key, const char* value) {
    FILE* f = fopen(g_outpath, "a");
    if (f == NULL) return;
    fprintf(f, "%s=%s\n", key, value);
    fclose(f);
}

JNIEXPORT jint JNICALL Agent_OnAttach(JavaVM* vm, char* options, void* reserved) {
    jvmtiEnv* jvmti = NULL;
    jvmtiPhase phase = 0;
    jint version = 0;
    jthread current = NULL;
    jint rc;
    char number[64];
    (void)reserved;

    if (options == NULL || options[0] == '\0')
        return JNI_ERR;
    strncpy(g_outpath, options, sizeof g_outpath - 1);
    g_outpath[sizeof g_outpath - 1] = '\0';

    emit("attach", "yes");

    rc = (*vm)->GetEnv(vm, (void**)&jvmti, JVMTI_VERSION_1_2);
    snprintf(number, sizeof number, "%d", (int)rc);
    emit("getenv.rc", number);
    if (rc != JNI_OK)
        return JNI_ERR;

    if ((*jvmti)->GetVersionNumber(jvmti, &version) == JVMTI_ERROR_NONE) {
        snprintf(number, sizeof number, "%d", (int)version);
        emit("version", number);
    }

    if ((*jvmti)->GetPhase(jvmti, &phase) == JVMTI_ERROR_NONE) {
        snprintf(number, sizeof number, "%d", (int)phase);
        emit("phase", number);
    }

    if ((*jvmti)->GetCurrentThread(jvmti, &current) == JVMTI_ERROR_NONE
            && current != NULL)
        emit("currentthread", "yes");

    return JNI_OK;
}
