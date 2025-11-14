<template>
  <v-row>
    <!---------------------- partie gauche, choix du mood et du type de contenu ---------------------->
    <v-col cols="12" md="3" class="d-flex flex-column ga-4 mood-select">
      <!-- Select pour choisir le mood -->
      <v-select
        :label="$t('moodSelector.whichMood')"
        :items="[{ label: $t('moodSelector.romantic'), value: 'romantic' }]"
        item-title="label"
        item-value="value"
        variant="outlined"
        class="w-full"
        model-value="romantic"
        disabled
      ></v-select>

      <!-- Radio buttons pour choisir entre movies et series -->
      <div class="d-flex flex-column ga-2">
        <h3 class="text-subtitle-1">{{ $t("moodSelector.chooseMedia") }}</h3>
        <v-radio-group model-value="movies" class="d-flex flex-column" disabled>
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
      <v-btn color="primary" class="text-white" disabled>
        {{ $t("moodSelector.search") }}
      </v-btn>
    </v-col>

    <!---------------------- partie droite, carousel de choix de contenu ---------------------->
    <v-col cols="12" md="9">
      <v-sheet class="mx-auto" elevation="4">
        <v-slide-group
          class="custom-slide-group"
          selected-class="bg-primary"
          center-active
          v-model="selectedDemoItem"
        >
          <!-- Affichage des cartes de démonstration -->
          <v-slide-group-item
            v-for="(item, index) in demoMovies"
            :key="index"
            v-slot="{ isSelected, toggle }"
          >
            <v-card
              class="ma-4 card-item"
              :class="{ 'center-card': isSelected }"
              @click="handleClick(item, toggle)"
            >
              <!-- Afficher l'image du film -->
              <v-img
                :src="item.poster"
                cover
                height="100%"
                width="100%"
                :alt="item.title"
              >
                <template v-slot:placeholder>
                  <v-skeleton-loader type="image" height="100%" width="100%" />
                </template>
              </v-img>
            </v-card>
          </v-slide-group-item>
        </v-slide-group>
      </v-sheet>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import { ref } from "vue";

const selectedDemoItem = ref(0);

const demoMovies = ref([
  {
    id: 1,
    title: "The Notebook",
    poster: "https://image.tmdb.org/t/p/w500/qom1SZSENdmHFNZBXbtJAU0WTlC.jpg",
    backdrop_path:
      "https://image.tmdb.org/t/p/w1280/qom1SZSENdmHFNZBXbtJAU0WTlC.jpg",
    vote_average: 7.8,
    release_date: "2004-06-25",
    genre_ids: [18, 10749],
    overview:
      "Une histoire d'amour passionnée et intemporelle qui transcende les années et les obstacles de la vie.",
  },
  {
    id: 2,
    title: "Titanic",
    poster: "https://image.tmdb.org/t/p/w500/9xjZS2rlVxm8SFx8kPC3aIGCOYQ.jpg",
    backdrop_path:
      "https://image.tmdb.org/t/p/w1280/9xjZS2rlVxm8SFx8kPC3aIGCOYQ.jpg",
    vote_average: 7.9,
    release_date: "1997-11-18",
    genre_ids: [18, 10749],
    overview:
      "L'histoire d'amour épique entre Jack et Rose à bord du navire le plus célèbre de l'histoire.",
  },
  {
    id: 3,
    title: "La La Land",
    poster: "https://image.tmdb.org/t/p/w500/uDO8zWDhfWwoFdKS4fzkUJt0Rf0.jpg",
    backdrop_path:
      "https://image.tmdb.org/t/p/w1280/uDO8zWDhfWwoFdKS4fzkUJt0Rf0.jpg",
    vote_average: 8.0,
    release_date: "2016-11-29",
    genre_ids: [18, 10749, 10402],
    overview:
      "Un pianiste de jazz et une actrice en devenir tombent amoureux à Los Angeles.",
  },
  {
    id: 4,
    title: "Dirty Dancing",
    poster: "https://image.tmdb.org/t/p/w500/osfBQ18P0y3pwT5qVuhdPk8btbj.jpg",
    backdrop_path:
      "https://image.tmdb.org/t/p/w1280/osfBQ18P0y3pwT5qVuhdPk8btbj.jpg",
    vote_average: 7.0,
    release_date: "1987-08-21",
    genre_ids: [18, 10749],
    overview:
      "L'histoire d'amour entre une jeune fille et son professeur de danse pendant les vacances d'été.",
  },
  {
    id: 5,
    title: "Ghost",
    poster: "https://image.tmdb.org/t/p/w500/8y9mxFKeTMYWIiXQHJKlIszDdAf.jpg",
    backdrop_path:
      "https://image.tmdb.org/t/p/w1280/8y9mxFKeTMYWIiXQHJKlIszDdAf.jpg",
    vote_average: 7.1,
    release_date: "1990-07-13",
    genre_ids: [18, 10749, 14],
    overview:
      "Un homme assassiné revient sous forme de fantôme pour protéger sa bien-aimée.",
  },
]);

const handleClick = (item: any, toggle: () => void) => {
  const currentIndex = demoMovies.value.findIndex(
    (movie) => movie.id === item.id
  );
  if (selectedDemoItem.value === currentIndex) {
    selectedDemoItem.value = -1;
  } else {
    selectedDemoItem.value = currentIndex;
  }
  toggle();
};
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
