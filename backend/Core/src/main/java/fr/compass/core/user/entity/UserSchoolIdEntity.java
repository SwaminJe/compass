package fr.compass.core.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
@Embeddable
public class UserSchoolIdEntity implements Serializable {
    @Column(name = "user_id")
    private String userId;

    @Column(name = "school_id")
    private UUID schoolId;
}
