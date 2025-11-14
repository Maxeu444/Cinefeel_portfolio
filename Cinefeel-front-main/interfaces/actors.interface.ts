export interface Actors {
  total_pages: number;
  total_results: number;
  results: Results[];
}

interface Results {
  id: number;
  name: string;
  profile_path: string;
}

export interface Actor {
  id: number;
  name: string;
  biography: string;
  birthday: string | null;
  deathday: string | null;
  place_of_birth: string | null;
  profile_path: string | null;
  also_known_as: string[];
  known_for_department: string;
  images: ActorImage[];
  knownFor: KnownFor[];
}

export interface ActorImage {
  file_path: string;
}

export interface KnownFor {
  id: number;
  vote_average: number;
  poster_path?: string;
  title?: string;
  name?: string;
  media_type: "movie" | "tv";
}
