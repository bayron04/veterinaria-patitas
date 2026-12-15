# Veterinaria Patitas 🐾

Aplicación de escritorio en **Java + JavaFX** para registrar las mascotas de una veterinaria y a sus dueños.
Evaluación Final Transversal — **DSY1102 Programación Orientada a Objetos**, DUOC UC.

- **Arquitectura:** MVC (FXML + Controlador + Modelo)
- **Persistencia:** patrón DAO/Repository sobre **MySQL** con JDBC y sentencias parametrizadas
- **Caso de negocio:** la veterinaria atiende perros, gatos y animales exóticos. Cada tipo tiene datos propios y un costo de consulta distinto.


## Integrantes

| Integrante | Usuario GitHub | Rama de trabajo | Aporte principal |
|---|---|---|---|
| Bayron Peñaloza | bayron04 | `feature/modelo-y-bd` | Modelo OOP, excepciones, validador, base de datos, DAO y Repository |
| Yasna Prado | yasnita20 | `feature/interfaz-javafx` | Clase de inicio JavaFX, vistas FXML, estilos y controladores MVC |

Repositorio: https://github.com/bayron04/veterinaria-patitas

---

## 1. Requisitos

| Herramienta | Versión |
|---|---|
| JDK | 17 o 21 |
| IntelliJ IDEA | Community o Ultimate (trae Maven) |
| Laragon | Con MySQL 8 iniciado |

## 2. Puesta en marcha (paso a paso)

1. **Iniciar MySQL:** abrir Laragon y presionar **Iniciar todo** (*Start All*).
2. **Crear la base de datos:** en Laragon presionar **Base de datos** (abre HeidiSQL), conectarse, ir a
   *Archivo → Cargar archivo SQL* y abrir `database/veterinaria_db.sql`. Ejecutarlo completo con **F9**.
   La consulta final debe mostrar 7 mascotas.
3. **Abrir el proyecto:** en IntelliJ, *File → Open* y elegir la carpeta que contiene `pom.xml`.
   Esperar a que Maven descargue las dependencias (barra inferior).
4. **Revisar credenciales:** si su MySQL tiene contraseña, cambiarla en
   `src/main/java/cl/duoc/veterinaria/dao/ConexionBD.java` (constante `CLAVE`).
   Por defecto Laragon usa usuario `root` sin contraseña.
5. **Ejecutar:** abrir `Launcher.java` y presionar ▶ (*Run 'Launcher.main()'*).
   Alternativa por Maven: panel *Maven → Plugins → javafx → javafx:run*.

> Si aparece "No se pudo conectar con la base de datos": MySQL no está iniciado o no se ejecutó el script.

## 3. Cómo se usa

- **Buscar:** escribir en el buscador filtra la tabla al instante (nombre, tipo, dueño, raza o especie; sin importar tildes).
- **Nueva mascota:** abre un formulario. Al elegir el tipo aparecen los campos propios de Perro, Gato o Exótico.
  El botón **+** junto a "Dueño" permite registrar un dueño nuevo sin salir del formulario.
- **Editar:** seleccionar una fila y presionar *Editar* (o hacer doble clic).
- **Eliminar:** seleccionar una fila, presionar *Eliminar* y confirmar.
- **Detalle:** al seleccionar una fila se muestra la recomendación de cuidado y el costo normal y de urgencia.
- **Resumen:** la barra inferior muestra el total por tipo y el ingreso estimado.

## 4. Estructura del proyecto

```
veterinaria-patitas/
├── pom.xml                         Dependencias: JavaFX + mysql-connector-j
├── database/
│   ├── veterinaria_db.sql          Script de la BD con datos de prueba
│   └── MER_veterinaria.png / .pdf  Diagrama MER normalizado
└── src/main/
    ├── java/
    │   ├── module-info.java        Descriptor del módulo (requires / opens / exports)
    │   └── cl/duoc/veterinaria/
    │       ├── Launcher.java               Punto de entrada
    │       ├── VeterinariaApp.java         Clase Application: crea DAO → Repository → Controlador
    │       ├── model/                      MODELO
    │       │   ├── Cobrable.java           Interfaz (contrato de cobro)
    │       │   ├── Mascota.java            Clase abstracta
    │       │   ├── Perro.java, Gato.java, Exotico.java   Subclases
    │       │   ├── Duenio.java             Entidad relacionada (1 dueño → N mascotas)
    │       │   └── Tamanio.java            Enum
    │       ├── dao/                        ACCESO A DATOS
    │       │   ├── ConexionBD.java         Parámetros y conexión centralizados
    │       │   ├── CrudDAO.java            Interfaz genérica (contrato)
    │       │   ├── MascotaDAO.java, DuenioDAO.java       Interfaces específicas
    │       │   └── MascotaDAOImpl.java, DuenioDAOImpl.java   Implementación MySQL
    │       ├── repository/                 MascotaRepository, DuenioRepository
    │       ├── controller/                 CONTROLADORES (Principal, MascotaForm, DuenioForm, Alertas)
    │       ├── exception/                  ValidacionException, AccesoDatosException
    │       └── util/Validador.java         Reglas de validación (RUT módulo 11, email, etc.)
    └── resources/cl/duoc/veterinaria/view/ VISTAS: 3 archivos .fxml + estilos.css
```

**Flujo de una acción (ej. guardar una mascota):**

```
Usuario → Vista (FXML) → MascotaFormController (valida y crea Perro/Gato/Exotico)
        → PrincipalController → MascotaRepository (valida reglas)
        → MascotaDAO (interfaz) → MascotaDAOImpl (JDBC + transacción) → MySQL
        ← la tabla se recarga desde el Repository y se actualiza la vista
```

## 5. Modelo relacional

El diagrama completo está en `database/MER_veterinaria.png` (también en PDF).

```
duenio (id PK, rut UNIQUE, nombre, telefono, email)
   1
   │
   N
mascota (id PK, nombre, fecha_nacimiento, peso, tipo, duenio_id FK → duenio)
   1
   │ 1 (según tipo)
   ├── perro   (mascota_id PK/FK, raza, tamanio)
   ├── gato    (mascota_id PK/FK, es_interior)
   └── exotico (mascota_id PK/FK, especie, requiere_permiso)
```

La herencia del modelo de clases se representa con **una tabla por subclase**: no hay columnas vacías
(por ejemplo, un gato no tiene "raza") y cada dato se guarda una sola vez.

## 6. Dónde se cumple cada indicador de la pauta

| Indicador | Dónde mirar |
|---|---|
| **IE 1.1.1** Paradigma OOP y tipado estático | Todo el código está dentro de clases; todos los atributos y métodos tienen tipo declarado |
| **IE 1.2.1** Control, métodos y sobrecarga | `Validador.rutValido` (ciclo `for` + `if`); sobrecargas: `Mascota.calcularCostoConsulta()` / `calcularCostoConsulta(boolean)`, `Validador.texto(...)`, `Validador.validar(Mascota)` / `validar(Duenio)`, `MascotaRepository.buscar(int)` / `buscar(String)` |
| **IE 1.3.1** Encapsulamiento y colaboración | Atributos `private` + constructores + getters/setters en `model/`; `Mascota` tiene una referencia a `Duenio` |
| **IE 1.4.1** Herencia, abstractas, interfaces | `Mascota` (abstracta) → `Perro`, `Gato`, `Exotico`; interfaz `Cobrable`; interfaces `CrudDAO`, `MascotaDAO`, `DuenioDAO` |
| **IE 1.5.1** Polimorfismo y excepciones | `calcularCostoConsulta()`, `getDetalle()`, `getRecomendacion()` redefinidos; `MascotaRepository.calcularTotalConsultas()` recorre una `List<Mascota>`; captura de `NumberFormatException`, `SQLIntegrityConstraintViolationException`, `SQLException` y excepciones propias |
| **IE 1.6.1** Colecciones | `List<Mascota>` con `add`, `removeIf`, `replaceAll`; `Map<String,Integer>` (`TreeMap.merge`) en `contarPorTipo()`; `ObservableList`, `FilteredList`, `SortedList` |
| **IE 2.1.1** Configuración del proyecto | `pom.xml`, `module-info.java`, `VeterinariaApp.start()` |
| **IE 2.2.1** Vistas FXML | `principal-view.fxml`, `mascota-form-view.fxml`, `duenio-form-view.fxml` (todos con `fx:controller` y `fx:id`) |
| **IE 2.3.1** Controlador y eventos | `initialize()` en cada controlador; manejadores `onNueva`, `onEditar`, `onEliminar`, `onGuardar`, etc. |
| **IE 2.4.1** MVC | Vista (FXML) / Controlador (`controller/`) / Modelo (`model/`), sin SQL en el controlador |
| **IE 2.5.1** Tabla y filtrado en tiempo real | `PrincipalController.initialize()`: `FilteredList` + listener en el buscador |
| **IE 2.6.1** Navegación y validación | `abrirFormulario()` y `onNuevoDuenio()` abren ventanas modales y reciben el resultado; validaciones con mensajes descriptivos |
| **IE 2.7.1** DAO/Repository | Interfaz DAO → `MascotaDAOImpl` inyectado en `MascotaRepository`; el controlador solo usa Repository |
| **IE 2.8.1** Integración | Flujo completo vista → controlador → repository → DAO → MySQL → vista |
| **IE 3.1.1** Dependencia JDBC | `mysql-connector-j` en `pom.xml` |
| **IE 3.2.1** Esquema relacional | `database/veterinaria_db.sql`: PK, FK, UNIQUE, CHECK, 3FN |
| **IE 3.2.2** Clase de conexión | `ConexionBD`: parámetros centralizados, `obtenerConexion()`, `cerrar()`, try-with-resources |
| **IE 3.3.1** CRUD parametrizado | `MascotaDAOImpl` / `DuenioDAOImpl`: solo `PreparedStatement` con `?`, mapeo a objetos y verificación de filas afectadas |
| **IE 3.4.1** DAO concreto independiente | Cambiar MySQL por otra BD solo requiere otra clase que implemente `MascotaDAO` |
| **IE 3.6.1** Git | Ver sección 7 |

## 7. Trabajo con Git (dos integrantes)

1. Integrante A crea el repositorio **público** en GitHub, sube el proyecto a `main` e invita a B como colaborador.
2. Cada uno trabaja en su propia rama y hace commits **desde su propia cuenta**, por ejemplo:
   - Integrante A: `feature/modelo-y-bd` (model, dao, repository, script SQL)
   - Integrante B: `feature/interfaz-javafx` (controller, vistas FXML, estilos)
3. Hacer commits pequeños y descriptivos: `feat: agrega clase abstracta Mascota y subclases`.
4. Al terminar cada funcionalidad, abrir un **Pull Request** hacia `main` y fusionarlo (*merge*).
5. Para la entrega: comprimir la carpeta del proyecto **incluyendo la carpeta oculta `.git`**, pero **sin** `target/` ni `.idea/`.

## 8. Comparación: archivo vs. base de datos (IE 3.4)

| Aspecto | Persistencia en archivo (EA2) | Base de datos relacional (EA3) |
|---|---|---|
| Integridad | La aplicación debe controlar todo | PK, FK, UNIQUE y CHECK la protegen |
| Concurrencia | Un solo usuario a la vez | Varios usuarios, con transacciones |
| Búsquedas | Se lee el archivo completo | Consultas SQL con índices |
| Cambio de tecnología | Se reemplaza solo la clase DAO concreta | Repository, controladores y vistas no cambian |
