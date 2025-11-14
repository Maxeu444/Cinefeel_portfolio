<template>
  <v-list-item
    class="pa-2"
    link
    to="/profile"
    :prepend-avatar="
      user?.avatar
        ? `data:${user.avatarType};base64,${user.avatar}`
        : noUserImage
    "
    append-icon="mdi-pencil"
  >
    <v-list-item-title>{{ user?.firstName }}</v-list-item-title>
    <v-list-item-subtitle style="font-size: 10px; width: fit-content">{{
      user?.email
    }}</v-list-item-subtitle>
  </v-list-item>
</template>

<script setup lang="ts">
const usersStore = useUsersStore();

const user = computed(() => usersStore.getUser);

const noUserImage = "/images/no-user.webp";
</script>
