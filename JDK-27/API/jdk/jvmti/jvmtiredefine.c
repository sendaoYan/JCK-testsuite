/*
 * JVMTI agent: class redefinition / retransformation observations
 * (RedefineClasses / RetransformClasses / ClassFileLoadHook).
 *
 * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe
 * class RedefProbe declares native methods redefine(path) and retransform()
 * implemented here; the agent records (every key is emitted exactly once):
 *
 *   onload=yes                    Agent_OnLoad entered and returned JNI_OK
 *   addcaps.rc=<jvmtiError>       AddCapabilities return code (expect NONE=0)
 *   redefine.rc=<jvmtiError>      RedefineClasses(new bytes) return code (expect NONE=0)
 *   retransform.rc=<jvmtiError>   RetransformClasses([klass]) return code (expect NONE=0)
 *   hook.initial=<jint>           ClassFileLoadHook calls for RedefProbe with
 *                                 class_being_redefined == NULL (initial load)
 *   hook.redefined=<jint>         ClassFileLoadHook calls for RedefProbe with
 *                                 class_being_redefined != NULL (redefine/retransform)
 *   unload=yes                    Agent_OnUnload entered at VM shutdown
 *
 * RedefineClasses replaces the in-memory class with the bytes read from the
 * path passed to redefine(); the probe compiles two versions of RedefProbe, one
 * whose value() returns 111 (the running class) and one whose value() returns
 * 222 (the redefinition bytes), so the behavioural effect is observable as
 * "after=222".  RetransformClasses then re-fires ClassFileLoadHook with
 * class_being_redefined set.
 *
 * Compiled at run time against the JDK under test's own jvmti.h; see
 * JvmtiRedefineTest.java for the Java side.
 */
#include <jvmti.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

static char g_outpath[4096];
static jvmtiEnv* g_jvmti;
static jint g_hook_initial;
static jint g_hook_redefined;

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

static void JNICALL onClassFileLoadHook(jvmtiEnv* jvmti, JNIEnv* env,
                                        jclass being_redefined, jobject loader,
                                        const char* name, jobject protection_domain,
                                        jint class_data_len,
                                        const unsigned char* class_data,
                                        jint* new_class_data_len,
                                        unsigned char** new_class_data) {
    (void)jvmti; (void)env; (void)loader; (void)protection_domain;
    (void)class_data_len; (void)class_data;
    (void)new_class_data_len; (void)new_class_data;

    if (name == NULL || strcmp(name, "RedefProbe") != 0)
        return;
    if (being_redefined == NULL)
        g_hook_initial++;
    else
        g_hook_redefined++;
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
    caps.can_redefine_classes = 1;
    caps.can_retransform_classes = 1;
    caps.can_generate_all_class_hook_events = 1;
    rc = (*jvmti)->AddCapabilities(jvmti, &caps);
    emitint("addcaps.rc", rc);

    memset(&callbacks, 0, sizeof callbacks);
    callbacks.ClassFileLoadHook = onClassFileLoadHook;
    (*jvmti)->SetEventCallbacks(jvmti, &callbacks, sizeof callbacks);
    (*jvmti)->SetEventNotificationMode(jvmti, JVMTI_ENABLE,
                                       JVMTI_EVENT_CLASS_FILE_LOAD_HOOK, NULL);

    return JNI_OK;
}

JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {
    (void)vm;
    emitint("hook.initial", g_hook_initial);
    emitint("hook.redefined", g_hook_redefined);
    emit("unload", "yes");
}

JNIEXPORT void JNICALL Java_RedefProbe_redefine(JNIEnv* env, jclass klass, jstring path) {
    jvmtiEnv* jvmti = g_jvmti;
    const char* cpath;
    FILE* f;
    long size;
    unsigned char* bytes;
    jvmtiClassDefinition def;
    jint rc;

    if (jvmti == NULL) return;
    cpath = (*env)->GetStringUTFChars(env, path, NULL);
    if (cpath == NULL)
        return;
    f = fopen(cpath, "rb");
    if (f == NULL) {
        emit("redefine.read", "fail");
        (*env)->ReleaseStringUTFChars(env, path, cpath);
        return;
    }
    if (fseek(f, 0, SEEK_END) != 0) {
        fclose(f);
        emit("redefine.read", "fail");
        (*env)->ReleaseStringUTFChars(env, path, cpath);
        return;
    }
    size = ftell(f);
    rewind(f);
    if (size <= 0) {
        fclose(f);
        emit("redefine.read", "fail");
        (*env)->ReleaseStringUTFChars(env, path, cpath);
        return;
    }
    bytes = (unsigned char*)malloc((size_t)size);
    if (bytes == NULL) {
        fclose(f);
        emit("redefine.read", "fail");
        (*env)->ReleaseStringUTFChars(env, path, cpath);
        return;
    }
    if (fread(bytes, 1, (size_t)size, f) != (size_t)size) {
        free(bytes);
        fclose(f);
        emit("redefine.read", "fail");
        (*env)->ReleaseStringUTFChars(env, path, cpath);
        return;
    }
    fclose(f);
    (*env)->ReleaseStringUTFChars(env, path, cpath);

    def.klass = klass;
    def.class_byte_count = (jint)size;
    def.class_bytes = bytes;
    rc = (*jvmti)->RedefineClasses(jvmti, 1, &def);
    emitint("redefine.rc", rc);
    free(bytes);
}

JNIEXPORT void JNICALL Java_RedefProbe_retransform(JNIEnv* env, jclass klass) {
    jvmtiEnv* jvmti = g_jvmti;
    jclass classes[1];
    jint rc;
    (void)env;

    if (jvmti == NULL) return;
    classes[0] = klass;
    rc = (*jvmti)->RetransformClasses(jvmti, 1, classes);
    emitint("retransform.rc", rc);
}
