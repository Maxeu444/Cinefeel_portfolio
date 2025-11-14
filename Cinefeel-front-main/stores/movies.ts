import { useDateFormat } from "@vueuse/core";
import type {
  MovieFilter,
  MovieFilterSearch,
  Movies,
  TmdbResponse,
} from "../interfaces/movies.interface";

export const useMoviesStore = defineStore("movies", () => {
  const runtimeConfig = useRuntimeConfig();

  const searchString = ref("" as string);
  const lastSearchString = ref("" as string);
  const movies: Ref<Movies | null> = ref(null);
  const messageStore = useMessageStore();

  const page: Ref<number> = ref(1);

  const loading: Ref<boolean> = ref(false);

  const isSearching = ref(false);

  // fonction pour mélanger la liste des films de manière aléatoire sur le carrousel
  const shuffleArray = (array: any[]) => {
    for (let i = array.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [array[i], array[j]] = [array[j], array[i]];
    }
    return array;
  };

  // fonction pour récupérer les featured movies via le back
  const featureMovies = async () => {
    if (searchString.value) return;
    try {
      loading.value = true;
      const response = await $fetch<Movies>(
        `${runtimeConfig.public.backend}api/tmdb/movies`,
        {
          params: { page: page.value },
          headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
          },
        }
      );

      lastSearchString.value = "";

      movies.value = {
        ...response,
        total_pages: response.total_pages,
        results: response.results
          .filter((_: any, index: any) => index < 18)
          .map((movie: any) => {
            return {
              ...movie,
              release_date: useDateFormat(
                new Date(movie.release_date),
                "MMMM YYYY",
                { locales: "fr-FR" }
              ),
              poster_path: runtimeConfig.public.images + movie.poster_path,
            };
          }),
      };
      loading.value = false;
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error(error);
      loading.value = false;
    }
  };

  const searchMovies = async () => {
    try {
      isSearching.value = true;
      loading.value = true;
      const response = await $fetch<Movies>(
        `${runtimeConfig.public.backend}api/tmdb/movies/search`,
        {
          params: { page: page.value, searchString: searchString.value },
          headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
          },
        }
      );

      lastSearchString.value = searchString.value;

      movies.value = {
        ...response,
        results: response.results.map((movie: any) => {
          return {
            ...movie,
            release_date: useDateFormat(
              new Date(movie.release_date),
              "MMMM YYYY",
              { locales: "fr-FR" }
            ),
            poster_path: runtimeConfig.public.images + movie.poster_path,
          };
        }),
      };
      isSearching.value = false;
      loading.value = false;
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error(error);
    } finally {
      isSearching.value = false;
      loading.value = false;
    }
  };

  const searchFilteredMovies = async (filters: MovieFilterSearch) => {
    try {
      loading.value = true;

      const params = {
        page: page.value,
        genres: filters.genre || undefined,
        country: filters.country ? getCountryCode(filters.country) : undefined,
        year: filters.year,
        rating: filters.rating,
      };
      const response: Movies = await $fetch<Movies>(
        `${runtimeConfig.public.backend}api/tmdb/movies/filtered`,
        {
          params,
          responseType: "json",
        }
      );

      if (!response || !Array.isArray(response.results)) {
        console.error("Réponse API invalide:", response);
        throw new Error("Réponse API invalide - structure incorrecte");
      }

      const results = Array.isArray(response.results) ? response.results : [];

      movies.value = {
        total_pages: response.total_pages || 1,
        total_results: response.total_results || 0,
        results: results.map((movie: any) => ({
          ...movie,
          release_date: useDateFormat(
            new Date(movie.release_date),
            "MMMM YYYY",
            { locales: "fr-FR" }
          ),
          poster_path: runtimeConfig.public.images + movie.poster_path,
        })),
      };
    } catch (error) {
      console.error("Erreur détaillée:", error);
      movies.value = {
        total_pages: 1,
        total_results: 0,
        results: [],
      };
      throw error;
    } finally {
      loading.value = false;
    }
  };

  const searchRandomFilteredMovies = async (
    filters: MovieFilter,
    mood: string
  ) => {
    try {
      loading.value = true;

      const filtersParams = {
        voteAverageGte: filters.voteAverageGte,
        voteAverageLte: filters.voteAverageLte,
        sortBy: filters.sortBy,
        mood: mood,
      };

      // On récupère le nombre total de pages possible avec les filtres
      const firstResponse: TmdbResponse = await $fetch(
        `${runtimeConfig.public.backend}api/tmdb/movies/random-filtered`,
        {
          params: {
            ...filtersParams,
            page: 1,
          },
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        }
      );

      const totalPages = Math.min(Number(firstResponse.total_pages), 500);

      const randomPage = Math.floor(Math.random() * totalPages) + 1;

      // On effectue une deuxième requête avec cette fois une page random
      const response: TmdbResponse = await $fetch(
        `${runtimeConfig.public.backend}api/tmdb/movies/random-filtered`,
        {
          params: {
            ...filtersParams,
            page: randomPage,
          },
          headers: {
            "Content-Type": "application/json",
          },
          credentials: "include",
        }
      );

      const formattedResults = response.results.map((movie) => ({
        ...movie,
        release_date: useDateFormat(new Date(movie.release_date), "MMMM YYYY", {
          locales: "fr-FR",
        }),
        poster_path: runtimeConfig.public.images + movie.poster_path,
      }));

      const shuffledResults = shuffleArray(formattedResults);

      movies.value = {
        ...response,
        results: shuffledResults,
      };
    } catch (error) {
      console.error("Erreur lors de la recherche filtrée :", error);
    } finally {
      loading.value = false;
    }
  };

  const getCountryCode = (country: string) => {
    const countryCodes: { [key: string]: string } = {
      France: "fr",
      "États-Unis": "en",
      Allemagne: "de",
      Japon: "ja",
      "Corée du Sud": "ko",
      Roumanie: "ro",
    };
    return countryCodes[country] || "";
  };

  const resetMovies = () => {
    movies.value = null;
    lastSearchString.value = "";
    searchString.value = "";
  };

  return {
    featureMovies,
    searchMovies,
    searchFilteredMovies,
    searchRandomFilteredMovies,
    resetMovies,
    movies,
    page,
    loading,
    searchString,
    lastSearchString,
  };
});
