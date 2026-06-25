<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'

interface ThemeToggleProps {
  className?: string
}

const props = withDefaults(defineProps<ThemeToggleProps>(), {
  className: ''
})

const emit = defineEmits<{
  (e: 'themeChange', value: boolean): void
}>()

const isDark = ref(false)

function toggle() {
  isDark.value = !isDark.value
  document.documentElement.setAttribute('data-theme', isDark.value ? 'dark' : '')
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
  emit('themeChange', isDark.value)
}

onMounted(() => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme === 'dark') {
    isDark.value = true
    document.documentElement.setAttribute('data-theme', 'dark')
  }
})
</script>

<template>
  <div
    :class="[
      'flex w-16 h-8 p-1 rounded-full cursor-pointer transition-all duration-300',
      isDark
        ? 'bg-zinc-950 border border-zinc-800'
        : 'bg-white border border-zinc-200',
      props.className
    ]"
    @click="toggle"
    role="button"
    tabindex="0"
  >
    <div class="flex justify-between items-center w-full">
      <div
        :class="[
          'flex justify-center items-center w-6 h-6 rounded-full transition-transform duration-300',
          isDark
            ? 'translate-x-0 bg-zinc-800'
            : 'translate-x-8 bg-gray-200'
        ]"
      >
        <svg v-if="isDark" viewBox="0 0 24 24" fill="none" class="w-4 h-4 text-white" stroke-width="1.5" stroke="currentColor">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <svg v-else viewBox="0 0 24 24" fill="none" class="w-4 h-4 text-gray-700" stroke-width="1.5" stroke="currentColor">
          <circle cx="12" cy="12" r="5" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
      <div
        :class="[
          'flex justify-center items-center w-6 h-6 rounded-full transition-transform duration-300',
          isDark
            ? 'bg-transparent'
            : '-translate-x-8'
        ]"
      >
        <svg v-if="isDark" viewBox="0 0 24 24" fill="none" class="w-4 h-4 text-gray-500" stroke-width="1.5" stroke="currentColor">
          <circle cx="12" cy="12" r="5" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <svg v-else viewBox="0 0 24 24" fill="none" class="w-4 h-4 text-black" stroke-width="1.5" stroke="currentColor">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
    </div>
  </div>
</template>
