package org.example.sessione2e0_baitap03.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class UserToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String refreshToken;
    private boolean isRevoked;
    private boolean isExpired;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;
}