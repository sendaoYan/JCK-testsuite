/*
 * JVMTI agent: negative (error-return) observations.
 *
 * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe
 * class ErrorProbe declares a native method probe() implemented here; the
 * agent records, for a series of deliberately wrong arguments, the exact
 * JVMTI_ERROR_* code returned (every key is emitted exactly once):
 *
 *   onload=yes                        Agent_OnLoad entered and returned JNI_OK
 *   onload.currentthread.rc=<err>     GetCurrentThread in OnLoad (expect WRONG_PHASE=112)
 *   addcaps.rc=<err>                  AddCapabilities return code (expect NONE=0)
 *   neg.getsig.null=<err>             GetClassSignature(NULL) (expect INVALID_CLASS=21)
 *   neg.gettag.null=<err>             GetTag(NULL) (expect INVALID_OBJECT=20)
 *   neg.settag.null=<err>             SetTag(NULL) (expect INVALID_OBJECT=20)
 *   neg.getmethodname.null=<err>      GetMethodName(NULL) (expect INVALID_METHODID=23)
 *   neg.setbp.null=<err>              SetBreakpoint(NULL,0) (expect INVALID_METHODID=23)
 *   neg.getln.null=<err>              GetLineNumberTable(NULL) (expect INVALID_METHODID=23)
 *   neg.ismethodobsolete.null=<err>   IsMethodObsolete(NULL) (expect INVALID_METHODID=23)
 *   neg.redefine.nullclass=<err>      RedefineClasses(NULL klass) (expect INVALID_CLASS=21)
 *   neg.retransform.nullclass=<err>   RetransformClasses(NULL class) (expect INVALID_CLASS=21)
 *   neg.setevent.bad=<err>            SetEventNotificationMode(bad type) (expect INVALID_EVENT_TYPE=102)
 *   neg.getversion.null=<err>         GetVersionNumber(NULL) (expect NULL_POINTER=100)
 *   neg.setbp.badloc=<err>            SetBreakpoint(method, bogus location) (expect INVALID_LOCATION=24)
 *   neg.getlocalint.deep=<err>        GetLocalInt(current, depth=1000) (expect NO_MORE_FRAMES=31)
 *   unload=yes                        Agent_OnUnload entered at VM shutdown
 *
 * Capability-gated functions are only probed after their capabilities are
 * acquired in Agent_OnLoad, so the parameter error (not MUST_POSSESS_CAPABILITY)
 * is what is observed.  Compiled at run time against the JDK under test's own
 * jvmti.h; see JvmtiErrorTest.java for the Java side.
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

JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {
    jvmtiEnv* jvmti = NULL;
    jvmtiCapabilities caps;
    jthread current = NULL;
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

    rc = (*jvmti)->GetCurrentThread(jvmti, &current);
    emitint("onload.currentthread.rc", rc);

    memset(&caps, 0, sizeof caps);
    caps.can_tag_objects = 1;
    caps.can_generate_breakpoint_events = 1;
    caps.can_access_local_variables = 1;
    caps.can_get_line_numbers = 1;
    caps.can_redefine_classes = 1;
    caps.can_retransform_classes = 1;
    rc = (*jvmti)->AddCapabilities(jvmti, &caps);
    emitint("addcaps.rc", rc);

    return JNI_OK;
}

JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {
    (void)vm;
    emit("unload", "yes");
}

JNIEXPORT void JNICALL Java_ErrorProbe_probe(JNIEnv* env, jclass klass) {
    jvmtiEnv* j = g_jvmti;
    jint i = 0;
    jint count = 0;
    jlong l = 0;
    jboolean isobsolete = JNI_FALSE;
    char* signature = NULL;
    jvmtiLineNumberEntry* lnt = NULL;
    jvmtiClassDefinition def;
    jclass nullclass = NULL;
    jthread current = NULL;
    jmethodID mid = NULL;
    jint rc;

    if (j == NULL) return;

    rc = (*j)->GetClassSignature(j, NULL, &signature, NULL);
    emitint("neg.getsig.null", rc);

    rc = (*j)->GetTag(j, NULL, &l);
    emitint("neg.gettag.null", rc);
    rc = (*j)->SetTag(j, NULL, 1);
    emitint("neg.settag.null", rc);

    rc = (*j)->GetMethodName(j, NULL, NULL, NULL, NULL);
    emitint("neg.getmethodname.null", rc);

    rc = (*j)->SetBreakpoint(j, NULL, 0);
    emitint("neg.setbp.null", rc);

    rc = (*j)->GetLineNumberTable(j, NULL, &count, &lnt);
    emitint("neg.getln.null", rc);

    rc = (*j)->IsMethodObsolete(j, NULL, &isobsolete);
    emitint("neg.ismethodobsolete.null", rc);

    memset(&def, 0, sizeof def);
    def.klass = NULL;
    def.class_byte_count = 0;
    def.class_bytes = NULL;
    rc = (*j)->RedefineClasses(j, 1, &def);
    emitint("neg.redefine.nullclass", rc);

    rc = (*j)->RetransformClasses(j, 1, &nullclass);
    emitint("neg.retransform.nullclass", rc);

    rc = (*j)->SetEventNotificationMode(j, JVMTI_ENABLE,
                                        JVMTI_MAX_EVENT_TYPE_VAL + 1, NULL);
    emitint("neg.setevent.bad", rc);

    rc = (*j)->GetVersionNumber(j, NULL);
    emitint("neg.getversion.null", rc);

    mid = (*env)->GetStaticMethodID(env, klass, "probe", "()V");
    if (mid != NULL) {
        rc = (*j)->SetBreakpoint(j, mid, 999999);
        emitint("neg.setbp.badloc", rc);
    }

    if ((*j)->GetCurrentThread(j, &current) == JVMTI_ERROR_NONE && current != NULL) {
        rc = (*j)->GetLocalInt(j, current, 1000, 0, &i);
        emitint("neg.getlocalint.deep", rc);
    }
}
