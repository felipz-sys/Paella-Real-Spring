    # Paella - Aplicación Spring Boot

Proyecto Java Spring Boot para la gestión de Paella (inventario, pedidos, usuarios).

## Ejecutar localmente

Requisitos:
- Java 17
- Maven (se incluye `mvnw` para entornos Windows/Linux)

Comandos útiles (Windows PowerShell):

```powershell
# Compilar sin tests
.\mvnw.cmd clean package -DskipTests

# Ejecutar la aplicación
.\mvnw.cmd spring-boot:run
```

## Estructura
- `src/main/java` - código fuente
- `src/main/resources/templates` - vistas Thymeleaf
- `src/main/resources/static` - CSS, JS, imágenes

## Git
- Añadí un `.gitignore` con entradas comunes. Para crear un repo remoto en GitHub responde si quieres que lo cree yo (necesitaré la URL o credenciales/`gh` instalado).

## Siguientes pasos recomendados
- Verificar que el proyecto compila y la aplicación arranca.
- Probar los flujos: login, crear producto, editar producto.

