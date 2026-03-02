package com.codewithcoffee.entities;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reaction")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Reaction {
    @Id
    private String id;
    private String blogId;
    private String userId;
    private ReactionType reactionType;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ReactionType {
        LIKE;

        @JsonCreator
        public static ReactionType from(String value) {
            try {
                return ReactionType.valueOf(value.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("'" + value + "' is invalid reaction type.");
            }
        }
    }

    @PrePersist
    public void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
