package com.cinefeel.cinefeelapi.film.dtos;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class TmdbResponseDto {
  private int page;
  private int total_pages;
  private int total_results;
  private List<Map<String, Object>> results;
}
