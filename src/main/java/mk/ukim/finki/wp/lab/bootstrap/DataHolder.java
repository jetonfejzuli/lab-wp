package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.InstructorRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DataHolder {
    private final WorkshopRepository workshopRepository;
    private final InstructorRepository instructorRepository;

    @PostConstruct
    void init() {
        if (this.instructorRepository.count() == 0) {
            Instructor instructor1 = new Instructor("John", "Defoe", "john.defoe", "johndefoe@mail.com", "Data Science");
            Instructor instructor2 = new Instructor("Alex", "Baena", "alex.baena", "baenaalex@mail.com", "Web Programming");
            Instructor instructor3 = new Instructor("Diego", "Maradona", "diego.maradona", "diegomaradona10@mail.com", "Cybersecurity");
            this.instructorRepository.save(instructor1);
            this.instructorRepository.save(instructor2);
            this.instructorRepository.save(instructor3);
        }

        if (this.workshopRepository.count() == 0) {
            Instructor instructor1 = this.instructorRepository.findByName("John").orElseThrow();
            Instructor instructor2 = this.instructorRepository.findByName("Alex").orElseThrow();
            Instructor instructor3 = this.instructorRepository.findByName("Diego").orElseThrow();
            this.workshopRepository.save(new Workshop("Java Basics", "Programming", 1500, 20, instructor2));
            this.workshopRepository.save(new Workshop("Intro to Python", "Programming", 1200, 25, instructor1));
            this.workshopRepository.save(new Workshop("UI/UX Design", "Design", 2000, 10, instructor2));
            this.workshopRepository.save(new Workshop("Photoshop Essentials", "Design", 1800, 8, instructor3));
            this.workshopRepository.save(new Workshop("Data Analysis with R", "Data Science", 2200, 12, instructor1));
            this.workshopRepository.save(new Workshop("Machine Learning 101", "Data Science", 3000, 5, instructor1));
            this.workshopRepository.save(new Workshop("Public Speaking", "Soft Skills", 900, 30, instructor3));
            this.workshopRepository.save(new Workshop("Time Management", "Soft Skills", 700, 18, instructor3));
            this.workshopRepository.save(new Workshop("Docker Workshop", "DevOps", 2700, 0, instructor3));
            this.workshopRepository.save(new Workshop("Spring Boot Intro", "Programming", 2500, 15, instructor2));
        }
    }
}
