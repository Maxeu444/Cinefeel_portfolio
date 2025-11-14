<template>
  <v-container>
    <div class="header-title">
      <h1>{{ $t("actors.title") }}</h1>
      <p class="font-italic">
        {{ $t("actors.subtitle") }}
      </p>
    </div>

    <div class="bg-secondary rounded filters-area">
      <v-text-field
        v-model="actorsStore.searchString"
        variant="outlined"
        density="compact"
        :label="$t('actors.search')"
        append-inner-icon="mdi-magnify"
        hide-details
        @click:append-inner="resetSearch()"
        @keyup.enter="resetSearch()"
      ></v-text-field>
    </div>

    <h2 class="mt-4 mb-4" v-if="actorsStore.lastSearchString !== ''">
      {{ $t("general.results_for") }} "{{ actorsStore.lastSearchString }}"
    </h2>

    <h2 class="mt-4 mb-4" v-else>{{ $t("actors.discover") }}</h2>

    <CommonSkeleton v-if="actorsStore.loading" />

    <v-row v-else>
      <v-col
        v-for="(actor, index) in actorsStore.actors?.results"
        :key="index"
        cols="6"
        md="3"
        lg="2"
      >
        <CardsActorCard
          :id="actor.id"
          :profile_path="actor.profile_path"
          :name="actor.name"
        />
      </v-col>
    </v-row>

    <v-pagination
      v-if="totalPages > 1"
      v-model="actorsStore.page"
      :length="totalPages > 500 ? 500 : totalPages"
      class="my-4"
      rounded
      @update:model-value="handleSearch"
    />
  </v-container>
</template>

<script setup lang="ts">
import { watch } from "vue";
const actorsStore = useActorsStore();

const route = useRoute();

const router = useRouter();

const totalPages = computed(() => actorsStore.actors?.total_pages || 1);

const handleSearch = () => {
  if (actorsStore.searchString !== "") {
    actorsStore.searchActors();
    router.push({
      path: "/actors",
      query: { search: actorsStore.searchString, page: actorsStore.page },
    });
  } else {
    actorsStore.popularActors();
    router.push({
      path: "/actors",
      query: { page: actorsStore.page },
    });
  }
};

const resetSearch = () => {
  actorsStore.page = 1;
  handleSearch();
};

onBeforeMount(() => {
  const searchQuery = route.query.search as string;
  if (searchQuery) {
    actorsStore.searchString = searchQuery;
    actorsStore.searchActors();
  } else {
    actorsStore.popularActors();
  }
});

watch(
  () => route.query.search,
  (newSearch) => {
    if (newSearch) {
      actorsStore.searchString = newSearch as string;
      actorsStore.searchActors();
    } else {
      actorsStore.popularActors();
    }
  },
  { immediate: true }
);
</script>

<style scoped>
.header-title {
  border-left: 8px solid #fff15b;
  padding: 0 0 0 8px;
  margin-bottom: 32px;
}

.filters-area {
  padding: 8px 16px;
}
</style>
