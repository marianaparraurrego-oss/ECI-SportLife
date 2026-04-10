package edu.dosw.preparcial2.core.service;

import edu.dosw.preparcial2.core.model.User;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository    userRepository;
    private final PasswordEncoder    passwordEncoder;
    private final JwtService         jwtService;
    private final AuthenticationManager authManager;

    public ApiResponse<User> register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email ya registrado");

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();

        User saved = userRepository.save(user);
        return ApiResponse.<User>builder()
                .success(true)
                .message("Usuario registrado exitosamente")
                .data(saved).build();
    }

    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getEmail(), req.getPassword()));

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .userId(user.getId()).build();
    }