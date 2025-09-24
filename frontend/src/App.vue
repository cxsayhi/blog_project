<template>
  <div id="app">
    <main>
      <router-view/>
    </main>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
#app { font-family: sans-serif; }
.main-nav {
  display: flex;
  gap: 1rem;
  background: #f5f5f5;
  padding: 0.5rem 1rem;
}
.main-nav .logo { font-weight: bold; }
main { padding: 1rem; }
</style>
