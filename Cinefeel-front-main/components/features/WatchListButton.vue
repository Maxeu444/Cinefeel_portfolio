<template>
  <v-btn
    :color="isInWatchlist ? 'primary' : undefined"
    class="watchlist-btn"
    @click="toggleWatchlist"
    variant="text"
    icon="mdi-clock-outline"
  >
  </v-btn>
</template>

<script setup lang="ts">
import { useMediasStore } from "~/stores/medias";
import { useUsersStore } from "~/stores/users";

const props = defineProps<{
  id: string | number;
  type: string;
  title: string;
  poster: string;
}>();

const usersStore = useUsersStore();
const mediasStore = useMediasStore();
const userId = computed(() => usersStore.user?.id);
const tmdbId = computed(() => Number(props.id));
const type = computed(() => props.type);
const title = computed(() => props.title);
const poster = computed(() => props.poster);

const isInWatchlist = computed(() =>
  mediasStore.getWatchLater.some((later) => later.tmdbId === tmdbId.value)
);
const isFavorite = computed(() =>
  mediasStore.getFavorites.some((fav) => fav.tmdbId === tmdbId.value)
);

const toggleWatchlist = async () => {
  if (!userId.value) return;

  try {
    if (isInWatchlist.value) {
      const media = mediasStore.getWatchLater.find(
        (later) => later.tmdbId === tmdbId.value
      );
      if (media?.mediaId) {
        await mediasStore.deleteMedia(userId.value, media.mediaId, "watchlist");
      }
    } else {
      await mediasStore.addOrUpdateMedia(userId.value, {
        isFavorite: isFavorite.value,
        statusId: 1,
        mediaType: type.value,
        title: title.value,
        poster: poster.value,
        tmdbId: tmdbId.value,
      });
    }

    await mediasStore.fetchUserMedias(userId.value);
  } catch (e) {
    console.error("Erreur lors du changement de favori :", e);
  }
};
</script>

<style scoped>
.watchlist-btn {
  text-transform: none;
}
</style>
