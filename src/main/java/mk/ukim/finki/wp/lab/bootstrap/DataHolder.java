package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@AllArgsConstructor
public class DataHolder {
    public static List<Workshop> workshops = null;
    public static List<Registration> registrations = null;
    public static List<Instructor> instructors = null;

    private final WorkshopRepository workshopRepository;

    @PostConstruct
    void init() {
        workshops = new ArrayList<>();
        instructors = new ArrayList<>();
        Instructor instructor1 = new Instructor("John", "Defoe", "johndefoe@mail.com", "Data Science");
        instructors.add(instructor1);
        Instructor instructor2 = new Instructor("Alex", "Baena", "baenaalex@mail.com", "Web Programming");
        instructors.add(instructor2);
        Instructor instructor3 = new Instructor("Diego", "Maradona", "diegomaradona10@mail.com", "Cybersecurity");
        instructors.add(instructor3);

        workshops.add(new Workshop("Java Basics", "Programming", 1500, 20, instructor2));
        workshops.add(new Workshop("Spring Boot Intro", "Programming", 2500, 15, instructor2));
        workshops.add(new Workshop("Intro to Python", "Programming", 1200, 25, instructor1));
        workshops.add(new Workshop("UI/UX Design", "Design", 2000, 10, instructor2));
        workshops.add(new Workshop("Photoshop Essentials", "Design", 1800, 8, instructor3));
        workshops.add(new Workshop("Data Analysis with R", "Data Science", 2200, 12, instructor1));
        workshops.add(new Workshop("Machine Learning 101", "Data Science", 3000, 5, instructor1));
        workshops.add(new Workshop("Public Speaking", "Soft Skills", 900, 30, instructor3));
        workshops.add(new Workshop("Time Management", "Soft Skills", 700, 18, instructor3));
        workshops.add(new Workshop("Docker Workshop", "DevOps", 2700, 0, instructor3));
        registrations = new ArrayList<>();
    }
}
