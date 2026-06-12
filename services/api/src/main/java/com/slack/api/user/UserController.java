package com.slack.api.user;

import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * PATCH /api/users/me
     *
     * Spring Security's JwtAuthFilter already validated the Bearer token
     * and stored the user-id string as the Authentication principal before
     * this method is called.  Spring then injects that principal here as
     * a java.security.Principal, so principal.getName() returns the UUID
     * string we encoded in the JWT subject — no extra parsing needed.
     *
     * Because SecurityConfig requires authentication for every route
     * that is NOT in the permit-list, Spring will reject requests with
     * no / invalid token with a 401 before this method is ever reached.
     *
     * @Valid triggers Bean Validation on the request body.  Any violation
     * is caught by ApiExceptionHandler.handleValidation and returned as a
     * 400 with field-level error messages, exactly like the auth endpoints.
     */
    @PatchMapping("/me")
    public ResponseEntity<ProfileResponse> updateProfile(
            Principal principal,
            @Valid @RequestBody UpdateProfileRequest request) {

        ProfileResponse response = userService.updateProfile(principal.getName(), request);
        return ResponseEntity.ok(response);
    }
}
