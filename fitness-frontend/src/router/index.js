import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store'

const routes = [
  // 公共路由
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },

  // 用户端路由
  {
    path: '/user',
    name: 'UserLayout',
    component: () => import('../views/user/Layout.vue'),
    children: [
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('../views/user/Profile.vue')
      },
      {
        path: 'body-data',
        name: 'UserBodyData',
        component: () => import('../views/user/BodyData.vue')
      },
      {
        path: 'fitness-goal',
        name: 'UserFitnessGoal',
        component: () => import('../views/user/FitnessGoal.vue')
      },
      {
        path: 'training-plan',
        name: 'UserTrainingPlan',
        component: () => import('../views/user/TrainingPlan.vue')
      },
      {
        path: 'training-record',
        name: 'UserTrainingRecord',
        component: () => import('../views/user/TrainingRecord.vue')
      },
      {
        path: 'dietary-advice',
        name: 'UserDietaryAdvice',
        component: () => import('../views/user/DietaryAdvice.vue')
      },
      {
        path: 'data-center',
        name: 'UserDataCenter',
        component: () => import('../views/user/DataCenter.vue')
      },
      {
        path: 'nutrition-plan',
        name: 'UserNutritionPlan',
        component: () => import('../views/user/NutritionPlan.vue')
      },
      {
        path: 'training-progress',
        name: 'UserTrainingProgress',
        component: () => import('../views/user/TrainingProgress.vue')
      },
      {
        path: 'achievement',
        name: 'UserAchievement',
        component: () => import('../views/user/Achievement.vue')
      },
      {
        path: 'exercise-video',
        name: 'UserExerciseVideo',
        component: () => import('../views/user/ExerciseVideo.vue')
      },
      {
        path: 'training-feedback',
        name: 'UserTrainingFeedback',
        component: () => import('../views/user/TrainingFeedback.vue')
      },
      {
        path: 'training-execute',
        name: 'UserTrainingExecute',
        component: () => import('../views/user/TrainingExecute.vue')
      },
      {
            path: 'social',
            name: 'UserSocial',
            component: () => import('../views/user/SocialMain.vue'),
            children: [
              { path: 'chat-room', name: 'UserChatRoom', redirect: { path: '/user/social', query: { function: 'chat-room' } } },
              { path: 'friend', name: 'UserFriend', redirect: { path: '/user/social', query: { function: 'friend' } } },
              { path: 'trainer-consult', name: 'UserTrainerConsult', redirect: { path: '/user/social', query: { function: 'trainer-consult' } } }
            ]
          }
    ]
  },

  // 教练端路由
  {
    path: '/trainer',
    name: 'TrainerLayout',
    component: () => import('../views/trainer/Layout.vue'),
    children: [
      {
        path: 'students',
        name: 'TrainerStudents',
        component: () => import('../views/trainer/Students.vue')
      },
      {
        path: 'training-plans',
        name: 'TrainerTrainingPlans',
        component: () => import('../views/trainer/TrainingPlans.vue')
      },
      {
        path: 'online-guidance',
        name: 'TrainerOnlineGuidance',
        component: () => import('../views/trainer/OnlineGuidance.vue')
      },
      {
        path: 'training-records',
        name: 'TrainerTrainingRecords',
        component: () => import('../views/trainer/TrainingRecords.vue')
      },
      {
        path: 'achievements',
        name: 'TrainerAchievements',
        component: () => import('../views/trainer/Achievements.vue')
      }
    ]
  },

  // 管理员端路由
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('../views/admin/Layout.vue'),
    children: [
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/admin/Users.vue')
      },
      {
        path: 'trainers',
        name: 'AdminTrainers',
        component: () => import('../views/admin/Trainers.vue')
      },
      {
        path: 'training-plans',
        name: 'AdminTrainingPlans',
        component: () => import('../views/admin/TrainingPlans.vue')
      },
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('../views/admin/Statistics.vue')
      },
      {
        path: 'coach-applications',
        name: 'AdminCoachApplications',
        component: () => import('../views/admin/CoachApplications.vue')
      },
      {
        path: 'achievements',
        name: 'AdminAchievements',
        component: () => import('../views/admin/Achievements.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 初始化用户信息（如果有token但没有userInfo）
  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.initUserInfo()
    } catch (error) {
      console.error('初始化用户信息失败:', error)
    }
  }
  
  // 公共路由（登录、注册）
  if (to.path === '/login' || to.path === '/register') {
    if (userStore.isLoggedIn) {
      // 已登录用户重定向到对应角色的首页
      if (userStore.role === 'ADMIN') {
        next('/admin/statistics')
      } else if (userStore.role === 'TRAINER') {
        next('/trainer/students')
      } else {
        next('/user/profile')
      }
    } else {
      next()
    }
  } else {
    // 需要登录的路由
    if (!userStore.isLoggedIn) {
      next('/login')
    } else {
      // 权限检查
      const path = to.path
      if (path.startsWith('/admin/') && userStore.role !== 'ADMIN') {
        next('/user/profile')
      } else if (path.startsWith('/trainer/') && userStore.role !== 'TRAINER') {
        next('/user/profile')
      } else if (path.startsWith('/user/') && (userStore.role === 'ADMIN' || userStore.role === 'TRAINER')) {
        // 管理员和教练可以访问用户端
        next()
      } else {
        next()
      }
    }
  }
})

export default router
