<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("series.title") }}</h1>
      <p class="font-italic">
        {{ $t("series.filtered_subtitle") }}<br />
        {{ $t("series.filtered_subtitle2") }}
      </p>
    </div>

    <FeaturesFilters @apply-filters="applyFilters" type="series" />

    <h2 class="mt-4 mb-4">{{ $t("general.results") }}</h2>

    <CommonSkeleton v-if="seriesStore.loading" />

    <CardsSerieCard v-else />

    <v-pagination
      v-if="seriesStore.series?.total_pages !== 1"
      v-model="seriesStore.page"
      :length="seriesStore.series?.total_pages"
      class="my-4"
      rounded
      @update:model-value="handlePageChange"
    ></v-pagination>
  </v-container>
</template>

<script setup lang="ts">
import { onMounted, watch } from "vue";
import { useSeriesStore } from "~/stores/series";
import { useRoute, useRouter } from "vue-router";

const seriesStore = useSeriesStore();
const route = useRoute();
const router = useRouter();

// Fonction pour convertir les query params en filtres valides
const parseFilters = (query: any) => {
  return {
    genre: query.genre ? String(query.genre) : undefined,
    country: query.country ? String(query.country) : undefined,
    first_air_date: query.year ? String(query.year) : undefined,
    rating: query.rating ? Number(query.rating) : undefined,
  };
};

const applyFilters = async (filters: any) => {
  // Réinitialise la page à 1 quand de nouveaux filtres sont appliqués
  seriesStore.page = 1;

  // Convertit les filtres en query params
  const queryParams: any = {};
  if (filters.genre) queryParams.genre = filters.genre;
  if (filters.country) queryParams.country = filters.country;
  if (filters.first_air_date) queryParams.year = filters.first_air_date;
  if (filters.rating) queryParams.rating = filters.rating;

  router.push({
    path: "/filtered-series",
    query: queryParams,
  });

  await seriesStore.searchFilteredSeries(filters);
};

const handlePageChange = async () => {
  const filters = parseFilters(route.query);

  router.push({
    path: "/filtered-series",
    query: {
      ...route.query,
      page: seriesStore.page,
    },
  });

  await seriesStore.searchFilteredSeries(filters);
};

// Watcher pour réagir aux changements de route
watch(
  () => route.query,
  async (newQuery) => {
    if (Object.keys(newQuery).length > 0) {
      const filters = parseFilters(newQuery);
      await seriesStore.searchFilteredSeries(filters);
    }
  },
  { immediate: true }
);

onMounted(() => {
  // Initialise la page depuis les query params
  if (route.query.page) {
    seriesStore.page = Number(route.query.page);
  }
});
</script>

<style scoped>
.header-title {
  border-left: 8px solid #ad5bff;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}
</style>
