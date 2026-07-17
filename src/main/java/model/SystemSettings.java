package model;

import jakarta.persistence.*;

@Entity
@Table(name = "system_settings")
public class SystemSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "cost_per_km", nullable = false)
    private Double costPerKm = 7.0;
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Double getCostPerKm() { return costPerKm; }
    public void setCostPerKm(Double costPerKm) { this.costPerKm = costPerKm; }
}