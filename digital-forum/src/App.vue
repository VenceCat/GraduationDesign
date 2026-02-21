<template>
  <div id="app">
    <NavBar v-if="!isAdmin" />
    <main class="main-content" :class="{ 'no-nav': isAdmin }">
      <router-view />
    </main>
    <FooterBar v-if="!isAdmin" />
  </div>
</template>

<script>
import NavBar from '@/components/common/NavBar.vue'
import FooterBar from '@/components/common/FooterBar.vue'

export default {
  name: 'App',
  components: { NavBar, FooterBar },
  computed: {
    isAdmin() { return this.$route.path.startsWith('/admin') }
  }
}
</script>

<style>
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.main-content {
  flex: 1;
  padding-top: 80px;
}
.main-content.no-nav {
  padding-top: 0;
}
</style>