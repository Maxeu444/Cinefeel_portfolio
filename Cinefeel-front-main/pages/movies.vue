<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("films.title") }}</h1>
      <p class="font-italic">{{ $t("films.subtitle") }}</p>
    </div>

    <div class="bg-secondary rounded filters-area">
      <v-text-field
        v-model="moviesStore.searchString"
        variant="outlined"
        density="compact"
        :label="$t('films.search')"
        append-inner-icon="mdi-magnify"
        hide-details
        @click:append-inner="resetSearch()"
        @keyup.enter="resetSearch()"
      ></v-text-field>
    </div>

    <h2 class="mt-4 mb-4" v-if="moviesStore.lastSearchString !== ''">
      Résultats pour "{{ moviesStore.lastSearchString }}"
    </h2>

    <h2 class="mt-4 mb-4" v-else>{{ $t("films.discover") }}</h2>

    <CommonSkeleton v-if="moviesStore.loading" />

    <CardsMovieCard v-else />

    <v-pagination
      v-if="totalPages > 1"
      v-model="moviesStore.page"
      :length="totalPages > 500 ? 500 : totalPages"
      class="my-4"
      rounded
      @update:model-value="handleSearch"
    ></v-pagination>
  </v-container>
</template>

<script setup lang="ts">
import { watch } from "vue";
const moviesStore = useMoviesStore();

const route = useRoute();

const router = useRouter();

const totalPages = computed(() => moviesStore.movies?.total_pages || 1);

const handleSearch = () => {
  if (moviesStore.searchString !== "") {
    moviesStore.searchMovies();
    router.push({
      path: "/movies",
      query: { search: moviesStore.searchString, page: moviesStore.page },
    });
  } else {
    moviesStore.featureMovies();
    router.push({
      path: "/movies",
      query: { page: moviesStore.page },
    });
  }
};

const resetSearch = () => {
  moviesStore.page = 1;
  handleSearch();
};

onBeforeMount(() => {
  const searchQuery = route.query.search as string;
  if (searchQuery) {
    moviesStore.searchString = searchQuery;
    moviesStore.searchMovies();
  } else {
    moviesStore.featureMovies();
  }
});

watch(
  () => route.query.search,
  (newSearch) => {
    if (newSearch) {
      moviesStore.searchString = newSearch as string;
      moviesStore.searchMovies();
    } else {
      moviesStore.featureMovies();
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.header-title {
  border-left: 8px solid #ff5b5b;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}

.filters-area {
  padding: 8px 16px;
}
</style>
