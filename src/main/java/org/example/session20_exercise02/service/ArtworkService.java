package org.example.session20_exercise02.service;

import org.example.session20_exercise02.dto.ArtworkDTO;
import org.example.session20_exercise02.model.Artwork;
import org.example.session20_exercise02.repository.ArtworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArtworkService {

    @Autowired
    private ArtworkRepository artworkRepository;

    public List<ArtworkDTO> getAllArtworks() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        Set<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        List<Artwork> allArtworks = artworkRepository.findAll();

        return allArtworks.stream()
                .filter(artwork -> {
                    if (roles.contains("ROLE_ADMIN")) {
                        return true;
                    }
                    if (roles.contains("ROLE_ARTIST")) {
                        return artwork.isPublished() || 
                               artwork.getOwner().getUsername().equals(currentUsername);
                    }
                    return false;
                })
                .map(artwork -> ArtworkDTO.builder()
                        .id(artwork.getId())
                        .title(artwork.getTitle())
                        .description(artwork.getDescription())
                        .isPublished(artwork.isPublished())
                        .ownerName(artwork.getOwner().getUsername())
                        .build())
                .collect(Collectors.toList());
    }
}
