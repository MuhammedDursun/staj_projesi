package repository;

import model.VehicleData;
import model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<VehicleData, Long> {

    @Query("SELECT v FROM VehicleData v ORDER BY v.dateTime ASC")
    List<VehicleData> findAllOrderByDateTimeAsc();

    @Query("SELECT v FROM VehicleData v WHERE v.user = :user ORDER BY v.dateTime ASC")
    List<VehicleData> findByUserOrderByDateTimeAsc(@Param("user") User user);
    @Query("SELECT v.routeSession FROM VehicleData v WHERE v.routeSession IS NOT NULL AND v.routeSession != '' ORDER BY v.id DESC LIMIT 1")
    String findLatestRouteSessionGlobal();

    @Query("SELECT v.routeSession FROM VehicleData v WHERE v.user = :user AND v.routeSession IS NOT NULL AND v.routeSession != '' ORDER BY v.id DESC LIMIT 1")
    String findLatestRouteSessionByUser(@Param("user") User user);
    @Query(value = "SELECT route_session, plaka, MIN(date_time) " +
            "FROM arac_bilgileri " +
            "WHERE user_id = :#{#user.id} AND route_session IS NOT NULL AND route_session != '' " +
            "GROUP BY route_session, plaka " +
            "ORDER BY MIN(date_time) DESC", nativeQuery = true)
    List<Object[]> findUniqueRoutesByUser(@Param("user") User user);
    @Query(value = "SELECT ab.route_session, ab.plaka, MIN(ab.date_time), u.username " +
            "FROM arac_bilgileri ab " +
            "JOIN kullanicilar u ON ab.user_id = u.id " +
            "WHERE ab.route_session IS NOT NULL AND ab.route_session != '' " +
            "GROUP BY ab.route_session, ab.plaka, u.username " +
            "ORDER BY MIN(ab.date_time) DESC", nativeQuery = true)
    List<Object[]> findUniqueRoutesGlobal();

    List<VehicleData> findByRouteSessionOrderByDateTimeAsc(String routeSession);
}