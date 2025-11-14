<template>
  <v-row>
    <!---------------------- partie gauche, choix du mood et du type de contenu ---------------------->
    <v-col cols="12" md="3" class="d-flex flex-column ga-4 mood-select">
      <!-- Select pour choisir le mood -->
      <v-select
        :label="$t('moodSelector.whichMood')"
        :items="filteredMoods"
        item-title="label"
        item-value="mood"
        variant="outlined"
        class="w-full"
        v-model="selectedMood"
      ></v-select>

      <!-- Radio buttons pour choisir entre movies et series -->
      <div class="d-flex flex-column ga-2">
        <h3 class="text-subtitle-1">{{ $t("moodSelector.chooseMedia") }}</h3>
        <v-radio-group v-model="selectedType" class="d-flex flex-column">
          <v-radio
            color="secondary"
            :label="$t('moodSelector.movies')"
            value="movies"
          ></v-radio>
          <v-radio
            color="tertiary"
            :label="$t('moodSelector.series')"
            value="series"
          ></v-radio>
        </v-radio-group>
      </div>

      <!-- Bouton de recherche -->
      <v-btn color="primary" class="text-white" @click="handleSearch">{{
        $t("moodSelector.search")
      }}</v-btn>
    </v-col>

    <!---------------------- partie droite, carousel de choix de contenu ---------------------->
    <v-col cols="12" md="9">
      <v-sheet class="mx-auto" elevation="4">
        <v-slide-group
          class="custom-slide-group"
          selected-class="bg-primary"
          center-active
        >
          <!-- si ça charge, on affiche un skeleton à la place des cartes -->
          <v-slide-group-item v-if="moviesStore.loading || seriesStore.loading">
            <v-skeleton-loader type="image" height="100%" width="100%" />
          </v-slide-group-item>

          <!-- sinon, on affiche la cartes des médias -->
          <v-slide-group-item
            v-else
            v-for="(item, index) in results"
            :key="index"
            v-slot="{ isSelected, toggle }"
          >
            <v-card
              class="ma-4 card-item"
              :class="{ 'center-card': isSelected }"
              @click="handleClick(item, toggle)"
            >
              <!-- Afficher l'image du film/série -->
              <v-img :src="item.poster_path" cover height="100%" width="100%">
                <template v-slot:placeholder>
                  <v-skeleton-loader type="image" height="100%" width="100%" />
                </template>
              </v-img>
            </v-card>
          </v-slide-group-item>
        </v-slide-group>

        <!-- menu déroulant pour les détails -->
        <CardsExpandSection :selectedItem="selectedItem" />
      </v-sheet>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
const { t } = useI18n();

const moviesStore = useMoviesStore();
const seriesStore = useSeriesStore();

const selectedType = ref("movies");
const currentType = ref("movies");
const selectedMood = ref<string | null>(null);

const selectedItem = ref<any>(null);

const moods = [
  {
    mood: t("moodSelector.sad"),
    key: "sad",
  },
  {
    mood: t("moodSelector.fear"),
    key: "fear",
  },
  {
    mood: t("moodSelector.family"),
    key: "family",
  },
  {
    mood: t("moodSelector.friends"),
    key: "friends",
  },
  {
    mood: t("moodSelector.nostalgic"),
    key: "nostalgic",
  },
  {
    mood: t("moodSelector.angry"),
    key: "angry",
  },
  {
    mood: t("moodSelector.romantic"),
    key: "romantic",
  },
  {
    mood: t("moodSelector.tired"),
    key: "tired",
  },
  {
    mood: t("moodSelector.introspection"),
    key: "introspection",
  },
  {
    mood: t("moodSelector.adventure"),
    key: "adventure",
  },
  {
    mood: t("moodSelector.reflexion"),
    key: "reflexion",
  },
  {
    mood: t("moodSelector.music"),
    key: "music",
  },
  {
    mood: t("moodSelector.mystery"),
    key: "mystery",
  },
];

const filteredMoods = computed(() => {
  return moods.map((mood) => ({
    label: mood.mood,
    mood: mood.key,
  }));
});

const results = computed(() => {
  return currentType.value === "movies"
    ? moviesStore.movies?.results || []
    : seriesStore.series?.results || [];
});

const handleClick = (item: any, toggle: () => void) => {
  if (selectedItem.value?.id === item.id) {
    selectedItem.value = null;
  } else {
    selectedItem.value = item;
  }
  toggle();
};

const handleSearch = async () => {
  if (!selectedMood.value) return;

  const selectedMoodObject = moods.find(
    (mood) => mood.key === selectedMood.value
  );
  if (!selectedMoodObject) return;

  const filters = {
    sortBy: "popularity.desc",
    voteAverageGte: 6.5,
    voteAverageLte: 9.5,
  };

  try {
    if (selectedType.value === "movies") {
      moviesStore.movies = null;
      await moviesStore.searchRandomFilteredMovies(
        filters,
        selectedMoodObject.key
      );
    } else {
      seriesStore.series = null;
      await seriesStore.searchRandomFilteredSeries(
        filters,
        selectedMoodObject.key
      );
    }

    currentType.value = selectedType.value;
    selectedItem.value = null;
  } catch (error) {
    console.error("Erreur lors de la recherche :", error);
  }
};

onMounted(() => {
  if (filteredMoods.value.length > 0) {
    selectedMood.value = filteredMoods.value[0].mood;
    currentType.value = selectedType.value;
    handleSearch();
  }
});
</script>

<style scoped>
.mood-select {
  max-height: 300px;
}

.custom-slide-group {
  padding: 0;
}

.card-item {
  transition: transform 0.3s ease, height 0.3s ease, width 0.3s ease;
  height: 300px;
  width: 220px;
}

.center-card {
  height: 320px;
  width: 240px;
  transform: scale(1);
}

.v-slide-group__content {
  display: flex;
  align-items: center;
  justify-content: center;
}

.v-skeleton-loader__image {
  height: 100% !important;
  width: 100% !important;
}

@media (max-width: 600px) {
  .card-item {
    height: 200px;
    width: 140px;
  }

  .center-card {
    height: 240px;
    width: 180px;
    transform: scale(1);
  }
}
</style>
