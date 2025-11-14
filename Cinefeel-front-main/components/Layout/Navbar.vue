<template>
  <v-app-bar color="background">
    <v-container class="d-flex align-center text-white">
      <!-- Bouton de toggle des liens -->
      <v-app-bar-nav-icon
        variant="text"
        @click.stop="drawer = !drawer"
      ></v-app-bar-nav-icon>

      <!-- Logo -->
      <v-app-bar-title>
        <img
          class="cursor-pointer"
          src="@/assets/images/logo.png"
          alt="logo"
          width="200"
          @click="router.push({ path: '/' })"
        />
      </v-app-bar-title>
    </v-container>
  </v-app-bar>

  <!-- Menu contenant les liens de navigation -->
  <v-navigation-drawer v-model="drawer" color="background" temporary>
    <v-list>
      <!-- Lien Accueil -->
      <v-list-item link :title="$t('navbar.home')" to="/"></v-list-item>

      <!-- Menu déroulant pour Films -->
      <v-list-group :value="$t('navbar.movies')">
        <template v-slot:activator="{ props }">
          <v-list-item
            v-bind="props"
            :title="$t('navbar.movies')"
          ></v-list-item>
        </template>

        <!-- Sous-menu pour Films -->
        <v-list-item
          link
          :title="$t('navbar.by_name')"
          to="/movies"
        ></v-list-item>
        <v-list-item
          link
          :title="$t('navbar.by_filters')"
          to="/filtered-movies"
        ></v-list-item>
      </v-list-group>

      <!-- Menu déroulant pour Séries -->
      <v-list-group :value="$t('navbar.series')">
        <template v-slot:activator="{ props }">
          <v-list-item
            v-bind="props"
            :title="$t('navbar.series')"
          ></v-list-item>
        </template>

        <!-- Sous-menu pour Séries -->
        <v-list-item
          link
          :title="$t('navbar.by_name')"
          to="/series"
        ></v-list-item>
        <v-list-item
          link
          :title="$t('navbar.by_filters')"
          to="/filtered-series"
        ></v-list-item>
      </v-list-group>

      <!-- Menu déroulant pour Séries -->
      <v-list-group :value="$t('navbar.actors')">
        <template v-slot:activator="{ props }">
          <v-list-item
            v-bind="props"
            :title="$t('navbar.actors')"
          ></v-list-item>
        </template>

        <!-- Sous-menu pour Séries -->
        <v-list-item
          link
          :title="$t('navbar.popular')"
          to="/actors"
        ></v-list-item>
      </v-list-group>
    </v-list>

    <!-- Section inférieure (connexion/déconnexion) -->
    <template v-slot:append>
      <div class="pa-2 border-t-sm">
        <!-- Lien vers le profil utilisateur lorsque celui-ci est loggé -->
        <UserProfileLink v-if="usersStore.isAuthenticated" />

        <!-- Bouton de connexion/déconnexion -->
        <v-btn
          v-if="!usersStore.isAuthenticated"
          link
          to="/login"
          block
          color="primary"
          class="text-capitalize text-white"
        >
          {{ $t("general.login") }}
        </v-btn>
        <v-btn
          v-else
          block
          color="red"
          class="text-capitalize"
          @click="handleLogout"
        >
          {{ $t("general.logout") }}
        </v-btn>
      </div>
    </template>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import { useUsersStore } from "~/stores/users";
import { useRouter } from "vue-router";

const router = useRouter();
const usersStore = useUsersStore();

const drawer = ref(false);

// Fonction de déconnexion
const handleLogout = () => {
  usersStore.logout();
  drawer.value = false;
  router.push("/");
};
</script>
