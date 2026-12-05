<script setup lang="ts">
var on: boolean = false;

</script>

<template>
  <NuxtLayout>
    <div class="overflow-hidden">
      <div class="fixed z-2 inset-x-0 h-1/7 bottom-0 md:top-0 md:mask-[linear-gradient(to_top,transparent,black_75%)] backdrop-blur-3xl mask-[linear-gradient(to_bottom,transparent,black_75%)]"></div>
      <header class="fixed bottom-4 left-0 z-100 flex justify-around md:justify-between md:px-16 gap-2 w-full px-2 md:top-4">
        <!--Левая часть шапки-->
        <div class="flex gap-2">
          <!--Логотип-->
          <a
            href="/" class="bg-stone-950/25 border border-white/10 h-12 w-12 md:h-16 md:w-16 flex items-center justify-center rounded-2xl backdrop-blur-3xl">
            <img
              class="h-6 md:h-10"
              src="/logo.png"
            />
          </a>
          <div
            class="bg-stone-950/25 border border-white/10 h-16 w-16 lg:flex hidden items-center justify-center rounded-2xl backdrop-blur-3xl text-white text-3xl">
            <β
          </div>

          <!--Версия бота-->
          <div class="bg-stone-950/25 border border-white/10 h-16 w-32 lg:flex hidden items-center justify-center rounded-2xl backdrop-blur-3xl">
            <div class="bg-lime-500 h-10 w-26 rounded-lg flex justify-center items-center text-2xl">
              <p class="mono font-extrabold">v0.9.0</p>
            </div>
          </div>

          <!--Ссылки шапки-->
          <div class="bg-stone-950/25 border border-white/10 h-16 w-90 md:flex hidden items-center justify-center rounded-2xl text-white/75 gap-4 text-lg font-medium backdrop-blur-3xl">
            <a href="https://t.me/kikaaad" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
              <Icon name="solar:help-bold-duotone" class="text-2xl"/>
              <p class="hidden md:block">Контакты</p>
            </a>
            <a href="https://status.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
              <Icon name="solar:info-square-bold-duotone" class="text-2xl"/>
              <p class="hidden md:block">Статус</p>
            </a>
            <a href="https://wiki.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
              <Icon name="solar:book-bold-duotone" class="text-2xl"/>
              <p class="hidden md:block">Вики</p>
            </a>
          </div>
        </div>

        <!--Ссылки шапки телефон-->
        <div class="bg-stone-950/25 border border-white/10 h-12 w-32 md:hidden flex items-center justify-center rounded-2xl text-white/75 gap-4 text-lg font-medium backdrop-blur-3xl">
          <a href="https://t.me/kikaaad" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
            <Icon name="solar:help-bold-duotone" class="text-2xl"/>
            <p class="hidden md:block">Контакты</p>
          </a>
          <a href="https://status.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
            <Icon name="solar:info-square-bold-duotone" class="text-2xl"/>
            <p class="hidden md:block">Статус</p>
          </a>
          <a href="https://wiki.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
            <Icon name="solar:book-bold-duotone" class="text-2xl"/>
            <p class="hidden md:block">Вики</p>
          </a>
        </div>

        <!--Правая часть шапки-->
        <div class="flex text-2xl gap-2">
          <!--Добавить бота к себе-->
          <div class="bg-stone-950/25 border border-white/10 h-12 md:h-16 w-12 md:w-16 flex items-center justify-center rounded-2xl backdrop-blur-3xl">
            <div class="flex justify-center items-center bg-white hover:bg-lime-400 duration-100 h-6 md:h-10 w-6 md:w-10 rounded-md text-4xl">
              <a href="https://discord.com/oauth2/authorize?client_id=873596380659191859" class="hover:rotate-360 duration-500">+</a>
            </div>
          </div>

          <!--Войти-->
          <div class="bg-stone-950/25 border border-white/10 h-16 w-32 md:flex hidden items-center justify-center rounded-2xl backdrop-blur-3xl cursor-not-allowed">
            <div class="flex justify-center items-center bg-white/25 h-12 w-28 rounded-lg">
              Войти
            </div>
          </div>
        </div>
      </header>
      <!--Изображение meow :3-->
      <div class="relative z-0 bottom-2">
        <img
          class="absolute w-full left-12 -rotate-4 opacity-80 [image-rendering:pixelated] blur-[.1px]"
          src="/meowdiscord.png"
        />
      </div>

      <!--Крутейшее название бота-->
      <div class="h-dvh flex pb-24 md:pb-8 pl-3 md:pl-12 lg:pl-0 text-white flex-col justify-end gap-1">
        <h1 class="text-2xl md:text-5xl lg:text-7xl w-200 font-bold z-1">smlly – бот для ваших <p class="text-red-200">мягеньких лапок :3</p></h1>
        <h2 class="w-72 md:text-lg lg:text-2xl md:w-200 text-white/50 font-medium">Модерируйте гильдии, просматривайте статистику своего профиля, зарабатывайте ирис-коины</h2>
      </div>
    </div>
  </NuxtLayout>
</template>