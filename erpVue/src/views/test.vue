<template>
<div>
    <h1>这是一个测试页面</h1>
    <button @click="clickHandler">测试按钮</button>
    <p>{{ data }}</p>
</div>
</template>
<script setup>
import { ref } from 'vue';

const data = ref();



function clickHandler() {
    data.value = '按钮被点击了！';  
}

</script>
<style scoped>
</style>