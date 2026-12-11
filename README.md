# Sistema de Gestión de Almacén

Aplicación de escritorio desarrollada en **Java (Swing y AWT)** para administrar los usuarios y el inventario
de un almacén. Se conecta por **JDBC** a una base de datos **MySQL remota** (Aiven) mediante una conexión
cifrada con **SSL**.

Autor: **Melvis Yael Comas Ramírez**

## Funcionalidades

- **Inicio de sesión y registro** de usuarios. La contraseña se oculta al escribirla y el formulario de registro
  valida que todos los campos estén completos, que las contraseñas coincidan y que el usuario y el correo no se repitan.
- **Panel principal** con dos accesos, **Usuarios** y **Productos**, y la opción de **cerrar sesión**.
- **Gestión de usuarios:** listado de todos los usuarios registrados, con opciones para crear, actualizar y eliminar.
- **Gestión de productos:** listado del inventario (nombre, marca, categoría, precio y cantidad disponible) con el total
  de productos y de unidades. Al seleccionar un producto se abre su formulario para guardar cambios o eliminarlo.
- Los cambios se reflejan en los listados de forma inmediata.

## Arquitectura

El código está organizado por capas:

| Paquete | Responsabilidad |
|---|---|
| `conexion` | Conexión a MySQL (`ConexionBD`). |
| `modelo` | Clases de datos: `Persona`, `Usuario`, `Producto` y la interfaz `Describible`. |
| `dao` | Acceso a datos: interfaz `IDAO`, `UsuarioDAO`, `ProductoDAO`, `FabricaDAO` y `EsquemaBD`. |
| `vista` | Ventanas y componentes gráficos de Swing. |
| `principal` | Punto de entrada (`Main`). |

**Patrones de diseño**

- **Singleton** (`ConexionBD`): una única conexión compartida por toda la aplicación.
- **DAO** (`UsuarioDAO`, `ProductoDAO`): todo el SQL está aislado en estas clases.
- **Fábrica** (`FabricaDAO`): las vistas obtienen los DAO desde la fábrica en lugar de instanciarlos.

**Programación orientada a objetos**

- **Abstracción:** clases abstractas `Persona` y `VentanaBase`; interfaces `IDAO` y `Describible`.
- **Encapsulamiento:** atributos privados con métodos de acceso.
- **Herencia:** `Usuario` extiende `Persona`; las ventanas internas extienden `VentanaBase`.
- **Polimorfismo:** `getDescripcion()` y los métodos de `IDAO` se implementan de forma distinta en cada clase.

Cada uno está indicado con comentarios en el código fuente.

## Base de datos

La aplicación usa las tablas `usuarios` y `productos` de la base de datos remota. Antes de consultar,
cada DAO lee qué columnas tiene la tabla (clase `EsquemaBD`) y arma sus consultas con esos nombres,
por lo que funciona con cualquiera de estas dos estructuras:

| Tabla | Estructura 1 | Estructura 2 |
|---|---|---|
| `usuarios` | `idUser`, `UserName`, `Nombre`, `Apellido`, `Telefono`, `Email`, `Password` | `id`, `usuario`, `nombre`, `apellido`, `telefono`, `correo`, `password` |
| `productos` | `idProducto`, `NombreProducto`, `MarcaProducto`, `CategoriaProducto`, `PrecioProducto`, `StockProducto` | `id`, `nombre`, `marca`, `categoria`, `precio`, `cantidad` |

Si la tabla tiene la columna `deleted_at`, la eliminación es **lógica (soft delete)**: el registro no se borra,
se marca con la fecha y deja de mostrarse. Si no la tiene, el registro se elimina.

### Nota sobre el cambio en las tablas

El 9 de diciembre un estudiante cambió las tablas de la base de datos remota sin permiso. Les puso otros
nombres a las columnas (por ejemplo `idProducto` pasó a ser `id` y `NombreProducto` pasó a ser `nombre`) y les
quitó `created_at`, `updated_at` y `deleted_at`, así que el soft delete dejó de funcionar. Por eso agregué la
clase `EsquemaBD`, para que el programa revise las columnas antes de hacer cada consulta y funcione con las
dos estructuras.

Después el profesor volvió a crear las tablas como estaban al principio y nos dio un usuario nuevo
que solo puede ver, crear y editar datos. Como el programa elimina con soft delete (un `UPDATE`
que llena `deleted_at`), eliminar funciona igual con ese usuario.

## Configuración

Los datos de conexión no se guardan en el código. `ConexionBD` los lee de las variables de entorno
`DB_URL`, `DB_USER` y `DB_PASSWORD`; si no están definidas en el sistema, los toma del archivo `.env`
de la raíz del proyecto. Este archivo no forma parte del repositorio.

Hay dos formas de darle los datos de conexión al programa:

**Opción 1: archivo `.env`**

1. Copiar la plantilla:
   ```bash
   cp .env.example .env
   ```
2. Abrir `.env` y completar `DB_URL`, `DB_USER` y `DB_PASSWORD` con los datos de la base de datos.

**Opción 2: variables de entorno del sistema**

- macOS o Linux (los valores van entre comillas simples, porque la clave o la URL pueden tener caracteres
  como `!` o `&`):
  ```bash
  export DB_URL='jdbc:mysql://SERVIDOR:PUERTO/NOMBRE_BASE?sslMode=REQUIRED&serverTimezone=UTC'
  export DB_USER='usuario'
  export DB_PASSWORD='contraseña'
  ```
- Windows (PowerShell):
  ```powershell
  $env:DB_URL = "jdbc:mysql://SERVIDOR:PUERTO/NOMBRE_BASE?sslMode=REQUIRED&serverTimezone=UTC"
  $env:DB_USER = "usuario"
  $env:DB_PASSWORD = "contraseña"
  ```

Si una variable está definida en el sistema y también en el `.env`, se usa la del sistema.

## Ejecución

Requisitos: Java 17 o superior y conexión a internet.

```bash
./ejecutar.sh
```

El script usa las variables de entorno del sistema; las que falten las toma del `.env` (si no existe, lo crea
a partir de `.env.example` y avisa qué datos faltan). Después compila el proyecto con el conector `lib/mysql-connector-j-9.0.0.jar` y abre la aplicación.

También se puede abrir en Eclipse o VS Code y ejecutar la clase `principal.Main` (con el `.env` en la raíz del proyecto).
