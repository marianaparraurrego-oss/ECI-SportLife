package edu.dosw.preparcial2.core.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import lombok.*;
import org.hibernate.annotations.Table;
import org.springframework.data.annotation.*;

public class User {
    @Entity
    @Table(name = "users")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class User {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private String id;

        @Column(nullable = false)
        private String name;

        @Column(nullable = false, unique = true)
        private String email;

        @Column(nullable = false)
        private String password;
        @Enumerated(EnumType.STRING)
        @Builder.Default
        private Role role = Role.ROLE_USER;

        @Builder.Default
        private Boolean active = true;

        @CreationTimestamp
        private LocalDateTime createdAt;
}
