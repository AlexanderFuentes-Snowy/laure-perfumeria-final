# Despliegue de demostración en Railway

El Dockerfile compila Angular y lo incluye en Spring Boot. Solo se ejecutan dos
servicios: la aplicación Java y MySQL. Las llamadas `/api` usan el mismo dominio.
Maven y Node se usan durante la compilación, no quedan ejecutándose en producción.

1. Crear MySQL en el proyecto Railway.
2. Crear un servicio desde este repositorio, rama `main`, raíz `/`.
3. Configurar estas variables privadas en el servicio de la aplicación:

| Variable | Valor |
| --- | --- |
| DB_URL | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}` |
| DB_USERNAME | `${{MySQL.MYSQLUSER}}` |
| DB_PASSWORD | `${{MySQL.MYSQLPASSWORD}}` |
| APP_JWT_SECRET | Secreto aleatorio privado de al menos 32 bytes, codificado en Base64 |
| SUNAT_API_TOKEN | Token privado de Decolecta |
| DEMO_INIT_MODE | `always` en el primer arranque; cambiar a `never` después |

4. Montar un volumen de la aplicación en `/app/uploads` para conservar las fotos
   subidas. MySQL también debe tener su propio volumen persistente.
5. Generar un dominio público para la aplicación. MySQL usa red privada.
6. Comprobar `/api/health`, acceso de administrador y comprador, catálogo y formularios.

La inicialización de ejemplo agrega los datos faltantes sin vaciar tablas ni
sobrescribir contraseñas. Usar únicamente en una base de demostración nueva.
Las cuentas de prueba están documentadas en README.md. No representan clientes reales.
No incluir secretos en GitHub ni en archivos del frontend.

El consumo depende de memoria, CPU, almacenamiento y tráfico. El crédito de prueba
no garantiza un mes completo; revisar Usage en Railway y retirar el despliegue
al terminar la evaluación.
