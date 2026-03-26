cmake_minimum_required(VERSION 3.10.2)
project("edgeimpulse2")

# 1. Recolectar todos los archivos necesarios con las extensiones correctas (.cpp, .cc, .c)
file(GLOB_RECURSE EI_CLASSIFIER "edge-impulse-sdk/classifier/*.cpp" "edge-impulse-sdk/classifier/*.c" "edge-impulse-sdk/classifier/*.cc")
file(GLOB_RECURSE EI_DSP "edge-impulse-sdk/dsp/*.cpp" "edge-impulse-sdk/dsp/*.c" "edge-impulse-sdk/dsp/*.cc")
file(GLOB_RECURSE EI_TENSORFLOW "edge-impulse-sdk/tensorflow/*.cpp" "edge-impulse-sdk/tensorflow/*.c" "edge-impulse-sdk/tensorflow/*.cc")
file(GLOB_RECURSE EI_THIRD_PARTY "edge-impulse-sdk/third_party/*.cpp" "edge-impulse-sdk/third_party/*.c" "edge-impulse-sdk/third_party/*.cc")

# 2. IMPORTANTE: Extraer solo el puerto de Android para evitar el error de "duplicate symbol"
file(GLOB_RECURSE EI_PORTING "edge-impulse-sdk/porting/android/*.cpp" "edge-impulse-sdk/porting/android/*.c" "edge-impulse-sdk/porting/android/*.cc")

# 3. Recolectar el modelo de inferencia
file(GLOB_RECURSE EI_MODEL "model-parameters/*.cpp" "model-parameters/*.c" "model-parameters/*.cc")
file(GLOB_RECURSE EI_TFLITE "tflite-model/*.cpp" "tflite-model/*.c" "tflite-model/*.cc")

# 4. Crear la librería nativa para Android Studio
add_library(
        edgeimpulse2
        SHARED
        edge-impulse-bridge.cpp
        ${EI_CLASSIFIER}
        ${EI_DSP}
        ${EI_TENSORFLOW}
        ${EI_THIRD_PARTY}
        ${EI_PORTING}
        ${EI_MODEL}
        ${EI_TFLITE}
)

# Definir la variable del puerto de Android para el compilador
target_compile_definitions(edgeimpulse2 PRIVATE EI_PORTING_ANDROID=1)

# Solución obligatoria para la compatibilidad con Android 15+ (Paginación 16 KB)
set_target_properties(edgeimpulse2 PROPERTIES LINK_FLAGS "-Wl,-z,max-page-size=16384")

# Indicar los directorios donde se encuentran las cabeceras (.h)
target_include_directories(
        edgeimpulse2
        PRIVATE
        .
        edge-impulse-sdk
        edge-impulse-sdk/classifier
        edge-impulse-sdk/dsp
        edge-impulse-sdk/tensorflow
        edge-impulse-sdk/third_party
        model-parameters
        tflite-model
)

# Vincular la librería generada con los logs del sistema Android
find_library(log-lib log)
target_link_libraries(edgeimpulse2 ${log-lib})