<template>
  <v-row>
    <v-col
      v-for="(serie, index) in seriesStore.series?.results"
      :key="index"
      cols="6"
      md="3"
      lg="2"
    >
      <v-card
        class="position-relative cursor-pointer"
        @click="router.push({ path: `/serie-${serie.id}` })"
      >
        <v-icon
          v-if="serie.poster_path === 'https://image.tmdb.org/t/p/originalnull'"
          style="height: 262px; width: 100%"
          size="100"
          >mdi-image-off</v-icon
        >

        <v-img
          v-else
          :src="serie.poster_path"
          :alt="serie.name"
          style="height: 262px"
          cover
        ></v-img>

        <CommonReviewCircle :vote_average="serie.vote_average" />

        <v-card-text>
          <p class="font-weight-bold text-body-1 text-no-wrap text-truncate">
            {{ serie.name }}
          </p>
          <p class="font-italic text-grey text-capitalize">
            {{ serie.first_air_date }}
          </p>
        </v-card-text>
      </v-card>
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
const seriesStore = useSeriesStore();

const router = useRouter();
</script>
