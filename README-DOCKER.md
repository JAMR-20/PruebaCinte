# 🛒 Tienda Online - Quarkus + MySQL

Una tienda online completa desarrollada con Quarkus, Java 17, MySQL y Docker.

## 🚀 Inicio Rápido

### Opción 1: Script Automático (Recomendado)

**En Windows (PowerShell):**
```powershell
.\start-dev.ps1
```

**En Windows (CMD):**
```cmd
start-dev.bat
```

### Opción 2: Manual

1. **Iniciar MySQL con Docker:**
   ```bash
   docker-compose -f docker-compose.dev.yml up -d mysql
   ```

2. **Esperar 30 segundos** para que MySQL esté listo

3. **Compilar la aplicación:**
   ```bash
   mvnw.cmd clean compile
   ```

4. **Iniciar Quarkus:**
   ```bash
   mvnw.cmd quarkus:dev
   ```

## 📋 Requisitos

- ✅ Java 17
- ✅ Docker Desktop
- ✅ Maven (incluido con mvnw)

## 🌐 Endpoints Disponibles

### 🔐 Autenticación
- **POST** `/auth/register` - Registro de usuario
- **POST** `/auth/login` - Login de usuario
- **GET** `/auth/check-email/{email}` - Verificar email
- **GET** `/auth/check-username/{username}` - Verificar username

### 🧪 Pruebas
- **GET** `/hello` - Endpoint de prueba

## 👤 Usuario Administrador

- **Email:** `admin@tienda.com`
- **Password:** `admin123`

## 📊 Base de Datos

La aplicación crea automáticamente:
- ✅ Base de datos `tienda_online`
- ✅ Tablas: usuarios, productos, carrito_items, ordenes, orden_items
- ✅ Usuario administrador
- ✅ 10 productos de ejemplo

## 🐳 Docker

### Solo MySQL:
```bash
docker-compose -f docker-compose.dev.yml up -d mysql
```

### Aplicación completa:
```bash
docker-compose up -d
```

## 🧪 Pruebas en Postman

### Registro de Usuario
```json
POST http://localhost:8080/auth/register
{
  "username": "juan123",
  "email": "juan@email.com",
  "password": "password123",
  "nombre": "Juan",
  "apellido": "Pérez",
  "telefono": "123456789",
  "direccion": "Calle 123, Ciudad"
}
```

### Login
```json
POST http://localhost:8080/auth/login
{
  "email": "admin@tienda.com",
  "password": "admin123"
}
```

## 🛠️ Desarrollo

### Estructura del Proyecto
```
src/main/java/org/prueba/
├── entity/          # Entidades JPA
├── dto/             # Objetos de transferencia
├── service/         # Lógica de negocio
├── resource/        # Endpoints REST
└── GreetingResource.java
```

### Próximas Funcionalidades
- [ ] CRUD de productos
- [ ] Carrito de compras
- [ ] Proceso de checkout
- [ ] Interfaz web con Qute
- [ ] Gestión de órdenes

## 🔧 Solución de Problemas

### Puerto 3306 ocupado
```bash
# Verificar qué usa el puerto
netstat -ano | findstr :3306

# Detener MySQL local si está corriendo
net stop mysql
```

### Puerto 8080 ocupado
```bash
# Cambiar puerto en application.properties
quarkus.http.port=8081
```

### Error de conexión a MySQL
- Verificar que Docker esté corriendo
- Esperar más tiempo para que MySQL inicie
- Verificar logs: `docker logs tienda-mysql`
