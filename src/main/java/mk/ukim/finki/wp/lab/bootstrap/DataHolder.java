package mk.ukim.finki.wp.lab.bootstrap;

import jakarta.annotation.PostConstruct;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataHolder {
    public static List<Workshop> workshops = null;
    public static List<Registration> registrations = null;

    @PostConstruct
    void init() {
        workshops = new ArrayList<>();
        workshops.add(new Workshop("Java Basics", "Programming", 1500, 20));
        workshops.add(new Workshop("Spring Boot Intro", "Programming", 2500, 15));
        workshops.add(new Workshop("Intro to Python", "Programming", 1200, 25));
        workshops.add(new Workshop("UI/UX Design", "Design", 2000, 10));
        workshops.add(new Workshop("Photoshop Essentials", "Design", 1800, 8));
        workshops.add(new Workshop("Data Analysis with R", "Data Science", 2200, 12));
        workshops.add(new Workshop("Machine Learning 101", "Data Science", 3000, 5));
        workshops.add(new Workshop("Public Speaking", "Soft Skills", 900, 30));
        workshops.add(new Workshop("Time Management", "Soft Skills", 700, 18));
        workshops.add(new Workshop("Docker Workshop", "DevOps", 2700, 0));
        registrations = new ArrayList<>();
    }
}
