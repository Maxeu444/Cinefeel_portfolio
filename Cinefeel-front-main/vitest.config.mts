import { defineVitestConfig } from "@nuxt/test-utils/config";

const isCI = process.env.CI === "true";

export default defineVitestConfig({
  test: {
    environment: "nuxt",
    setupFiles: ["./test/setup.ts"],
    globals: true,
    coverage: {
      provider: isCI ? "istanbul" : "v8",
      reporter: isCI ? ["lcov"] : ["text"],
      reportsDirectory: "./coverage",
      exclude: ["node_modules/", "dist/", "tests/", "coverage/"],
    },
  },
});
