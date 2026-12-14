package mk.ukim.finki.wp.lab.service.impl;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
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
    private final RegistrationRepository registrationRepository;

    @Override
    public List<Workshop> listAll() {
        return this.workshopRepository.findAll();
    }

    @Override
    public List<Workshop> search(String text, Double maxPrice) {
        return this.workshopRepository.findAll()
                .stream()
                .filter(w -> text == null || text.isBlank()
                        || w.getTitle().toLowerCase().contains(text.toLowerCase())
                        || w.getCategory().toLowerCase().contains(text.toLowerCase()))
                .filter(w -> maxPrice == null || w.getPrice() <= maxPrice)
                .toList();
    }

    @Override
    public Optional<Workshop> findById(Long id) {
        return this.workshopRepository.findById(id);
    }

    @Override
    public List<Workshop> findAllByInstructor(Long instructorId) {
        return this.workshopRepository.findAllByInstructor_Id(instructorId);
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
    public boolean canEdit(Long workshopId, String username, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }

        Workshop workshop = findById(workshopId).orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        return workshop.getInstructor().getUsername().equals(username);
    }

    @Override
    public List<Workshop> findAllByInstructorUsername(String username) {
        return this.workshopRepository.findAllByInstructor_Username(username);
    }

    @Override
    public void deleteById(Long id) {
        this.registrationRepository.deleteByWorkshop_Id(id);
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
