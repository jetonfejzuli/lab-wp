package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration,Long> {

    void deleteByWorkshop_Title(String workshopTitle);

    void deleteByWorkshop_Id(Long workshopId);
}
