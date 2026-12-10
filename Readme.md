# 🏦 Fondo de Empleados FEM - Sistema de Gestión Financiera

Este proyecto es una aplicación web completa desarrollada para el **Fondo de Empleados FEM** (contexto académico ADSO). El sistema permite la gestión de empleados, afiliaciones, préstamos con amortización de cuota fija (Sistema Francés), firma digital mediante códigos OTP (enviados por WhatsApp) y la generación automática de descuentos por nómina.

## 🚀 Tecnologías Utilizadas

**Backend:**
* Java 17+ / Spring Boot 3
* Spring Data JPA (Hibernate)
* PostgreSQL (Alojado en Supabase)
* Twilio API (Envío de WhatsApp)
* OpenPDF (Generación de documentos PDF)

**Frontend:**
* React 18 (Vite)
* React Router DOM
* Axios (Peticiones HTTP)
* SweetAlert2 (Alertas y notificaciones)
* Tailwind CSS / Estilos en línea (Diseño responsivo y modo oscuro)

## 📋 Requisitos Previos

Para ejecutar este proyecto en tu máquina local, necesitas tener instalado:
* [Java JDK 17 o superior](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
* [Node.js (v18+) y npm](https://nodejs.org/)
* [NetBeans](https://netbeans.apache.org/) o [IntelliJ IDEA](https://www.jetbrains.com/idea/) (Para el Backend)
* [Visual Studio Code](https://code.visualstudio.com/) (Para el Frontend)
* Una cuenta gratuita en [Supabase](https://supabase.com/) y [Twilio](https://www.twilio.com/)

## ⚙️ Instalación y Configuración

### 1. Base de Datos (Supabase)
1. Crea un nuevo proyecto en Supabase.
2. Ve al **SQL Editor** y ejecuta el script de creación de tablas e inserción de datos de prueba (incluido en la carpeta `/database/script.sql` del repositorio).
3. Obtén tus credenciales de conexión (URL de Session Pooler, Usuario, Contraseña).

### 2. Backend (Spring Boot)
1. Abre la carpeta `backend` en NetBeans o IntelliJ.
2. Dirígete al archivo `src/main/resources/application.properties` y configura tus credenciales:
   ```properties
   spring.datasource.url=jdbc:postgresql://aws-0-us-east-1.pooler.supabase.com:5432/postgres?sslmode=require
   spring.datasource.username=tu_usuario_supabase
   spring.datasource.password=tu_contraseña_supabase
   
   # Credenciales de Twilio
   twilio.account_sid=tu_account_sid
   twilio.auth_token=tu_auth_token
   twilio.from_number=whatsapp:+14155238886




   <img width="1916" height="938" alt="Captura de pantalla 2026-12-10 140428" src="https://github.com/user-attachments/assets/e6d07270-6181-4bcb-877c-0f04e78172d9" />

