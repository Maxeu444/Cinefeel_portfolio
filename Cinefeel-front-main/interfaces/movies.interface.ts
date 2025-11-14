export interface Movies {
  total_pages: number;
  total_results: number;
  results: Results[];
}

interface Results {
  id: number;
  title: string;
  vote_average: number;
  poster_path: string;
  release_date: string;
}

export interface Movie {
  title: string;
  backdrop_path: string;
  poster_path: string;
  cast: Cast[];
  release_date: string;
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

export interface MovieFilter {
  sortBy: string;
  voteAverageGte?: number;
  voteAverageLte?: number;
}

export interface MovieFilterSearch {
  genre: string;
  country: string;
  year: string;
  rating: string;
}

export interface TmdbMovie {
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
  results: TmdbMovie[];
}
