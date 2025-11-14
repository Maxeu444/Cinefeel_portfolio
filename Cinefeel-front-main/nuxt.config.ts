// https://nuxt.com/docs/api/configuration/nuxt-config

const cinefeelTheme = {
  dark: true,
  colors: {
    background: "#011627",
    primary: "#23CE6B", // vert
    secondary: "#FF5B5B", // orange
    tertiary: "#824670", // violet
    jaune: "#fff15b", // jaune
    fluo: "#00FF75", // vert fluo
  },
};

export default defineNuxtConfig({
  compatibilityDate: "2024-11-01",
  devtools: { enabled: true },
  css: ["~/assets/styles/main.css"],
  app: {
    head: {
      title: "Cinéfeel",
    },
  },
  ssr: true,
  modules: [
    "@pinia/nuxt",
    "@vueuse/nuxt",
    "pinia-plugin-persistedstate/nuxt",
    "@nuxt/test-utils/module",
    "@nuxtjs/i18n",
    "vuetify-nuxt-module",
  ],
  components: {
    global: true, // https://nuxt.com/docs/guide/directory-structure/components#dynamic-components
    dirs: ["~/components"],
  },
  i18n: {
    bundle: {
      optimizeTranslationDirective: false,
    },
    lazy: true,
    langDir: "locales/",
    strategy: "prefix_except_default",
    defaultLocale: "fr-FR",
    locales: [
      {
        code: "en-US",
        name: "English(US)",
        file: "en-US.ts",
      },
      {
        code: "fr-FR",
        name: "Français",
        file: "fr-FR.ts",
      },
    ],
  },
  vuetify: {
    moduleOptions: {},
    vuetifyOptions: {
      theme: {
        defaultTheme: "cinefeelTheme",
        themes: {
          cinefeelTheme,
        },
      },
      // utilisation des icônes de vuetify
      icons: {
        defaultSet: "mdi",
        sets: ["mdi", "fa"],
      },
    },
  },
  imports: {
    autoImport: true,
  },
  pinia: {
    storesDirs: ["./stores/**"],
  },
  runtimeConfig: {
    public: {
      apiKey: process.env.API_KEY,
      accessToken: process.env.ACCESS_TOKEN,
      images: process.env.IMAGES,
      backend: process.env.BACK_END,
    },
  },
});
