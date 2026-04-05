# Task Manager — Microservicio Spring Boot

## Stack y versiones
- Java 17
- Spring Boot 3.3.x
- Maven (no Gradle)
- Spring Web, Spring Data JPA, Spring Validation
- H2 en memoria (para desarrollo), PostgreSQL (para producción)
- Lombok

## Estructura de paquetes
com.example.taskmanager
├── controller
├── service
├── repository
├── model (entidades JPA)
├── dto
└── exception

## Convenciones de código
- Nombres de clases y métodos en inglés
- Comentarios en inglés
- Usar DTOs para request/response, nunca exponer entidades directamente
- Validaciones con Bean Validation (@NotNull, @NotBlank, etc.)
- Manejo de errores con @ControllerAdvice

## Entidad principal: Task
- id (Long, autogenerado)
- title (String, obligatorio)
- description (String, opcional)
- status (Enum: PENDING, IN_PROGRESS, DONE)
- createdAt (LocalDateTime, autogenerado)

## Endpoints esperados
- GET  /api/tasks        → listar todas las tareas
- GET  /api/tasks/{id}   → obtener una tarea
- POST /api/tasks        → crear tarea
- PUT  /api/tasks/{id}/status → actualizar solo el status
- DELETE /api/tasks/{id} → eliminar tarea

## Comandos útiles del proyecto
- Compilar: mvn clean install
- Ejecutar: mvn spring-boot:run
- Tests: mvn test