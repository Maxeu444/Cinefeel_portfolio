import type {
  SerieFilter,
  SerieFilterSearch,
  Series,
  TmdbResponse,
} from "~/interfaces/series.interface";

export const useSeriesStore = defineStore("series", () => {
  const runtimeConfig = useRuntimeConfig();

  const searchString = ref("" as string);
  const lastSearchString = ref("" as string);
  const series: Ref<Series | null> = ref(null);
  const messageStore = useMessageStore();

  const page: Ref<number> = ref(1);
  const loading: Ref<boolean> = ref(false);
  const isSearching = ref(false);

  const shuffleArray = (array: any[]) => {
    for (let i = array.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [array[i], array[j]] = [array[j], array[i]];
    }
    return array;
  };

  const featureSeries = async () => {
    if (searchString.value) return;
    try {
      loading.value = true;
      const response: Series = await $fetch<Series>(
        `${runtimeConfig.public.backend}api/tmdb/series`,
        {
          params: { page: page.value },
          headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
          },
        }
      );

      lastSearchString.value = "";

      series.value = {
        ...response,
        total_pages: response.total_pages,
        results: response.results.slice(0, 18).map((serie: any) => ({
          ...serie,
          first_air_date: useDateFormat(
            new Date(serie.first_air_date),
            "MMMM YYYY",
            { locales: "fr-FR" }
          ),
          poster_path: runtimeConfig.public.images + serie.poster_path,
        })),
      };
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error(error);
    } finally {
      loading.value = false;
    }
  };

  const searchSeries = async () => {
    try {
      isSearching.value = true;
      loading.value = true;
      const response: Series = await $fetch<Series>(
        `${runtimeConfig.public.backend}api/tmdb/series/search`,
        {
          params: {
            page: page.value,
            searchString: searchString.value,
          },
          headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
          },
        }
      );

      lastSearchString.value = searchString.value;

      series.value = {
        ...response,
        results: response.results.map((serie: any) => ({
          ...serie,
          first_air_date: useDateFormat(
            new Date(serie.first_air_date),
            "MMMM YYYY",
            { locales: "fr-FR" }
          ),
          poster_path: runtimeConfig.public.images + serie.poster_path,
        })),
      };
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error(error);
    } finally {
      isSearching.value = false;
      loading.value = false;
    }
  };

  const searchFilteredSeries = async (filters: SerieFilterSearch) => {
    try {
      loading.value = true;

      const params = {
        page: page.value,
        genres: filters.genre || undefined,
        country: filters.country ? getCountryCode(filters.country) : undefined,
        year: filters.first_air_date
          ? new Date(filters.first_air_date).getFullYear()
          : undefined,
        rating: filters.rating || undefined,
      };

      const response = await $fetch<any>(
        `${runtimeConfig.public.backend}api/tmdb/series/filtered`,
        { params, responseType: "json" }
      );

      if (!response || !Array.isArray(response.results)) {
        throw new Error("Réponse API invalide - structure incorrecte");
      }

      series.value = {
        total_pages: response.total_pages || 1,
        total_results: response.total_results || 0,
        results: response.results.map((serie: any) => ({
          ...serie,
          first_air_date: serie.first_air_date
            ? useDateFormat(new Date(serie.first_air_date), "MMMM YYYY", {
                locales: "fr-FR",
              })
            : "Date inconnue",
          poster_path: serie.poster_path
            ? `${runtimeConfig.public.images}${serie.poster_path}`
            : "/placeholder-serie.jpg",
        })),
      };
    } catch (error) {
      console.error("Erreur détaillée:", error);
      series.value = {
        total_pages: 1,
        total_results: 0,
        results: [],
      };
      throw error;
    } finally {
      loading.value = false;
    }
  };

  const searchRandomFilteredSeries = async (
    filters: SerieFilter,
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
        `${runtimeConfig.public.backend}api/tmdb/series/random-filtered`,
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
        `${runtimeConfig.public.backend}api/tmdb/series/random-filtered`,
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

      const formattedResults = response.results.map((serie) => ({
        ...serie,
        release_date: useDateFormat(new Date(serie.release_date), "MMMM YYYY", {
          locales: "fr-FR",
        }),
        poster_path: runtimeConfig.public.images + serie.poster_path,
      }));

      const shuffledResults = shuffleArray(formattedResults);

      series.value = {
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

  const resetSeries = () => {
    series.value = null;
    lastSearchString.value = "";
    searchString.value = "";
  };

  return {
    featureSeries,
    searchSeries,
    searchFilteredSeries,
    searchRandomFilteredSeries,
    resetSeries,
    series,
    page,
    loading,
    searchString,
    lastSearchString,
  };
});
