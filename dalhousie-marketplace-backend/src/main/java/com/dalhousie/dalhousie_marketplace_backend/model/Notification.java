package com.dalhousie.dalhousie_marketplace_backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private User user; 

    @Column(nullable = false)
    private String message; 

    @Column(nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp; 

    @Column(nullable = false)
    private Boolean readStatus = false;
    
    @PrePersist
    protected void onCreate() {
        this.timestamp = new Date();
    }
}
