> [!IMPORTANT]
> **Mapa de repositorios Agrotec — no confundir**
>
> - **`AGROTEC-GUINEA` (este repo):** app Android/código móvil y presentación pública del proyecto.
> - **[`agrotec-production`](https://github.com/Tranquilino1/agrotec-production):** backend web en Vercel, API, modelo local del servidor, iOS y releases/descargas APK.
>
> La descarga oficial vive en `agrotec-production`/Vercel; el código Android y la vitrina pública viven aquí.

<div align="center">

![Agrotec — Diagnóstico agrícola con IA para Guinea Ecuatorial](docs/images/banner.jpg)

# 🌿 Agrotec

### Diagnóstico agrícola con inteligencia artificial para Guinea Ecuatorial

Fotografía una hoja, un fruto o la planta completa y recibe un informe claro con
la condición probable, su severidad, síntomas, tratamiento natural y comercial,
dosis para mochila de 15 L y seguimiento a 7 y 14 días.

[![Android](https://img.shields.io/badge/Android-3.1.0-3DDC84?logo=android&logoColor=white)](https://github.com/Tranquilino1/agrotec-production/releases/tag/v3.1.0)
[![iOS](https://img.shields.io/badge/iOS-3.0.0%20unsigned-000000?logo=apple&logoColor=white)](#ios)
[![Backend](https://img.shields.io/badge/Backend-Vercel-000000?logo=vercel&logoColor=white)](https://agrotec-production.vercel.app)
[![Coste](https://img.shields.io/badge/Infraestructura-coste%20cero-1B7A43)](#arquitectura)
[![Offline](https://img.shields.io/badge/Modo-offline%20local-F2A900)](#modo-offline)

**[📲 Descargar Agrotec 3.1](https://agrotec-production.vercel.app/Agrotec_3.1.apk)** ·
**[🌐 Página de descarga con QR](https://agrotec-production.vercel.app/descargar.html)** ·
**[📦 Release en GitHub](https://github.com/Tranquilino1/agrotec-production/releases/tag/v3.1.0)**

<img src="docs/images/qr-descarga.png" alt="QR de descarga de Agrotec" width="180">

</div>

---

## El problema

En Guinea Ecuatorial, muchos agricultores detectan las enfermedades de sus
cultivos cuando el daño ya está avanzado. El acceso a un agrónomo no siempre es
inmediato, la conectividad es irregular y una decisión tardía puede costar la
cosecha. Cultivos clave como el cacao, la yuca, el plátano o el maíz necesitan
una primera orientación rápida, en español y desde el teléfono que el agricultor
ya lleva en el bolsillo.

## La solución

**Agrotec** convierte el móvil en un primer triaje fitosanitario:

1. **Diagnosticar o identificar** — cámara inmersiva con marco 4:5, enfoque
   táctil, linterna y selector de órgano (hoja, fruto, tallo o planta).
2. **Informe claro** — cultivo, condición probable, confianza, severidad, área
   afectada, descripción y síntomas.
3. **Tratamiento accionable** — opción natural y comercial, dosis calculada
   para mochila de 15 L, prevención y medidas de seguridad.
4. **Seguimiento** — recordatorio de revisión a los 7 y 14 días y nuevo escaneo.
5. **Asistente agrícola** — chat con voz para preguntas de agronomía, con
   contexto opcional del último diagnóstico.
6. **Mi finca** — historial local de diagnósticos con foto, fecha, provincia y
   resultado, sin necesidad de cuenta.

## Capturas

| Inicio | Cámara | Escaneo | Resultado |
|---|---|---|---|
| ![Inicio](docs/images/01-inicio.jpg) | ![Cámara](docs/images/02-camara.jpg) | ![Escaneo](docs/images/03-escaneo-3d.jpg) | ![Resultado](docs/images/04-resultado.jpg) |

*Interfaz Agrotec 3.x: fotografía de cacao/Bioko, cristal esmerilado, navegación
flotante y animaciones 3D ligeras que respetan el modo de movimiento reducido.*

## Funciones

- 📷 Cámara directa tras conceder el permiso, con marco de encuadre, galería y
  cámara del sistema como respaldo.
- 🧠 Diagnóstico por IA en cascada gratuita con respaldo local (ver arquitectura).
- 🔌 **Modo offline** automático si no hay conexión o las API fallan.
- 🗣️ Lectura por voz del diagnóstico y del tratamiento, activable y con
  velocidad ajustable.
- 🎙️ Asistente por texto y voz en español.
- 📍 Provincia seleccionable entre las 8 provincias de Guinea Ecuatorial.
- 🔒 Sin claves de IA dentro de la app: todo pasa por el backend.

## Arquitectura

```text
┌─────────────────────────────┐        ┌──────────────────────────────────────┐
│  App Android 3.1 / iOS 3.0  │  HTTPS │  Backend en Vercel (coste cero)      │
│  cámara · historial · voz   │ ─────► │  /api/diagnose · /api/assistant       │
│  modelo local offline       │        │                                      │
└─────────────────────────────┘        │  Cascada gratuita de visión:         │
                                       │  1. Gemini Flash-Lite                │
                                       │  2. OpenRouter (modelo free)         │
                                       │  3. Groq                             │
                                       │  4. Cloudflare Workers AI            │
                                       │  5. Modelo local ONNX en el servidor │
                                       └──────────────────────────────────────┘
```

- Si un proveedor agota su cuota gratuita o falla, Agrotec prueba el siguiente
  sin coste para el agricultor.
- Capacidad estimada de la cascada: **~820 diagnósticos/día** en el mejor caso;
  planificación prudente: **~650/día**. Son cuotas gratuitas de terceros y
  pueden cambiar.
- Las claves viven solo como variables secretas del servidor, nunca en la app.

### Modo offline

Si no hay red o todos los proveedores fallan, entra un modelo local
(MobileNetV3-Small INT8, ONNX, licencia MIT) alojado en el servidor y también
dentro de la app Android. Cubre 5 clases de hoja —mancha angular de la judía,
mosaico de la yuca, hoja de maíz sana, tizón norteño y roya común del maíz— con
umbral alto de confianza: fuera de ese dominio devuelve un resultado
**«no concluyente»** honesto en lugar de inventar una enfermedad.

## Descarga e instalación

| Plataforma | Enlace | Notas |
|---|---|---|
| Android 7+ | [Agrotec_3.1.apk](https://agrotec-production.vercel.app/Agrotec_3.1.apk) | Instala sobre la 3.0 conservando el historial |
| Android (GitHub) | [Release v3.1.0](https://github.com/Tranquilino1/agrotec-production/releases/tag/v3.1.0) | Misma APK, hash verificable |
| Web / QR | [agrotec-production.vercel.app/descargar.html](https://agrotec-production.vercel.app/descargar.html) | Página de descarga con QR |
| iOS | Compilada 3.0.0 (IPA sin firmar) | Requiere firma Apple Developer para instalar/TestFlight |

SHA-256 de la APK 3.1:
`6fa38788a2a733df74b11001efe90f9985bbedc635c5fd807dff2e1a86ab4589`

Si Android no permite actualizar una versión antigua de AgroScan/Agrotec por
cambio de firma, desinstálala primero y vuelve a instalar.

## Uso

1. Abre Agrotec y elige **Diagnosticar** o **Identificar**.
2. Concede el permiso de cámara: se abre directamente.
3. Encuadra la hoja, fruto o planta dentro del marco y captura.
4. Revisa la foto y pulsa analizar.
5. Lee el informe, aplica el tratamiento y programa el seguimiento.

Consejo: luz natural, fondo simple y una sola hoja o fruto por foto mejoran el
diagnóstico.

## Cultivos

La IA en la nube orienta sobre cultivos de Guinea Ecuatorial como cacao,
plátano, yuca, malanga, café, maíz, judía y hortalizas. El modelo offline
local está limitado a hojas de judía, yuca y maíz (ver limitaciones).

## Privacidad y seguridad

- Sin claves ni proveedores de IA dentro de la aplicación.
- Comunicación cifrada por HTTPS; historial guardado localmente en el teléfono.
- Panel de administración protegido con token; sin autenticación devuelve 401.
- Validación de imagen real antes de diagnosticar: un archivo que no sea foto
  se rechaza.
- Las fotos se envían al backend solo para generar el diagnóstico.

## Estado y limitaciones honestas

Agrotec es un **piloto funcional**, no un sustituto del agrónomo ni de un
diagnóstico de laboratorio.

- La precisión depende del proveedor de IA que responda y de la calidad de la
  foto; aún falta una evaluación sistemática con fotos de campo de Guinea
  Ecuatorial.
- El modelo offline no diagnostica cacao, plátano ni café todavía.
- Las cuotas gratuitas pueden cambiar; por eso existe el respaldo local.
- iOS está compilada pero sin firmar: falta cuenta Apple Developer para
  TestFlight/App Store.
- Pendiente: rotar secretos antiguos de base de datos y publicar en tiendas.

## Roadmap

- [ ] Modelo local específico de cacao entrenado con datos de campo locales.
- [ ] Evaluación de precisión con agrónomos y fotos reales de Guinea Ecuatorial.
- [ ] Publicación en Google Play (AAB) y TestFlight.
- [ ] Sincronización opcional del historial y alertas por provincia.
- [ ] Más idiomas locales además del español.

## Autor

**Tranquilino Mba Ncogo Andeme (Aris)** — Ingeniería Informática y de Gestión
de Sistemas, Universidad Afro-Americana de África Central (AAUCA), Ciudad de la
Paz, Guinea Ecuatorial.

Proyecto presentado en el II Foro Nacional de IA AAUCA 2026 y ganador del
Hackathon Deep Learning Indaba Guinea Ecuatorial 2026.

- GitHub: [@Tranquilino1](https://github.com/Tranquilino1)
- Backend y releases: [agrotec-production](https://github.com/Tranquilino1/agrotec-production)

## Licencia

Sin licencia pública declarada por el momento. Todos los derechos reservados
por el autor. El modelo local de respaldo se distribuye bajo licencia MIT de
sus autores originales.

---

<div align="center">

**Agrotec — tecnología agrícola hecha en Guinea Ecuatorial** 🇬🇶

</div>
