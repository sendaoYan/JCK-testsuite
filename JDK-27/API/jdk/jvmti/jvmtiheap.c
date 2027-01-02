/*
 * JVMTI agent: heap object tagging observations (SetTag / GetTag /
 * IterateOverHeap / GetObjectsWithTags).
 *
 * Loaded by a child JVM through -agentpath:<this.so>=<outfile>.  The probe
 * class HeapProbe declares native methods implemented here; inside those
 * live-phase calls the agent records (every key is emitted exactly once):
 *
 *   onload=yes                    Agent_OnLoad entered and returned JNI_OK
 *   addcaps.rc=<jvmtiError>       AddCapabilities(can_tag_objects) return code
 *   untagged.value=<jlong>        GetTag on a fresh object (expect default 0)
 *   roundtrip.set.rc=<jvmtiError> SetTag(object, 12345) return code
 *   roundtrip.get.rc=<jvmtiError> GetTag(object) return code after SetTag
 *   roundtrip.value=<jlong>       the tag read back (expect 12345)
 *   tagged.value=<jlong>          GetTag on the now-tagged object (expect 12345)
 *   other.set.rc=<jvmtiError>     SetTag(array, 54321) return code
 *   other.value=<jlong>           GetTag on the array (expect 54321)
 *   iterate.rc=<jvmtiError>       IterateOverHeap(JVMTI_HEAP_OBJECT_TAGGED) return code
 *   iterate.count=<jlong>         number of tagged objects visited
 *   iterate.tag12345=<jlong>      tagged objects carrying tag 12345
 *   iterate.tag54321=<jlong>      tagged objects carrying tag 54321
 *   gowt.rc=<jvmtiError>          GetObjectsWithTags({12345}) return code
 *   gowt.count=<jint>             number of objects returned
 *   gowt.tag=<jlong>              tag of the first returned object (expect 12345)
 *   unload=yes                    Agent_OnUnload entered at VM shutdown
 *
 * SetTag / GetTag / IterateOverHeap / GetObjectsWithTags all require the
 * can_tag_objects capability, acquired in Agent_OnLoad (and the environment is
 * stashed in a global so the live-phase native methods reuse it).
 *
 * Compiled at run time against the JDK under test's own jvmti.h; see
 * JvmtiHeapTest.java for the Java side.  All JVMTI-allocated buffers are
 * released with Deallocate per the specification.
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

static void emitlong(const char* key, jlong value) {
    char number[64];
    snprintf(number, sizeof number, "%lld", (long long)value);
    emit(key, number);
}

static void emitint(const char* key, jint value) {
    char number[64];
    snprintf(number, sizeof number, "%d", (int)value);
    emit(key, number);
}

typedef struct {
    jlong total;
    jlong with12345;
    jlong with54321;
} heap_data_t;

static jvmtiIterationControl JNICALL onHeapObject(jlong class_tag, jlong size,
                                                  jlong* tag_ptr, void* user_data) {
    heap_data_t* d = (heap_data_t*)user_data;
    (void)class_tag; (void)size;
    d->total++;
    if (tag_ptr != NULL) {
        if (*tag_ptr == 12345L) d->with12345++;
        else if (*tag_ptr == 54321L) d->with54321++;
    }
    return JVMTI_ITERATION_CONTINUE;
}

JNIEXPORT jint JNICALL Agent_OnLoad(JavaVM* vm, char* options, void* reserved) {
    jvmtiEnv* jvmti = NULL;
    jvmtiCapabilities caps;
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
    caps.can_tag_objects = 1;
    rc = (*jvmti)->AddCapabilities(jvmti, &caps);
    emitint("addcaps.rc", rc);

    return JNI_OK;
}

JNIEXPORT void JNICALL Agent_OnUnload(JavaVM* vm) {
    (void)vm;
    emit("unload", "yes");
}

JNIEXPORT void JNICALL Java_HeapProbe_getUntagged(JNIEnv* env, jclass klass, jobject object) {
    jvmtiEnv* jvmti = g_jvmti;
    jlong value = 0;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    if ((*jvmti)->GetTag(jvmti, object, &value) == JVMTI_ERROR_NONE)
        emitlong("untagged.value", value);
}

JNIEXPORT void JNICALL Java_HeapProbe_setGetTag(JNIEnv* env, jclass klass, jobject object, jlong tag) {
    jvmtiEnv* jvmti = g_jvmti;
    jlong readback = 0;
    jint rc;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    rc = (*jvmti)->SetTag(jvmti, object, tag);
    emitint("roundtrip.set.rc", rc);
    rc = (*jvmti)->GetTag(jvmti, object, &readback);
    emitint("roundtrip.get.rc", rc);
    emitlong("roundtrip.value", readback);
}

JNIEXPORT void JNICALL Java_HeapProbe_getTagged(JNIEnv* env, jclass klass, jobject object) {
    jvmtiEnv* jvmti = g_jvmti;
    jlong value = 0;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    if ((*jvmti)->GetTag(jvmti, object, &value) == JVMTI_ERROR_NONE)
        emitlong("tagged.value", value);
}

JNIEXPORT void JNICALL Java_HeapProbe_tagOther(JNIEnv* env, jclass klass, jobject object, jlong tag) {
    jvmtiEnv* jvmti = g_jvmti;
    jlong readback = 0;
    jint rc;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    rc = (*jvmti)->SetTag(jvmti, object, tag);
    emitint("other.set.rc", rc);
    if ((*jvmti)->GetTag(jvmti, object, &readback) == JVMTI_ERROR_NONE)
        emitlong("other.value", readback);
}

JNIEXPORT void JNICALL Java_HeapProbe_iterateTagged(JNIEnv* env, jclass klass) {
    jvmtiEnv* jvmti = g_jvmti;
    heap_data_t data;
    jint rc;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    memset(&data, 0, sizeof data);
    rc = (*jvmti)->IterateOverHeap(jvmti, JVMTI_HEAP_OBJECT_TAGGED,
                                   onHeapObject, &data);
    emitint("iterate.rc", rc);
    emitlong("iterate.count", data.total);
    emitlong("iterate.tag12345", data.with12345);
    emitlong("iterate.tag54321", data.with54321);
}

JNIEXPORT void JNICALL Java_HeapProbe_getObjectsWithTag(JNIEnv* env, jclass klass, jlong tag) {
    jvmtiEnv* jvmti = g_jvmti;
    jint count = 0;
    jobject* objects = NULL;
    jlong* tags = NULL;
    jint rc;
    (void)env; (void)klass;

    if (jvmti == NULL) return;
    rc = (*jvmti)->GetObjectsWithTags(jvmti, 1, &tag, &count, &objects, &tags);
    emitint("gowt.rc", rc);
    emitint("gowt.count", count);
    if (rc == JVMTI_ERROR_NONE && count > 0 && tags != NULL) {
        emitlong("gowt.tag", tags[0]);
    } else {
        emitlong("gowt.tag", -1);
    }
    if (objects != NULL)
        (*jvmti)->Deallocate(jvmti, (unsigned char*)objects);
    if (tags != NULL)
        (*jvmti)->Deallocate(jvmti, (unsigned char*)tags);
}
