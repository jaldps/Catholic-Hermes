# Laboratorio de compilación (F3)

Candidatos locales y reproducibles de [03-compilacion.md](../../docs/projects/rendimiento/03-compilacion.md).
Informe y matriz A–E: [informes/F3.md](../../docs/projects/rendimiento/informes/F3.md).

Nada de esta carpeta interviene en una compilación normal ni en la de publicación: solo actúa si se
pasa `-I tools/perf-lab/perf-lab.gradle` a mano. Se niega a combinarse con `tools/hermes-preview.gradle`,
a firmar con la clave de publicación o con cualquier clave cuyo titular no sea
`CN=Catholic1 perf lab (throwaway)`.

| Archivo | Para qué |
|---|---|
| `perf-lab.gradle` | Script de inicio. `-PperfLab=A|B|C`, `-PperfLabKeystore=…`, contraseña en `PERF_LAB_STORE_PASSWORD`. Paquete `…qvmrpx.perflab`, etiqueta «Catholic1 Lab». |
| `r8-lab.pro` | Reglas R8 del candidato C (atributos de reflexión, Sherpa-ONNX por JNI, Room). |
| `r8-moshi.pro` | Generado por `moshi_keep.py`: clases que Moshi lee por reflexión. No editar a mano. |
| `moshi_keep.py` | Calcula esas clases desde el código. `--check r8-moshi.pro` falla si el código cambió. |
| `dump-config.gradle` | Solo lectura: imprime la configuración efectiva de cada variante. |
| `inspect_apks.py` | Comandos de inspección de la ficha, tabla A/B/C, símbolos que C debe conservar y paridad. |
| `emulator_smoke.sh` | Humo funcional en emulador (CI). No mide rendimiento. |

## Compilar en local (con Android SDK)

```sh
pw=$(openssl rand -hex 24); export PERF_LAB_STORE_PASSWORD=$pw
keytool -genkeypair -keystore /tmp/perflab.keystore -storetype PKCS12 -storepass "$pw" -keypass "$pw" \
  -alias perflab -keyalg RSA -keysize 2048 -validity 3 -dname "CN=Catholic1 perf lab (throwaway)" -noprompt
./gradlew --no-configuration-cache -I tools/perf-lab/perf-lab.gradle -PperfLab=C \
  -PperfLabKeystore=/tmp/perflab.keystore :app:assembleDebug
```

La salida es `app/build/outputs/apk/debug/app-debug.apk`; el mapping de C queda en
`app/build/outputs/mapping/debug/` y no debe subirse a ningún sitio público. Para instalar en un
teléfono de pruebas: `adb install -r app-debug.apk` (paquete distinto de la app personal; no hace
falta ni se debe desinstalar nada). A, B y C de una misma ejecución comparten clave, así que se
pueden instalar uno sobre otro con `adb install -r`.

En CI lo hace `.github/workflows/perf-build.yml`, que solo se ejecuta al subir la rama `ext/perf-build`.
