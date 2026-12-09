// https://nuxt.com/docs/api/configuration/nuxt-config
import tailwindcss from "@tailwindcss/vite";

export default defineNuxtConfig({
  modules: ['@nuxt/fonts', '@nuxt/icon/module', '@nuxt/icon'],
  icon: {
    serverBundle: {
      collections: ['solar']
    }
  },
  pages: true,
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
      { name: 'Bree Serif', weights: ['100 900'] , provider: 'google' }
    ],
  },
})
