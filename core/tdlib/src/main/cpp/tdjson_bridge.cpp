#include <dlfcn.h>
#include <jni.h>

#include <mutex>
#include <string>

namespace {

using TdCreateClientId = int (*)();
using TdSend = void (*)(int, const char *);
using TdReceive = const char *(*)(double);
using TdExecute = const char *(*)(const char *);

struct TdJsonApi {
    void *handle = nullptr;
    TdCreateClientId create_client_id = nullptr;
    TdSend send = nullptr;
    TdReceive receive = nullptr;
    TdExecute execute = nullptr;
};

std::mutex api_mutex;
TdJsonApi api;

void throw_illegal_state(JNIEnv *env, const char *message) {
    jclass exception_class = env->FindClass("java/lang/IllegalStateException");
    if (exception_class != nullptr) {
        env->ThrowNew(exception_class, message);
    }
}

void *load_symbol(JNIEnv *env, void *handle, const char *name) {
    void *symbol = dlsym(handle, name);
    if (symbol == nullptr) {
        std::string message = "Missing TDLib symbol: ";
        message += name;
        throw_illegal_state(env, message.c_str());
    }
    return symbol;
}

bool ensure_api(JNIEnv *env) {
    std::lock_guard<std::mutex> lock(api_mutex);
    if (api.handle != nullptr) {
        return true;
    }

    void *handle = dlopen("libtdjson.so", RTLD_NOW);
    if (handle == nullptr) {
        std::string message = "Unable to load libtdjson.so: ";
        const char *error = dlerror();
        message += error == nullptr ? "unknown error" : error;
        throw_illegal_state(env, message.c_str());
        return false;
    }

    api.handle = handle;
    api.create_client_id = reinterpret_cast<TdCreateClientId>(
        load_symbol(env, handle, "td_create_client_id"));
    api.send = reinterpret_cast<TdSend>(load_symbol(env, handle, "td_send"));
    api.receive = reinterpret_cast<TdReceive>(load_symbol(env, handle, "td_receive"));
    api.execute = reinterpret_cast<TdExecute>(load_symbol(env, handle, "td_execute"));

    return !env->ExceptionCheck();
}

jstring to_jstring(JNIEnv *env, const char *value) {
    if (value == nullptr) {
        return nullptr;
    }
    return env->NewStringUTF(value);
}

}  // namespace

extern "C" JNIEXPORT jint JNICALL
Java_com_lingbin_telegramtv_core_tdlib_TdJsonNative_createClientId(JNIEnv *env, jobject) {
    if (!ensure_api(env)) {
        return 0;
    }
    return api.create_client_id();
}

extern "C" JNIEXPORT void JNICALL
Java_com_lingbin_telegramtv_core_tdlib_TdJsonNative_send(
    JNIEnv *env,
    jobject,
    jint client_id,
    jstring request_json
) {
    if (!ensure_api(env)) {
        return;
    }
    const char *request = env->GetStringUTFChars(request_json, nullptr);
    if (request == nullptr) {
        return;
    }
    api.send(client_id, request);
    env->ReleaseStringUTFChars(request_json, request);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_lingbin_telegramtv_core_tdlib_TdJsonNative_receive(
    JNIEnv *env,
    jobject,
    jdouble timeout_seconds
) {
    if (!ensure_api(env)) {
        return nullptr;
    }
    return to_jstring(env, api.receive(timeout_seconds));
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_lingbin_telegramtv_core_tdlib_TdJsonNative_execute(
    JNIEnv *env,
    jobject,
    jstring request_json
) {
    if (!ensure_api(env)) {
        return nullptr;
    }
    const char *request = env->GetStringUTFChars(request_json, nullptr);
    if (request == nullptr) {
        return nullptr;
    }
    const char *response = api.execute(request);
    jstring result = to_jstring(env, response);
    env->ReleaseStringUTFChars(request_json, request);
    return result;
}
