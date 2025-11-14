<template>
  <v-app id="inspire">
    <LayoutNavbar />
    <v-main>
      <slot></slot>
      <CommonMessage />
    </v-main>
  </v-app>
</template>

<script setup lang="ts"></script>
