# API de Gestión de Eventos y Reservas

Backend REST desarrollado con Spring Boot para la gestión de eventos, compra y reserva de entradas, con autenticación JWT y base de datos PostgresSQL.

# 🚀 Descripción


Esta API permite digitalizar y centralizar la gestión de eventos y la venta de entradas, evitando procesos manuales, sobreventa de tickets y falta de control sobre disponibilidad.
Proporciona control de cupos, gestión de usuarios y registro de compras en tiempo real.

Está pensado para:
- Organizadores de eventos
- Productoras
- Recitales y conferencias
- Plataformas de venta de entradas online

También puede funcionar como backend para una aplicación web o móvil de venta de tickets similar a plataformas como Passline o Eventbrite.

Es una API REST monolítica, desarrollada con Spring Boot, que expone endpoints para:
- Registro e inicio de sesión de usuarios (JWT)
- Creación y administración de eventos
- Gestión de categorías de entradas
- Reserva y compra de tickets
- Control de disponibilidad
- Historial de compras

Puede integrarse fácilmente con:
- Frontend web (React, Angular, etc.)
- Aplicaciones móviles


# 🛠️ Tecnologías utilizadas

- Spring Boot
- Spring Security
- JWT
- Hibernate / JPA
- PostgreSQL
- Docker
- RabbitMQ
- Amazon S3

# 📐 Arquitectura


```text
.
├── src/
│   ├── main/
│      ├── java/
│      │   └── com/ticket/app
│      │       ├── config/          # Configuraciones de la aplicación e integraciones externas
│      │       ├── infrastructure/  # Servicios utilitarios y adaptaciones a sistemas externos
│      │       ├── modules/         # Módulos de negocio (order, user, coupon, etc.)
│      │       └── shared/          # Clases, utilidades y modelos compartidos
│      └── resources/               # Recursos de la aplicación: configuración, plantillas, estáticos y migraciones de DB
│          ├── db.migration         # Archivos SQL
           ├── static
           ├── templates
           ├── application.properties
├── mvnw / mvnw.cmd                   # Wrapper de Maven
├── pom.xml                           # Archivo de configuración de Maven y dependencias
└── README.md                         # Documentación principal
```


Se utilizó:

- Patrón DTO.
- Manejo global de excepciones.
- Separación por capas.
- Mappers.

# ☁️ Infraestructura
- Almacenamiento de imágenes de eventos mediante Amazon S3.
- Gestión de credenciales mediante variables de entorno.
- Base de datos PostgreSQL containerizada con Docker.

Las imágenes asociadas a eventos (banners, flyers, etc.) se almacenan en Amazon S3, evitando carga innecesaria en el servidor y permitiendo escalabilidad horizontal.

# 🔐 Seguridad 

- Autenticación con JWT, access tokens y rotación de refresh tokens.
- Roles (ORGANIZER / USER).
- Encriptación de contraseñas con BCrypt.
- Protección de endpoints.

# 📦 Instalación y ejecución

### **Clonar repositorio**

git clone https://github.com/fedespa/tickets.git

### **Entrar al proyecto**

cd tu-repo

### **Ejecutar**

docker-compose up

mvn spring-boot:run


# 📌 Endpoints principales
| Método | Endpoint                                      | Descripción |
|--------|-----------------------------------------------|-------------|
| POST   | /api/auth/register                            | Registro de usuario |
| POST   | /api/auth/login                               | Inicio de sesión |
| POST   | /api/auth/refresh                             | Renovar token JWT |
| GET    | /api/auth/verify                              | Verificar cuenta |
| GET    | /api/events                                   | Obtener eventos activos |
| GET    | /api/events/{id}                              | Obtener detalle de un evento |
| POST   | /api/events                                   | Crear evento (multipart) |
| PATCH  | /api/events/{id}/publish                      | Publicar evento |
| POST   | /api/events/{eventId}/tickets                 | Crear tipo de ticket para un evento |
| POST   | /api/ticket-types/{ticketTypeId}/promotions   | Crear promoción para un ticket |
| GET    | /api/ticket-types/{ticketTypeId}/promotions   | Obtener promociones activas |
| POST   | /api/promotions/{promotionId}/coupons         | Crear cupón para una promoción |
| POST   | /api/coupons/validate                         | Validar cupón |
| PATCH  | /api/coupons/{id}/disable                     | Deshabilitar cupón |
| POST   | /api/purchases/orders                         | Crear orden de compra |
| POST   | /api/check-in/validate                        | Validar ticket en check-in |
| POST   | /api/webhook/mercadopago                      | Webhook de Mercado Pago |

# 📊 Base de datos
- Script SQL.
- Migraciones con Flyway.
- Diagrama entidad-relación (DER).
  ![DER](docs/DER.png)


# 📈 Mejoras futuras

- Agregar cache con Redis
- Desplegar en AWS
- Implementar CI/CD