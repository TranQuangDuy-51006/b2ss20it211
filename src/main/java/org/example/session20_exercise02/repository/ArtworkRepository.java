package org.example.session20_exercise02.repository;

import org.example.session20_exercise02.model.Artwork;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
}
