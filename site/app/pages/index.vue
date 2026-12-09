<script setup lang="ts">
var on: boolean = false;

useSeoMeta({
  title: 'smllybot – дискорд-бот для ваших лапок :3',
  ogTitle: 'smllybot – дискорд-бот для ваших лапок :3',
  description: 'Модерируйте гильдии, просматривайте статистику своего профиля, зарабатывайте ирис-коины',
  ogDescription: 'Модерируйте гильдии, просматривайте статистику своего профиля, зарабатывайте ирис-коины',
  ogImage: 'https://bot.smlly.cc/smllybotbannerwinter.png'
})

useHead({
  title: '⛄ smllybot'
})
</script>

<template>
  <NuxtLayout>
    <div class="overflow-hidden">
      <!--Изображение meow :3-->
      <div class="relative z-0 top-16 select-none">
        <img
          class="absolute w-full left-12 -rotate-4 opacity-80 [image-rendering:pixelated] blur-[.1px]"
          src="/meowdiscord.png"
        />
      </div>

      <!--Крутейшее название бота-->
      <div class="h-dvh flex pb-24 md:pb-8 pl-3 md:pl-12 lg:pl-0 text-white flex-col justify-end gap-1">
        <h1 class="text-2xl md:text-5xl lg:text-7xl md:w-200 font-bold z-1">smlly – бот для ваших <span class="text-red-200">мягеньких лапок :3</span></h1>
        <h2 class="w-72 md:text-lg lg:text-2xl md:w-200 text-white/50 font-medium z-1">Модерируйте гильдии, просматривайте статистику своего профиля, зарабатывайте ирис-коины</h2>
      </div>
    </div>
  </NuxtLayout>
</template>