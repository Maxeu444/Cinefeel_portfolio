<template>
  <!-- carrousel pour les utilisateurs connectés -->
  <v-container
    class="d-flex flex-column min-h-screen align-center ga-6 pt-6"
    v-if="usersStore.isAuthenticated"
  >
    <v-container v-if="usersStore.isAuthenticated">
      <CarouselsCarousel />
    </v-container>
  </v-container>

  <!-- hompage pour les utilisateurs non connectés -->
  <div v-else>
    <!-- Hero Section -->
    <div class="hero-section text-center mb-12">
      <h1 class="display-1 font-weight-bold mb-4" style="line-height: 1.2">
        {{ $t("herobanner.mainTitle") }}
      </h1>
      <p class="text-h6 font-weight-light mb-6 text-grey-lighten-1">
        {{ $t("herobanner.title") }}
      </p>

      <div
        class="d-flex flex-column flex-md-row justify-center buttons-container"
      >
        <v-btn
          to="/register"
          size="large"
          color="primary"
          class="text-white text-capitalize px-8 mb-4 mb-md-0 mr-md-6"
        >
          {{ $t("general.register") }}
        </v-btn>
        <v-btn
          to="/login"
          size="large"
          color="primary"
          variant="outlined"
          class="text-capitalize px-8"
        >
          {{ $t("general.log") }}
        </v-btn>
      </div>
    </div>

    <v-container>
      <!-- Demo Carousel Section -->
      <div class="demo-carousel-section mb-12 section-container">
        <CarouselsDemoCarousel />
      </div>

      <!-- Features Section -->
      <div class="features-section mb-12 section-container">
        <v-row class="align-center">
          <v-col cols="12" md="6">
            <div class="feature-content">
              <h2 class="text-h4 mb-4">{{ $t("herobanner.explore") }}</h2>
              <p class="text-body-1 mb-6 text-grey-lighten-1">
                {{ $t("herobanner.subtitle") }}
              </p>

              <!-- Features list -->
              <div class="features-list">
                <div class="feature-item d-flex align-center mb-3">
                  <v-icon color="primary" class="mr-3">mdi-heart</v-icon>
                  <span>{{
                    $t("herobanner.features.mood_recommendations")
                  }}</span>
                </div>
                <div class="feature-item d-flex align-center mb-3">
                  <v-icon color="primary" class="mr-3">mdi-link</v-icon>
                  <span>{{ $t("herobanner.features.stream_links") }}</span>
                </div>
                <div class="feature-item d-flex align-center mb-3">
                  <v-icon color="primary" class="mr-3">mdi-bookmark</v-icon>
                  <span>{{ $t("herobanner.features.personal_lists") }}</span>
                </div>
              </div>
            </div>
          </v-col>
          <v-col cols="12" md="6">
            <div class="feature-image text-center">
              <v-img
                src="@/assets/images/logo.png"
                alt="Cinéfeel preview"
                max-width="400"
                class="mx-auto"
              />
            </div>
          </v-col>
        </v-row>
      </div>

      <div class="cta-section section-container">
        <v-card
          class="pa-8 text-center rounded-lg elevation-4 border"
          color="transparent"
        >
          <h3 class="text-h5 mb-4">{{ $t("herobanner.cta.title") }}</h3>
          <p class="text-body-1 mb-6 opacity-90">
            {{ $t("herobanner.cta.subtitle") }}
          </p>
          <v-btn to="/register" class="register-btn font-weight-bold">
            {{ $t("herobanner.cta.button") }}
          </v-btn>
        </v-card>
      </div>
    </v-container>
  </div>
</template>

<script setup lang="ts">
import { useUsersStore } from "~/stores/users";
const usersStore = useUsersStore();
</script>

<style scoped>
.register-btn {
  background-color: gray;
  border-radius: 4px !important;
}

.hero-section {
  padding: 0;
  margin: 0;
  position: relative;
  overflow: hidden;
  min-height: 100vh;
  width: 100vw;
  margin-left: calc(-50vw + 50%);
  background-image: url("~/assets/images/filmGrid.jpg");
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.hero-section::before {
  content: "";
  position: absolute;
  top: -20%;
  left: -20%;
  right: -20%;
  bottom: -20%;
  background: black;
  transform: rotate(-5deg) scale(1.4);
  z-index: 0;
  opacity: 0.8;
}

.hero-section > * {
  position: relative;
  z-index: 1;
}

.feature-item {
  transition: transform 0.2s ease;
}

.feature-item:hover {
  transform: translateX(8px);
}
</style>
