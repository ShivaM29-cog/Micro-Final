# @PreAuthorize Implementation Guide

## Overview
The application now uses Spring Security's **@PreAuthorize** annotation for method-level authorization instead of URL-based authorization. This provides more granular control over access to individual endpoints.

## What is @PreAuthorize?

**@PreAuthorize** is a Spring Security annotation that:
- Checks authorization BEFORE a method is executed
- Uses Spring Expression Language (SpEL) for flexible authorization rules
- Can be applied to any method (controller, service, etc.)
- Throws an `AccessDeniedException` if authorization fails

## Syntax

```java
@PreAuthorize("expression")
public ResponseEntity<...> methodName() {
    // method implementation
}
```

## Common Expressions

| Expression | Meaning |
|------------|---------|
| `hasRole('HOSPITAL_ADMINISTRATOR')` | User must have hospital administrator role |
| `hasAnyRole('HOSPITAL_ADMINISTRATOR', 'DOCTOR')` | User must have at least one of these roles |
| `hasAuthority('permission')` | User must have specific authority |
| `isAuthenticated()` | User must be authenticated |
| `permitAll()` | Anyone can access (no auth needed) |
| `denyAll()` | No one can access |

## Examples in Our Application

### Notification Service

```java
// Only users with PATIENT, DOCTOR, or HOSPITAL_ADMINISTRATOR roles can view notifications
@GetMapping("/user/{userId}")
@PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR', 'HOSPITAL_ADMINISTRATOR')")
public ResponseEntity<List<NotificationDTO>> getNotificationsByUserId(@PathVariable Integer userId) {
    return ResponseEntity.ok(notificationService.getNotificationsByUserId(userId));
}

// Only HOSPITAL_ADMINISTRATOR can view all notifications
@GetMapping("/all")
@PreAuthorize("hasRole('HOSPITAL_ADMINISTRATOR')")
public ResponseEntity<List<NotificationDTO>> getAllNotifications() {
    return ResponseEntity.ok(notificationService.getAllNotifications());
}
```

### Appointment Service

```java
// Only DOCTOR role can set availability
@PostMapping("/availability")
@PreAuthorize("hasRole('DOCTOR')")
public ResponseEntity<String> setAvailability(...) {
    appointmentService.setAvailability(doctorid, hospitalid, date, slots);
    return new ResponseEntity<>("Slots created successfully", HttpStatus.CREATED);
}

// Only HOSPITAL_ADMINISTRATOR can confirm appointments
@PutMapping("/confirm/{id}")
@PreAuthorize("hasRole('HOSPITAL_ADMINISTRATOR')")
public ResponseEntity<String> confirmAppointment(@PathVariable Integer id) {
    appointmentService.confirmAppointment(id);
    return ResponseEntity.ok("Appointment confirmed by hospital administrator");
}

// Only PATIENT can cancel appointments
@DeleteMapping("/cancel/{id}")
@PreAuthorize("hasRole('PATIENT')")
public ResponseEntity<String> cancel(@PathVariable Integer id) {
    appointmentService.cancelAppointment(id);
    return ResponseEntity.ok("Appointment cancelled and time slot released");
}
```

### Compliance Service

```java
// Only COMPLIANCE_OFFICER can create compliance records
@PostMapping
@PreAuthorize("hasRole('COMPLIANCE_OFFICER')")
public ResponseEntity<ComplianceResponse> create(...) {
    return new ResponseEntity<>(complianceService.create(req, officerId), HttpStatus.CREATED);
}

// Only COMPLIANCE_OFFICER can update compliance records
@PutMapping("/{id}")
@PreAuthorize("hasRole('COMPLIANCE_OFFICER')")
public ResponseEntity<ComplianceResponse> update(...) {
    return ResponseEntity.ok(complianceService.update(id, req, officerId));
}
```

## How It Works

1. **Request arrives** at a controller method with @PreAuthorize
2. **Spring Security intercepts** the request
3. **Expression is evaluated** against the current Authentication
4. **If expression is true** → Method executes
5. **If expression is false** → `AccessDeniedException` is thrown

## Configuration Required

To enable @PreAuthorize, add this to SecurityConfig:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)  // ← This enables @PreAuthorize
public class SecurityConfig {
    // ... rest of config
}
```

## Advantages Over URL-based Authorization

| Aspect | @PreAuthorize | URL-based |
|--------|---------------|----------|
| Granularity | Method-level | URL pattern-level |
| Flexibility | High (SpEL support) | Limited |
| Code readability | High (near method definition) | Scattered in config |
| Maintainability | Easier | Complex with many patterns |
| Business logic control | Can use complex expressions | Simple yes/no |

## Error Handling

When access is denied, the `JwtAccessDeniedHandler` is invoked:

```java
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, 
                       AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json");
        // Returns error response with timestamp and message
    }
}
```

## Testing

```bash
# Without authentication - returns 401 Unauthorized
curl -X GET http://localhost:8089/api/appointments/all

# With PATIENT token - returns 403 Forbidden (wrong role)
curl -H "Authorization: Bearer PATIENT_TOKEN" http://localhost:8089/api/appointments/all

# With HOSPITAL_ADMINISTRATOR token - returns 200 OK
curl -H "Authorization: Bearer HOSPITAL_ADMINISTRATOR_TOKEN" http://localhost:8089/api/appointments/all
```

## Summary

@PreAuthorize provides a clean, declarative way to specify authorization rules directly on methods, making the security policy clear and maintainable at the point of use.
