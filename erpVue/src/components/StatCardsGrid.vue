<template>
  <section class="stats-grid">
    <div
      v-for="(card, idx) in cards"
      :key="card.key"
      :style="{ animationDelay: idx * 0.1 + 's' }"
    >
      <StatCard
        :icon="card.icon"
        :label="card.label"
        :value="card.value"
        :unit="card.unit"
        :gradient="card.gradient"
        :color="card.color"
      />
    </div>
  </section>
</template>

<script setup>
import StatCard from './StatCard.vue'

defineProps({
  cards: {
    type: Array,
    required: true,
  },
})
</script>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stats-grid > div {
  animation: fadeUp 0.5s ease both;
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
