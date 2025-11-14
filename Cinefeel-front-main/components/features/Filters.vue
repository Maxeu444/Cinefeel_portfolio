<template>
  <div
    :class="[
      'rounded filters-area pa-4',
      type === 'movies' ? 'bg-secondary' : 'bg-tertiary',
    ]"
  >
    <v-row align="center" class="flex-column flex-sm-row">
      <v-col cols="12" sm="6" md="3">
        <v-select
          v-model="selectedGenre"
          :items="type === 'movies' ? genres : seriesGenres"
          item-title="name"
          item-value="id"
          :label="$t('films.filters.genre')"
          variant="outlined"
          density="compact"
          clearable
        ></v-select>
      </v-col>

      <v-col cols="12" sm="6" md="3">
        <v-select
          v-model="selectedCountry"
          :items="countries"
          :label="$t('films.filters.country')"
          variant="outlined"
          density="compact"
          clearable
        ></v-select>
      </v-col>

      <v-col cols="12" sm="6" md="3">
        <v-select
          v-model="selectedYear"
          :items="years"
          :label="$t('films.filters.year')"
          variant="outlined"
          density="compact"
          clearable
        ></v-select>
      </v-col>

      <v-col cols="12" sm="6" md="3">
        <v-select
          v-model="selectedRating"
          :items="ratings"
          :label="$t('films.filters.min_note')"
          variant="outlined"
          density="compact"
          clearable
        ></v-select>
      </v-col>

      <v-col cols="12">
        <v-btn
          block
          variant="outlined"
          class="text-capitalize"
          @click="applyFilters"
          >Filtrer</v-btn
        >
      </v-col>
    </v-row>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";

const props = defineProps({
  type: {
    type: String,
    required: true,
    validator: (value: string) => ["movies", "series"].includes(value),
  },
});

const emit = defineEmits(["apply-filters"]);

const selectedGenre = ref<string | null>(null);
const selectedCountry = ref<string | null>(null);
const selectedYear = ref<string | null>(null);
const selectedRating = ref<string | null>(null);

const { t } = useI18n();

// genres pour les films
const genres = ref([
  { id: 28, name: t("genres.movies.action") },
  { id: 12, name: t("genres.movies.adventure") },
  { id: 16, name: t("genres.movies.animation") },
  { id: 35, name: t("genres.movies.comedy") },
  { id: 80, name: t("genres.movies.crime") },
  { id: 99, name: t("genres.movies.documentary") },
  { id: 18, name: t("genres.movies.drama") },
  { id: 10751, name: t("genres.movies.family") },
  { id: 14, name: t("genres.movies.fantasy") },
  { id: 36, name: t("genres.movies.history") },
  { id: 27, name: t("genres.movies.horror") },
  { id: 10402, name: t("genres.movies.music") },
  { id: 9648, name: t("genres.movies.mystery") },
  { id: 10749, name: t("genres.movies.romance") },
  { id: 878, name: t("genres.movies.science_fiction") },
  { id: 10770, name: t("genres.movies.tv_movie") },
  { id: 53, name: t("genres.movies.thriller") },
  { id: 10752, name: t("genres.movies.war") },
  { id: 37, name: t("genres.movies.western") },
]);

// genres pour les séries
const seriesGenres = ref([
  { id: 10759, name: t("genres.series.action_adventure") },
  { id: 16, name: t("genres.series.animation") },
  { id: 35, name: t("genres.series.comedy") },
  { id: 80, name: t("genres.series.crime") },
  { id: 99, name: t("genres.series.documentary") },
  { id: 18, name: t("genres.series.drama") },
  { id: 10751, name: t("genres.series.family") },
  { id: 10762, name: t("genres.series.kids") },
  { id: 9648, name: t("genres.series.mystery") },
  { id: 10763, name: t("genres.series.news") },
  { id: 10764, name: t("genres.series.reality_tv") },
  { id: 10765, name: t("genres.series.science_fiction_fantasy") },
  { id: 10766, name: t("genres.series.soap") },
  { id: 10767, name: t("genres.series.talk") },
  { id: 10768, name: t("genres.series.war_politics") },
  { id: 37, name: t("genres.series.western") },
]);

const countries = ref([
  t("countries.france"),
  t("countries.us"),
  t("countries.germany"),
  t("countries.japan"),
  t("countries.south_korea"),
  t("countries.romania"),
]);

const years = ref(
  Array.from({ length: 120 }, (_, i) =>
    (new Date().getFullYear() - i).toString()
  )
);

const ratings = ref(["1", "2", "3", "4", "5", "6", "7", "8", "9", "10"]);

const applyFilters = () => {
  const filters: any = {
    genre: selectedGenre.value, // Utilisez directement l'ID du genre sélectionné
    country: selectedCountry.value,
    rating: selectedRating.value,
  };

  if (props.type === "movies") {
    filters.year = selectedYear.value;
  } else if (props.type === "series") {
    filters.first_air_date = selectedYear.value;
  }

  emit("apply-filters", filters);
};
</script>
