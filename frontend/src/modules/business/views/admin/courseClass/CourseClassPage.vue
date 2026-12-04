<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: CourseClassPage.vue
Versão........: 1.0.0

Descrição:
Página administrativa para consultar e cadastrar turmas da instituição.

Responsabilidades:
- Carregar, filtrar e paginar turmas.
- Disponibilizar cursos e instrutores no cadastro.
- Manter a apresentação visual alinhada à página de cursos.

Observação:
Os endpoints atuais permitem listar e cadastrar turmas. Atualização
e exclusão não possuem rotas implementadas no backend.
=========================================================
-->

<template>
  <div class="course-class-page">
    <header class="course-class-page__header">
      <h1 class="course-class-page__title">Turmas</h1>
      <BaseButton type="button" @click="openCreateForm">Nova Turma</BaseButton>
    </header>

    <div class="course-class-page__filters">
      <input
        v-model="searchTerm"
        type="search"
        class="course-class-page__search"
        placeholder="Procurar por turma, curso ou instrutor..."
        aria-label="Pesquisar turmas"
      />
    </div>

    <div v-if="isLoading" class="course-class-page__loading">
      Carregando turmas...
    </div>

    <table v-else class="course-class-page__table">
      <thead>
        <tr>
          <th>Curso</th>
          <th>Instrutor</th>
          <th>Participantes</th>
          <th>Situação</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="courseClass in paginatedCourseClasses" :key="courseClass.id">
          <td>{{ courseClass.courseName || '—' }}</td>
          <td>{{ courseClass.userName || '—' }}</td>
          <td>{{ courseClass.participantIds?.length || 0 }}</td>
          <td>
            <span
              class="course-class-page__status"
              :class="{
                'course-class-page__status--active': courseClass.isActive,
                'course-class-page__status--inactive': !courseClass.isActive,
              }"
            >
              {{ courseClass.isActive ? 'Ativa' : 'Inativa' }}
            </span>
          </td>
        </tr>
        <tr v-if="paginatedCourseClasses.length === 0">
          <td colspan="4" class="course-class-page__empty">
            <strong>Nenhuma turma encontrada.</strong><br />
            <span>Cadastre uma turma para começar.</span>
          </td>
        </tr>
      </tbody>
    </table>

    <nav
      v-if="totalPages > 1"
      class="course-class-page__pagination"
      aria-label="Paginação de turmas"
    >
      <button
        type="button"
        class="course-class-page__page-btn"
        :disabled="currentPage === 1"
        @click="currentPage--"
      >
        ‹
      </button>
      <span class="course-class-page__page-info">
        Página {{ currentPage }} de {{ totalPages }}
      </span>
      <button
        type="button"
        class="course-class-page__page-btn"
        :disabled="currentPage === totalPages"
        @click="currentPage++"
      >
        ›
      </button>
    </nav>

    <Teleport to="body">
      <div v-if="isFormOpen" class="course-class-page__form-overlay">
        <div class="course-class-page__form-container">
          <FormCourseClass
            :instructors="instructors"
            :courses="courses"
            :submitting="isSubmitting"
            @submit="handleFormSubmit"
            @cancel="closeForm"
          />
        </div>
      </div>

      <div v-if="feedback" class="course-class-page__feedback-backdrop">
        <section
          class="course-class-page__feedback-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="course-class-feedback-title"
        >
          <h2 id="course-class-feedback-title">
            {{ feedback.type === 'error' ? 'Não foi possível concluir' : 'Concluído' }}
          </h2>
          <p>{{ feedback.message }}</p>
          <button
            type="button"
            class="course-class-page__feedback-ok"
            @click="feedback = null"
          >
            OK
          </button>
        </section>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import { useAuthStore } from '@/modules/auth/stores/Auth.store'
import FormCourseClass from './FormCourseClass.vue'
import { courseClassService } from '@/modules/business/services/CourseClass.service'
import { courseService } from '@/modules/business/services/Course.service'
import { instructorService } from '@/modules/business/services/Instructor.service'
import type { CourseClass, CourseClassCreatePayload } from '@/modules/business/types/CourseClass.types'
import type { Course } from '@/modules/business/types/Course.types'
import type { InstructorSummary } from '@/modules/business/types/Instructor.types'

const authStore = useAuthStore()

const courseClasses = ref<CourseClass[]>([])
const courses = ref<Course[]>([])
const instructors = ref<InstructorSummary[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const isFormOpen = ref(false)

const searchTerm = ref('')
const currentPage = ref(1)
const pageSize = 10

type Feedback = { message: string; type: 'success' | 'error' }
const feedback = ref<Feedback | null>(null)

const notify = (message: string, type: Feedback['type'] = 'success') => {
  feedback.value = { message, type }
}

const requireToken = (): string | null => {
  const token = authStore.session?.accessToken
  if (!token) {
    notify('Sua sessão expirou. Entre novamente para continuar.', 'error')
    return null
  }
  return token
}

const filteredCourseClasses = computed(() => {
  const term = searchTerm.value.trim().toLowerCase()
  if (!term) return courseClasses.value

  return courseClasses.value.filter((courseClass) =>
    [courseClass.courseName, courseClass.userName]
      .some((value) => value?.toLowerCase().includes(term)),
  )
})

const totalPages = computed(() =>
  Math.max(1, Math.ceil(filteredCourseClasses.value.length / pageSize)),
)

const paginatedCourseClasses = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredCourseClasses.value.slice(start, start + pageSize)
})

watch(searchTerm, () => {
  currentPage.value = 1
})

const loadCourseClasses = async (): Promise<void> => {
  const token = requireToken()
  if (!token) return

  isLoading.value = true
  try {
    courseClasses.value = await courseClassService.getAll(token)
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar as turmas.',
      'error',
    )
  } finally {
    isLoading.value = false
  }
}

const loadFormOptions = async (): Promise<void> => {
  const token = requireToken()
  if (!token) return

  try {
    const [loadedCourses, loadedInstructors] = await Promise.all([
      courseService.getAll(token),
      instructorService.getAll(token),
    ])
    courses.value = loadedCourses
    instructors.value = loadedInstructors
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar cursos e instrutores.',
      'error',
    )
  }
}

const openCreateForm = (): void => {
  isFormOpen.value = true
  void loadFormOptions()
}

const closeForm = (): void => {
  isFormOpen.value = false
}

const handleFormSubmit = async (payload: CourseClassCreatePayload): Promise<void> => {
  const token = requireToken()
  if (!token) return

  isSubmitting.value = true
  try {
    await courseClassService.create(token, payload)
    closeForm()
    searchTerm.value = ''
    currentPage.value = 1
    await loadCourseClasses()
    notify('Turma cadastrada com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível cadastrar a turma.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

onMounted(loadCourseClasses)
</script>

<style scoped>
@import './CourseClassPage.css';
</style>
