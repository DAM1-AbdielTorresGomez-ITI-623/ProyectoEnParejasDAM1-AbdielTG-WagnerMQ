# Rotá — Dale una nueva vida a lo que ya no utilizás

## Descripción del proyecto

Rotá es una aplicación móvil orientada a promover la reutilización mediante la donación gratuita de artículos de distintas categorías. Permite a las personas publicar objetos que ya no necesitan y conectar con otros usuarios de su comunidad o zonas cercanas que puedan darles una segunda vida, facilitando la coordinación de entregas en puntos acordados.

## Integrantes

- Abdiel Torres Gómez
- Wagner Molina Quirós

## Funcionalidades

### Publicaciones y exploración

- Publicación, consulta, edición y eliminación de artículos para donación.
- Búsqueda por nombre o descripción y filtrado por categoría.
- Gestión de publicaciones propias, con filtros por estado.
- Confirmación de cambios y eliminación, con opción de restaurar publicaciones eliminadas.
- Restricciones de edición y eliminación de artículos reservados.

### Autenticación y perfil

- Inicio de sesión con Google mediante Firebase Authentication.
- Recuperación y cierre de sesiones.
- Visualización del nombre y la fotografía de perfil del usuario.

### Solicitudes de donación y reservas

- Envío, consulta, aceptación, rechazo y cancelación de solicitudes de donación.
- Visualización de solicitudes recibidas y enviadas, con filtros por estado y contadores.
- Confirmación de operaciones y visualización del tiempo transcurrido.
- Reserva y liberación automática de artículos según el estado de las solicitudes.
- Rechazo automático de otras solicitudes pendientes al aceptar una.

### Mensajería

- Conversaciones independientes asociadas a cada solicitud de donación.
- Envío y consulta de mensajes, con fechas y contadores de mensajes no leídos.
- Consulta del historial de conversaciones finalizadas en modo de solo lectura.

### Persistencia de datos

- Almacenamiento local de usuarios, artículos, solicitudes y mensajes mediante Room.
- Conservación de la información entre sesiones y actualización automática de las listas ante cambios en los datos.
- Conservación del historial de solicitudes y mensajes asociados a publicaciones eliminadas.

## Funcionalidades pendientes

- Captura y selección de fotografías de artículos desde la cámara o galería.
- Selección y gestión de la ubicación de los artículos.
- Personalización de la fotografía de perfil.
- Selección de puntos de encuentro y visualización de rutas de entrega.
- Confirmación de entregas y finalización de donaciones.
- Sincronización de artículos, solicitudes y mensajes entre dispositivos.

## Video demostrativo
[Ver video de Rotá](https://pub-fafc33a2ca5442209c84ed535f6fa75c.r2.dev/VideoRot%C3%A1.mp4)
