package com.pastryshop.identity.service.user;

import com.pastryshop.identity.service.exception.AccountDisabledException;
import com.pastryshop.identity.service.exception.UserNotFoundException;
import com.pastryshop.identity.service.user.update.UpdateProfileRequest;
import com.pastryshop.identity.service.user.update.UpdateProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse getCurrentUser(Long userId) {

        User user = findActiveUser(userId);
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }

    @Transactional
    public UpdateProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {

        User user = findActiveUser(userId);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        return new UpdateProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    @Transactional
    public void deleteAccount(Long userId) {
        userRepository.delete(findUser(userId));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found"));
    }

    private User findActiveUser(Long userId) {
        User user = findUser(userId);
        if (!user.isEnabled()) {
            throw new AccountDisabledException("Account is disabled");
        }
        return user;
    }
}

