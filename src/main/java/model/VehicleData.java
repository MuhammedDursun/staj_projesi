package model;

import jakarta.persistence.*;

@Entity
@Table(name = "arac_bilgileri")
public class VehicleData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "X_kordinat")
    private String xKoordinat;

    @Column(name = "Y_kordinat")
    private String yKoordinat;

    @Column(name = "Date_time")
    private String dateTime;

    @Column(name = "Plaka")
    private String plaka;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "route_session")
    private String routeSession;

    public VehicleData() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getxKoordinat() { return xKoordinat; }
    public void setxKoordinat(String xKoordinat) { this.xKoordinat = xKoordinat; }
    public String getyKoordinat() { return yKoordinat; }
    public void setyKoordinat(String yKoordinat) { this.yKoordinat = yKoordinat; }
    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }
    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
    public String getRouteSession() { return routeSession; }
    public void setRouteSession(String routeSession) { this.routeSession = routeSession; }

}