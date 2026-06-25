import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 公共路由
  {
    path: '/',
    redirect: '/intro'
  },
  {
    path: '/intro',
    name: 'AppIntro',
    component: () => import('../views/AppIntro.vue')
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
      },
      {
        path: 'chat-room/:roomId?',
        name: 'TrainerChatRoom',
        component: () => import('../views/trainer/ChatRoom.vue')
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

export default router
