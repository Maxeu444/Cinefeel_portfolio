<template>
  <v-btn
    :icon="isFavorite ? 'mdi-heart' : 'mdi-heart-outline'"
    :color="isFavorite ? 'primary' : 'white'"
    @click="toggleFavorite"
    variant="text"
    class="elevation-0"
  />
</template>

<script setup lang="ts">
import { useMediasStore } from "~/stores/medias";
import { useUsersStore } from "~/stores/users";

const props = defineProps<{
  id: string | number;
  type: string;
  title: string;
  poster: string;
  statusId?: number;
}>();

const mediasStore = useMediasStore();
const usersStore = useUsersStore();

const userId = computed(() => usersStore.user?.id);
const tmdbId = computed(() => Number(props.id));
const type = computed(() => props.type);
const title = computed(() => props.title);
const poster = computed(() => props.poster);
const statusId = computed(() => Number(props.statusId)); // Assuming statusId is always 1 for favorites

const isFavorite = computed(() =>
  mediasStore.getFavorites.some((fav) => fav.tmdbId === tmdbId.value)
);

const toggleFavorite = async () => {
  if (!userId.value) return;

  try {
    if (isFavorite.value) {
      const media = mediasStore.getFavorites.find(
        (fav) => fav.tmdbId === tmdbId.value
      );
      if (media?.mediaId) {
        await mediasStore.deleteMedia(userId.value, media.mediaId, "favorite");
      }
    } else {
      await mediasStore.addOrUpdateMedia(userId.value, {
        isFavorite: true,
        statusId: statusId.value,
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
v-btn {
  background: #00000063;
}
</style>
