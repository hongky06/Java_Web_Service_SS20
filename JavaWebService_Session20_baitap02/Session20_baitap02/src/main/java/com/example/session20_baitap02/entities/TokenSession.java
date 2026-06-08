package com.example.session20_baitap02.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String refreshTokenValue;
    private boolean isRevoked;
    private boolean isExpired;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;
}
