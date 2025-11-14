package com.cinefeel.cinefeelapi.entities;

import java.util.List;

import com.cinefeel.cinefeelapi.entities.medias_user.MediaUser;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Table(name = "status")
@Entity
@Getter@Setter
public class Status {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_status", nullable = false)
    private Integer id;

    @Column(name = "title_status", nullable = false)
    private String title;

    @OneToMany(mappedBy = "status")
    private List<MediaUser> mediaUser;
    
}
