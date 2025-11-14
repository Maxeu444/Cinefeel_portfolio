<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("films.title") }}</h1>
      <p class="font-italic">
        {{ $t("films.filtered_subtitle") }}<br />
        {{ $t("films.filtered_subtitle2") }}
      </p>
    </div>

    <FeaturesFilters @apply-filters="applyFilters" type="movies" />

    <h2 class="mt-4 mb-4">{{ $t("general.results") }}</h2>

    <CommonSkeleton v-if="moviesStore.loading" />

    <CardsMovieCard v-else />

    <v-pagination
      v-if="moviesStore.movies?.total_pages !== 1"
      v-model="moviesStore.page"
      :length="moviesStore.movies?.total_pages"
      class="my-4"
      rounded
      @update:model-value="handlePageChange"
    ></v-pagination>
  </v-container>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useMoviesStore } from "~/stores/movies";
import { useRoute, useRouter } from "vue-router";

const moviesStore = useMoviesStore();
const route = useRoute();
const router = useRouter();

const applyFilters = async (filters: any) => {
  router.push({ path: "/filtered-movies", query: filters });

  await moviesStore.searchFilteredMovies(filters);
};

const handlePageChange = async () => {
  const filters = {
    genre: route.query.genre as string,
    country: route.query.country as string,
    year: route.query.year as string,
    rating: route.query.rating as string,
  };

  router.push({
    path: "/filtered-movies",
    query: { ...filters, page: moviesStore.page },
  });

  await moviesStore.searchFilteredMovies(filters);
};

onMounted(() => {
  const { genre, country, year, rating, page: pageQuery } = route.query;

  if (pageQuery) moviesStore.page = parseInt(pageQuery as string);

  if (Object.keys(route.query).length > 0) {
    const filters = {
      genre: genre as string,
      country: country as string,
      year: year as string,
      rating: rating as string,
    };
    moviesStore.searchFilteredMovies(filters);
  }
});
</script>

<style scoped>
.header-title {
  border-left: 8px solid #ff5b5b;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}
</style>
