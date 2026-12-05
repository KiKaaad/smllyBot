// https://nuxt.com/docs/api/configuration/nuxt-config
import tailwindcss from "@tailwindcss/vite";

export default defineNuxtConfig({
  modules: ['@nuxt/fonts', '@nuxt/icon/module'],
  compatibilityDate: '2025-07-15',
  devtools: { enabled: true },
  css: ['~/assets/main.css'],
    vite: {
      plugins: [
        tailwindcss(),
    ],
  },
  fonts: {
    families: [
      { name: 'Montserrat', weights: ['100 900'], provider: 'google' },
    ],
  },
})
