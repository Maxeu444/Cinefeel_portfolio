package com.cinefeel.cinefeelapi.entities;

import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Table(name = "types")
@Entity
@Getter@Setter
public class MediaType {
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  @Column(name = "id_type", nullable = false)
  private Integer id;

  @Column(name = "title_type", nullable = false)
  private String title;

  @OneToMany(mappedBy = "type")
  private List<Media> medias;
  
}
