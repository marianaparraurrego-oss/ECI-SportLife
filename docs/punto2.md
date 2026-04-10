# Punto 2 — Especificación de funcionalidades REST

---

## F-01 · Registro de usuario

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` |
| **Endpoint** | `POST /api/v1/auth/register` |
| **Idempotente** | No — cada llamada crea un nuevo recurso; dos peticiones con el mismo correo retornan error en la segunda |
| **Razón técnica** | `POST` modifica estado del servidor creando un nuevo documento de usuario; no es seguro ni idempotente por definición REST |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `name` | `String` | Sí | Nombre completo del usuario |
| `email` | `String` | Sí | Correo electrónico único |
| `password` | `String` | Sí | Contraseña en texto plano (se hashea en servidor) |

**Ejemplo de entrada**
```json
{
  "name": "Laura Gómez",
  "email": "laura@example.com",
  "password": "Secure123!"
}
```

**Ejemplo de salida (201)**
```json
{
  "id": "64a1f2b3c4d5e6f7a8b9c0d1",
  "name": "Laura Gómez",
  "email": "laura@example.com",
  "createdAt": "2025-04-10T14:30:00Z"
}
```

**Validaciones de input**
- `name`: no vacío, mínimo 2 caracteres, máximo 100
- `email`: formato válido (regex RFC 5322), no mayor a 255 caracteres
- `password`: mínimo 8 caracteres, al menos una mayúscula, un número y un carácter especial

**Validaciones de negocio**
- El correo no debe estar registrado previamente
- La contraseña se hashea con BCrypt antes de persistir

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `201 Created` | Usuario creado exitosamente | `"User registered successfully"` |
| `400 Bad Request` | Datos de entrada inválidos | `"Validation failed: email format is invalid"` |
| `409 Conflict` | El correo ya existe | `"Email already registered"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-02 · Autenticación (login)

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` |
| **Endpoint** | `POST /api/v1/auth/login` |
| **Idempotente** | No — genera un nuevo token JWT en cada llamada; el estado del servidor (sesión/token) cambia |
| **Razón técnica** | Aunque los mismos datos de entrada produzcan un token válido, cada invocación produce un artefacto diferente (nuevo JWT con distinto `iat`), por lo que no es idempotente |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `email` | `String` | Sí | Correo registrado |
| `password` | `String` | Sí | Contraseña del usuario |

**Ejemplo de entrada**
```json
{
  "email": "laura@example.com",
  "password": "Secure123!"
}
```

**Ejemplo de salida (200)**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": "64a1f2b3c4d5e6f7a8b9c0d1"
}
```

**Validaciones de input**
- `email`: no vacío, formato válido
- `password`: no vacío, mínimo 1 carácter

**Validaciones de negocio**
- El correo debe existir en la base de datos
- La contraseña debe coincidir con el hash almacenado (BCrypt compare)
- El usuario debe estar activo

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Autenticación exitosa | `"Login successful"` |
| `400 Bad Request` | Campos vacíos o formato inválido | `"Validation failed: email is required"` |
| `401 Unauthorized` | Credenciales incorrectas | `"Invalid email or password"` |
| `403 Forbidden` | Usuario inactivo | `"Account is disabled"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-03 · Listar productos (con filtros)

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `GET` |
| **Endpoint** | `GET /api/v1/products?category=running&name=tenis&page=0&size=10` |
| **Idempotente** | Sí — múltiples llamadas con los mismos parámetros retornan el mismo resultado sin modificar estado |
| **Razón técnica** | `GET` es por definición seguro e idempotente; solo lee datos |

**Entrada (query params)**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `category` | `String` | No | Filtra por categoría (running, gimnasio, ciclismo…) |
| `name` | `String` | No | Búsqueda parcial por nombre |
| `page` | `Integer` | No | Número de página (default: 0) |
| `size` | `Integer` | No | Registros por página (default: 10, max: 50) |

**Ejemplo de salida (200)**
```json
{
  "content": [
    {
      "id": "prod-001",
      "name": "Tenis Running Pro",
      "category": "running",
      "price": 250000,
      "stock": 15,
      "status": "ACTIVE",
      "images": ["https://cdn.sportlife.co/prod-001-a.jpg"]
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0
}
```

**Validaciones de input**
- `page`: >= 0
- `size`: entre 1 y 50
- `category`: valor del enum permitido si se envía

**Validaciones de negocio**
- Solo se retornan productos con `status = ACTIVE`
- La búsqueda por `name` es case-insensitive

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Lista retornada (puede estar vacía) | — |
| `400 Bad Request` | Parámetros inválidos | `"Validation failed: size must be between 1 and 50"` |
| `401 Unauthorized` | Token ausente o inválido | `"Authentication required"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-04 · Ver detalle de producto

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `GET` |
| **Endpoint** | `GET /api/v1/products/{productId}` |
| **Idempotente** | Sí — solo lectura, no modifica estado |
| **Razón técnica** | `GET` es seguro e idempotente por especificación HTTP (RFC 7231) |

**Entrada (path param)**

| Parámetro | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `productId` | `String` | Sí | Identificador único del producto |

**Ejemplo de salida (200)**
```json
{
  "id": "prod-001",
  "name": "Tenis Running Pro",
  "description": "Zapatilla ligera para corredores de alto rendimiento",
  "category": "running",
  "price": 250000,
  "stock": 15,
  "status": "ACTIVE",
  "images": [
    "https://cdn.sportlife.co/prod-001-a.jpg",
    "https://cdn.sportlife.co/prod-001-b.jpg"
  ]
}
```

**Validaciones de input**
- `productId`: no vacío, formato UUID/ObjectId válido

**Validaciones de negocio**
- El producto debe existir y tener `status = ACTIVE`

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Producto encontrado | — |
| `400 Bad Request` | ID con formato inválido | `"Invalid product ID format"` |
| `401 Unauthorized` | Token ausente o inválido | `"Authentication required"` |
| `404 Not Found` | Producto no existe o está inactivo | `"Product not found"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-05 · Agregar producto al carrito

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` |
| **Endpoint** | `POST /api/v1/cart/items` |
| **Idempotente** | No — llamadas repetidas incrementan la cantidad del ítem en el carrito |
| **Razón técnica** | Cada invocación modifica el estado del carrito (suma unidades); el resultado final varía con cada llamada |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `productId` | `String` | Sí | ID del producto a agregar |
| `quantity` | `Integer` | Sí | Cantidad deseada |

**Ejemplo de entrada**
```json
{
  "productId": "prod-001",
  "quantity": 2
}
```

**Ejemplo de salida (200)**
```json
{
  "cartId": "cart-abc123",
  "items": [
    {
      "productId": "prod-001",
      "name": "Tenis Running Pro",
      "quantity": 2,
      "unitPrice": 250000,
      "subtotal": 500000
    }
  ],
  "total": 500000
}
```

**Validaciones de input**
- `productId`: no vacío
- `quantity`: entero >= 1

**Validaciones de negocio**
- El producto debe existir y estar activo
- `quantity` <= stock disponible del producto
- Si el producto ya existe en el carrito, se suma la cantidad; el total no debe superar el stock

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Producto agregado al carrito | — |
| `400 Bad Request` | Datos inválidos | `"Validation failed: quantity must be at least 1"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `404 Not Found` | Producto no encontrado | `"Product not found"` |
| `409 Conflict` | Stock insuficiente | `"Insufficient stock. Available: 1"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-06 · Ver resumen del carrito

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `GET` |
| **Endpoint** | `GET /api/v1/cart` |
| **Idempotente** | Sí — solo lectura del carrito activo del usuario |
| **Razón técnica** | `GET` no modifica estado; retorna el mismo carrito mientras no haya cambios externos |

**Entrada:** Header `Authorization: Bearer <token>` (no body)

**Ejemplo de salida (200)**
```json
{
  "cartId": "cart-abc123",
  "items": [
    {
      "productId": "prod-001",
      "name": "Tenis Running Pro",
      "quantity": 2,
      "unitPrice": 250000,
      "subtotal": 500000
    },
    {
      "productId": "prod-002",
      "name": "Camiseta Gym",
      "quantity": 1,
      "unitPrice": 80000,
      "subtotal": 80000
    }
  ],
  "total": 580000
}
```

**Validaciones de negocio**
- Si el carrito está vacío, retorna `items: []` y `total: 0`

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Carrito retornado | — |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-07 · Iniciar proceso de pago

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` |
| **Endpoint** | `POST /api/v1/orders` |
| **Idempotente** | No — genera una nueva orden de compra con un ID único en cada llamada |
| **Razón técnica** | La creación de una orden es una operación que modifica múltiples recursos (carrito, orden, stock tentativo); dos llamadas crearían dos órdenes distintas |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `paymentMethod` | `String` | Sí | Método de pago (`CREDIT_CARD`, `PSE`, `NEQUI`) |
| `paymentDetails` | `Object` | Sí | Datos del método de pago seleccionado |

**Ejemplo de entrada**
```json
{
  "paymentMethod": "CREDIT_CARD",
  "paymentDetails": {
    "cardNumber": "****1234",
    "cardHolder": "Laura Gómez",
    "expiryDate": "12/27",
    "cvv": "***"
  }
}
```

**Ejemplo de salida (201)**
```json
{
  "orderId": "ord-xyz789",
  "status": "PENDING",
  "total": 580000,
  "createdAt": "2025-04-10T15:00:00Z",
  "items": [
    { "productId": "prod-001", "quantity": 2, "subtotal": 500000 },
    { "productId": "prod-002", "quantity": 1, "subtotal": 80000 }
  ]
}
```

**Validaciones de input**
- `paymentMethod`: valor del enum permitido
- `paymentDetails`: campos requeridos según método seleccionado

**Validaciones de negocio**
- El carrito no debe estar vacío
- Todos los productos del carrito deben tener stock disponible en el momento del checkout
- Se valida el total calculado en el servidor (no se confía en totales del cliente)

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `201 Created` | Orden creada, pago en proceso | — |
| `400 Bad Request` | Carrito vacío o datos inválidos | `"Cart is empty"` / `"Validation failed"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `409 Conflict` | Stock insuficiente al procesar | `"Stock changed: product prod-001 has insufficient stock"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-08 · Confirmar / rechazar pago

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `PATCH` |
| **Endpoint** | `PATCH /api/v1/orders/{orderId}/payment` |
| **Idempotente** | Sí — aplicar el mismo resultado de pago a una orden ya en estado `PAID` o `REJECTED` retorna el mismo estado sin efectos secundarios adicionales |
| **Razón técnica** | `PATCH` con el mismo payload sobre el mismo recurso produce el mismo estado final; el stock no se descuenta dos veces si ya fue procesado |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `status` | `String` | Sí | `APPROVED` o `REJECTED` |
| `transactionId` | `String` | Sí | ID de transacción del proveedor de pago |
| `reason` | `String` | No | Motivo del rechazo (si aplica) |

**Ejemplo de entrada (aprobado)**
```json
{
  "status": "APPROVED",
  "transactionId": "txn-20250410-001"
}
```

**Ejemplo de salida — pago aprobado (200)**
```json
{
  "orderId": "ord-xyz789",
  "status": "PAID",
  "transactionId": "txn-20250410-001",
  "message": "Payment confirmed. Your order has been placed successfully.",
  "summary": {
    "items": [
      { "productId": "prod-001", "quantity": 2, "subtotal": 500000 },
      { "productId": "prod-002", "quantity": 1, "subtotal": 80000 }
    ],
    "total": 580000
  }
}
```

**Ejemplo de salida — pago rechazado (200)**
```json
{
  "orderId": "ord-xyz789",
  "status": "REJECTED",
  "transactionId": "txn-20250410-002",
  "message": "Payment rejected. Please try again.",
  "reason": "Insufficient funds"
}
```

**Validaciones de negocio**
- Si `APPROVED`: se descuenta stock y la orden pasa a `PAID`
- Si `REJECTED`: el stock no se toca, la orden pasa a `REJECTED`
- Una orden en estado final (`PAID`, `REJECTED`) no puede ser revertida a `PENDING`

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Resultado de pago procesado | — |
| `400 Bad Request` | Datos inválidos | `"Validation failed: status must be APPROVED or REJECTED"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `404 Not Found` | Orden no encontrada | `"Order not found"` |
| `409 Conflict` | Orden ya procesada | `"Order already in final state: PAID"` |
| `500 Internal Server Error` | Error inesperado | `"An unexpected error occurred"` |

---

## F-09 · Actualizar cantidad en carrito

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `PUT` |
| **Endpoint** | `PUT /api/v1/cart/items/{productId}` |
| **Idempotente** | Sí — enviar la misma cantidad dos veces produce el mismo estado en el carrito |
| **Razón técnica** | `PUT` reemplaza el recurso completo con el valor enviado; aplicar el mismo valor N veces da el mismo resultado |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `quantity` | `Integer` | Sí | Nueva cantidad deseada |

**Ejemplo de entrada**
```json
{ "quantity": 3 }
```

**Ejemplo de salida (200)**
```json
{
  "cartId": "cart-abc123",
  "updatedItem": {
    "productId": "prod-001",
    "quantity": 3,
    "unitPrice": 250000,
    "subtotal": 750000
  },
  "total": 830000
}
```

**Validaciones de input**
- `quantity`: entero >= 1

**Validaciones de negocio**
- Nueva cantidad <= stock disponible del producto
- El producto debe existir en el carrito

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Cantidad actualizada | — |
| `400 Bad Request` | Cantidad inválida | `"Validation failed: quantity must be at least 1"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `404 Not Found` | Producto no está en el carrito | `"Item not found in cart"` |
| `409 Conflict` | Stock insuficiente | `"Insufficient stock. Available: 2"` |

---

## F-10 · Eliminar producto del carrito

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `DELETE` |
| **Endpoint** | `DELETE /api/v1/cart/items/{productId}` |
| **Idempotente** | Sí — eliminar un ítem que ya no existe retorna el mismo resultado (carrito sin ese ítem) |
| **Razón técnica** | `DELETE` es idempotente: la primera llamada elimina el recurso, las siguientes encuentran que ya no existe, pero el estado final es idéntico |

**Entrada:** `productId` en path param, sin body

**Ejemplo de salida (200)**
```json
{
  "cartId": "cart-abc123",
  "message": "Item removed from cart",
  "total": 80000
}
```

**Validaciones de negocio**
- Si el producto no está en el carrito, retornar 404

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Ítem eliminado | `"Item removed from cart"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `404 Not Found` | Ítem no en carrito | `"Item not found in cart"` |

---

## F-11 · Reintentar pago rechazado

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` |
| **Endpoint** | `POST /api/v1/orders/{orderId}/retry-payment` |
| **Idempotente** | No — genera una nueva transacción de pago; cada intento produce un nuevo `transactionId` |
| **Razón técnica** | Cada reintento es una operación nueva que contacta al proveedor de pago; el resultado puede variar entre intentos |

**Entrada**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `paymentMethod` | `String` | Sí | Método de pago (puede ser distinto al original) |
| `paymentDetails` | `Object` | Sí | Nuevos datos de pago |

**Ejemplo de salida (200)**
```json
{
  "orderId": "ord-xyz789",
  "status": "PENDING",
  "message": "Payment retry initiated",
  "newTransactionId": "txn-20250410-003"
}
```

**Validaciones de negocio**
- Solo se puede reintentar en órdenes con estado `REJECTED`
- Se re-valida stock antes de procesar el reintento

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `200 OK` | Reintento iniciado | `"Payment retry initiated"` |
| `400 Bad Request` | Datos inválidos | `"Validation failed"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `404 Not Found` | Orden no encontrada | `"Order not found"` |
| `409 Conflict` | Orden no está en estado REJECTED | `"Cannot retry payment for order in state: PAID"` |

---

## F-12 · Crear / gestionar productos (admin)

| Campo | Detalle |
|---|---|
| **Verbo HTTP** | `POST` (crear) / `PUT` (actualizar) / `PATCH` (activar-inactivar) / `DELETE` (eliminar) |
| **Endpoint** | `POST /api/v1/admin/products` · `PUT /api/v1/admin/products/{id}` · `PATCH /api/v1/admin/products/{id}/status` |
| **Idempotente** | `PUT` y `PATCH`: Sí — mismo payload produce mismo estado. `POST`: No |
| **Razón técnica** | `POST` crea un nuevo recurso cada vez; `PUT` reemplaza el recurso con el mismo valor sin efecto adicional |

**Entrada (crear producto)**

| Campo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `name` | `String` | Sí | Nombre del producto |
| `description` | `String` | Sí | Descripción detallada |
| `category` | `String` | Sí | Categoría (enum) |
| `price` | `Number` | Sí | Precio en COP, > 0 |
| `stock` | `Integer` | Sí | Stock inicial, >= 0 |
| `images` | `String[]` | No | URLs de imágenes |
| `status` | `String` | No | `ACTIVE` / `INACTIVE` (default: `ACTIVE`) |

**Ejemplo de entrada**
```json
{
  "name": "Bicicleta MTB 29",
  "description": "Bicicleta de montaña con suspensión delantera",
  "category": "ciclismo",
  "price": 1800000,
  "stock": 5,
  "images": ["https://cdn.sportlife.co/bici-001.jpg"],
  "status": "ACTIVE"
}
```

**Ejemplo de salida (201)**
```json
{
  "id": "prod-003",
  "name": "Bicicleta MTB 29",
  "category": "ciclismo",
  "price": 1800000,
  "stock": 5,
  "status": "ACTIVE",
  "createdAt": "2025-04-10T16:00:00Z"
}
```

**Validaciones de input**
- `price`: número > 0
- `stock`: entero >= 0
- `category`: valor del enum permitido
- `images`: máximo 5 URLs, formato URL válida

**Validaciones de negocio**
- Solo usuarios con rol `ADMIN` pueden acceder a estos endpoints
- No se puede eliminar un producto que tenga órdenes activas

**Códigos HTTP**

| Código | Escenario | Mensaje |
|---|---|---|
| `201 Created` | Producto creado | — |
| `200 OK` | Producto actualizado | — |
| `400 Bad Request` | Datos inválidos | `"Validation failed: price must be greater than 0"` |
| `401 Unauthorized` | No autenticado | `"Authentication required"` |
| `403 Forbidden` | No tiene rol ADMIN | `"Access denied: insufficient permissions"` |
| `404 Not Found` | Producto no encontrado (en update) | `"Product not found"` |
| `409 Conflict` | Producto con órdenes activas | `"Cannot delete product with active orders"` |