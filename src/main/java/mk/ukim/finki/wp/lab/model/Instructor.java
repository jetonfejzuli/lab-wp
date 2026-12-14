package mk.ukim.finki.wp.lab.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String surname;
    @Column(unique = true)
    private String username;
    private String email;
    private String expertise;
    @OneToMany(mappedBy = "instructor")
    private List<Workshop> workshops;

    public Instructor(String name, String surname, String username, String email, String expertise) {
        this.name = name;
        this.surname = surname;
        this.username = username;
        this.email = email;
        this.expertise = expertise;
    }
}
