import type {
  MediaUserRequest,
  MediaUserResponse,
} from "~/interfaces/media.interface";

export const useMediasStore = defineStore(
  "medias",
  () => {
    const runtimeConfig = useRuntimeConfig();
    const messageStore = useMessageStore();

    const loading = ref(false);
    const error = ref<string | null>(null);
    const userMedias = ref<MediaUserResponse[]>([]);

    const getUserMedias = computed(() => userMedias.value);
    const getFavorites = computed(() =>
      userMedias.value.filter((media) => media.isFavorite)
    );
    const getWatchLater = computed(() =>
      userMedias.value.filter((media) => media.statusId === 1)
    );

    // Récupération de tous les médias de l'utilisateur
    const fetchUserMedias = async (userId: number) => {
      loading.value = true;
      error.value = null;
      try {
        const response = await $fetch<MediaUserResponse[]>(
          `${runtimeConfig.public.backend}media-user/${userId}`,
          {
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
          }
        );
        userMedias.value = response;
      } catch (err: any) {
        error.value = err.message || "Erreur lors du chargement des médias";
        messageStore.message = error.value;
      } finally {
        loading.value = false;
      }
    };

    // Ajout ou mise à jour d’un média pour l'utilisateur
    const addOrUpdateMedia = async (userId: number, dto: MediaUserRequest) => {
      loading.value = true;
      error.value = null;
      try {
        await $fetch<void>(
          `${runtimeConfig.public.backend}media-user/${userId}`,
          {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
            body: dto,
          }
        );
        await fetchUserMedias(userId);
      } catch (err: any) {
        error.value = err.message || "Erreur lors de l'ajout du média";
        messageStore.message = error.value;
        throw err;
      } finally {
        loading.value = false;
      }
    };

    // Suppression d’un lien utilisateur/média
    const deleteMedia = async (
      userId: number,
      mediaId: number,
      type: "favorite" | "watchlist"
    ) => {
      loading.value = true;
      error.value = null;

      try {
        await $fetch<void>(
          `${runtimeConfig.public.backend}media-user/${type}/${userId}/${mediaId}`,
          {
            method: "DELETE",
            headers: {
              "Content-Type": "application/json",
            },
            credentials: "include",
          }
        );
      } catch (err) {
        error.value = "Erreur lors de la suppression du média.";
        console.error(err);
      } finally {
        loading.value = false;
      }
    };

    return {
      loading,
      error,
      userMedias,
      getUserMedias,
      getFavorites,
      getWatchLater,
      fetchUserMedias,
      addOrUpdateMedia,
      deleteMedia,
    };
  },
  {
    persist: true,
  }
);
