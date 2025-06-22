package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@Builder
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    @NotNull(message = "The trip id must not be null")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Trip trip;

    @NotNull(message = "Latitude must not be null")
    private double latitude;

    @NotNull(message = "Longitude must not be null")
    private double longitude;

    private String country;

    private String city;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "address")
    private String formattedAddress;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "The type of location must not be null. It needs to be of 'COUNTRY', 'CITY' or 'PLACE'")
    private LocationType type;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "parent_id")
    private Location parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<Location> children = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "note_id", unique = true)
    private Note note;

    public Location() {
    }

    @Override
    public String toString() {
        return "Location{"
            + "id=" + id
            + ", tripId=" + (trip != null ? trip.getId() : 0)
            + ", type=" + type
            + ", country='" + country + '\''
            + ", city='" + city + '\''
            + ", latitude=" + latitude
            + ", longitude=" + longitude
            + ", startDate=" + startDate
            + ", endDate=" + endDate
            + ", parentId=" + (parent != null ? parent.getId() : null)
            + ", childrenCount=" + (children != null ? children.size() : 0)
            + '}';
    }
}
