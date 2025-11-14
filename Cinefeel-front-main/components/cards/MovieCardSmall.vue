<template>
  <v-card
    class="position-relative cursor-pointer"
    @click="router.push({ path: `/movie-${props.id}` })"
  >
    <!-- Bouton favoris -->
    <div
      v-if="props.id !== undefined && usersStore.isAuthenticated"
      class="position-absolute"
      style="top: 8px; right: 8px; z-index: 2"
      @click.stop
    >
      <FeaturesAddToFavorites
        :id="props.id"
        type="movie"
        :title="props.title"
        :poster="props.poster_path"
        v-if="!isNotProfilePage"
      />

      <FeaturesWatchListButton
        :title="props.title"
        :poster="props.poster_path"
        :type="'movie'"
        :id="props.id"
        v-if="!isNotProfilePage"
      />
    </div>

    <v-icon
      v-if="props.poster_path === 'https://image.tmdb.org/t/p/originalnull'"
      style="height: 262px; width: 100%"
      size="100"
      >mdi-image-off</v-icon
    >

    <v-img
      v-else
      :src="`${runtimeConfig.public.images}/${props.poster_path}`"
      :alt="props.title"
      style="height: 262px"
      cover
    ></v-img>

    <CommonReviewCircle
      :vote_average="props.vote_average"
      v-if="isNotProfilePage"
    />

    <v-card-text>
      <p class="font-weight-bold text-body-1 text-no-wrap text-truncate">
        {{ props.title }}
      </p>
    </v-card-text>
  </v-card>
</template>

<script setup lang="ts">
const runtimeConfig = useRuntimeConfig();

const usersStore = useUsersStore();

const router = useRouter();
const route = useRoute();

const isNotProfilePage = computed(() => route.path !== "/profile");

const props = defineProps({
  id: {
    type: Number,
  },
  title: {
    type: String,
    required: true,
  },
  poster_path: {
    type: String,
    required: true,
  },
  vote_average: {
    type: Number,
  },
});
</script>
