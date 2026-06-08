package com.example.session20_baitap02.services;

import com.example.session20_baitap02.dto.ArtworkDTO;
import com.example.session20_baitap02.entities.Account;
import com.example.session20_baitap02.entities.Artwork;
import com.example.session20_baitap02.repositories.AccountRepository;
import com.example.session20_baitap02.repositories.ArtworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtworkService {

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private AccountRepository accountRepository;

    public List<ArtworkDTO> getArtworks() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Account account = accountRepository.findByUsername(userDetails.getUsername()).get();

        List<Artwork> artworks = artworkRepository.findAll();

        if (account.getRoles().stream().anyMatch(role -> role.getRoleName().equals("ROLE_ADMIN"))) {
            return artworks.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        } else {
            return artworks.stream()
                    .filter(artwork -> artwork.isPublished() || artwork.getOwner().equals(account))
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        }
    }

    private ArtworkDTO convertToDto(Artwork artwork) {
        return new ArtworkDTO(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.isPublished(),
                artwork.getOwner().getUsername()
        );
    }
}
