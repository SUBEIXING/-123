<script setup lang="ts">
import { ref, provide, readonly } from 'vue'

const props = withDefaults(defineProps<{
  totalSteps: number
  initialStep?: number
  backButtonText?: string
  nextButtonText?: string
  completeButtonText?: string
}>(), {
  initialStep: 1,
  backButtonText: '上一步',
  nextButtonText: '下一步',
  completeButtonText: '完成'
})

const emit = defineEmits<{
  'step-change': [step: number]
  'complete': []
}>()

const currentStep = ref(props.initialStep)
const direction = ref(1) // 1=forward, -1=backward

// 暴露给子 Step 的总步骤数
provide('stepperCurrentStep', currentStep)
provide('stepperDirection', direction)

function goBack() {
  if (currentStep.value > 1) {
    direction.value = -1
    currentStep.value--
    emit('step-change', currentStep.value)
  }
}

function goNext() {
  if (currentStep.value < totalSteps.value) {
    direction.value = 1
    currentStep.value++
    emit('step-change', currentStep.value)
  } else {
    emit('complete')
  }
}

function goToStep(step: number) {
  direction.value = step > currentStep.value ? 1 : -1
  currentStep.value = step
  emit('step-change', step)
}

defineExpose({ goToStep, goNext, goBack })
</script>

<template>
  <div class="stepper">
    <!-- 步骤指示器 -->
    <div class="step-indicators">
      <template v-for="i in totalSteps" :key="i">
        <div
          class="step-dot"
          :class="{ active: i === currentStep, done: i < currentStep }"
          @click="goToStep(i)"
        >
          <div class="dot-inner">
            <svg v-if="i < currentStep" class="check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span v-else class="num">{{ i }}</span>
          </div>
        </div>
        <div v-if="i < totalSteps" class="step-line" :class="{ filled: i < currentStep }">
          <span class="line-fill" :style="{ width: i < currentStep ? '100%' : '0%' }" />
        </div>
      </template>
    </div>

    <!-- 步骤内容 -->
    <div class="step-body">
      <Transition :name="direction === 1 ? 'slide-left' : 'slide-right'" mode="out-in">
        <div :key="currentStep" class="step-content">
          <slot :name="'step-' + currentStep" />
        </div>
      </Transition>
    </div>

    <!-- 按钮栏 -->
    <div class="step-footer" :class="{ single: currentStep === 1 }">
      <button v-if="currentStep > 1" class="btn-back" @click="goBack">
        {{ backButtonText }}
      </button>
      <button class="btn-next" @click="goNext">
        {{ currentStep === totalSteps ? completeButtonText : nextButtonText }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.stepper {
  width: 100%;
  max-width: 420px;
  margin: 0 auto;
}

/* 步骤指示器 */
.step-indicators {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0;
  margin-bottom: 32px;
}

.step-dot {
  cursor: pointer;
  flex-shrink: 0;
}

.dot-inner {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  transition: all 0.35s ease;
  background: #E4E4ED;
  color: #A1A1AA;
}

.step-dot.active .dot-inner {
  background: linear-gradient(135deg, #7C6FF7, #9B8FFF);
  color: #fff;
  box-shadow: 0 0 0 4px rgba(124,111,247,0.15);
  transform: scale(1.1);
}

.step-dot.done .dot-inner {
  background: #7C6FF7;
  color: #fff;
}

.check {
  width: 16px;
  height: 16px;
}

.step-line {
  flex: 1;
  height: 3px;
  background: #E4E4ED;
  border-radius: 2px;
  margin: 0 6px;
  position: relative;
  overflow: hidden;
}

.line-fill {
  position: absolute;
  inset: 0;
  background: #7C6FF7;
  border-radius: 2px;
  transition: width 0.4s ease;
}

/* 步骤内容 */
.step-body {
  position: relative;
  overflow: hidden;
  min-height: 200px;
}

.step-content {
  padding: 0 4px;
}

/* 过渡动画 */
.slide-left-enter-active,
.slide-right-enter-active {
  transition: all 0.35s ease-out;
}

.slide-left-leave-active,
.slide-right-leave-active {
  transition: all 0.25s ease-in;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(40px);
}

.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-40px);
}

.slide-right-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

/* 按钮 */
.step-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 32px;
  gap: 12px;
}

.step-footer.single {
  justify-content: flex-end;
}

.btn-back {
  padding: 10px 24px;
  border-radius: 10px;
  border: 1.5px solid #E4E4ED;
  background: #fff;
  color: #5A6070;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-back:hover {
  border-color: #7C6FF7;
  color: #7C6FF7;
}

.btn-next {
  padding: 10px 28px;
  border-radius: 10px;
  border: none;
  background: linear-gradient(135deg, #7C6FF7, #9B8FFF);
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 2px 12px rgba(124,111,247,0.25);
}

.btn-next:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(124,111,247,0.35);
}
</style>
