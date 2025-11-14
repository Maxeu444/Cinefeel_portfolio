// test/setup.ts
import { config } from "@vue/test-utils";
import { createI18n } from "vue-i18n";
import { vi } from "vitest";

//chargement des json contenant les traductions
import frFR from "../i18n/locales/fr-FR";
import enUS from "../i18n/locales/en-US";

// setup de i18n
export const i18n = createI18n({
  legacy: false,
  locale: "fr-FR",
  fallbackLocale: "en-US",
  messages: { "fr-FR": frFR, "en-US": enUS },
});

// ajout du plugin pour tous les tests
config.global.plugins.push(i18n);

vi.stubGlobal("useRuntimeConfig", () => ({
  public: {
    backend: process.env.BACK_END,
    images: "https://image.tmdb.org/t/p/w500",
  },
}));

vi.stubGlobal(
  "$fetch",
  vi.fn().mockResolvedValue({ matcher: { routes: [] } })
)
