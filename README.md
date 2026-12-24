# 🦞 Langosta Store - Suite Integral de Pruebas Automatizadas (POS e Inventario)

Proyecto final de automatización de pruebas funcionales y de integración para **Langosta Store** (Tienda de Cómputo y Tecnología - Perú, moneda PEN con desglose tributario de IGV 18%).

## 🛠️ Stack Tecnológico
* **Backend & Web App:** Java 27 + Spring Boot (`localhost:8080`)
* **Pruebas Unitarias:** JUnit 5 (`InventarioServiceTest`)
* **Pruebas de API REST:** Postman Collection v2.1 (`postman/LangostaStore_API_Postman.json`)
* **Automatización Web E2E:** Selenium WebDriver (Microsoft Edge)
* **Patrón de Diseño:** Page Object Model (`POM`)
* **Framework de Ejecución y Datos:** TestNG (`@DataProvider`, prioridades y reportes)

## 📂 Estructura del Proyecto
* `src/main/java/.../inventario/` → Servidor Spring Boot, `VentaApiController` (`/api/productos`, `/api/ventas`) e `InventarioService` (lógica de precios PEN e IGV 18%).
* `src/main/resources/static/` → Interfaces web (`login.html`, `productos.html`, `nueva-venta.html`).
* `src/test/java/.../inventario/pages/` → Clases **Page Object Model** (`LoginPage`, `ProductosPage`, `NuevaVentaPage`) con `WebDriverWait` y XPath dinámico.
* `src/test/java/.../inventario/tests/` → Suite E2E `LangostaStoreSuiteTest` con TestNG y `@DataProvider`.
* `postman/` → Colección automatizada con 10 aserciones HTTP (incluyendo pruebas negativas `400 Bad Request`).
* `capturas/` → Evidencias automáticas PNG generadas durante la ejecución.

## ▶️ Orden de Ejecución
1. Iniciar `VentasInventarioApplication.java` (`http://localhost:8080`).
2. Ejecutar `InventarioServiceTest.java` (JUnit 5 - 3 pruebas unitarias).
3. Ejecutar la colección `postman/LangostaStore_API_Postman.json` en Postman Runner (10 aserciones).
4. Ejecutar `LangostaStoreSuiteTest.java` (TestNG - 5 pruebas web E2E).
