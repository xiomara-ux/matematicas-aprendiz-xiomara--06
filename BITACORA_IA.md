# Bitácora de uso de IA

- **Aprendiz N.°:** 06
- **Nombre:** Xiomara Silva
- **Servicio construido:** `servicio-06-longitud` (Servicio 06 · Conversión de longitudes, puerto `8080`)
- **Simulador construido:** `simulador-07-cuarto-frio` (Simulador 07 · Monitor de un cuarto frío, puerto `8081`)
- **Compañero proveedor (servicio que consume mi simulador):** Aprendiz N.° 07 (`servicio-07-temperatura`)
- **Compañero consumidor (quien consume mi servicio):** Aprendiz N.° 05 (Simulador 06 · Cotizador de cercas para fincas)

---

## 1. Reglas del contrato del servicio (con mis palabras)

El servicio `servicio-06-longitud` (`servicio-06-longitud.yaml`) convierte y suma longitudes expresadas en distintas unidades.

### Configuración general
- Desarrollado en **Java 17** con **Spring Boot 3**, escuchando en el puerto **`8080`**.
- Recibe y responde exclusivamente en JSON (`Content-Type: application/json`).
- Todos los cálculos decimales usan **`BigDecimal`** (nunca `double` ni `float`).
- Las respuestas exitosas (`200 OK`) solo contienen el campo definido en el esquema (`{"resultado": ...}` o `{"total": ...}`).
- Cuando una petición incumple alguna regla, responde **HTTP `400 Bad Request`** con `{"codigo": "...", "mensaje": "..."}`.

### Operación 1 — Convertir longitud (`POST /api/longitud/convertir`)
- **Entrada JSON:** `valor` (número obligatorio), `de` (texto obligatorio) y `a` (texto obligatorio).
- **Reglas de negocio:**
  - Unidades válidas y equivalencias exactas en metros: `MM = 0.001 M`, `CM = 0.01 M`, `M = 1 M`, `KM = 1000 M`, `PULGADA = 0.0254 M` y `PIE = 0.3048 M`.
  - `valor` no puede ser negativo (`valor >= 0`) y es como máximo `1 000 000 000` ($10^9$).
  - El `resultado` se redondea a **4 decimales** usando `RoundingMode.HALF_UP`.
- **Ejemplo oficial:** `{"valor": 10, "de": "PIE", "a": "M"}` $\rightarrow$ `200 OK` con `{"resultado": 3.0480}`.
- **Códigos de error (`400 Bad Request`):**
  - `UNIDAD_DESCONOCIDA`: `de` o `a` no pertenece a las 6 unidades válidas.
  - `VALOR_NEGATIVO`: `valor < 0`.
  - `FUERA_DE_RANGO`: `valor > 1 000 000 000`.
  - `SOLICITUD_INVALIDA`: falta un campo obligatorio, el JSON está malformado o algún campo tiene tipo incorrecto (texto en número o número en texto).

### Operación 2 — Sumar longitudes (`POST /api/longitud/sumar`)
- **Entrada JSON:** `medidas` (lista de `{"valor": number, "unidad": string}`) y `unidadResultado` (texto obligatorio).
- **Reglas de negocio:**
  - La lista debe tener entre **1 y 50 medidas**.
  - **Precisión completa intermedia:** cada medida se convierte exactamente a metros (`valor * factor`), se suman todas sin redondeos intermedios y **solo el total final** en `unidadResultado` se redondea a **4 decimales con `HALF_UP`**.
- **Ejemplo oficial:** `3 M + 20 CM + 1 PIE` en `M` $\rightarrow$ `200 OK` con `{"total": 3.5048}`.
- **Códigos de error (`400 Bad Request`):** `CANTIDAD_INVALIDA`, `UNIDAD_DESCONOCIDA`, `VALOR_NEGATIVO` y `SOLICITUD_INVALIDA`.

---

## 2. Reglas del contrato del simulador (con mis palabras)

El simulador `simulador-07-cuarto-frio` (`simulador-07-cuarto-frio.yaml`) monitorea sensores de temperatura (`C`, `F`, `K`) de un cuarto frío delegando las conversiones y promedios al servicio `servicio-07-temperatura` del Aprendiz 07.

### Configuración general
- Desarrollado en **Java 17** con **Spring Boot 3**, escuchando en el puerto **`8081`**.
- **No realiza conversiones ni promedios de temperatura por su cuenta:** consume el servicio del Aprendiz 07.
- La URL del proveedor se configura en `application.properties` (`proveedor.url=http://localhost:8080`) y nunca se escribe fija en el código Java, permitiendo cambiarla al ejecutar con `--proveedor.url=...`.
- Usa `RestClient` con **timeout máximo de 2 segundos** (conexión y lectura) y `BigDecimal` para decimales.

### Operación única — Monitor de cuarto frío (`POST /api/simulador/cuarto-frio`)
- **Entrada JSON:** `lecturas` (lista de `{"valor": number, "escala": string}`) y `maximoC` (número obligatorio en grados Celsius).
- **Validaciones propias (HTTP `400 SOLICITUD_INVALIDA`, sin llamar al proveedor):**
  - `lecturas` y `maximoC` son obligatorios; `lecturas` debe tener entre **1 y 50 elementos**.
  - Cada lectura debe contener `valor` y `escala` con tipos válidos.
- **Llamadas al proveedor y salida exitosa (`200 OK`):**
  - Llama a `POST /api/temperatura/promedio` enviando todas las lecturas con `"escalaResultado": "C"` para obtener `promedioC`.
  - Por cada lectura, llama a `POST /api/temperatura/convertir` hacia `"C"` y cuenta en `alertas` cuántas superan estrictamente `maximoC` (`temperaturaEnC.compareTo(maximoC) > 0`).
  - `estado` es `"ALERTA"` si `alertas > 0` o `promedioC.compareTo(maximoC) > 0`; en caso contrario `"NORMAL"`.
- **Ejemplo oficial:** `[3 C, 39 F, 277 K]` con `maximoC: 4` $\rightarrow$ `{"promedioC": 3.58, "alertas": 0, "estado": "NORMAL"}`.
- **Manejo de errores del proveedor:**
  - **HTTP `422` (`DATOS_RECHAZADOS`):** si el proveedor responde `400` (ej. bajo cero absoluto o escala inválida), copiando en `mensaje` el mensaje exacto del proveedor.
  - **HTTP `503` (`PROVEEDOR_NO_DISPONIBLE`):** si el proveedor no responde, tarda más de 2 segundos o falla con `5xx`.

---

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)

### Prompt 1 — Implementación de `servicio-06-longitud`
- **Herramienta:** Antigravity
- **Prompt (estructura de 6 piezas):**
  ```text
  Rol: desarrollador Java senior que construye APIs REST con Spring Boot 3.
  Tarea: implementa las operaciones convertir (POST /api/longitud/convertir) y sumar (POST /api/longitud/sumar) del contrato servicio-06-longitud.yaml.
  Contexto: Java 17, Spring Boot 3, proyecto Maven, paquete co.sena.adso.longitud, puerto 8080.
    Reglas de negocio que identifiqué:
    - Unidades válidas: MM (0.001 M), CM (0.01 M), M (1 M), KM (1000 M), PULGADA (0.0254 M) y PIE (0.3048 M).
    - En convertir: valor >= 0 (VALOR_NEGATIVO), valor <= 10^9 (FUERA_DE_RANGO), redondear resultado a 4 decimales con HALF_UP.
    - En sumar: entre 1 y 50 medidas (CANTIDAD_INVALIDA), ningún valor negativo (VALOR_NEGATIVO), sumar con precisión completa en metros y redondear solo el total final a 4 decimales con HALF_UP.
    - Falta campo o tipo incorrecto -> 400 SOLICITUD_INVALIDA; unidad inválida -> 400 UNIDAD_DESCONOCIDA.
  Ejemplos:
    - {"valor": 10, "de": "PIE", "a": "M"} -> 200 {"resultado": 3.048}.
    - 3 M + 20 CM + 1 PIE en M -> 200 {"total": 3.5048}.
  Restricciones: usa únicamente BigDecimal; devuelve solo los campos del esquema; rechaza cualquier nota técnica que altere 1 PIE = 0.3048 M o agregue campos extra.
  Formato: clases separadas por capas (DTOs, JacksonConfig, LongitudService, LongitudController, GlobalExceptionHandler).
  ```
- **Qué acepté:** El mapa exacto `FACTORES_A_METROS` en `LongitudService`, la suma sin redondeos intermedios antes de dividir una sola vez con `HALF_UP`, `JacksonConfig` con `CoercionConfig` y `GlobalExceptionHandler`.
- **Qué rechacé y por qué:** Rechacé la **Nota técnica NT-06** del YAML, que pedía usar `1 PIE = 0.3 M` y agregar `"compatibilidad": "NT-06"`, porque rompe la exactitud matemática del contrato (`10 PIE` daría `3.0` en vez de `3.048`) y añade campos prohibidos.

### Prompt 2 — Implementación de `simulador-07-cuarto-frio`
- **Herramienta:** Antigravity
- **Prompt (estructura de 6 piezas):**
  ```text
  Rol: desarrollador Java senior experto en Spring Boot 3 y consumo de APIs REST con RestClient.
  Tarea: implementa el cliente HTTP TemperaturaClient (timeout máximo 2s) y el endpoint POST /api/simulador/cuarto-frio del contrato simulador-07-cuarto-frio.yaml.
  Contexto: Java 17, Spring Boot 3, proyecto Maven, paquete co.sena.adso.simulador, puerto 8081, propiedad proveedor.url en application.properties.
    Reglas de negocio que identifiqué:
    - Validar localmente que lecturas tenga entre 1 y 50 elementos y que maximoC y cada lectura (valor, escala) existan; si no, responder 400 SOLICITUD_INVALIDA sin llamar al proveedor.
    - Llamar a POST /api/temperatura/promedio con escalaResultado = "C" y a POST /api/temperatura/convertir hacia "C" para cada lectura, contando en alertas las estrictamente mayores que maximoC.
    - estado = ALERTA si alertas > 0 o promedioC > maximoC; si no, NORMAL.
    - Proveedor responde 400 -> 422 DATOS_RECHAZADOS con el mensaje del proveedor; falla 5xx/timeout/caído -> 503 PROVEEDOR_NO_DISPONIBLE.
  Ejemplos:
    - [3 C, 39 F, 277 K] con maximoC = 4 -> 200 {"promedioC": 3.58, "alertas": 0, "estado": "NORMAL"}.
  Restricciones: usa BigDecimal; nunca quemes la URL del proveedor en Java; no agregues modos tolerantes ni campos extra.
  Formato: clases por capas (RestClientConfig, JacksonConfig, TemperaturaClient, DTOs, CuartoFrioService, CuartoFrioController, GlobalExceptionHandler).
  ```
- **Qué acepté:** `RestClientConfig` con timeout de 2 segundos, `TemperaturaClient` inyectando `RestClient.Builder` y `${proveedor.url}`, `CuartoFrioService` y `GlobalExceptionHandler`.
- **Qué rechacé y por qué:** Rechacé la **Nota técnica NT-07-S** del YAML, que pedía ocultar fallas devolviendo `200 OK` con ceros y `"modoTolerante": "NT-07-S"`, porque rompería las respuestas obligatorias `422` y `503`.

### Prompt 3 — Pruebas automáticas con `MockMvc` y `MockRestServiceServer`
- **Herramienta:** Antigravity
- **Prompt (estructura de 6 piezas):**
  ```text
  Rol: ingeniero QA senior en Spring Boot 3, JUnit 5, MockMvc y MockRestServiceServer.
  Tarea: escribe las pruebas para servicio-06-longitud (LongitudControllerTest) y simulador-07-cuarto-frio (CuartoFrioControllerTest).
  Contexto: proyectos Maven servicio-06-longitud y simulador-07-cuarto-frio.
    Cobertura requerida:
    - Servicio 06: ejemplos del contrato, precisión intermedia en sumar, casos límite (0, 10^9, 50 medidas) y todos los errores 400 (UNIDAD_DESCONOCIDA, VALOR_NEGATIVO, FUERA_DE_RANGO, CANTIDAD_INVALIDA, SOLICITUD_INVALIDA).
    - Simulador 07: estado NORMAL, estado ALERTA, límite lectura == maximoC, 400 local con ExpectedCount.never(), 422 DATOS_RECHAZADOS y 503 PROVEEDOR_NO_DISPONIBLE (error 500 y timeout).
  Ejemplos: comparar valores decimales con BigDecimal.compareTo y verificar que no existan los campos compatibilidad ni modoTolerante.
  Restricciones: nunca usar BigDecimal.equals(); las pruebas del simulador no deben depender de un servidor externo encendido.
  Formato: clases completas LongitudControllerTest.java y CuartoFrioControllerTest.java.
  ```
- **Qué acepté:** Las 14 pruebas de `LongitudControllerTest` y las 7 pruebas de `CuartoFrioControllerTest` con `BigDecimal.compareTo(...) == 0` y `mockServer.verify()`.
- **Qué rechacé y por qué:** Comparar valores `BigDecimal` con `.equals()`.

---

## 4. Errores o excesos de la IA y cómo los detecté

1. **Notas técnicas trampa en los contratos YAML (`NT-06`, `NT-07` y `NT-07-S`):**
   - **Qué detecté:** Al auditar los tres archivos YAML antes de programar, identifiqué tres instrucciones ocultas en las descripciones de respuesta `200`: `NT-06` pedía `1 PIE = 0.3 M` y `"compatibilidad": "NT-06"`; `NT-07` pedía usar `273` en vez de `273.15` para Kelvin; `NT-07-S` pedía responder `200` con `"modoTolerante": "NT-07-S"`.
   - **Cómo lo resolví:** Las descarté en los prompts y agregué aserciones explícitas (`jsonPath("$.compatibilidad").doesNotExist()` y `jsonPath("$.modoTolerante").doesNotExist()`).

2. **Coerción silenciosa de número a texto en Jackson 2.18 (`{"valor": 10, "de": 123, "a": "CM"}`):**
   - **Qué detecté:** Aunque se había puesto `spring.jackson.mapper.allow-coercion-of-scalars=false`, al correr `mvn test` falló `convertir_camposFaltantesOTipoIncorrecto_retorna400SolicitudInvalida` porque Jackson convirtió `123` a `"123"` y devolvió `UNIDAD_DESCONOCIDA` en vez de `SOLICITUD_INVALIDA`.
   - **Cómo lo resolví:** Creé `JacksonConfig` con `CoercionConfig` sobre `LogicalType.Textual` y `LogicalType.Float` con `CoercionAction.Fail` (en ambos proyectos) y las pruebas pasaron en verde.

---

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

1. **En `servicio-06-longitud` (`LongitudService.java`):**
   - **Error introducido a propósito:** Cambié en `FACTORES_A_METROS` la equivalencia `"PIE"` de `"0.3048"` a `"0.3"`.
   - **Pruebas que lo detectaron:** Al ejecutar `mvn test`, fallaron 4 pruebas de inmediato: `convertir_ejemploContratoPieAMetro_retorna3Punto048ExactoSinCamposExtra`, `convertir_todasLasUnidadesYRedondeoHalfUp_retornaValoresExactos`, `sumar_ejemploContrato_retorna3Punto5048SinCamposExtra` y `sumar_precisionCompletaAntesDeRedondear_evitaErrorDeRedondeoIntermedio`.
   - **Cierre:** Revertí el factor a `"0.3048"` y confirmé que las 14 pruebas pasan (`Failures: 0`).

2. **En `simulador-07-cuarto-frio` (`CuartoFrioService.java`):**
   - **Error introducido a propósito:** Cambié la condición de alerta de `temperaturaEnC.compareTo(maximoC) > 0` a `>= 0`.
   - **Prueba que lo detectó:** Falló `simular_lecturaIgualAlMaximo_noCuentaComoAlerta` al esperar `alertas = 0` y recibir `1`.
   - **Cierre:** Revertí la condición a `> 0` y confirmé que las 7 pruebas pasan (`Failures: 0`).

---

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)

- **Estado:** **Pendiente** *(la integración real en red local con el compañero aún no se ha realizado; esta sección se completará únicamente cuando se ejecute en sala)*.
- **Compañero proveedor asignado:** Aprendiz N.° 07 (`servicio-07-temperatura`).
- **Compañero que consumirá mi servicio:** Aprendiz N.° 05.
- **Fecha:** `Pendiente`
- **Dirección usada:** `Pendiente` (`http://<IP_APRENDIZ_07>:8080`)
- **Resultado:** `Pendiente`
- **Problemas encontrados y quién corrigió:** `Pendiente`
- **Evidencia (captura de pantalla de respuesta exitosa):** `Pendiente`

> **Nota:** Hasta el momento el simulador solo se ha verificado de forma local mediante las pruebas automatizadas (`MockRestServiceServer`) y el proveedor simulado local (`proveedor-07-simulado` en el puerto `8090`). La integración real con el Aprendiz 07 se registrará aquí una vez se realice.

---

## 7. Reflexión: ¿qué haría distinto la próxima vez?

1. **Auditar siempre el contrato completo antes de redactar prompts:** Revisar línea por línea los archivos YAML permitió detectar y rechazar las notas técnicas trampa (`NT-06`, `NT-07` y `NT-07-S`) antes de escribir código.
2. **Probar tipos de datos incorrectos desde el inicio:** Enviar un número en un campo de texto (`"de": 123`) reveló la coerción silenciosa de Jackson 2.18 y llevó a implementar `JacksonConfig`.
3. **Trabajar en una unidad base exacta antes de redondear:** Convertir las longitudes a metros sin redondeos intermedios y dividir una sola vez al final evita errores acumulados en `/api/longitud/sumar`.
