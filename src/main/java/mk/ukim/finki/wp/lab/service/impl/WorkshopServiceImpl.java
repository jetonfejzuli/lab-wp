package mk.ukim.finki.wp.lab.service.impl;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.bootstrap.DataHolder;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class WorkshopServiceImpl implements WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final InstructorService instructorService;

    @Override
    public List<Workshop> listAll() {
        return this.workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return this.workshopRepository.search(text, maxPrice);
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return this.workshopRepository.findById(id);
    }

    @Override
    public Workshop create(String title, String category, Double price, Integer capacity, Long instructorId) {
        validate(title, category, price, capacity, instructorId);

        Instructor instructor = this.instructorService.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        return this.workshopRepository.save(new Workshop(title, category, price, capacity, instructor));
    }

    @Override
    public Workshop update(Long id, String title, String category, Double price, Integer capacity, Long instructorId) {
        validate(title, category, price, capacity, instructorId);

        Instructor instructor = this.instructorService.findById(instructorId)
                .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

        Workshop workshop = this.workshopRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        workshop.setTitle(title);
        workshop.setCategory(category);
        workshop.setPrice(price);
        workshop.setCapacity(capacity);
        workshop.setInstructor(instructor);

        return this.workshopRepository.save(workshop);
    }

    @Override
    public void deleteById(Long id) {
        this.workshopRepository.deleteById(id);
    }

    @Override
    public void delete(String title) {
        this.workshopRepository.deleteByTitle(title);
    }

    private void validate(String title, String category, Double price, Integer capacity, Long instructorId) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        if (category == null || category.isBlank()) throw new IllegalArgumentException("Category is required");
        if (price == null || price < 0) throw new IllegalArgumentException("Price must not be negative");
        if (capacity == null || capacity < 0) throw new IllegalArgumentException("Capacity must not be negative");
        if (instructorId == null) throw new IllegalArgumentException("Instructor is required");
    }
}
