export interface MediaUserRequest {
  mediaId?: number;
  statusId?: number | null;
  isFavorite?: boolean;
  title: string;
  poster: string;
  tmdbId: number;
  mediaType: string;
}

export interface MediaUserResponse {
  mediaId: number;
  title: string;
  poster: string;
  statusId?: number | null;
  isFavorite: boolean;
  tmdbId: number;
  mediaType: "movie" | "serie";
}
