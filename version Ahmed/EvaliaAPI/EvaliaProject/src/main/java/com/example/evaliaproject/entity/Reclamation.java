package com.example.evaliaproject.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="_reclamation")
public class Reclamation {
    @Id
    @UuidGenerator
    private String Idreclamation;
    private String content;
//    @Enumerated
//    typeReclamation typeReclamation;
@Enumerated(EnumType.STRING)
@Column(nullable = false)
private Motif motif;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_user")          // <— le nom doit être EXACTEMENT type_user
    private TypeUser userType;
    @PrePersist @PreUpdate
    private void syncUserType() {
        if (user != null) userType = user.getTypeUser();
    }
}
