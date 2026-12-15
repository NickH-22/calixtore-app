# Calixtore App

Sistema web de ventas e inventario para figuras coleccionables.

## Requisitos

- Java JDK 17 o superior
- MySQL 8
- Git

No necesitas instalar Maven; usa el wrapper incluido.

## Instalación

### 1. Clonar el proyecto

```powershell
git clone https://github.com/TU_USUARIO/calixtore-app.git
cd calixtore-app
```

### 2. Crear la base de datos

Ejecuta el archivo `src/main/resources/db.sql` desde MySQL Workbench,
DBeaver o la consola de MySQL.

### 3. Configurar la conexión

Copia el archivo de ejemplo:

```powershell
Copy-Item src/main/resources/application.properties.example src/main/resources/application.properties
```

Edita `application.properties` con tu usuario y contraseña de MySQL:

```properties
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CLAVE
```

El archivo `application.properties` real no se sube al repositorio.

### 4. Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

Abre:

```text
http://localhost:8089/calixtoreapp/login
```

## Usuarios de prueba

El script `db.sql` incluye:

- `admin` / `admin123`
- `vendedor1` / `venta123`
- `almacen1` / `stock123`

## Problemas frecuentes

- **Acceso denegado:** revisa usuario y contraseña de MySQL.
- **Base desconocida:** ejecuta nuevamente `db.sql`.
- **Puerto ocupado:** cambia `server.port` en `application.properties`.
- **Archivo de configuración inexistente:** vuelve a copiar el archivo `.example`.

## Despliegue en AWS

Estas variables de entorno reemplazan lo que diga `application.properties`,
sin cambiar el código. En Elastic Beanstalk se agregan en las propiedades de
entorno:

| Variable | Ejemplo |
|---|---|
| `SERVER_PORT` | `5000` |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://ENDPOINT_RDS:3306/calixtore_db` |
| `SPRING_DATASOURCE_USERNAME` | usuario de RDS |
| `SPRING_DATASOURCE_PASSWORD` | contraseña de RDS |

Crea `application.properties` (paso 3) antes de generar el `.jar`:

```powershell
.\mvnw.cmd clean package
```

La ruta de verificación de estado es `/calixtoreapp/login`.

## API REST y Postman

Importa `postman/Calixtore.postman_collection.json` y ejecuta la colección
con la aplicación encendida. Incluye mostrar, registrar, actualizar, eliminar,
habilitar y deshabilitar. Para probar en AWS cambia la variable `baseUrl`.

Cada ejecución deja una venta anulada y movimientos de inventario de prueba.

## Pruebas

```powershell
.\mvnw.cmd clean test
```
