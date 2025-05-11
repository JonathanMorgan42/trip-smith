package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.Trips;

import java.time.LocalDate;

/**
 * DTO for returning trip details.
 */
public class TripDetailDto {

    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private String ownerName;

    public TripDetailDto() {
    }

    public TripDetailDto(Trips trip) {
        this.id = trip.getId();
        this.name = trip.getName();
        this.startDate = trip.getStartDate();
        this.endDate = trip.getEndDate();
        this.ownerName = trip.getOwner().getName();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
}