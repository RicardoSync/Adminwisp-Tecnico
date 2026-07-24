# Documentación de APIs del Técnico - MiWISPro

Documentación oficial y guía de integración para la aplicación móvil o cliente HTTP del técnico.

---

## 🔑 Autenticación y Parámetros Base

Todas las peticiones a la API requieren incluir los siguientes parámetros universales en la URL o en el cuerpo de la petición (`GET` / `POST`):

| Parámetro | Tipo | Descripción | Ejemplo |
| :--- | :--- | :--- | :--- |
| `token` | String | Token de seguridad configurado en el sistema (`token_app_movil`). | `abc123xyzToken` |
| `subdominio` | String | Subdominio asignado a la empresa / ISP (o parámetro `dominio`). | `demo` |

### 🔒 Control de Acceso por Rol (Seguridad)
Los endpoints del módulo del técnico (`app_tecnico_*.php`) verifican automáticamente:
1. Que el usuario especificado (`id_tecnico` o `id_usuario`) exista y se encuentre activo (`activo = 1`).
2. Que el rol asignado a dicho usuario sea **`tecnico`**.
3. Si un cajero, administrador o vendedor intenta usar estos endpoints con su ID, la API responderá con un error HTTP **403 Forbidden**.

### ⚠️ Respuestas de Error Comunes

- **HTTP 400 Bad Request**: Faltan parámetros obligatorios (`subdominio`, `id_tecnico`, `id_ticket`).
- **HTTP 401 Unauthorized**: Token de seguridad ausente, inválido o no configurado.
- **HTTP 403 Forbidden**: El usuario no tiene rol `'tecnico'`.
- **HTTP 404 Not Found**: Subdominio no registrado o ticket/técnico no encontrado.
- **HTTP 500 Internal Server Error**: Error en la base de datos o fallo al guardar archivos.

---

## 📋 1. Obtener Tickets del Técnico

Obtiene el listado completo de los tickets asignados a un técnico en específico.

- **URL Endpoint**: `/api/app_tecnico_tickets.php`
- **Métodos**: `GET` | `POST`
- **Parámetros**:

| Parámetro | Tipo | Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `token` | String | **Sí** | Token de autenticación de la app móvil |
| `subdominio` | String | **Sí** | Subdominio de la empresa |
| `id_tecnico` | Integer | **Sí** | ID del técnico (acepta también `id_usuario`) |

### 🔗 Ejemplo de Petición GET
```http
GET /api/app_tecnico_tickets.php?token=TOKEN_SECRET&subdominio=demo&id_tecnico=5 HTTP/1.1
Host: tu-servidor.com
```

### 📩 Ejemplo de Respuesta Exitosa (HTTP 200 OK)
```json
{
  "success": true,
  "subdominio": "demo",
  "total": 2,
  "data": [
    {
      "id": 12,
      "id_cliente": 45,
      "nombre_cliente": "Juan Pérez",
      "dni_rfc_cliente": "PERJ850101",
      "telefono_cliente": "5512345678",
      "direccion_cliente": "Av. Principal #123, Col. Centro",
      "ip_cliente": "192.168.10.50",
      "estado_cliente": 1,
      "proximo_pago_cliente": "2026-08-01",
      "nombre_plan": "Plan 10 Megas",
      "id_tecnico": 5,
      "nombre_tecnico": "Carlos López",
      "id_usuario_registro": 1,
      "nombre_usuario_registro": "admin",
      "fecha_inicio": "2026-07-23 10:00:00",
      "fecha_final": null,
      "descripcion": "Fallo en antena receptora. Sin señal de internet.",
      "prioridad": "prioridad",
      "evidencias": []
    }
  ]
}
```

---

## 🔍 2. Ver Detalle Completo de un Ticket

Retorna la información completa de un ticket específico, incluyendo los datos extendidos del cliente (plan contratado, velocidades de subida y bajada, precio, estado, fecha de pago, etc.).

- **URL Endpoint**: `/api/app_tecnico_ver_ticket.php`
- **Métodos**: `GET` | `POST`
- **Parámetros**:

| Parámetro | Tipo | Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `token` | String | **Sí** | Token de autenticación |
| `subdominio` | String | **Sí** | Subdominio de la empresa |
| `id_tecnico` | Integer | **Sí** | ID del técnico (`id_tecnico` o `id_usuario`) |
| `id_ticket` | Integer | **Sí** | ID del ticket a consultar (`id_ticket` o `id`) |

### 🔗 Ejemplo de Petición GET
```http
GET /api/app_tecnico_ver_ticket.php?token=TOKEN_SECRET&subdominio=demo&id_tecnico=5&id_ticket=12 HTTP/1.1
Host: tu-servidor.com
```

### 📩 Ejemplo de Respuesta Exitosa (HTTP 200 OK)
```json
{
  "success": true,
  "subdominio": "demo",
  "data": {
    "id": 12,
    "id_cliente": 45,
    "cliente": {
      "id": 45,
      "nombre_completo": "Juan Pérez",
      "dni_rfc": "PERJ850101",
      "telefono": "5512345678",
      "direccion": "Av. Principal #123, Col. Centro",
      "ip_cliente": "192.168.10.50",
      "estado": 1,
      "proximo_pago": "2026-08-01",
      "dia_corte": 5,
      "id_comunidad": 1,
      "id_ap": 2,
      "nombre_plan": "Plan 10 Megas",
      "precio_plan": "350.00",
      "velocidad_subida": "5M",
      "velocidad_bajada": "10M"
    },
    "id_tecnico": 5,
    "nombre_tecnico": "Carlos López",
    "id_usuario_registro": 1,
    "nombre_usuario_registro": "admin",
    "fecha_inicio": "2026-07-23 10:00:00",
    "fecha_final": null,
    "descripcion": "Fallo en antena receptora. Sin señal de internet.",
    "prioridad": "prioridad",
    "evidencias": []
  }
}
```

---

## 🛠️ 3. Resolver Ticket y Subir Evidencias

Marca el ticket como resuelto (`prioridad = 'resuelto'`), registra la fecha/hora actual del servidor, anexa la solución a la descripción del ticket y almacena las imágenes de evidencia subidas.

- **URL Endpoint**: `/api/app_tecnico_resolver_ticket.php`
- **Método**: `POST` (`multipart/form-data` o `application/x-www-form-urlencoded`)
- **Parámetros**:

| Parámetro | Tipo | Requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `token` | String | **Sí** | Token de autenticación |
| `subdominio` | String | **Sí** | Subdominio de la empresa |
| `id_tecnico` | Integer | **Sí** | ID del técnico |
| `id_ticket` | Integer | **Sí** | ID del ticket a resolver |
| `descripcion` | String | Opcional | Explicación/Solución técnica realizada (acepta `descripcion`, `solucion` o `comentario`) |
| `evidencias[]` | Archivo(s) | Opcional | Archivo(s) de imagen (PNG, JPG, JPEG, WEBP) enviados en `multipart/form-data`. También soporta las llaves `imagenes[]`, `evidencia` o `imagen`. |
| `evidencias_base64[]` | Array String | Opcional | Alternativa enviando imágenes codificadas en Base64 (`data:image/jpeg;base64,...`) |

### 🔗 Ejemplo de Petición POST (multipart/form-data)
```http
POST /api/app_tecnico_resolver_ticket.php HTTP/1.1
Host: tu-servidor.com
Content-Type: multipart/form-data; boundary=----WebKitFormBoundary7MA4YWxkTrZu0gW

------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="token"

TOKEN_SECRET
------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="subdominio"

demo
------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="id_tecnico"

5
------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="id_ticket"

12
------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="descripcion"

Se reemplazó el conector RJ45 dañado y se ajustó la potencia de la antena.
------WebKitFormBoundary7MA4YWxkTrZu0gW
Content-Disposition: form-data; name="evidencias[]"; filename="foto1.jpg"
Content-Type: image/jpeg

(datos binarios de la imagen 1)
------WebKitFormBoundary7MA4YWxkTrZu0gW--
```

### 📩 Ejemplo de Respuesta Exitosa (HTTP 200 OK)
```json
{
  "success": true,
  "subdominio": "demo",
  "message": "El ticket #12 se ha marcado como resuelto exitosamente",
  "data": {
    "id_ticket": 12,
    "prioridad": "resuelto",
    "fecha_solucion": "2026-07-24 11:58:30",
    "descripcion_actualizada": "Fallo en antena receptora. Sin señal de internet.\n\n[SOLUCIÓN 2026-07-24 11:58:30 por Carlos López]:\nSe reemplazó el conector RJ45 dañado y se ajustó la potencia de la antena.",
    "evidencias": [
      "assets/uploads/tickets/ticket_res_66a0e981f21a4.jpg"
    ]
  }
}
```

---

## ⚡ 4. Otras APIs Útiles para el Técnico

Además de los tickets, las siguientes APIs de MiWISPro le sirven al técnico durante sus tareas en campo (instalaciones, reparaciones, soporte):

### 1. Obtener Datos Completos de un Cliente (`get_cliente.php`)
- **Endpoint**: `/api/get_cliente.php?token=TOKEN_SECRET&subdominio=demo&id=45`
- **Uso**: Muestra toda la información técnica del cliente: IP asignada, Coordenadas GPS, tipo de conexión (Estática / PPPoE), Usuario y Contraseña PPPoE, Router MikroTik asignado, Teléfono y Dirección.

### 2. Editar Datos del Cliente (`editar_cliente.php`)
- **Endpoint**: `/api/editar_cliente.php`
- **Uso**: Permite al técnico actualizar las coordenadas GPS capturadas en la instalación, cambiar la IP asignada, o configurar credenciales PPPoE.
- **Parámetros**: `token`, `subdominio`, `id` (del cliente), `coordenadas`, `ip_cliente`, `pppoe_usuario`, `pppoe_password`, `tipo_conexion`.

### 3. Sincronizar Cliente en Router MikroTik (`sync_mikrotik.php`)
- **Endpoint**: `/api/sync_mikrotik.php?token=TOKEN_SECRET&subdominio=demo&id=45`
- **Uso**: Envía y aplica la configuración del cliente (Simple Queue, Secret PPPoE o IP Binding) directamente al router MikroTik.

### 4. Consultar Estado Físico y Ping (`get_estado_fisico.php`)
- **Endpoint**: `/api/get_estado_fisico.php?id=45`
- **Uso**: Realiza una prueba de conectividad y estado en tiempo real contra el router MikroTik para verificar si el equipo del cliente responde a ping o si la sesión PPPoE está conectada.

### 5. Reiniciar Router MikroTik (`reiniciar_mikrotik.php`)
- **Endpoint**: `/api/reiniciar_mikrotik.php?token=TOKEN_SECRET&subdominio=demo&id=1`
- **Uso**: Permite al técnico enviar la orden de reinicio remoto al router MikroTik especificado.

### 6. Activar / Suspender Servicio del Cliente (`toggle_status.php`)
- **Endpoint**: `/api/toggle_status.php?token=TOKEN_SECRET&subdominio=demo&id=45&accion=2`
- **Uso**: Cambia el estado del servicio (`accion=2` para Activar, `accion=1` para Suspender).
