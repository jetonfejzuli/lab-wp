package mk.ukim.finki.wp.lab.service.impl;

import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.repository.RegistrationRepository;
import mk.ukim.finki.wp.lab.repository.WorkshopRepository;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;

    @Override
    @Transactional
    public Registration register(String workshopTitle, String username, String participantName, String participantEmail, int numberOfSeats) {
        if (workshopTitle == null || workshopTitle.isEmpty()
                || participantName == null || participantName.isEmpty()
                || participantEmail == null || participantEmail.isEmpty()
                || numberOfSeats < 1) {
            throw new IllegalArgumentException("Invalid input");
        }
        Workshop workshop = workshopRepository.findByTitle(workshopTitle)
                .orElseThrow(() -> new IllegalArgumentException("Workshop Not Found"));

        if (this.registrationRepository.existsByUsernameAndWorkshop_Id(username, workshop.getId())) {
            throw new IllegalArgumentException("Already registered for this workshop.");
        }

        if (numberOfSeats > workshop.getCapacity()) {
            throw new IllegalArgumentException("Not enough free seats");
        }

        workshop.setCapacity(workshop.getCapacity() - numberOfSeats);

        workshopRepository.save(workshop);

        Registration registration = new Registration();
        registration.setWorkshop(workshop);
        registration.setUsername(username);
        registration.setParticipantName(participantName);
        registration.setParticipantEmail(participantEmail);
        registration.setNumberOfSeats(numberOfSeats);

        return this.registrationRepository.save(
                registration);
    }

    @Override
    public List<Registration> listAll() {
        return this.registrationRepository.findAll();
    }

    @Override
    public List<Registration> findAllByUsername(String username) {
        return this.registrationRepository.findAllByUsername(username);
    }

    @Override
    public List<Registration> findAllByWorkshopId(Long workshopId) {
        return this.registrationRepository.findAllByWorkshop_Id(workshopId);
    }

    @Override
    @Transactional
    public void cancel(Long registrationId, String username) {
        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found"));

        if (!registration.getUsername().equals(username)) {
            throw new IllegalArgumentException("You cannot cancel this registration.");
        }

        Workshop workshop = registration.getWorkshop();
        workshop.setCapacity(workshop.getCapacity() + registration.getNumberOfSeats());

        workshopRepository.save(workshop);
        registrationRepository.delete(registration);
    }

    @Override
    public void delete(String workShopTitle) {
        this.registrationRepository.deleteByWorkshop_Title(workShopTitle);
    }
}
