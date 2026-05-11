package com.assist.server.service;
import com.assist.server.model.User;
import com.assist.server.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;

    public User authenticateOrRegister(String uid, String email){
        return userRepository.findByFirebaseUid(uid)
                .orElseGet(()->{
                    User newUser = new User();
                    newUser.setFirebaseUid(uid);
                    newUser.setEmail(email);
                    return userRepository.save(newUser);
                });
    }
}
