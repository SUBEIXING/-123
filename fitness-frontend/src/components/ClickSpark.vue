<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const props = withDefaults(defineProps<{
  sparkColor?: string
  sparkSize?: number
  sparkRadius?: number
  sparkCount?: number
  duration?: number
  easing?: string
  extraScale?: number
}>(), {
  sparkColor: '#7C6FF7',
  sparkSize: 10,
  sparkRadius: 20,
  sparkCount: 8,
  duration: 500,
  easing: 'ease-out',
  extraScale: 1.0
})

const canvasRef = ref<HTMLCanvasElement | null>(null)
const sparksRef: { x: number; y: number; angle: number; startTime: number }[] = []
let animationId = 0

function easeFunc(t: number): number {
  switch (props.easing) {
    case 'linear': return t
    case 'ease-in': return t * t
    case 'ease-in-out': return t < 0.5 ? 2 * t * t : -1 + (4 - 2 * t) * t
    default: return t * (2 - t) // ease-out
  }
}

let resizeObserver: ResizeObserver | null = null

function resizeCanvas() {
  const canvas = canvasRef.value
  if (!canvas) return
  const parent = canvas.parentElement
  if (!parent) return
  const { width, height } = parent.getBoundingClientRect()
  if (canvas.width !== width || canvas.height !== height) {
    canvas.width = width
    canvas.height = height
  }
}

onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return

  resizeCanvas()
  resizeObserver = new ResizeObserver(() => resizeCanvas())
  if (canvas.parentElement) resizeObserver.observe(canvas.parentElement)

  const ctx = canvas.getContext('2d')!
  let startTime = performance.now()

  function draw(timestamp: number) {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    const elapsed = timestamp - startTime

    for (let i = sparksRef.length - 1; i >= 0; i--) {
      const spark = sparksRef[i]
      const sparkElapsed = timestamp - spark.startTime
      if (sparkElapsed >= props.duration) {
        sparksRef.splice(i, 1)
        continue
      }

      const progress = sparkElapsed / props.duration
      const eased = easeFunc(progress)
      const distance = eased * props.sparkRadius * props.extraScale
      const lineLength = props.sparkSize * (1 - eased)

      const x1 = spark.x + distance * Math.cos(spark.angle)
      const y1 = spark.y + distance * Math.sin(spark.angle)
      const x2 = spark.x + (distance + lineLength) * Math.cos(spark.angle)
      const y2 = spark.y + (distance + lineLength) * Math.sin(spark.angle)

      ctx.strokeStyle = props.sparkColor
      ctx.lineWidth = 2 * (1 - progress)
      ctx.beginPath()
      ctx.moveTo(x1, y1)
      ctx.lineTo(x2, y2)
      ctx.stroke()
    }

    startTime = timestamp
    animationId = requestAnimationFrame(draw)
  }

  animationId = requestAnimationFrame(draw)
})

onUnmounted(() => {
  cancelAnimationFrame(animationId)
  resizeObserver?.disconnect()
})

// 关键：用 window 捕获全局点击，Canvas 覆盖全屏，pointer-events: none 不阻挡交互
function handleClick(e: MouseEvent) {
  sparksRef.push(...Array.from({ length: props.sparkCount }, (_, i) => ({
    x: e.clientX,
    y: e.clientY,
    angle: (2 * Math.PI * i) / props.sparkCount,
    startTime: performance.now()
  })))
}

onMounted(() => window.addEventListener('click', handleClick))
onUnmounted(() => window.removeEventListener('click', handleClick))
</script>

<template>
  <canvas
    ref="canvasRef"
    style="
      position: fixed;
      top: 0;
      left: 0;
      width: 100vw;
      height: 100vh;
      pointer-events: none;
      z-index: 9999;
    "
  />
</template>
