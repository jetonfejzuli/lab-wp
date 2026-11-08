package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Workshop;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository {
    List<Workshop> findAll();

    Optional<Workshop> findByTitle(String title);

    Optional<Workshop> findById(Long id);

    Workshop save(Workshop workshop);

    List<Workshop> search(String text, Double maxPrice);

    void deleteByTitle(String title);

    void deleteById(Long id);
}
