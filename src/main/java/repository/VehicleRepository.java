package repository;

import model.VehicleData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleData, Long> {
    @Query("SELECT v FROM VehicleData v ORDER BY v.dateTime ASC")
    List<VehicleData> findAllOrderByDateTimeAsc();
}