package mk.ukim.finki.wp.lab.service;

import mk.ukim.finki.wp.lab.model.Registration;

import java.util.List;

public interface RegistrationService {
    Registration register(String workshopTitle, String username, String participantName,
                          String participantEmail, int numberOfSeats);

    List<Registration> listAll();

    List<Registration> findAllByUsername(String username);

    List<Registration> findAllByWorkshopId(Long workshopId);

    void cancel(Long registrationId, String username);

    void delete(String workShopTitle);


}
