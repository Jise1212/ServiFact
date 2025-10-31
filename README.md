# Sistema de Facturación - Servicio Web REST

Este es un servicio web REST desarrollado con Spring Boot para gestionar un sistema de facturación. Permite administrar clientes, productos y facturas.

## Requisitos Previos

- Java JDK 17 o superior
- MySQL 8.0 o superior
- Maven 3.8 o superior

## Configuración de la Base de Datos

La aplicación está configurada para usar MySQL. Asegúrate de tener MySQL instalado y en ejecución. La base de datos se creará automáticamente con el nombre `facturationdb`.

Las credenciales por defecto son:
- Usuario: root
- Contraseña: root
- Puerto: 3306

Si necesitas modificar estas configuraciones, puedes hacerlo en el archivo `src/main/resources/application.properties`.

## Instalación y Ejecución

1. Clona el repositorio:
```bash
git clone [url-del-repositorio]
```

2. Navega al directorio del proyecto:
```bash
cd ServiWebFact
```

3. Compila el proyecto:
```bash
mvn clean install
```

4. Ejecuta la aplicación:
```bash
mvn spring-boot:run
```

El servicio estará disponible en `http://localhost:8080`

## Endpoints Disponibles

### Clientes

| Método HTTP | Endpoint | Descripción |
|------------|----------|-------------|
| GET | `/api/clientes` | Obtiene la lista de todos los clientes |
| GET | `/api/clientes/{id}` | Obtiene un cliente específico por su ID |
| POST | `/api/clientes` | Crea un nuevo cliente |
| PUT | `/api/clientes/{id}` | Actualiza un cliente existente |
| DELETE | `/api/clientes/{id}` | Elimina un cliente |

#### Ejemplo de request para crear cliente:
```json
POST /api/clientes
{
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@email.com",
    "telefono": "+1234567890",
    "direccion": "Calle Principal 123"
}
```

### Productos

| Método HTTP | Endpoint | Descripción |
|------------|----------|-------------|
| GET | `/api/productos` | Obtiene la lista de todos los productos |
| GET | `/api/productos/{id}` | Obtiene un producto específico por su ID |
| POST | `/api/productos` | Crea un nuevo producto |
| PUT | `/api/productos/{id}` | Actualiza un producto existente |
| DELETE | `/api/productos/{id}` | Elimina un producto |

#### Ejemplo de request para crear producto:
```json
POST /api/productos
{
    "nombre": "Laptop",
    "descripcion": "Laptop gaming de última generación",
    "precio": 1299.99,
    "stock": 10,
    "codigo": "LAP001"
}
```

### Facturas

| Método HTTP | Endpoint | Descripción |
|------------|----------|-------------|
| GET | `/api/facturas` | Obtiene la lista de todas las facturas |
| GET | `/api/facturas/{id}` | Obtiene una factura específica por su ID |
| POST | `/api/facturas` | Crea una nueva factura |
| PUT | `/api/facturas/{id}` | Actualiza una factura existente |
| DELETE | `/api/facturas/{id}` | Elimina una factura |

#### Ejemplo de request para crear factura:
```json
POST /api/facturas
{
    "numeroFactura": "F001",
    "cliente": {
        "id": 1
    },
    "detalles": [
        {
            "producto": {
                "id": 1
            },
            "cantidad": 1
        }
    ]
}
```

## Códigos de Estado HTTP

- 200 OK: La petición se completó exitosamente
- 201 Created: El recurso se creó exitosamente
- 400 Bad Request: Error en la petición del cliente
- 404 Not Found: El recurso no fue encontrado
- 500 Internal Server Error: Error interno del servidor

## Validaciones

### Clientes
- El nombre y apellido son obligatorios
- El email debe ser válido y único
- El teléfono debe tener un formato válido (e.g., +1234567890)
- La dirección es obligatoria

### Productos
- El nombre y descripción son obligatorios
- El precio debe ser mayor que 0
- El stock no puede ser negativo
- El código debe ser único

### Facturas
- El número de factura es obligatorio y único
- Debe tener un cliente válido
- Debe tener al menos un detalle de factura
- La cantidad en los detalles debe ser mayor que 0

## Control de Errores

La API incluye un manejador global de excepciones que proporciona mensajes de error claros y consistentes. Los errores se devuelven en el siguiente formato:

```json
{
    "message": "Descripción del error"
}
```

Para errores de validación:
```json
{
    "campo1": "mensaje de error 1",
    "campo2": "mensaje de error 2"
}
```

## Seguridad y Consideraciones

- La API está configurada para aceptar solicitudes CORS desde cualquier origen
- Las contraseñas y datos sensibles no se almacenan en texto plano
- Se implementan validaciones tanto en el cliente como en el servidor
- Se utiliza el manejo adecuado de transacciones para mantener la integridad de los datos

## Notas Adicionales

- Los precios se manejan con BigDecimal para evitar errores de redondeo
- Las fechas se manejan en formato ISO-8601
- El stock de productos se actualiza automáticamente al crear/modificar facturas
- Se implementa soft delete para mantener el historial de registros