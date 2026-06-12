package com.slack.api.user;

import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

//
//      Update the display name for the authenticated user and return the
//      updated profile.  The userId string comes straight from the JWT
//     subject set by JwtAuthFilter — it is the UUID we stored when the
//        user registered.
//
//
    @Transactional
    public ProfileResponse updateProfile(String userId, UpdateProfileRequest request) {
        UUID id = UUID.fromString(userId);

        // findById returns an Optional.  If the UUID is not in the DB
        // something is very wrong (deleted account?), so we blow up with
        // a clear message rather than returning garbage.
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + userId));

        user.setDisplayName(request.displayName());

        return new ProfileResponse(user.getId(), user.getEmail(), user.getDisplayName());
    }
}
