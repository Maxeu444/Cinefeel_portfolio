export interface Series {
  page?: number;
  total_pages: number;
  total_results: number;
  results: Results[];
}

interface Results {
  id: number;
  name: string;
  vote_average: number;
  poster_path: string;
  first_air_date: string;
}

export interface Serie {
  name: string;
  backdrop_path: string;
  poster_path: string;
  cast: Cast[];
  first_air_date: string;
  number_of_seasons: number;
  number_of_episodes: number;
  runtime: number;
  credits: Credits;
  budget: number;
  genres: Genre[];
  vote_average: number;
  overview: string;
  videos: Video;
}

interface Cast {
  id: number;
  profile_path: string;
  name: string;
  character: string;
}

interface Credits {
  cast: Cast[];
}

interface Genre {
  name: string;
}

interface Video {
  results: VideoResults[];
}

interface VideoResults {
  key: string;
}

export interface SerieFilter {
  sortBy: string;
  voteAverageGte?: number;
  voteAverageLte?: number;
}

export interface SerieFilterSearch {
  genre: string;
  country: string;
  first_air_date: string;
  rating: string;
}

export interface TmdbSerie {
  id: number;
  title: string;
  release_date: string;
  poster_path: string | null;
  overview: string;
  vote_average: number;
  genre_ids: number[];
}

export interface TmdbResponse {
  page: number;
  total_pages: number;
  total_results: number;
  results: TmdbSerie[];
}
