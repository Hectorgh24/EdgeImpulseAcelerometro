#include <jni.h>
#include <string>
#include "edge-impulse-sdk/classifier/ei_run_classifier.h"
#include "model-parameters/model_metadata.h"

extern "C" JNIEXPORT jstring JNICALL
Java_com_empresa_edgeimpulse2_MainActivity_stringFromJNI(JNIEnv* env, jobject /* this */) {
    return env->NewStringUTF("SDK de Edge Impulse cargado correctamente");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_empresa_edgeimpulse2_MainActivity_classifyFeatures(JNIEnv* env, jobject /* this */, jfloatArray features) {
    // Convierte el arreglo de Kotlin a un puntero de C++
    jsize len = env->GetArrayLength(features);
    jfloat *body = env->GetFloatArrayElements(features, 0);

    // Asigna los datos a la estructura de señal requerida por el SDK
    signal_t signal;
    numpy::signal_from_buffer(body, len, &signal);

    // Ejecuta el clasificador
    ei_impulse_result_t result = { 0 };
    EI_IMPULSE_ERROR res = run_classifier(&signal, &result, false);

    // Libera la memoria del arreglo para evitar fugas de memoria
    env->ReleaseFloatArrayElements(features, body, 0);

    // Retorna error si la inferencia falla
    if (res != EI_IMPULSE_OK) {
        return env->NewStringUTF("Error,0,0");
    }

    // Identifica la etiqueta con el valor de confianza más alto
    int max_idx = 0;
    float max_val = 0.0;
    for (size_t ix = 0; ix < EI_CLASSIFIER_LABEL_COUNT; ix++) {
        if (result.classification[ix].value > max_val) {
            max_val = result.classification[ix].value;
            max_idx = ix;
        }
    }

    // Formatea la salida como "Etiqueta,Confianza,Anomalía"
    std::string output = std::string(result.classification[max_idx].label) + "," +
                         std::to_string((int)(max_val * 100)) + "," +
                         std::to_string(result.anomaly);

    return env->NewStringUTF(output.c_str());
}