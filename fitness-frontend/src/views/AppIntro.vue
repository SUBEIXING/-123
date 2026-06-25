<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// ============ 滚动导航 ============
const navScrolled = ref(false)
const activeSection = ref('hero')

function onScroll() {
  navScrolled.value = window.scrollY > 80
  const sections = document.querySelectorAll('section[id]')
  const scrollPos = window.scrollY + 120
  sections.forEach((s: any) => {
    if (s.offsetTop <= scrollPos && s.offsetTop + s.offsetHeight > scrollPos) {
      activeSection.value = s.id
    }
  })
}

// ============ 数字递增 ============
const statsAnimated = ref(false)
const stats = ref([
  { value: 0, target: 50000, suffix: '+', label: '活跃用户', icon: 'users' },
  { value: 0, target: 1200, suffix: '+', label: '训练视频', icon: 'video' },
  { value: 0, target: 200, suffix: '+', label: '认证教练', icon: 'coach' },
  { value: 0, target: 98, suffix: '%', label: '用户好评', icon: 'star' },
])

function animateStats() {
  const duration = 2200
  const steps = 50
  const interval = duration / steps
  const increments = stats.value.map(s => s.target / steps)
  let step = 0
  const timer = setInterval(() => {
    step++
    stats.value.forEach((s, i) => {
      s.value = Math.min(Math.round(increments[i] * step), s.target)
    })
    if (step >= steps) {
      clearInterval(timer)
      stats.value.forEach((s, i) => { s.value = s.target })
    }
  }, interval)
}

// ============ Canvas 粒子背景 ============
let animId = 0
function initParticles() {
  const canvas = document.getElementById('particle-canvas') as HTMLCanvasElement
  if (!canvas) return
  const ctx = canvas.getContext('2d')!
  canvas.width = canvas.offsetWidth
  canvas.height = canvas.offsetHeight

  const particles: any[] = []
  const max = 60

  for (let i = 0; i < max; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      r: Math.random() * 2 + 0.5,
      vx: (Math.random() - 0.5) * 0.4,
      vy: (Math.random() - 0.5) * 0.4,
      alpha: Math.random() * 0.5 + 0.2,
    })
  }

  function draw() {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    particles.forEach((p, i) => {
      p.x += p.vx
      p.y += p.vy
      if (p.x < 0 || p.x > canvas.width) p.vx *= -1
      if (p.y < 0 || p.y > canvas.height) p.vy *= -1

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = `rgba(139, 92, 246, ${p.alpha})`
      ctx.fill()

      // 连线
      for (let j = i + 1; j < particles.length; j++) {
        const dx = p.x - particles[j].x
        const dy = p.y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 100) {
          ctx.beginPath()
          ctx.moveTo(p.x, p.y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = `rgba(139, 92, 246, ${0.06 * (1 - dist / 100)})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    })
    animId = requestAnimationFrame(draw)
  }
  draw()
}

// ============ 视频切换 ============
const currentVideo = ref(0)
const videos = [
  {
    src: 'https://www.w3schools.com/html/mov_bbb.mp4',
    title: '训练动作演示 — 深蹲标准教学',
    label: '深蹲 · 标准动作',
    color: '#818CF8',
  },
  {
    src: 'https://filesamples.com/samples/video/mp4/sample_640x360.mp4',
    title: '训练动作演示 — 卧推标准教学',
    label: '卧推 · 标准动作',
    color: '#F472B6',
  },
  {
    src: 'https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4',
    title: '训练动作演示 — 硬拉标准教学',
    label: '硬拉 · 标准动作',
    color: '#FBBF24',
  },
]

function switchVideo(i: number) {
  currentVideo.value = i
}

// ============ 评价轮播 ============
const testimonials = [
  { name: '张先生', role: '健身爱好者', text: '使用GYM PRO三个月，体重减了12公斤，体能大幅提升。AI训练计划非常科学，强烈推荐！', avatar: 'Z' },
  { name: '李女士', role: '瑜伽教练', text: '作为专业教练，我推荐我的学员都使用这个平台。动作库非常全面，饮食指导也很专业。', avatar: 'L' },
  { name: '王同学', role: '大学生', text: '宿舍就能跟着视频训练，太方便了！社交功能让我认识了几个一起健身的朋友，互相监督效果很好。', avatar: 'W' },
]
const activeTestimonial = ref(0)
let testimonialTimer: any = null

function startTestimonialAuto() {
  testimonialTimer = setInterval(() => {
    activeTestimonial.value = (activeTestimonial.value + 1) % testimonials.length
  }, 4000)
}

// ============ 功能列表 ============
const features = [
  { icon: 'plan', title: '智能训练计划', desc: 'AI算法根据体能和目标生成个性化训练方案，每一次训练都更高效。', color: '#6366F1' },
  { icon: 'diet', title: '专业饮食指导', desc: '科学搭配每日营养摄入，定制化膳食方案，让健康饮食变得简单易行。', color: '#16A34A' },
  { icon: 'video', title: '动作视频库', desc: '海量高清训练动作视频，多角度分解演示，轻松掌握每个动作的要领。', color: '#F59E0B' },
  { icon: 'data', title: '数据追踪分析', desc: '实时记录训练数据，可视化展示进步轨迹，用数据驱动每一次突破。', color: '#EC4899' },
  { icon: 'coach', title: '教练在线指导', desc: '认证教练一对一在线指导，解答训练疑惑，纠正动作姿势，加速成长。', color: '#8B5CF6' },
  { icon: 'social', title: '健身社交圈子', desc: '结识志同道合的健身伙伴，分享训练心得，互相激励，让健身不再孤单。', color: '#06B6D4' },
]

const exercises = [
  { name: '深蹲', icon: '🏋️', color: '#6366F1' },
  { name: '卧推', icon: '💪', color: '#EC4899' },
  { name: '硬拉', icon: '🏃', color: '#F59E0B' },
  { name: '引体向上', icon: '🎯', color: '#16A34A' },
  { name: '俯卧撑', icon: '🔥', color: '#EF4444' },
  { name: '平板支撑', icon: '⏱️', color: '#8B5CF6' },
  { name: '箭步蹲', icon: '🦵', color: '#06B6D4' },
  { name: '二头弯举', icon: '🤸', color: '#F97316' },
]

const steps = [
  { step: '01', title: '创建账户', desc: '填写信息，30秒完成注册', icon: 'user' },
  { step: '02', title: '设定目标', desc: '选择健身目标与训练偏好', icon: 'target' },
  { step: '03', title: '获取计划', desc: 'AI智能生成专属训练方案', icon: 'ai' },
  { step: '04', title: '开始训练', desc: '跟着视频指导开启健身之旅', icon: 'play' },
]

const plans = [
  { name: '免费版', price: '0', unit: '元/月', features: ['基础训练计划', '10个动作视频', '数据记录', '社区交流'], popular: false, color: '#6366F1' },
  { name: 'Pro版', price: '29', unit: '元/月', features: ['AI智能训练计划', '全部动作视频', '详细数据分析', '饮食指导', '教练咨询'], popular: true, color: '#8B5CF6' },
  { name: '教练版', price: '99', unit: '元/月', features: ['Pro全部功能', '一对一教练指导', '定制饮食方案', '实时在线指导', '优先客服支持'], popular: false, color: '#16A34A' },
]

// ============ 生命周期 ============
let observer: IntersectionObserver | null = null

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  nextTick(() => initParticles())

  observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting && !statsAnimated.value) {
        statsAnimated.value = true
        animateStats()
        observer?.unobserve(entry.target)
      }
    })
  }, { threshold: 0.3 })
  const el = document.querySelector('#stats')
  if (el) observer.observe(el)

  startTestimonialAuto()
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
  cancelAnimationFrame(animId)
  observer?.disconnect()
  clearInterval(testimonialTimer)
})

function scrollTo(id: string) {
  const el = document.getElementById(id)
  if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

const goLogin = () => router.push('/login')
const goRegister = () => router.push('/register')
</script>

<template>
  <div class="app-intro">
    <!-- ========== 导航栏 ========== -->
    <nav class="top-nav" :class="{ scrolled: navScrolled }">
      <div class="nav-inner">
        <div class="nav-brand">
          <svg viewBox="0 0 32 32" fill="none" class="nav-logo-icon">
            <rect width="32" height="32" rx="10" fill="url(#nl)"/>
            <path d="M10 19C10 19 12 23 16 23C20 23 22 19 22 19" stroke="white" stroke-width="2" stroke-linecap="round"/>
            <path d="M13 14V12C13 10.34 14.34 9 16 9C17.66 9 19 10.34 19 12V14" stroke="white" stroke-width="2" stroke-linecap="round"/>
            <defs><linearGradient id="nl" x1="0" y1="0" x2="32" y2="32"><stop stop-color="#6366F1"/><stop offset="1" stop-color="#8B5CF6"/></linearGradient></defs>
          </svg>
          <span>GYM PRO</span>
        </div>
        <div class="nav-links">
          <a :class="{ active: activeSection === 'features' }" @click="scrollTo('features')">功能</a>
          <a :class="{ active: activeSection === 'video' }" @click="scrollTo('video')">视频</a>
          <a :class="{ active: activeSection === 'plans' }" @click="scrollTo('plans')">套餐</a>
          <a :class="{ active: activeSection === 'steps' }" @click="scrollTo('steps')">流程</a>
        </div>
        <div class="nav-actions">
          <button class="nav-btn-outline" @click="goLogin">登录</button>
          <button class="nav-btn-solid" @click="goRegister">免费注册</button>
        </div>
      </div>
    </nav>

    <!-- ========== Hero ========== -->
    <section id="hero" class="hero-section">
      <canvas id="particle-canvas" class="particle-canvas"></canvas>
      <div class="hero-bg-orb"></div>

      <div class="hero-content">
        <div class="hero-badge">
          <span class="badge-dot"></span>
          GYM PRO 正式发布 · 限时免费体验
        </div>

        <h1 class="hero-title">
          <span class="title-main">自律给我自由</span>
          <span class="title-sub">
            <span class="title-char">专</span><span class="title-char">业</span><span class="title-char">健</span><span class="title-char">身</span><span class="title-char">管</span><span class="title-char">理</span><span class="title-char">，</span><span class="title-char">从</span><span class="title-char">这</span><span class="title-char">里</span><span class="title-char">开</span><span class="title-char">始</span>
          </span>
        </h1>

        <p class="hero-desc">
          融合<span class="highlight">AI智能算法</span>与<span class="highlight">专业训练体系</span>，为你打造专属健身方案。
        </p>

        <div class="hero-cta">
          <button class="cta-primary" @click="goRegister">
            立即开始
            <svg viewBox="0 0 20 20" fill="none"><path d="M4 10H16M16 10L11 5M16 10L11 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
          </button>
          <button class="cta-secondary" @click="scrollTo('video')">
            <svg viewBox="0 0 20 20" fill="none" class="play-icon"><circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/><path d="M8 7L13 10L8 13V7Z" fill="currentColor"/></svg>
            观看演示
          </button>
        </div>

        <!-- 浮动app卡片 -->
        <div class="floating-cards">
          <div class="float-card fc-1">
            <div class="fc-icon">🔥</div>
            <div class="fc-info"><b>856</b> kcal</div>
          </div>
          <div class="float-card fc-2">
            <div class="fc-icon">⏱️</div>
            <div class="fc-info"><b>45</b> 分钟</div>
          </div>
          <div class="float-card fc-3">
            <div class="fc-icon">💪</div>
            <div class="fc-info"><b>12</b> 组完成</div>
          </div>
        </div>
      </div>

      <div class="scroll-indicator" @click="scrollTo('stats')">
        <div class="scroll-mouse"><div class="scroll-wheel"></div></div>
        <span>向下探索</span>
      </div>
    </section>

    <!-- ========== Stats ========== -->
    <section id="stats" class="stats-section">
      <div class="section-container">
        <div class="stats-grid">
          <div class="stat-card" v-for="s in stats" :key="s.label">
            <div class="stat-ring">
              <svg viewBox="0 0 100 100">
                <circle cx="50" cy="50" r="42" fill="none" stroke="#F0EEF8" stroke-width="4"/>
                <circle cx="50" cy="50" r="42" fill="none" stroke="url(#ringGrad)" stroke-width="4"
                  stroke-linecap="round" :stroke-dasharray="264" :stroke-dashoffset="264 - 264 * (s.value / s.target)"
                  transform="rotate(-90 50 50)" style="transition: stroke-dashoffset 2.2s ease-out"/>
              </svg>
              <div class="stat-value-inner">
                <span class="s-number">{{ s.value.toLocaleString() }}</span>
                <span class="s-suffix">{{ s.suffix }}</span>
              </div>
            </div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
          <defs>
            <linearGradient id="ringGrad" x1="0" y1="0" x2="1" y2="1">
              <stop stop-color="#6366F1"/><stop offset="1" stop-color="#8B5CF6"/>
            </linearGradient>
          </defs>
        </div>
      </div>
    </section>

    <!-- ========== Features ========== -->
    <section id="features" class="features-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">核心功能</span>
          <h2>全方位健身体验</h2>
          <p>六大核心功能，覆盖你健身旅程的每一个环节</p>
        </div>
        <div class="features-grid">
          <div class="feature-card" v-for="f in features" :key="f.title" :style="{ '--accent': f.color }">
            <div class="feature-icon" :style="{ background: f.color + '14', color: f.color }">
              <svg v-if="f.icon==='plan'" viewBox="0 0 28 28" fill="none"><rect x="3" y="4" width="22" height="20" rx="3" stroke="currentColor" stroke-width="1.8"/><path d="M9 11H19M9 16H16M9 21H19" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>
              <svg v-else-if="f.icon==='diet'" viewBox="0 0 28 28" fill="none"><circle cx="14" cy="14" r="10" stroke="currentColor" stroke-width="1.8"/><path d="M14 8V20M8 14H20" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/><circle cx="14" cy="14" r="4" stroke="currentColor" stroke-width="1.8"/></svg>
              <svg v-else-if="f.icon==='video'" viewBox="0 0 28 28" fill="none"><rect x="3" y="6" width="22" height="16" rx="3" stroke="currentColor" stroke-width="1.8"/><path d="M12 11L18 14L12 17V11Z" fill="currentColor"/></svg>
              <svg v-else-if="f.icon==='data'" viewBox="0 0 28 28" fill="none"><rect x="4" y="16" width="4" height="8" rx="1" fill="currentColor"/><rect x="12" y="10" width="4" height="14" rx="1" fill="currentColor"/><rect x="20" y="4" width="4" height="20" rx="1" fill="currentColor"/></svg>
              <svg v-else-if="f.icon==='coach'" viewBox="0 0 28 28" fill="none"><circle cx="14" cy="9" r="5" stroke="currentColor" stroke-width="1.8"/><path d="M5 24C5 19.6 9 16 14 16C19 16 23 19.6 23 24" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>
              <svg v-else viewBox="0 0 28 28" fill="none"><circle cx="10" cy="10" r="4" stroke="currentColor" stroke-width="1.8"/><circle cx="18" cy="10" r="4" stroke="currentColor" stroke-width="1.8"/><circle cx="14" cy="20" r="4" stroke="currentColor" stroke-width="1.8"/><path d="M12.5 13L15.5 17M15.5 13L12.5 17" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>
            </div>
            <h3>{{ f.title }}</h3>
            <p>{{ f.desc }}</p>
            <div class="feature-hover-line"></div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== Video ========== -->
    <section id="video" class="video-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">训练视频</span>
          <h2>专业动作演示</h2>
          <p>MIT OCW 认证训练课程，标准动作一学就会</p>
        </div>
        <div class="video-showcase">
          <div class="video-frame">
            <video :src="videos[currentVideo].src" controls preload="metadata" class="main-video"
              :key="currentVideo" :style="{ '--vid-color': videos[currentVideo].color }"></video>
            <div class="video-frame-label">{{ videos[currentVideo].title }}</div>
          </div>
          <div class="video-thumbnails">
            <div v-for="(v, i) in videos" :key="i"
              class="video-thumb" :class="{ active: currentVideo === i }"
              :style="{ '--vid-bg': v.color }" @click="switchVideo(i)">
              <div class="thumb-icon">▶</div>
              <span>{{ v.label }}</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== Exercises ========== -->
    <section id="exercises" class="exercises-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">动作库</span>
          <h2>丰富的训练动作库</h2>
          <p>涵盖全身各大肌群，专业视频分解演示</p>
        </div>
        <div class="exercises-grid">
          <div class="exercise-card" v-for="ex in exercises" :key="ex.name" :style="{ '--accent': ex.color }">
            <div class="exercise-icon-wrap" :style="{ background: ex.color + '14' }">
              <span class="ex-emoji">{{ ex.icon }}</span>
            </div>
            <span class="ex-name">{{ ex.name }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== Plans ========== -->
    <section id="plans" class="plans-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">套餐计划</span>
          <h2>选择适合你的方案</h2>
          <p>从免费开始，随时升级，解锁更多专业功能</p>
        </div>
        <div class="plans-grid">
          <div class="plan-card" v-for="p in plans" :key="p.name"
            :class="{ popular: p.popular }" :style="{ '--plan-color': p.color }">
            <div v-if="p.popular" class="popular-badge">最受欢迎</div>
            <div class="plan-icon" :style="{ background: p.color + '14', color: p.color }">
              <svg viewBox="0 0 28 28" fill="none"><circle cx="14" cy="14" r="10" stroke="currentColor" stroke-width="2"/><path d="M10 14L13 17L18 11" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </div>
            <h3>{{ p.name }}</h3>
            <div class="plan-price">
              <span class="price-num">{{ p.price }}</span>
              <span class="price-unit">{{ p.unit }}</span>
            </div>
            <ul class="plan-features">
              <li v-for="f in p.features" :key="f">
                <svg viewBox="0 0 16 16" fill="none"><path d="M3 8L7 12L13 4" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
                {{ f }}
              </li>
            </ul>
            <button class="plan-btn" :style="{ background: p.popular ? 'linear-gradient(135deg, #6366F1, #8B5CF6)' : 'transparent', color: p.popular ? '#fff' : '#1E1B4B', border: p.popular ? 'none' : '1.5px solid #E4E4ED' }">
              {{ p.popular ? '立即开通' : '免费开始' }}
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== Testimonials ========== -->
    <section class="testimonials-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">用户评价</span>
          <h2>他们都在用</h2>
          <p>来自真实用户的健身反馈</p>
        </div>
        <div class="testimonials-carousel">
          <div class="testimonial-card" v-for="(t, i) in testimonials" :key="i"
            :class="{ active: activeTestimonial === i }">
            <div class="testimonial-quote">
              <svg viewBox="0 0 32 28" fill="none" class="quote-icon">
                <path d="M2 28V16C2 8 8 2 14 2M18 28V16C18 8 24 2 30 2" stroke="#C7D2FE" stroke-width="3" stroke-linecap="round"/>
              </svg>
              <p>{{ t.text }}</p>
            </div>
            <div class="testimonial-author">
              <div class="avatar" :style="{ background: ['#6366F1','#16A34A','#8B5CF6'][i] }">{{ t.avatar }}</div>
              <div class="author-info">
                <strong>{{ t.name }}</strong>
                <span>{{ t.role }}</span>
              </div>
            </div>
          </div>
        </div>
        <div class="testimonial-dots">
          <button v-for="(_, i) in testimonials" :key="i"
            :class="{ active: activeTestimonial === i }"
            @click="activeTestimonial = i"></button>
        </div>
      </div>
    </section>

    <!-- ========== Steps ========== -->
    <section id="steps" class="steps-section">
      <div class="section-container">
        <div class="section-header">
          <span class="section-tag">快速开始</span>
          <h2>只需四步开始蜕变</h2>
          <p>简单快捷，立即开启你的健身旅程</p>
        </div>
        <div class="steps-list">
          <div class="step-item" v-for="(s, i) in steps" :key="s.step">
            <div class="step-indicator-row">
              <div class="step-dot" :class="{ done: true }">
                <div class="dot-inner">
                  <svg class="check" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                    <path d="M5 13l4 4L19 7" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </div>
              </div>
              <div v-if="i < steps.length - 1" class="step-connector">
                <span class="connector-fill" />
              </div>
            </div>
            <h3>{{ s.title }}</h3>
            <p>{{ s.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- ========== CTA ========== -->
    <section class="cta-section">
      <div class="cta-content">
        <h2>准备好改变了吗？</h2>
        <p>加入 50,000+ 用户，用自律换取自由</p>
        <button class="cta-btn-lg" @click="goRegister">免费注册 · 立即开始</button>
        <p class="cta-footnote">已有账号？<a @click="goLogin">立即登录</a></p>
      </div>
    </section>

    <!-- ========== Footer ========== -->
    <footer class="footer">
      <div class="footer-content">
        <div class="footer-brand">
          <span class="footer-logo">GYM PRO</span>
          <span>© 2026 专业健身管理平台</span>
        </div>
        <div class="footer-links">
          <a href="#">关于我们</a><a href="#">帮助中心</a><a href="#">用户协议</a><a href="#">隐私政策</a>
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* ==================== 全局 ==================== */
.app-intro {
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  color: #1E1B4B;
  background: #FAFAFE;
  overflow-x: hidden;
}

.section-container { max-width: 1120px; margin: 0 auto; padding: 0 24px; }

.section-header { text-align: center; margin-bottom: 60px; }
.section-tag {
  display: inline-block;
  font-size: 13px;
  font-weight: 700;
  color: #6366F1;
  background: #EEF2FF;
  padding: 6px 16px;
  border-radius: 20px;
  margin-bottom: 16px;
  letter-spacing: 0.04em;
}
.section-header h2 { font-size: 40px; font-weight: 800; color: #1E1B4B; margin-bottom: 12px; letter-spacing: -0.03em; }
.section-header p { font-size: 17px; color: #8E8EA0; }

/* ==================== 导航栏 ==================== */
.top-nav {
  position: fixed; top: 0; left: 0; right: 0; z-index: 100;
  padding: 16px 24px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background: transparent;
}
.top-nav.scrolled { background: rgba(15, 11, 26, 0.85); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255,255,255,0.06); }
.nav-inner { max-width: 1120px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between; }
.nav-brand { display: flex; align-items: center; gap: 10px; color: #fff; font-weight: 800; font-size: 17px; letter-spacing: 0.04em; }
.nav-logo-icon { width: 32px; height: 32px; }
.nav-links { display: flex; gap: 32px; }
.nav-links a { color: rgba(255,255,255,0.6); font-size: 14px; font-weight: 500; cursor: pointer; transition: color 0.2s; position: relative; }
.nav-links a:hover, .nav-links a.active { color: #fff; }
.nav-links a.active::after { content: ''; position: absolute; bottom: -4px; left: 50%; transform: translateX(-50%); width: 4px; height: 4px; border-radius: 50%; background: #818CF8; }
.nav-actions { display: flex; gap: 10px; }
.nav-btn-outline { background: transparent; border: 1px solid rgba(255,255,255,0.25); color: #fff; padding: 8px 18px; border-radius: 8px; font-size: 13px; font-weight: 600; cursor: pointer; transition: all 0.2s; }
.nav-btn-outline:hover { border-color: rgba(255,255,255,0.5); }
.nav-btn-solid { background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; color: #fff; padding: 8px 18px; border-radius: 8px; font-size: 13px; font-weight: 600; cursor: pointer; transition: all 0.2s; box-shadow: 0 2px 12px rgba(99,102,241,0.3); }
.nav-btn-solid:hover { box-shadow: 0 4px 20px rgba(99,102,241,0.5); transform: translateY(-1px); }

/* ==================== Hero ==================== */
.hero-section {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  position: relative; overflow: hidden; background: #080614; padding: 120px 24px;
}
.particle-canvas { position: absolute; inset: 0; z-index: 0; pointer-events: none; }
.hero-bg-orb {
  position: absolute; width: 700px; height: 700px; border-radius: 50%;
  background: radial-gradient(circle, rgba(99,102,241,0.25) 0%, rgba(139,92,246,0.15) 40%, transparent 70%);
  top: -100px; right: -100px; filter: blur(60px); z-index: 0;
  animation: bigOrb 12s ease-in-out infinite;
}
@keyframes bigOrb {
  0%,100% { transform: translate(0,0) scale(1); }
  50% { transform: translate(-30px,30px) scale(1.08); }
}
.hero-content { position: relative; z-index: 2; text-align: center; max-width: 680px; }
.hero-badge {
  display: inline-flex; align-items: center; gap: 8px;
  background: rgba(255,255,255,0.07); border: 1px solid rgba(255,255,255,0.1);
  border-radius: 50px; padding: 8px 22px; font-size: 13px; color: rgba(255,255,255,0.75);
  font-weight: 500; margin-bottom: 36px; backdrop-filter: blur(12px);
}
.badge-dot { width: 7px; height: 7px; border-radius: 50%; background: #22C55E; box-shadow: 0 0 8px #22C55E; animation: pulse 2s infinite; }
@keyframes pulse { 0%,100%{opacity:1;} 50%{opacity:.4;} }
.hero-title { margin-bottom: 28px; }
.title-main {
  display: block; font-size: 72px; font-weight: 900;
  background: linear-gradient(135deg, #FFFFFF 0%, #C7D2FE 50%, #A5B4FC 100%);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;
  letter-spacing: 0.06em; line-height: 1.15;
}
.title-sub {
  display: block; font-size: 20px; color: rgba(255,255,255,0.45);
  margin-top: 10px; letter-spacing: 0.12em;
}
.title-char { display: inline-block; transition: color 0.3s; }
.hero-desc { font-size: 17px; color: rgba(255,255,255,0.45); line-height: 1.8; margin-bottom: 48px; }
.hero-desc .highlight { color: rgba(255,255,255,0.75); font-weight: 600; }
.hero-cta { display: flex; gap: 16px; justify-content: center; margin-bottom: 56px; }
.cta-primary {
  display: inline-flex; align-items: center; gap: 8px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none;
  border-radius: 14px; padding: 16px 40px; color: #fff; font-size: 17px; font-weight: 700;
  cursor: pointer; transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 6px 30px rgba(99,102,241,0.45);
}
.cta-primary:hover { transform: translateY(-3px); box-shadow: 0 12px 40px rgba(99,102,241,0.6); }
.cta-primary svg { width: 20px; height: 20px; transition: transform 0.3s; }
.cta-primary:hover svg { transform: translateX(3px); }
.cta-secondary {
  display: inline-flex; align-items: center; gap: 8px;
  background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.12);
  border-radius: 14px; padding: 16px 36px; color: rgba(255,255,255,0.85); font-size: 16px;
  font-weight: 600; cursor: pointer; transition: all 0.3s;
}
.cta-secondary:hover { background: rgba(255,255,255,0.12); border-color: rgba(255,255,255,0.22); }
.play-icon { width: 18px; height: 18px; }

.floating-cards { display: flex; gap: 16px; justify-content: center; flex-wrap: wrap; }
.float-card {
  background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.08);
  border-radius: 16px; padding: 14px 22px; display: flex; align-items: center; gap: 10px;
  backdrop-filter: blur(12px); animation: fadeInUpC 1s ease-out forwards; opacity: 0;
}
.fc-1 { animation-delay: 0.1s; }
.fc-2 { animation-delay: 0.3s; }
.fc-3 { animation-delay: 0.5s; }
@keyframes fadeInUpC { from{opacity:0;transform:translateY(20px);} to{opacity:1;transform:translateY(0);} }
.fc-icon { font-size: 22px; }
.fc-info { color: rgba(255,255,255,0.7); font-size: 14px; }
.fc-info b { color: #fff; font-size: 18px; font-weight: 700; }

.scroll-indicator {
  position: absolute; bottom: 36px; left: 50%; transform: translateX(-50%);
  display: flex; flex-direction: column; align-items: center; gap: 10px;
  color: rgba(255,255,255,0.35); font-size: 12px; z-index: 3; cursor: pointer;
  animation: fadeInUpC 1.5s ease-out;
}
.scroll-mouse { width: 26px; height: 40px; border: 2px solid rgba(255,255,255,0.25); border-radius: 14px; display: flex; justify-content: center; padding-top: 10px; }
.scroll-wheel { width: 3px; height: 9px; background: rgba(255,255,255,0.4); border-radius: 2px; animation: scrollW 2s infinite; }
@keyframes scrollW { 0%{transform:translateY(0);opacity:1;} 100%{transform:translateY(14px);opacity:0;} }

/* ==================== Stats ==================== */
.stats-section { background: #fff; padding: 40px 0; }
.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.stat-card { text-align: center; padding: 24px; }
.stat-ring { width: 110px; height: 110px; margin: 0 auto 16px; position: relative; }
.stat-ring svg { width: 100%; height: 100%; }
.stat-value-inner { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; gap: 2px; flex-direction: column; }
.s-number { font-size: 26px; font-weight: 800; color: #1E1B4B; line-height: 1; }
.s-suffix { font-size: 16px; font-weight: 700; color: #6366F1; }
.stat-label { font-size: 14px; color: #8E8EA0; font-weight: 500; }

/* ==================== Features ==================== */
.features-section { padding: 110px 0; background: #fff; }
.features-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 28px; }
.feature-card {
  background: #fff; border: 1px solid #F0EEF8; border-radius: 24px; padding: 40px 28px;
  position: relative; overflow: hidden; transition: all 0.4s cubic-bezier(0.4,0,0.2,1);
  cursor: default;
}
.feature-card:hover { transform: translateY(-6px); box-shadow: 0 20px 50px rgba(0,0,0,0.08); border-color: var(--accent); }
.feature-hover-line { position: absolute; bottom: 0; left: 0; height: 3px; width: 0; background: var(--accent); border-radius: 0 0 24px 24px; transition: width 0.4s ease; }
.feature-card:hover .feature-hover-line { width: 100%; }
.feature-icon { width: 56px; height: 56px; border-radius: 16px; display: flex; align-items: center; justify-content: center; margin-bottom: 22px; transition: transform 0.3s; }
.feature-card:hover .feature-icon { transform: scale(1.08); }
.feature-icon svg { width: 28px; height: 28px; }
.feature-card h3 { font-size: 19px; font-weight: 700; color: #1E1B4B; margin-bottom: 10px; }
.feature-card p { font-size: 14px; color: #8E8EA0; line-height: 1.75; }

/* ==================== Video ==================== */
.video-section { padding: 110px 0; background: #F8F7FC; }
.video-showcase { max-width: 820px; margin: 0 auto; }
.video-frame { position: relative; border-radius: 24px; overflow: hidden; background: #0F0B1A; box-shadow: 0 25px 70px rgba(0,0,0,0.18); margin-bottom: 20px; }
.main-video { width: 100%; display: block; aspect-ratio: 16/9; object-fit: cover; }
.video-frame-label { text-align: center; padding: 14px; font-size: 15px; font-weight: 600; color: var(--vid-color, #818CF8); }
.video-thumbnails { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
.video-thumb {
  height: 90px; border-radius: 16px; display: flex; flex-direction: column; align-items: center;
  justify-content: center; gap: 6px; cursor: pointer; transition: all 0.3s;
  border: 2px solid transparent; background: #fff;
}
.video-thumb.active { border-color: #6366F1; box-shadow: 0 8px 24px rgba(99,102,241,0.12); }
.video-thumb:hover { border-color: var(--vid-bg); }
.thumb-icon { width: 28px; height: 28px; border-radius: 50%; background: var(--vid-bg, #6366F1); color: #fff; display: flex; align-items: center; justify-content: center; font-size: 11px; }
.video-thumb span { font-size: 13px; font-weight: 600; color: #1E1B4B; }

/* ==================== Exercises ==================== */
.exercises-section { padding: 100px 0; background: #fff; }
.exercises-grid { display: grid; grid-template-columns: repeat(8, 1fr); gap: 14px; }
.exercise-card { text-align: center; padding: 24px 8px; background: #F8F7FC; border-radius: 18px; cursor: pointer; transition: all 0.3s; border: 1px solid transparent; }
.exercise-card:hover { border-color: var(--accent); box-shadow: 0 8px 28px rgba(0,0,0,0.07); transform: translateY(-3px); background: #fff; }
.exercise-icon-wrap { width: 58px; height: 58px; border-radius: 16px; display: flex; align-items: center; justify-content: center; margin: 0 auto 12px; transition: transform 0.3s; }
.exercise-card:hover .exercise-icon-wrap { transform: scale(1.1) rotate(-5deg); }
.ex-emoji { font-size: 28px; }
.ex-name { font-size: 13px; font-weight: 650; color: #1E1B4B; }

/* ==================== Plans ==================== */
.plans-section { padding: 110px 0; background: #F8F7FC; }
.plans-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 28px; max-width: 960px; margin: 0 auto; }
.plan-card {
  background: #fff; border: 1px solid #E4E4ED; border-radius: 24px; padding: 40px 30px;
  text-align: center; position: relative; transition: all 0.35s;
}
.plan-card.popular { border-color: #8B5CF6; box-shadow: 0 16px 50px rgba(139,92,246,0.15); transform: scale(1.04); }
.plan-card:hover:not(.popular) { box-shadow: 0 12px 36px rgba(0,0,0,0.06); }
.popular-badge { position: absolute; top: -14px; left: 50%; transform: translateX(-50%); background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff; font-size: 12px; font-weight: 700; padding: 6px 20px; border-radius: 20px; box-shadow: 0 4px 16px rgba(99,102,241,0.4); }
.plan-icon { width: 56px; height: 56px; border-radius: 16px; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center; }
.plan-icon svg { width: 28px; height: 28px; }
.plan-card h3 { font-size: 20px; font-weight: 700; color: #1E1B4B; margin-bottom: 16px; }
.plan-price { margin-bottom: 28px; }
.price-num { font-size: 44px; font-weight: 900; color: #1E1B4B; }
.price-unit { font-size: 15px; color: #8E8EA0; font-weight: 500; }
.plan-features { list-style: none; padding: 0; margin: 0 0 32px; text-align: left; }
.plan-features li { display: flex; align-items: center; gap: 10px; padding: 10px 0; font-size: 14px; color: #4B5563; border-bottom: 1px solid #F5F5F5; }
.plan-features li svg { width: 16px; height: 16px; color: #22C55E; flex-shrink: 0; }
.plan-btn { width: 100%; padding: 14px; border-radius: 12px; font-size: 15px; font-weight: 700; cursor: pointer; transition: all 0.3s; }
.plan-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }

/* ==================== Testimonials ==================== */
.testimonials-section { padding: 110px 0; background: #fff; }
.testimonials-carousel { max-width: 600px; margin: 0 auto; position: relative; min-height: 200px; }
.testimonial-card { position: absolute; inset: 0; transition: opacity 0.6s, transform 0.6s; opacity: 0; transform: scale(0.92); pointer-events: none; display: flex; flex-direction: column; justify-content: center; }
.testimonial-card.active { opacity: 1; transform: scale(1); pointer-events: auto; }
.quote-icon { width: 40px; height: 35px; margin-bottom: 20px; }
.testimonial-quote p { font-size: 17px; line-height: 1.8; color: #4B5563; margin-bottom: 24px; font-style: italic; }
.testimonial-author { display: flex; align-items: center; gap: 14px; }
.avatar { width: 46px; height: 46px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; font-weight: 700; font-size: 17px; }
.author-info strong { display: block; font-size: 15px; color: #1E1B4B; margin-bottom: 2px; }
.author-info span { font-size: 13px; color: #8E8EA0; }
.testimonial-dots { display: flex; justify-content: center; gap: 10px; margin-top: 32px; }
.testimonial-dots button { width: 10px; height: 10px; border-radius: 50%; border: none; background: #E4E4ED; cursor: pointer; transition: all 0.3s; }
.testimonial-dots button.active { background: #6366F1; transform: scale(1.3); }

/* ==================== Steps ==================== */
.steps-section { padding: 110px 0; background: #F8F7FC; }
.steps-list { display: grid; grid-template-columns: repeat(4, 1fr); gap: 0; max-width: 960px; margin: 0 auto; }
.step-item { text-align: center; padding: 0 16px 20px; position: relative; display: flex; flex-direction: column; align-items: center; }

/* 步骤指示器行（圆点 + 连接线） */
.step-indicator-row {
  display: flex; align-items: center; width: 100%; margin-bottom: 24px;
  height: 48px; justify-content: center;
}
.step-dot { flex-shrink: 0; z-index: 1; }
.step-dot .dot-inner { transition: all 0.4s ease; }
.step-dot.done .dot-inner {
  width: 48px; height: 48px; border-radius: 50%;
  background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 16px rgba(99,102,241,0.3);
}
.step-item:hover .step-dot.done .dot-inner { transform: scale(1.08); box-shadow: 0 6px 24px rgba(99,102,241,0.4); }
.check { width: 18px; height: 18px; }
.step-connector { flex: 1; height: 3px; background: #E4E4ED; border-radius: 2px; margin: 0 8px; position: relative; overflow: hidden; }
.connector-fill { position: absolute; inset: 0; width: 100%; background: linear-gradient(90deg, #6366F1, #8B5CF6); border-radius: 2px; animation: fillLine 0.6s ease-out forwards; }
@keyframes fillLine { from { width: 0; } to { width: 100%; } }
.step-item:nth-child(2) .connector-fill { animation-delay: 0.2s; }
.step-item:nth-child(3) .connector-fill { animation-delay: 0.4s; }

.step-item h3 { font-size: 18px; font-weight: 700; color: #1E1B4B; margin-bottom: 8px; }
.step-item p { font-size: 14px; color: #8E8EA0; }
.step-item:hover h3 { color: #6366F1; }

/* ==================== CTA ==================== */
.cta-section {
  position: relative; padding: 140px 0; background: #080614; text-align: center; overflow: hidden;
}
.cta-section::before {
  content: ''; position: absolute; inset: 0;
  background: radial-gradient(ellipse 60% 70% at 50% 50%, rgba(99,102,241,0.2) 0%, transparent 70%);
  z-index: 0;
}
.cta-content { position: relative; z-index: 1; }
.cta-content h2 { font-size: 56px; font-weight: 900; background: linear-gradient(135deg, #FFFFFF, #C7D2FE); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; margin-bottom: 16px; }
.cta-content p { font-size: 19px; color: rgba(255,255,255,0.5); margin-bottom: 48px; }
.cta-btn-lg {
  background: linear-gradient(135deg, #6366F1, #8B5CF6); border: none; border-radius: 16px;
  padding: 20px 56px; color: #fff; font-size: 19px; font-weight: 700; cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4,0,0.2,1);
  box-shadow: 0 8px 36px rgba(99,102,241,0.5); letter-spacing: 0.04em;
}
.cta-btn-lg:hover { transform: translateY(-4px); box-shadow: 0 16px 50px rgba(99,102,241,0.65); }
.cta-footnote { margin-top: 24px; font-size: 14px; color: rgba(255,255,255,0.35); }
.cta-footnote a { color: #818CF8; cursor: pointer; font-weight: 600; }

/* ==================== Footer ==================== */
.footer { background: #080614; border-top: 1px solid rgba(255,255,255,0.04); padding: 36px 0; }
.footer-content { max-width: 1120px; margin: 0 auto; padding: 0 24px; display: flex; justify-content: space-between; align-items: center; }
.footer-brand { display: flex; align-items: center; gap: 12px; font-size: 13px; color: rgba(255,255,255,0.4); }
.footer-logo { font-weight: 800; color: rgba(255,255,255,0.65); letter-spacing: 0.06em; }
.footer-links { display: flex; gap: 24px; }
.footer-links a { font-size: 13px; color: rgba(255,255,255,0.35); text-decoration: none; cursor: pointer; transition: color 0.2s; }
.footer-links a:hover { color: rgba(255,255,255,0.6); }

/* ==================== 响应式 ==================== */
@media (max-width: 1024px) {
  .features-grid { grid-template-columns: repeat(2, 1fr); }
  .exercises-grid { grid-template-columns: repeat(4, 1fr); }
  .plans-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) {
  .nav-links { display: none; }
  .title-main { font-size: 48px; }
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .features-grid { grid-template-columns: 1fr; }
  .exercises-grid { grid-template-columns: repeat(4, 1fr); }
  .steps-list { grid-template-columns: repeat(2, 1fr); }
  .plans-grid { grid-template-columns: 1fr; }
  .plan-card.popular { transform: scale(1); }
  .step-line { display: none; }
  .section-header h2 { font-size: 30px; }
  .cta-content h2 { font-size: 36px; }
  .footer-content { flex-direction: column; gap: 14px; text-align: center; }
}
@media (max-width: 480px) {
  .title-main { font-size: 34px; }
  .hero-cta { flex-direction: column; align-items: center; }
  .exercises-grid { grid-template-columns: repeat(2, 1fr); }
  .steps-list { grid-template-columns: 1fr; }
  .stats-grid { grid-template-columns: 1fr; }
  .video-thumbnails { grid-template-columns: 1fr; }
}
</style>
