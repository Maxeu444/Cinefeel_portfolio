<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("series.title") }}</h1>
      <p class="font-italic">
        {{ $t("series.subtitle") }}
      </p>
    </div>

    <div class="bg-tertiary rounded filters-area">
      <v-text-field
        v-model="seriesStore.searchString"
        variant="outlined"
        density="compact"
        :label="$t('series.search')"
        append-inner-icon="mdi-magnify"
        hide-details
        @click:append-inner="resetSearch()"
        @keyup.enter="resetSearch()"
      ></v-text-field>
    </div>

    <h2 class="mt-4 mb-4" v-if="seriesStore.lastSearchString !== ''">
      {{ $t("general.results_for") }} "{{ seriesStore.lastSearchString }}"
    </h2>

    <h2 class="mt-4 mb-4" v-else>{{ $t("series.discover") }}</h2>

    <CommonSkeleton v-if="seriesStore.loading" />

    <CardsSerieCard v-else />

    <v-pagination
      v-if="totalPages > 1"
      v-model="seriesStore.page"
      :length="totalPages > 500 ? 500 : totalPages"
      class="my-4"
      rounded
      @update:model-value="handleSearch"
    ></v-pagination>
  </v-container>
</template>

<script setup lang="ts">
import { watch } from "vue";
const seriesStore = useSeriesStore();

const route = useRoute();

const router = useRouter();

const totalPages = computed(() => seriesStore.series?.total_pages || 1);

const handleSearch = () => {
  if (seriesStore.searchString !== "") {
    seriesStore.searchSeries();
    router.push({
      path: "/series",
      query: { search: seriesStore.searchString, page: seriesStore.page },
    });
  } else {
    seriesStore.featureSeries();
    router.push({
      path: "/series",
      query: { page: seriesStore.page },
    });
  }
};

const resetSearch = () => {
  seriesStore.page = 1;
  handleSearch();
};

onBeforeMount(() => {
  const searchQuery = route.query.search as string;
  if (searchQuery) {
    seriesStore.searchString = searchQuery;
    seriesStore.searchSeries();
  } else {
    seriesStore.featureSeries();
  }
});

watch(
  () => route.query.search,
  (newSearch) => {
    if (newSearch) {
      seriesStore.searchString = newSearch as string;
      seriesStore.searchSeries();
    } else {
      seriesStore.featureSeries();
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.header-title {
  border-left: 8px solid #ad5bff;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}

.filters-area {
  padding: 8px 16px;
}
</style>
