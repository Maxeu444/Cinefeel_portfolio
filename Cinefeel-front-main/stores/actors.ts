import type { Actors } from "../interfaces/actors.interface";

export const useActorsStore = defineStore("actors", () => {
  const runtimeConfig = useRuntimeConfig();

  const lastSearchString = ref("" as string);

  const searchString = ref("" as string);

  const loading: Ref<boolean> = ref(false);
  const isSearching: Ref<boolean> = ref(false);
  const messageStore = useMessageStore();

  const page: Ref<number> = ref(1);

  const actors: Ref<Actors | null> = ref(null);

  const popularActors = async () => {
    if (searchString.value) return;
    try {
      loading.value = true;
      const response: Actors = await $fetch(
        `${runtimeConfig.public.backend}api/tmdb/actors`,
        {
          params: {
            page: page.value,
          },
          headers: {
            Accept: "application/json",
            "Content-Type": "application/json",
          },
        }
      );

      lastSearchString.value = "";

      actors.value = {
        ...response,
        total_pages: response.total_pages,
        results: response.results
          .filter((_: any, index: any) => index < 18)
          .map((actor: any) => {
            return {
              ...actor,
              profile_path: runtimeConfig.public.images + actor.profile_path,
            };
          }),
      };
      loading.value = false;
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error();
      loading.value = false;
    }
  };

  const searchActors = async () => {
    try {
      isSearching.value = true;
      loading.value = true;
      const response: Actors = await $fetch(
        `${runtimeConfig.public.backend}api/tmdb/actors/search`,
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

      actors.value = {
        ...response,
        results: response.results.map((actor: any) => {
          return {
            ...actor,
            poster_path: runtimeConfig.public.images + actor.poster_path,
          };
        }),
      };
      isSearching.value = false;
      loading.value = false;
    } catch (error) {
      messageStore.showMessage = true;
      messageStore.message = error;
      console.error();
      isSearching.value = false;
      loading.value = false;
    }
  };

  const resetActors = () => {
    actors.value = null;
    lastSearchString.value = "";
    searchString.value = "";
  };

  return {
    searchString,
    page,
    loading,
    lastSearchString,
    actors,
    popularActors,
    searchActors,
    resetActors,
  };
});
