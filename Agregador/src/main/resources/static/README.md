Frontend liviano (HTML + CSS + JS)
==================================

Dónde está
----------
Este frontend se sirve como estático desde Spring Boot (módulo Agregador):
- Carpeta: Agregador/src/main/resources/static
- URL: http://localhost:8080/ (al levantar el Agregador)

Ventaja: mismo host/puerto que la API -> no hay problemas de CORS.

Estructura
----------
- index.html: página principal
- css/styles.css: estilos base
- js/api.js: helper de fetch y mapeo de endpoints
- js/main.js: lógica de UI (cargar colecciones, hechos, enviar solicitud)
- assets/: recursos estáticos (imágenes, etc.)

Cómo probar en IntelliJ IDEA
----------------------------
1) Ejecutar el módulo Agregador (Spring Boot) con la clase:
   - org.example.agregador.AgregadorApplication
2) Abrir el navegador en: http://localhost:8080/
3) Usar los botones para listar colecciones y hechos, y el formulario para enviar una solicitud.

Plugins/Herramientas recomendadas en IntelliJ (opcionales)
---------------------------------------------------------
- HTML Tools (built-in): Autocompletado y formateo para HTML/CSS/JS.
- Live Edit (JetBrains): refresca la página al guardar (útil si sirvieras el HTML desde un servidor dev). Aquí no es imprescindible.
- HTTP Client (built-in): crear archivos .http para probar endpoints rápidamente.
- Swagger/OpenAPI UI: si ya tienen OpenAPI configurado, acceder a /swagger-ui.html o similar (según config) para ver docs.

Configuración de endpoints
--------------------------
Este front asume que la API vive en el mismo host/puerto (window.location.origin). Si necesitaras apuntar a otro puerto/host:
- Edita js/api.js y cambia BASE_URL por la URL deseada (ej: 'http://localhost:8081'). Ten en cuenta CORS en el backend si no es mismo origen.

Endpoints usados por defecto
----------------------------
- GET /colecciones
- GET /colecciones/{id}/hechos
- GET /hechos
- POST /solicitudes

Notas
-----
- Si tus DTOs tienen otras propiedades (ej.: los nombres reales de campos de título, etc.), ajusta el render en js/main.js (propiedades c.nombre, h.titulo, h.origen son tentativas/convencionales).
- Para mantenerlo simple no se agregó routing ni framework. Si el proyecto creciera, se puede migrar a un bundler ligero o a un framework, pero para ahora es suficiente con HTML/CSS/JS planos.
