<script setup lang="ts">
import { ref, computed } from 'vue'

const props = withDefaults(defineProps<{
  size?: number
  maxDistance?: number
  pupilColor?: string
  forceLookX?: number
  forceLookY?: number
  mouseX: number
  mouseY: number
}>(), {
  size: 12,
  maxDistance: 5,
  pupilColor: '#2D2D2D'
})

const pupilRef = ref<HTMLElement | null>(null)

const pos = computed(() => {
  if (props.forceLookX !== undefined && props.forceLookY !== undefined) {
    return { x: props.forceLookX, y: props.forceLookY }
  }
  if (!pupilRef.value) return { x: 0, y: 0 }
  const rect = pupilRef.value.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 2
  const dx = props.mouseX - cx
  const dy = props.mouseY - cy
  const dist = Math.min(Math.sqrt(dx * dx + dy * dy), props.maxDistance)
  const angle = Math.atan2(dy, dx)
  return {
    x: Math.cos(angle) * dist,
    y: Math.sin(angle) * dist
  }
})
</script>

<template>
  <div
    ref="pupilRef"
    class="pupil-dot"
    :style="{
      width: size + 'px',
      height: size + 'px',
      backgroundColor: pupilColor,
      transform: `translate(${pos.x}px, ${pos.y}px)`,
    }"
  />
</template>

<style scoped>
.pupil-dot {
  border-radius: 50%;
  transition: transform 0.1s ease-out;
}
</style>
