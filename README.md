# Pluggable Auth Service

A Spring Boot application that serves as a pluggable authentication and authorization service for other projects. The service integrates with Supabase for user authentication, implements comprehensive RBAC with multi-tenant support, and provides audit logging.

## Features

- **Authentication**: Supabase integration with JWT tokens and httpOnly refresh cookies
- **Authorization**: Role-based access control (RBAC) with multi-tenant support
- **Audit Logging**: Comprehensive audit trail for all RBAC changes
- **Pluggable**: Easy integration into other Spring Boot projects
- **API Documentation**: Swagger/OpenAPI documentation

## Architecture

- **Single Spring Boot Application** (not microservices)
- **Port**: 8080
- **Database**: PostgreSQL with comprehensive RBAC schema
- **Authentication**: Supabase JWT validation
- **Security**: Method-level security with custom permissions

## Database Schema

The service implements the following tables:

- `profiles` - User profiles (aligned with Supabase auth.users.id)
- `projects` - Multi-tenant projects
- `user_projects` - User-project associations
- `roles` - RBAC roles (APP_ADMIN, APP_MANAGER, APP_VIEWER)
- `permissions` - Granular permissions (READ, EDIT, DELETE, CREATE)
- `role_permissions` - Role-permission mappings
- `user_roles` - Multi-tenant user-role assignments
- `audit_logs` - Comprehensive audit trail

## Quick Start (current setup)

### Prerequisites
- Java 17+
?- Maven 3.6+
?- Supabase project (PostgreSQL pooler)

### Configure (local)
1) **Datasource** (already set in `src/main/resources/application.yml` for the Supabase pooler):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://aws-1-ap-south-1.pooler.supabase.com:6543/postgres
    username: postgres.<project-ref>
    password: <your-db-password>
supabase:
  url: https://<project-ref>.supabase.co
  service-role-key: <your-service-role-key>
```
> Replace `<project-ref>` and secrets with your own values. For local overrides you can also use a `.env.local` file with:
> ```
> SPRING_DATASOURCE_URL=...
> SPRING_DATASOURCE_USERNAME=...
> SPRING_DATASOURCE_PASSWORD=...
> SUPABASE_URL=...
> SUPABASE_SERVICE_ROLE_KEY=...
> ```

2) **Build (optional)**
```bash
mvn clean install
```

3) **Run**
```bash
mvn spring-boot:run
```

4) **Verify**
- Home/status: http://localhost:8080/
- Health: http://localhost:8080/health
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## API Endpoints

All endpoints are prefixed with context path `/user-auth`.

### Authentication
- `POST /user-auth/auth/login` - Login with email/password; returns access token and sets httpOnly refresh cookie
- `POST /user-auth/auth/session` - Create session with httpOnly refresh cookie (for token exchange)
- `POST /user-auth/auth/refresh` - Refresh access token from httpOnly cookie
- `POST /user-auth/auth/logout` - Clear httpOnly refresh cookie

### User Management
- `GET /user-auth/profile` - Get current user profile
- `PUT /user-auth/profile` - Update current user profile (fullName, mobileNumber)
- `GET /user-auth/profile/all` - List all profiles (admin)
- `GET /user-auth/profile/{id}` - Get profile by id (admin)
- `POST /user-auth/profile` - Create profile (admin)
- `DELETE /user-auth/profile/{id}?hard=true|false` - Soft/hard delete profile (admin)

### Project Management
- `POST /user-auth/projects` - Create project
- `GET /user-auth/projects` - List all projects
- `GET /user-auth/projects/{id}` - Get project by id
- `PUT /user-auth/projects/{id}` - Update project
- `DELETE /user-auth/projects/{id}` - Delete project (hard delete)

### RBAC Management
- `POST /user-auth/rbac/assign-role` - Assign role to user in project
- `DELETE /user-auth/rbac/remove-role` - Remove role assignment
- `GET /user-auth/rbac/user-permissions/{userId}/{projectId}` - Get user permissions in project
- `GET /user-auth/rbac/roles` - List all roles (returns Role entities)
- `GET /user-auth/rbac/permissions` - List all permissions (returns Permission entities)

### Audit Logging
- `GET /user-auth/audit/logs` - List audit logs; optional query params:
  - `projectId` – filter by project
  - `since` – ISO datetime to fetch logs since (e.g. 2025-01-01T00:00:00)

## Integration Guide

### For Other Projects

1. **Add Dependency**
```xml
<dependency>
    <groupId>com.windsurf</groupId>
    <artifactId>pluggable-auth-service</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

2. **Configure JWT Validation**
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: https://your-project.supabase.co/auth/v1/jwks
```

3. **Use @RequirePermission Annotation**
```java
@RequirePermission(resource = "APP", action = "READ")
public ResponseEntity<?> getProtectedResource() {
    // Your implementation
}
```

4. **Call REST APIs**
```java
// Check user permissions
ResponseEntity<PermissionResponse> response = restTemplate.exchange(
    "http://localhost:8080/rbac/user-permissions/{userId}/{projectId}",
    HttpMethod.GET,
    null,
    PermissionResponse.class,
    userId,
    projectId
);
```

## Security Features

- **JWT Validation**: Using Supabase JWKS
- **Secure Cookies**: httpOnly, Secure, SameSite=Strict
- **Token Rotation**: Refresh tokens rotate on use
- **CORS**: Configured for frontend (localhost:5173)
- **Multi-tenant**: Role isolation per project
- **Audit Trail**: All RBAC changes logged

## Testing

Run the test suite:
```bash
mvn test
```

## Default Roles and Permissions

### APP_ADMIN
- Full access to all application features
- All permissions: READ, EDIT, DELETE, CREATE

### APP_MANAGER
- Manage projects and users
- Permissions: READ, EDIT, CREATE

### APP_VIEWER
- Read-only access to application data
- Permission: READ only

## Database Migration

The application uses Flyway for database migrations. Initial schema is in:
`src/main/resources/db/migration/V1__Create_initial_schema.sql`

## Monitoring

Health endpoints:
- `GET /actuator/health` - Application health
- `GET /actuator/info` - Application information

## Production Checklist

- [ ] Update Supabase configuration with production values
- [ ] Configure production database
- [ ] Set up SSL/TLS for production
- [ ] Configure logging levels
- [ ] Set up monitoring and alerting
- [ ] Review and tighten security configurations
- [ ] Backup database regularly
- [ ] Review audit log retention policy

## License

This project is licensed under the MIT License.


Then test:

Home/status: http://localhost:8080/
Health: http://localhost:8080/health
Swagger UI: http://localhost:8080/swagger-ui/index.html
OpenAPI JSON: http://localhost:8080/v3/api-docs
