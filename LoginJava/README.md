# LoginJava

##  Descripción
**LoginJava** es un proyecto Java de carácter educativo que implementa un sistema
básico de **registro e inicio de sesión de usuarios**, utilizando una arquitectura
por capas para separar responsabilidades.

El proyecto combina:
- **Handlers** para el control de peticiones
- **Servicios** para la lógica de negocio
- **DAO** para el acceso a datos
- **Vistas HTML** como interfaz de usuario

---

##  Tecnologías utilizadas
- **Java**
- **Maven**
- **HTML5**
- **Git / GitHub**

---

##  Estructura del proyecto
LoginJava/
+-- pom.xml
+-- src/
¦ +-- main/
¦ +-- java/
¦ +-- BaseHandler.java
¦ +-- StaticFileHandler.java
¦ +-- AuthHandler.java
¦ +-- UserHandler.java
¦ +-- AuthService.java
¦ +-- UserDAO.java
+-- web/
+-- index.html
+-- login.html
+-- register.html


---

##  Descripción de los archivos Java

###  `BaseHandler.java`
Clase base común para todos los handlers.
Proporciona métodos compartidos para:
- Manejo de respuestas HTTP
- Estructura común de los controladores
- Reutilización de código

---

###  `StaticFileHandler.java`
Handler encargado de servir **contenido estático**.

Funciones:
- Envío de archivos HTML al navegador
- Gestión de rutas estáticas
- Manejo de solicitudes GET

---

###  `AuthHandler.java`
Controlador de autenticación.

Funciones:
- Procesar peticiones de inicio de sesión
- Enviar credenciales al servicio de autenticación
- Devolver respuestas según el resultado

---

###  `UserHandler.java`
Controlador de usuarios.

Funciones:
- Registro de nuevos usuarios
- Gestión de peticiones relacionadas con usuarios
- Comunicación con la capa de servicios

---

###  `AuthService.java`
Capa de **lógica de negocio** para la autenticación.

Funciones:
- Validación de credenciales
- Control del flujo de autenticación
- Separación entre controlador y acceso a datos

---

###  `UserDAO.java`
Capa de **acceso a datos (DAO)**.

Funciones:
- Almacenamiento y recuperación de usuarios
- Gestión de datos de usuario
- Abstracción del origen de datos (memoria o persistencia)

---

##  Páginas HTML
- `index.html`: página principal
- `login.html`: formulario de inicio de sesión
- `register.html`: formulario de registro