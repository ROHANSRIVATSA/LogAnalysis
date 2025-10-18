<template>
  <div id="app">
    <LogUpload />
  </div>
</template>

<script>
import LogUpload from './components/LogUpload.vue';

export default {
  name: 'App',
  components: {
    LogUpload,
  },
};
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 60px;
}
</style>
