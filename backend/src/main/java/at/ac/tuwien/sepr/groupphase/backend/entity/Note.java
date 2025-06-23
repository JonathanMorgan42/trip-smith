package at.ac.tuwien.sepr.groupphase.backend.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Note {

    @GeneratedValue
    @Id
    private Long id;
    @Lob
    private String content;

    @OneToOne(mappedBy = "note", cascade = CascadeType.ALL)
    private Trip trip;

    @OneToOne(mappedBy = "note", cascade = CascadeType.ALL)
    private Location location;

    @OneToOne(mappedBy = "note", cascade = CascadeType.ALL)
    private Transportation transportation;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "note_lock_id", unique = true)
    private NoteLock noteLock;


    public Note(Long id, String content) {
        this.id = id;
        this.content = content;
    }

    public Note(String note) {
        this.content = note;
    }
}
