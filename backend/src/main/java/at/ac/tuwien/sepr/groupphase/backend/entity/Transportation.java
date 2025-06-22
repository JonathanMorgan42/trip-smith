package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class Transportation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    @NotNull
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Trip trip;

    @ManyToOne
    @JoinColumn(name = "city_id")
    @NotNull
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Location city;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name = "transportation_mode")
    private TransportationMode transportationMode;

    @Lob
    @Column(name = "encoded_polyline")
    private String encodedPolyline;

    @Column(name = "distance_meters")
    private Integer distanceMeters;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @NotNull
    @Column(name = "start_address")
    private String startAddress;

    @NotNull
    @Column(name = "end_address")
    private String endAddress;

    @Column(name = "estimated_cost", precision = 10, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "fuel_price", precision = 8, scale = 3)
    private BigDecimal fuelPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "gas_type")
    private GasType gasType;

    @Column(name = "departure_time")
    private LocalDateTime departureTime;

    @Column(name = "arrival_time")
    private LocalDateTime arrivalTime;

    @Column(name = "avoid_tolls")
    private boolean avoidTolls = false;

    @Column(name = "avoid_highways")
    private boolean avoidHighways = false;

    @Column(name = "avoid_ferries")
    private boolean avoidFerries = false;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "note_id", unique = true)
    private Note note;

    public Transportation() {
    }

    @Override
    public String toString() {
        return "Transportation{"
            + "id=" + id
            + ", tripId=" + trip.getId()
            + ", cityId=" + city.getId()
            + ", transportMode=" + transportationMode
            + ", distanceMeters=" + distanceMeters
            + ", durationSeconds=" + durationSeconds
            + ", startAddress='" + startAddress + '\''
            + ", endAddress='" + endAddress + '\''
            + ", estimatedCost=" + estimatedCost
            + ", fuelPrice=" + fuelPrice
            + ", gasType=" + gasType
            + ", departureTime=" + departureTime
            + ", arrivalTime=" + arrivalTime
            + ", avoidTolls=" + avoidTolls
            + ", avoidHighways=" + avoidHighways
            + ", avoidFerries=" + avoidFerries
            + '}';
    }
}