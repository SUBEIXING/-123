<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'

const props = defineProps<{
  isTyping?: boolean
  passwordVisible?: boolean
  hasPassword?: boolean
}>()

const mouseX = ref(0)
const mouseY = ref(0)
const isPurpleBlinking = ref(false)
const isBlackBlinking = ref(false)
const isLookingAtEachOther = ref(false)
const isPurplePeeking = ref(false)
const purpleRef = ref<HTMLElement | null>(null)
const blackRef = ref<HTMLElement | null>(null)
const yellowRef = ref<HTMLElement | null>(null)
const orangeRef = ref<HTMLElement | null>(null)

// 鼠标追踪
function onMouseMove(e: MouseEvent) {
  mouseX.value = e.clientX
  mouseY.value = e.clientY
}

onMounted(() => window.addEventListener('mousemove', onMouseMove))
onUnmounted(() => window.removeEventListener('mousemove', onMouseMove))

// 眨眼效果 - Purple
let purpleBlinkTimer: any = null
onMounted(() => {
  function schedulePurpleBlink() {
    const delay = Math.random() * 4000 + 3000
    purpleBlinkTimer = setTimeout(() => {
      isPurpleBlinking.value = true
      setTimeout(() => { isPurpleBlinking.value = false; schedulePurpleBlink() }, 150)
    }, delay)
  }
  schedulePurpleBlink()
})
onUnmounted(() => clearTimeout(purpleBlinkTimer))

// 眨眼效果 - Black
let blackBlinkTimer: any = null
onMounted(() => {
  function scheduleBlackBlink() {
    const delay = Math.random() * 4000 + 3000
    blackBlinkTimer = setTimeout(() => {
      isBlackBlinking.value = true
      setTimeout(() => { isBlackBlinking.value = false; scheduleBlackBlink() }, 150)
    }, delay)
  }
  scheduleBlackBlink()
})
onUnmounted(() => clearTimeout(blackBlinkTimer))

// 打字时互相看
watch(() => props.isTyping, (typing) => {
  if (typing) {
    isLookingAtEachOther.value = true
    setTimeout(() => { isLookingAtEachOther.value = false }, 800)
  } else {
    isLookingAtEachOther.value = false
  }
})

// 密码可见时 Purple 偷看
let peekTimer: any = null
function startPeeking() {
  peekTimer = setTimeout(() => {
    isPurplePeeking.value = true
    setTimeout(() => { isPurplePeeking.value = false; startPeeking() }, 800)
  }, Math.random() * 3000 + 2000)
}

watch([() => props.hasPassword, () => props.passwordVisible], ([hasPw, visible]) => {
  clearTimeout(peekTimer)
  if (hasPw && visible) {
    startPeeking()
  } else {
    isPurplePeeking.value = false
  }
})

onUnmounted(() => clearTimeout(peekTimer))

// 计算眼球看向位置
function calcLook(refEl: HTMLElement | null, maxDist: number) {
  if (!refEl) return { x: 0, y: 0, skew: 0 }
  const rect = refEl.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 3
  const dx = mouseX.value - cx
  const dy = mouseY.value - cy
  return {
    x: Math.max(-15, Math.min(15, dx / 20)),
    y: Math.max(-10, Math.min(10, dy / 30)),
    skew: Math.max(-6, Math.min(6, -dx / 120))
  }
}

const purpleLook = computed(() => calcLook(purpleRef.value, 15))
const blackLook = computed(() => calcLook(blackRef.value, 10))
const yellowLook = computed(() => calcLook(yellowRef.value, 10))
const orangeLook = computed(() => calcLook(orangeRef.value, 10))

// 密码可见时 Purple 和 Black 的反应
const typingIntense = computed(() => props.isTyping || (props.hasPassword && !props.passwordVisible))
const passwordShown = computed(() => props.hasPassword && props.passwordVisible)
</script>

<template>
  <div class="characters-stage">
    <!-- Purple 角色(后层) -->
    <div
      ref="purpleRef"
      class="character char-purple"
      :style="{
        height: typingIntense && !passwordShown ? '420px' : '380px',
        transform: passwordShown
          ? 'skewX(0deg)'
          : typingIntense
            ? `skewX(${purpleLook.skew - 12}deg) translateX(35px)`
            : `skewX(${purpleLook.skew}deg)`,
      }"
    >
      <div
        class="eyes-row"
        :style="{
          left: passwordShown ? '18px' : isLookingAtEachOther ? '52px' : `${42 + purpleLook.x}px`,
          top: passwordShown ? '32px' : isLookingAtEachOther ? '55px' : `${35 + purpleLook.y}px`,
        }"
      >
        <EyeBall
          :size="18" :pupil-size="7" eye-color="#fff" pupil-color="#2D2D2D"
          :is-blinking="isPurpleBlinking"
          :force-look-x="passwordShown ? (isPurplePeeking ? 4 : -4) : isLookingAtEachOther ? 3 : undefined"
          :force-look-y="passwordShown ? (isPurplePeeking ? 5 : -4) : isLookingAtEachOther ? 4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY"
        />
        <EyeBall
          :size="18" :pupil-size="7" eye-color="#fff" pupil-color="#2D2D2D"
          :is-blinking="isPurpleBlinking"
          :force-look-x="passwordShown ? (isPurplePeeking ? 4 : -4) : isLookingAtEachOther ? 3 : undefined"
          :force-look-y="passwordShown ? (isPurplePeeking ? 5 : -4) : isLookingAtEachOther ? 4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY"
        />
      </div>
    </div>

    <!-- Black 角色(中层) -->
    <div
      ref="blackRef"
      class="character char-black"
      :style="{
        transform: passwordShown
          ? 'skewX(0deg)'
          : isLookingAtEachOther
            ? `skewX(${blackLook.skew * 1.5 + 10}deg) translateX(18px)`
            : typingIntense
              ? `skewX(${blackLook.skew * 1.5}deg)`
              : `skewX(${blackLook.skew}deg)`,
      }"
    >
      <div
        class="eyes-row"
        :style="{
          left: passwordShown ? '8px' : isLookingAtEachOther ? '30px' : `${22 + blackLook.x}px`,
          top: passwordShown ? '26px' : isLookingAtEachOther ? '10px' : `${28 + blackLook.y}px`,
        }"
      >
        <EyeBall
          :size="16" :pupil-size="6" eye-color="#fff" pupil-color="#2D2D2D"
          :is-blinking="isBlackBlinking"
          :force-look-x="passwordShown ? -4 : isLookingAtEachOther ? 0 : undefined"
          :force-look-y="passwordShown ? -4 : isLookingAtEachOther ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY"
        />
        <EyeBall
          :size="16" :pupil-size="6" eye-color="#fff" pupil-color="#2D2D2D"
          :is-blinking="isBlackBlinking"
          :force-look-x="passwordShown ? -4 : isLookingAtEachOther ? 0 : undefined"
          :force-look-y="passwordShown ? -4 : isLookingAtEachOther ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY"
        />
      </div>
    </div>

    <!-- Orange 角色(前左) -->
    <div
      ref="orangeRef"
      class="character char-orange"
      :style="{
        transform: passwordShown ? 'skewX(0deg)' : `skewX(${orangeLook.skew}deg)`,
      }"
    >
      <div
        class="eyes-row"
        :style="{
          left: passwordShown ? '48px' : `${78 + orangeLook.x}px`,
          top: passwordShown ? '82px' : `${85 + orangeLook.y}px`,
        }"
      >
        <Pupil :size="12" pupil-color="#2D2D2D"
          :force-look-x="passwordShown ? -5 : undefined" :force-look-y="passwordShown ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY" :max-distance="5" />
        <Pupil :size="12" pupil-color="#2D2D2D"
          :force-look-x="passwordShown ? -5 : undefined" :force-look-y="passwordShown ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY" :max-distance="5" />
      </div>
    </div>

    <!-- Yellow 角色(前右) -->
    <div
      ref="yellowRef"
      class="character char-yellow"
      :style="{
        transform: passwordShown ? 'skewX(0deg)' : `skewX(${yellowLook.skew}deg)`,
      }"
    >
      <div
        class="eyes-row"
        :style="{
          left: passwordShown ? '18px' : `${48 + yellowLook.x}px`,
          top: passwordShown ? '32px' : `${36 + yellowLook.y}px`,
        }"
      >
        <Pupil :size="12" pupil-color="#2D2D2D"
          :force-look-x="passwordShown ? -5 : undefined" :force-look-y="passwordShown ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY" :max-distance="5" />
        <Pupil :size="12" pupil-color="#2D2D2D"
          :force-look-x="passwordShown ? -5 : undefined" :force-look-y="passwordShown ? -4 : undefined"
          :mouse-x="mouseX" :mouse-y="mouseY" :max-distance="5" />
      </div>
      <div
        class="char-mouth"
        :style="{
          left: passwordShown ? '8px' : `${36 + yellowLook.x}px`,
          top: passwordShown ? '84px' : `${84 + yellowLook.y}px`,
        }"
      />
    </div>
  </div>
</template>

<style scoped>
.characters-stage {
  position: relative;
  width: 500px;
  height: 360px;
  margin: 0 auto;
}
.character {
  position: absolute;
  bottom: 0;
  transition: all 0.7s ease-in-out;
  transform-origin: bottom center;
}
.char-purple {
  left: 60px;
  width: 150px;
  background: #6C3FF5;
  border-radius: 8px 8px 0 0;
  z-index: 1;
}
.char-black {
  left: 220px;
  width: 110px;
  height: 280px;
  background: #2D2D2D;
  border-radius: 8px 8px 0 0;
  z-index: 2;
}
.char-orange {
  left: 0px;
  width: 220px;
  height: 180px;
  background: #FF9B6B;
  border-radius: 110px 110px 0 0;
  z-index: 3;
}
.char-yellow {
  left: 290px;
  width: 130px;
  height: 210px;
  background: #E8D754;
  border-radius: 65px 65px 0 0;
  z-index: 4;
}
.eyes-row {
  position: absolute;
  display: flex;
  gap: 20px;
  transition: all 0.7s ease-in-out;
}
.char-black .eyes-row { gap: 16px; }
.char-orange .eyes-row { gap: 28px; }
.char-yellow .eyes-row { gap: 18px; }
.char-mouth {
  position: absolute;
  width: 70px;
  height: 4px;
  background: #2D2D2D;
  border-radius: 2px;
  transition: all 0.2s ease-out;
}
</style>
