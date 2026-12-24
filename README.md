# 🦞 Langosta Store - Suite Integral de Pruebas Automatizadas (QA & DevOps)

Proyecto final de la Unidad Didáctica **Testing y Automatización de Pruebas Funcionales** — **I.E.S.T.P. "Manuel Núñez Butrón" (Juliaca, Perú)**.

Este repositorio implementa la **pirámide completa de automatización de pruebas** sobre **Langosta Store**, un sistema web Punto de Venta (POS) y gestión de inventario de equipos de cómputo diseñado bajo la normativa tributaria peruana (moneda en **Soles - PEN**, precios con **IGV 18% incluido** y desglose automático de Base Imponible).

---

## 🏗️ Arquitectura del Repositorio y Flujo DevOps (GitFlow)

El desarrollo y aseguramiento de calidad se gestiona mediante una estructura de **5 ramas** para garantizar la integración continua y el aislamiento de entornos:

* `main` → Versión estable, verificada y lista para despliegue/sustentación.
* `develop` → Rama de integración de avances y revisión cruzada.
* `feature/api-tests` → Desarrollo de endpoints REST y colección automatizada en Postman.
* `feature/selenium-pom` → Implementación del patrón de diseño Page Object Model (POM).
* `feature/testng-suite` → Orquestación de pruebas E2E con TestNG, `@DataProvider` y evidencias.

### 📂 Estructura de Directorios

```text
langosta-store-qa-automation/
├── docs/                                    # Informes técnicos y matrices del ciclo QA (PDF)
├── postman/
│   └── LangostaStore_API_Postman.json       # Colección v2.1 (GET, POST, PUT, PATCH, DELETE)
├── capturas/                                # Evidencias PNG generadas automáticamente (PASS/FAIL)
├── src/
│   ├── main/
│   │   ├── java/pe/edu/iesptecnojuliaca/inventario/
│   │   │   ├── VentasInventarioApplication.java
│   │   │   ├── controller/
│   │   │   │   └── VentaApiController.java  # Endpoints REST (/api/productos, /api/ventas)
│   │   │   └── service/
│   │   │       └── InventarioService.java   # Reglas de negocio, cálculo IGV 18% y control de stock
│   │   └── resources/static/
│   │       ├── login.html                   # Módulo de autenticación (Cajero / Administrador)
│   │       ├── productos.html               # Módulo de catálogo e inventario en tiempo real
│   │       └── nueva-venta.html             # Módulo POS con emisión de boleta y demora simulada
│   └── test/
│       └── java/pe/edu/iesptecnojuliaca/inventario/
│           ├── InventarioServiceTest.java   # Nivel 1: Pruebas Unitarias (JUnit 5 - Caja Blanca)
│           ├── pages/                       # Patrón Page Object Model (POM)
│           │   ├── LoginPage.java
│           │   ├── ProductosPage.java
│           │   └── NuevaVentaPage.java
│           └── tests/                       # Nivel 3: Suite Web E2E (TestNG + @DataProvider)
│               └── LangostaStoreSuiteTest.java
└── pom.xml                                  # Gestión de dependencias Maven
```

---

## 🧪 Cobertura Detallada de Pruebas por Niveles

### 1️⃣ Nivel 1: Pruebas Unitarias y Caja Blanca (`JUnit 5`)
Ubicación: `src/test/java/pe/edu/iesptecnojuliaca/inventario/InventarioServiceTest.java`

Aplicando el patrón **Arrange – Act – Assert**, se verifican las reglas críticas del negocio de forma aislada sin levantar servidor web:

| Método de Prueba | Escenario Validado | Regla de Negocio / Aserción |
| :--- | :--- | :--- |
| `testCalculoDesgloseIgvPeru` | Cálculo tributario SUNAT (PEN) | Verifica que de un total de `S/ 1,180.00`, la Base Imponible sea `S/ 1,000.00` y el IGV (18%) sea `S/ 180.00`. |
| `testProcesarVentaDescuentaStock` | Venta válida y actualización | Verifica generación de correlativo `B001-1001` y descuento exacto de inventario (`10 → 7` unidades). |
| `testBloquearVentaSiSuperaStock` | Prueba negativa de límite | Verifica mediante `assertThrows(IllegalStateException.class)` el rechazo ante stock insuficiente. |

---

### 2️⃣ Nivel 2: Pruebas de Servicios e Integración API REST (`Postman`)
Ubicación: `postman/LangostaStore_API_Postman.json`

Colección automatizada con variable de entorno `{{base_url}}` (`http://localhost:8080`) y **11 scripts de aserción en JavaScript (`pm.test`)** cubriendo los **5 métodos HTTP**:

| # | Método | Endpoint | Descripción del Caso de Prueba | Status Esperado |
| :--- | :--- | :--- | :--- | :---: |
| **01** | `GET` | `/api/productos` | Lista el catálogo completo de equipos en soles y valida estructura de arreglo JSON. | `200 OK` |
| **02** | `POST` | `/api/productos` | Registra un nuevo equipo (`P007 - Impresora Epson`) y valida creación en almacén. | `201 Created` |
| **03** | `PUT` | `/api/productos/P007` | Actualiza íntegramente todos los atributos del equipo `P007` (nombre, precio y stock). | `200 OK` |
| **04** | `PATCH` | `/api/productos/P007` | Modifica parcialmente solo el precio del equipo (`S/ 420.00`) sin alterar los demás campos. | `200 OK` |
| **05** | `POST` | `/api/ventas` | Procesa una boleta por 2 unidades, valida moneda `PEN` y descuento de stock (`5 → 3`). | `201 Created` |
| **06** | `POST` | `/api/ventas` | **Prueba Negativa:** Intenta vender `99` unidades cuando solo existen `3` en stock. | `400 Bad Request` |
| **07** | `DELETE` | `/api/productos/P007` | Elimina el equipo de prueba `P007` del inventario. | `200 OK` |
| **08** | `GET` | `/api/ventas` | Consulta el historial de boletas electrónicas emitidas en el sistema. | `200 OK` |

---

### 3️⃣ Nivel 3: Automatización Web End-to-End (`Selenium WebDriver + POM + TestNG`)
Ubicación: `src/test/java/pe/edu/iesptecnojuliaca/inventario/tests/LangostaStoreSuiteTest.java`

Implementa las mejores prácticas de automatización de interfaz gráfica sobre Microsoft Edge:
* **Page Object Model (POM):** Encapsulamiento de elementos web en `LoginPage`, `ProductosPage` y `NuevaVentaPage`.
* **Localizadores Estratégicos:** Uso de `By.id`, `By.cssSelector`, `Select` (`selectByValue`) y **XPath dinámico** (`//tr[@data-codigo='...']/td[@class='celda-stock']`).
* **Sincronización Inteligente (`WebDriverWait`):** Eliminación total de `Thread.sleep()`, utilizando `ExpectedConditions` (`invisibilityOfElementLocated` y `visibilityOfElementLocated`) para esperar la validación asíncrona de boletas (2 segundos).
* **Parametrización (`@DataProvider`):** Inyección automática de múltiples equipos de cómputo en una sola ejecución.
* **Resiliencia y Evidencias (`@AfterMethod` / `@AfterClass`):** Captura automática de pantalla mediante `TakesScreenshot` al finalizar cada test (`PASS_...png` / `FAIL_...png`) en `capturas/` y cierre garantizado del navegador (`driver.quit()`).

| Prioridad | Caso Automatizado (TestNG) | Flujo y Verificación E2E |
| :---: | :--- | :--- |
| **1** | `testAutenticacionLangostaStore` | Ejecuta login negativo (verifica alerta roja) y login positivo (`admin@langostastore.pe` → redirección a `productos.html`). |
| **2** | `testRegistroEquiposConDataProvider` | Registra masivamente los equipos `P005` (Router TP-Link) y `P006` (SSD Kingston) y verifica su aparición en la tabla HTML. |
| **3** | `testVentaYDescuentoStockReal` | Vende `2` laptops `P001` (`S/ 4,998.00`), espera la emisión de boleta y navega a `productos.html` para confirmar que el stock bajó de `10` a `8 unid.`. |
| **4** | `testBloqueoVentaSinStockSuficiente` | Intenta facturar `50` monitores `P004` y verifica que la interfaz muestre el mensaje de bloqueo por stock insuficiente. |

---

## ▶️ Guía Rápida de Ejecución Local

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com
   cd langosta-store-qa-automation
   ```
2. **Levantar el servidor local (`localhost:8080`):**
   * Abrir el proyecto en **IntelliJ IDEA**, recargar dependencias Maven (`pom.xml`) y ejecutar **`VentasInventarioApplication.java`**.
   * Acceso web manual: `http://localhost:8080/login.html` *(Usuario: `admin@langostastore.pe` | Clave: `Langosta2026`)*.
3. **Ejecutar Pruebas Unitarias (JUnit 5):**
   * Clic derecho sobre `InventarioServiceTest.java` → **Run 'InventarioServiceTest'** *(Resultado esperado: 3 passed)*.
4. **Ejecutar Pruebas de API (Postman):**
   * Importar `postman/LangostaStore_API_Postman.json` en Postman y ejecutar **Run collection** *(Resultado esperado: 11 passed, 0 failed)*.
5. **Ejecutar Suite Web E2E (TestNG + Selenium):**
   * Clic derecho sobre `LangostaStoreSuiteTest.java` → **Run 'LangostaStoreSuiteTest'** *(Resultado esperado: 5 passed, 0 failed; evidencias guardadas en `capturas/`)*.

---

## 👤 Autor
* **Gustavo Velásquez** — Estudiante de Desarrollo de Sistemas de Información | I.E.S.T.P. "Manuel Núñez Butrón" (Juliaca).
