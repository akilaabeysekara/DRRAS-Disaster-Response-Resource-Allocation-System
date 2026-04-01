package lk.ijse.drras.entity.base;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    //Created timestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    //Last update timestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    //Set timestamps when entity is first saved
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    //Update timestamp when entity is modified
    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = LocalDateTime.now();
    }
}