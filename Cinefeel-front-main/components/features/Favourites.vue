<template>
  <v-card class="mb-6">
    <v-card-title class="px-4 py-2">{{
      $t("profile.my_favourites")
    }}</v-card-title>
    <v-card-text v-if="!mediasStore.getFavorites.length">
      {{ $t("profile.no_favourites") }}
    </v-card-text>
    <div class="pa-4" v-else>
      <v-sheet class="mx-auto">
        <v-slide-group
          v-model="model"
          class="custom-slide-group"
          selected-class="bg-primary"
          center-active
        >
          <!-- Skeleton en chargement -->
          <v-slide-group-item v-if="mediasStore.loading">
            <v-skeleton-loader type="image" height="100%" width="100%" />
          </v-slide-group-item>

          <!-- Cartes des médias favoris -->
          <v-slide-group-item
            v-else
            v-for="(media, index) in mediasStore.getFavorites"
            :key="index"
          >
            <CardsMovieCardSmall
              v-if="media.mediaType === 'movie'"
              class="ma-2 profile-card"
              :id="media.tmdbId"
              :title="media.title"
              :poster_path="media.poster"
            />
            <CardsSerieCardSmall
              v-else
              class="ma-2 profile-card"
              :id="media.tmdbId"
              :title="media.title"
              :poster_path="media.poster"
            />
          </v-slide-group-item>
        </v-slide-group>
      </v-sheet>
    </div>
  </v-card>
</template>

<script setup lang="ts">
const userStore = useUsersStore();
const mediasStore = useMediasStore();
const user = userStore.user;
const model = ref(null);

onMounted(async () => {
  if (user?.id) await mediasStore.fetchUserMedias(user.id);
});
</script>

<style scoped>
.profile-card {
  width: 180px;
}

.v-slide-groupcontent {
  display: flex;
  align-items: center;
  justify-content: center;
}

.v-skeleton-loaderimage {
  height: 100% !important;
  width: 100% !important;
}
</style>
