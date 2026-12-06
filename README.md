# Laure Perfumería — Proyecto integrador

Aplicación académica de catálogo, compras e inventario. Frontend Angular 22 / TypeScript, backend Java 21 / Spring Boot y MySQL.

## Funcionalidades

- Catálogo, carrito, pedidos y panel administrativo.
- Consulta RUC y DNI mediante Decolecta, con token configurado solo en el servidor.
- Boleta PDF de demostración; no constituye emisión electrónica ante SUNAT.
- Centro de ayuda, coordinación de envíos, cambios y reclamaciones guardadas en MySQL.
- Ventanas legales informativas de ejemplo académico.

## Requisitos

Java 21 o compatible (verificado con JDK 22), Node.js compatible con Angular 22 (verificado con Node 24), MySQL y Git.

## Base de datos

En una base destinada a demostración, importar `database/laure_perfumeria_demo.sql` desde MySQL Workbench. Revisar el script antes de ejecutarlo sobre una base existente. Incluye tablas, productos ficticios y cuentas de demostración. `solicitudes_atencion` se crea al iniciar el backend mediante Hibernate; también se incluye `database/solicitudes_atencion.sql`.

## Backend (PowerShell)

```powershell
cd backend
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "TU_CLAVE_MYSQL"
$env:APP_JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
# Opcional, necesario para consultas reales de RUC y DNI:
$env:SUNAT_API_TOKEN = "TU_TOKEN_DECOLECTA"
.\mvnw.cmd spring-boot:run
```

El servidor utiliza el puerto 8080. Configurar `JAVA_HOME` si Java no se encuentra. Guardar el secreto JWT en el entorno local para conservar sesiones entre reinicios. `.env.example` sirve como referencia y no se carga automáticamente.

## Frontend (otra terminal)

```powershell
cd laure-perfumeria-frontend
npm.cmd ci
npm.cmd start
```

Abrir http://localhost:4200. El proxy de desarrollo redirige `/api` al backend en el puerto 8080. MySQL y ambas terminales deben permanecer activos.

## Cuentas de demostración

Solo si se importó el SQL de ejemplo:

| Rol | Correo | Contraseña de ejemplo |
|---|---|---|
| Administrador | admin@laure.com | Laure-Admin-2026! |
| Comprador | cliente@laure.com | Laure-Cliente-2026! |

Estas credenciales son públicas dentro del código de ejemplo: reemplazarlas antes de un uso real.

## Atención al cliente

Los formularios del pie de página guardan solicitudes con estado PENDIENTE y un código único. No envían correos automáticos. WhatsApp abre una conversación con el contacto configurado. Las solicitudes se consultan desde MySQL o mediante `GET /api/atencion/solicitudes`, exclusivo de ADMIN. Ver `ATENCION_CLIENTE.txt`.

## Verificación

Con MySQL activo y las variables anteriores configuradas:

```powershell
cd backend
.\mvnw.cmd test
```

Las pruebas de atención usan MySQL con transacciones revertidas. La versión previa a esta publicación pasó 66 pruebas y compiló en modo development. Para compilar el frontend:

```powershell
cd laure-perfumeria-frontend
$env:NG_BUILD_MAX_WORKERS = "2"
npm.cmd run build -- --configuration development
```

## Alcance de esta publicación

Copia del estado actual del proyecto, con un nuevo historial Git. No incluye claves reales, la base operativa, documentos Word, dependencias instaladas ni compilados. La configuración original de la PC permanece separada. Para un alojamiento permanente todavía se requiere adaptar la conexión de producción entre frontend y backend.
