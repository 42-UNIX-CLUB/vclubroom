import { readdirSync } from "node:fs";
import js from "@eslint/js";
import reactHooks from "eslint-plugin-react-hooks";
import globals from "globals";
import tseslint from "typescript-eslint";

// Every folder in src/features is a feature. Read them rather than listing them: a hand-kept list missed "support"
// (E17) and then "platform" (E19), and a feature missing from it could be deep-imported without a lint error.
const FEATURES = readdirSync(`${import.meta.dirname}/src/features`, { withFileTypes: true })
  .filter((entry) => entry.isDirectory())
  .map((entry) => entry.name);

export default [
  { ignores: ["dist", "src/shared/api/schema.d.ts"] },
  js.configs.recommended,
  ...tseslint.configs.recommended,
  {
    files: ["src/**/*.{ts,tsx}"],
    languageOptions: { globals: globals.browser },
    plugins: { "react-hooks": reactHooks },
    rules: {
      "react-hooks/rules-of-hooks": "error",
      "react-hooks/exhaustive-deps": "warn",
      // Features talk to each other only through their public index (mirror of Spring Modulith rules).
      // Inside a feature, use relative imports.
      "no-restricted-imports": ["error", {
        patterns: [{
          group: FEATURES.map((f) => `@/features/${f}/*`),
          message: "Import other features only via their public API: '@/features/<feature>'.",
        }],
      }],
    },
  },
  {
    // shared/ must never depend on features/
    files: ["src/shared/**/*.{ts,tsx}"],
    rules: {
      "no-restricted-imports": ["error", { patterns: [{ group: ["@/features/*"], message: "shared must not import features." }] }],
    },
  },
];
