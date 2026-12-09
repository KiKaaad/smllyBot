<template>
  <div class="h-screen w-full bg-stone-950 lg:px-16 font-semibold">
    <main>
      <div class="fixed z-2 inset-x-0 h-1/7 bottom-0 md:top-0 md:bottom-auto md:mask-[linear-gradient(to_top,transparent,black_75%)] backdrop-blur-3xl mask-[linear-gradient(to_bottom,transparent,black_75%)]"></div>
      <header class="fixed bottom-4 md:bottom-auto left-0 z-100 flex justify-around md:justify-between md:px-16 gap-2 w-full px-2 md:top-4">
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
          <a href="https://t.me/kikaaad" class="hover:text-lime-400 duration-100 flex gap-2 items-center flex-col">
            <Icon name="solar:help-bold-duotone" class="text-2xl"/>
          </a>
          <a href="https://status.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
            <Icon name="solar:info-square-bold-duotone" class="text-2xl"/>
          </a>
          <a href="https://wiki.smlly.cc" class="hover:text-lime-400 duration-100 flex gap-2 items-center">
            <Icon name="solar:book-bold-duotone" class="text-2xl"/>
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
            <div class="flex justify-center items-center bg-white/25 h-10 w-26 rounded-lg text-lg">
              Войти
            </div>
          </div>
        </div>
      </header>
      <slot />
    </main>
  </div>

  <footer class="h-60 bg-stone-950 md:px-16 md:py-8 pt-4 text-stone-950">
    <div class="w-full h-full bg-lime-500 rounded-t-4xl md:rounded-4xl">
      <div class="p-10 items-center grid gap-2 en-serif justify-center md:justify-start">
        <div class="flex gap-3 items-center justify-center md:justify-start">
          <div class="text-stone-950 hidden md:block">
            <svg width="23" height="27" viewBox="0 0 23 27" fill="none" xmlns="http://www.w3.org/2000/svg" class="h-10 w-10">
              <path d="M21.5674 9.95199C22.1434 11.392 22.4314 12.96 22.4314 14.624C22.4314 16.256 22.1434 17.824 21.5674 19.264C21.0234 20.672 20.2554 21.92 19.2634 22.88C18.2714 23.904 17.0874 24.704 15.7434 25.28C14.3354 25.824 12.8634 26.112 11.2314 26.112C9.63138 26.112 8.12738 25.824 6.71938 25.28C5.40738 24.768 4.22338 23.968 3.16738 22.912C2.14338 21.888 1.37538 20.672 0.863375 19.264C0.287375 17.824 -0.000624955 16.256 -0.000624955 14.624C-0.000624955 12.96 0.287375 11.392 0.863375 9.95199C0.991375 9.59999 1.15138 9.24799 1.31138 8.89599C1.31138 8.19199 1.18338 7.48799 1.08738 6.81599C0.767375 4.67199 0.735375 2.52799 0.703375 0.383991C2.84738 0.959991 4.92738 1.79199 6.87938 2.84799C7.23138 3.03999 7.55138 3.35999 7.93538 3.51999C8.95938 3.23199 10.0794 3.07199 11.2314 3.07199C12.3514 3.07199 13.3754 3.23199 14.3674 3.48799C16.4154 2.14399 18.4954 0.76799 20.8314 -9.53674e-06C21.4074 2.11199 21.2794 4.31999 21.1194 6.49599C21.0874 7.13599 20.9274 7.74399 20.8314 8.38399C21.1194 8.86399 21.3754 9.40799 21.5674 9.95199ZM18.4314 5.53599C18.4954 4.99199 18.5274 4.44799 18.5914 3.90399C18.1114 4.12799 17.5994 4.35199 17.1514 4.63999C17.5994 4.92799 18.0474 5.21599 18.4314 5.53599ZM3.35938 4.06399C3.35938 4.73599 3.35938 5.40799 3.32738 6.04799C3.90338 5.63199 4.41538 5.15199 4.92738 4.67199L3.35938 4.06399ZM20.1914 7.39199C20.2234 7.39199 20.2234 7.35999 20.2234 7.32799L20.0634 7.23199C20.1274 7.29599 20.1594 7.35999 20.1914 7.39199ZM14.5594 17.984C15.3914 17.152 15.7754 16 15.7754 14.432C15.7754 13.024 15.3914 11.904 14.5594 11.072H14.5274C13.7274 10.208 12.6714 9.79199 11.2634 9.79199C9.79138 9.79199 8.67138 10.208 7.87138 11.072H7.83938C6.97538 11.968 6.55938 13.024 6.55938 14.496C6.55938 15.808 6.94338 16.928 7.80737 17.952C8.60738 18.784 9.72738 19.2 11.1994 19.2C12.7034 19.2 13.7594 18.816 14.5274 17.984H14.5594Z" fill="currentColor"/>
            </svg>
          </div>
          <p class="text-4xl">smlly, Nocm</p>
        </div>
        <div class="h-1 w-50 bg-black/20 rounded-full md:w-62"></div>
        <div class="flex justify-center md:justify-start">
         <p class="text-2xl justify-center md:justify-start">© 2024 | 
            <a href="https://t.me/kikaaad" class="hover:text-indigo-500">kikaaad</a>
        </p>
        </div>
      </div>
      <div>

      </div>
    </div>
  </footer>
</template>