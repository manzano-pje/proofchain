<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: CourseClassPage.vue
Versão........: 1.1.0

Descrição:
Página administrativa para consultar e cadastrar turmas da instituição.

Responsabilidades:
- Carregar, filtrar e paginar turmas.
- Disponibilizar cursos e instrutores no cadastro.
- Orquestrar visualização, atualização, matrícula de alunos e exclusões.
- Manter os modais alinhados ao padrão visual da plataforma.

Observação:
Os endpoints de atualização, exclusão e remoção de matrícula ainda não estão
implementados no backend. Os contratos provisórios estão sinalizados no service.
=========================================================
-->

<template>
  <div class="course-class-page">
    <header class="course-class-page__header">
      <h1 class="course-class-page__title">Turmas</h1>
      <div class="course-class-page__header-actions">
        <BaseButton type="button" variant="secondary" @click="openEnrollmentForm()">
          Cadastrar aluno
        </BaseButton>
        <BaseButton type="button" @click="openCreateForm">Nova Turma</BaseButton>
      </div>
    </header>

    <div class="course-class-page__filters">
      <input
        v-model="searchTerm"
        type="search"
        class="course-class-page__search"
        placeholder="Procurar por curso ou instrutor..."
        aria-label="Pesquisar turmas"
      />
    </div>

    <div v-if="isLoading" class="course-class-page__loading">
      Carregando turmas...
    </div>

    <table v-else class="course-class-page__table">
      <colgroup>
        <col class="course-class-page__course-column" />
        <col class="course-class-page__instructor-column" />
        <col class="course-class-page__status-column" />
        <col class="course-class-page__actions-column" />
      </colgroup>
      <thead>
        <tr class="course-class-page__table-row">
          <th class="course-class-page__table-head">Curso</th>
          <th class="course-class-page__table-head">Instrutor</th>
          <th class="course-class-page__table-head">Situação</th>
          <th class="course-class-page__table-head course-class-page__table-head--centered">
            Ações
          </th>
        </tr>
      </thead>
      <tbody>
        <tr
          v-for="courseClass in paginatedCourseClasses"
          :key="courseClass.id"
          class="course-class-page__table-row"
        >
          <td class="course-class-page__table-cell">{{ courseClass.courseName || '—' }}</td>
          <td class="course-class-page__table-cell">{{ courseClass.userName || '—' }}</td>
          <td class="course-class-page__table-cell">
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
          <td class="course-class-page__table-cell course-class-page__actions">
            <button
              type="button"
              class="course-class-page__action-button"
              :aria-label="`Visualizar turma de ${courseClass.courseName || 'curso'}`"
              title="Visualizar turma"
              @click="openDetails(courseClass)"
            >
              <svg class="course-class-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
            </button>
            <button
              type="button"
              class="course-class-page__action-button"
              :aria-label="`Atualizar turma de ${courseClass.courseName || 'curso'}`"
              title="Atualizar turma"
              @click="openEditForm(courseClass)"
            >
              <svg class="course-class-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="m14 5 5 5M4 20l4.5-1 11-11a2.1 2.1 0 0 0-3-3l-11 11L4 20Z" />
              </svg>
            </button>
            <button
              type="button"
              class="course-class-page__action-button course-class-page__action-button--danger"
              :aria-label="`Excluir turma de ${courseClass.courseName || 'curso'}`"
              title="Excluir turma"
              @click="openDeleteCourseClass(courseClass)"
            >
              <svg class="course-class-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M3 6h18M8 6V4h8v2m3 0-1 14H6L5 6m4 4v6m6-6v6" />
              </svg>
            </button>
          </td>
        </tr>
        <tr v-if="paginatedCourseClasses.length === 0" class="course-class-page__table-row">
          <td colspan="4" class="course-class-page__table-cell course-class-page__table-cell--empty">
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
            :mode="formMode"
            :initial-data="selectedCourseClass"
            :submitting="isSubmitting"
            @submit="handleFormSubmit"
            @update="handleFormUpdate"
            @cancel="closeForm"
          />
        </div>
      </div>

      <AppModal :is-open="isEnrollmentOpen" @close="closeEnrollmentModal">
        <template #header>
          <h2 class="course-class-page__modal-title">
            Cadastrar aluno na turma
          </h2>
        </template>
        <div v-if="isEnrollmentOpen">
          <div
            v-if="requiresCourseClassSelection"
            class="course-class-page__class-selection"
          >
            <label for="enrollment-course-class" class="course-class-page__class-label">
              Turma
            </label>
            <select
              id="enrollment-course-class"
              v-model="selectedCourseClassId"
              class="course-class-page__class-select"
            >
              <option value="" disabled>Selecione uma turma ativa</option>
              <option
                v-for="courseClass in activeCourseClasses"
                :key="courseClass.id"
                :value="String(courseClass.id)"
              >
                {{ courseClass.courseName || 'Curso sem nome' }} — {{ courseClass.userName || 'Instrutor não informado' }}
              </option>
            </select>
            <p
              v-if="activeCourseClasses.length === 0"
              class="course-class-page__class-selection-empty"
            >
              Não há turmas ativas para cadastrar alunos.
            </p>
            <div
              v-if="!selectedEnrollmentCourseClass"
              class="course-class-page__class-selection-actions"
            >
              <BaseButton
                type="button"
                variant="secondary"
                @click="closeEnrollmentModal"
              >
                Cancelar
              </BaseButton>
            </div>
          </div>

          <FormCourseClassParticipant
            v-if="selectedEnrollmentCourseClass"
            :key="selectedEnrollmentCourseClass.id"
            :course-class="selectedEnrollmentCourseClass"
            :participants="activeParticipants"
            :loading="isLoadingParticipants"
            :submitting="isEnrollingParticipant"
            @submit="handleParticipantSubmit"
            @cancel="closeEnrollmentModal"
          />

          <div
            v-else-if="requiresCourseClassSelection && isLoadingParticipants"
            class="course-class-page__participant-loading"
            role="status"
          >
            Carregando participantes ativos...
          </div>
        </div>
      </AppModal>

      <AppModal :is-open="isDetailsOpen" @close="closeDetails">
        <template #header>
          <div class="course-class-page__modal-heading">
            <h2 class="course-class-page__modal-title">Visualizar turma</h2>
            <p class="course-class-page__modal-subtitle">
              {{ selectedCourseClass?.courseName || 'Curso não informado' }}
            </p>
          </div>
        </template>
        <dl v-if="selectedCourseClass" class="course-class-page__details">
          <div>
            <dt class="course-class-page__detail-term">Instrutor</dt>
            <dd class="course-class-page__detail-value">
              {{ selectedCourseClass.userName || '—' }}
            </dd>
          </div>
          <div>
            <dt class="course-class-page__detail-term">Situação</dt>
            <dd class="course-class-page__detail-value">
              {{ selectedCourseClass.isActive ? 'Ativa' : 'Inativa' }}
            </dd>
          </div>
          <div class="course-class-page__participants">
            <dt class="course-class-page__detail-term">Alunos matriculados</dt>
            <dd class="course-class-page__detail-value">
              <p
                v-if="isLoadingClassParticipants"
                class="course-class-page__participant-loading"
                role="status"
              >
                Carregando alunos...
              </p>
              <p
                v-if="classParticipantsError"
                class="course-class-page__participants-error"
                role="alert"
              >
                {{ classParticipantsError }}
              </p>
              <p
                v-if="
                  !isLoadingClassParticipants
                  && selectedCourseClass.participantIds.length === 0
                "
                class="course-class-page__participants-empty"
              >
                Nenhum aluno matriculado.
              </p>
              <ul
                v-if="
                  !isLoadingClassParticipants
                  && selectedCourseClass.participantIds.length > 0
                "
                class="course-class-page__participant-list"
              >
                <li
                  v-for="participantId in selectedCourseClass.participantIds"
                  :key="participantId"
                  class="course-class-page__participant-item"
                >
                  <span>{{ getParticipantName(participantId) }}</span>
                  <button
                    type="button"
                    class="course-class-page__action-button course-class-page__action-button--danger"
                    :aria-label="`Remover ${getParticipantName(participantId)} da turma`"
                    title="Remover aluno da turma"
                    @click="openRemoveParticipant(selectedCourseClass, participantId)"
                  >
                    <svg class="course-class-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                      <path d="M4 7h16M10 11v6m4-6v6M6 7l1 14h10l1-14M9 7V4h6v3" />
                    </svg>
                  </button>
                </li>
              </ul>
            </dd>
          </div>
        </dl>
        <template #footer>
          <BaseButton type="button" variant="secondary" @click="closeDetails">
            Fechar
          </BaseButton>
          <BaseButton
            type="button"
            :disabled="!selectedCourseClass?.isActive"
            @click="selectedCourseClass && openEnrollmentForm(selectedCourseClass)"
          >
            Cadastrar aluno
          </BaseButton>
        </template>
      </AppModal>

      <div
        v-if="pendingConfirmation"
        class="course-class-page__confirmation-backdrop"
        @click.self="closeConfirmation"
      >
        <section
          class="course-class-page__confirmation-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="course-class-confirmation-title"
          aria-describedby="course-class-confirmation-description"
        >
          <h2 id="course-class-confirmation-title" class="course-class-page__confirmation-title">
            {{ confirmationTitle }}
          </h2>
          <p
            id="course-class-confirmation-description"
            class="course-class-page__confirmation-description"
          >
            {{ confirmationDescription }}
          </p>
          <p class="course-class-page__confirmation-warning">
            {{
              pendingConfirmation.kind === 'courseClass'
                ? 'Essa ação é permanente e não poderá ser desfeita.'
                : 'O cadastro do aluno será mantido; somente a matrícula será removida.'
            }}
          </p>
          <div class="course-class-page__confirmation-actions">
            <BaseButton
              type="button"
              variant="secondary"
              :disabled="isConfirmingDestructiveAction"
              @click="closeConfirmation"
            >
              Cancelar
            </BaseButton>
            <BaseButton
              type="button"
              variant="danger"
              :loading="isConfirmingDestructiveAction"
              :disabled="isConfirmingDestructiveAction"
              @click="confirmDestructiveAction"
            >
              {{ confirmationActionLabel }}
            </BaseButton>
          </div>
        </section>
      </div>

      <div v-if="feedback" class="course-class-page__feedback-backdrop">
        <section
          class="course-class-page__feedback-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="course-class-feedback-title"
        >
          <h2 id="course-class-feedback-title" class="course-class-page__feedback-title">
            {{ feedback.type === 'error' ? 'Não foi possível concluir' : 'Concluído' }}
          </h2>
          <p class="course-class-page__feedback-message">{{ feedback.message }}</p>
          <div class="course-class-page__feedback-actions">
            <BaseButton type="button" @click="feedback = null">
              OK
            </BaseButton>
          </div>
        </section>
      </div>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import './CourseClassPage.css'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import AppModal from '@/core/components/ui/Modal/AppModal.vue'
import { useAuthStore } from '@/modules/auth/stores/Auth.store'
import FormCourseClass from './FormCourseClass.vue'
import FormCourseClassParticipant from './FormCourseClassParticipant.vue'
import { courseClassService } from '@/modules/business/services/CourseClass.service'
import { courseService } from '@/modules/business/services/Course.service'
import { instructorService } from '@/modules/business/services/Instructor.service'
import { participantService } from '@/modules/business/services/Participant.service'
import type {
  CourseClass,
  CourseClassCreatePayload,
  CourseClassUpdatePayload,
} from '@/modules/business/types/CourseClass.types'
import type { Course } from '@/modules/business/types/Course.types'
import type { InstructorSummary } from '@/modules/business/types/Instructor.types'
import type { ParticipantOption } from '@/modules/business/types/Participant.types'

const authStore = useAuthStore()

const courseClasses = ref<CourseClass[]>([])
const courses = ref<Course[]>([])
const instructors = ref<InstructorSummary[]>([])
const activeParticipants = ref<ParticipantOption[]>([])
const detailsParticipants = ref<ParticipantOption[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const isConfirmingDestructiveAction = ref(false)
const isFormOpen = ref(false)
const isEnrollmentOpen = ref(false)
const isDetailsOpen = ref(false)
const requiresCourseClassSelection = ref(false)
const isLoadingParticipants = ref(false)
const isLoadingClassParticipants = ref(false)
const isEnrollingParticipant = ref(false)
const selectedCourseClassId = ref('')
const selectedCourseClass = ref<CourseClass | null>(null)
const formMode = ref<'create' | 'edit'>('create')
const classParticipantsError = ref('')

const searchTerm = ref('')
const currentPage = ref(1)
const pageSize = 10

type Feedback = { message: string; type: 'success' | 'error' }
const feedback = ref<Feedback | null>(null)

type PendingConfirmation =
  | { kind: 'courseClass'; courseClass: CourseClass }
  | { kind: 'participant'; courseClass: CourseClass; participantId: number }
const pendingConfirmation = ref<PendingConfirmation | null>(null)

const notify = (message: string, type: Feedback['type'] = 'success') => {
  feedback.value = { message, type }
}

const confirmationTitle = computed(() =>
  pendingConfirmation.value?.kind === 'courseClass'
    ? 'Excluir turma'
    : 'Remover aluno da turma',
)

const confirmationDescription = computed(() => {
  const action = pendingConfirmation.value
  if (!action) return ''

  if (action.kind === 'courseClass') {
    return `Tem certeza que deseja excluir a turma "${action.courseClass.courseName || 'sem nome'}"?`
  }

  return `Tem certeza que deseja remover ${getParticipantName(action.participantId)} da turma "${action.courseClass.courseName || 'sem nome'}"?`
})

const confirmationActionLabel = computed(() =>
  pendingConfirmation.value?.kind === 'courseClass'
    ? 'Confirmar exclusão'
    : 'Remover aluno',
)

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

const activeCourseClasses = computed(() =>
  courseClasses.value.filter((courseClass) => courseClass.isActive),
)

const selectedEnrollmentCourseClass = computed(() =>
  selectedCourseClassId.value
    ? courseClasses.value.find((courseClass) => courseClass.id === Number(selectedCourseClassId.value)) ?? null
    : null,
)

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

watch(totalPages, (newTotal) => {
  if (currentPage.value > newTotal) {
    currentPage.value = newTotal
  }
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
  formMode.value = 'create'
  selectedCourseClass.value = null
  isFormOpen.value = true
  void loadFormOptions()
}

const openEditForm = (courseClass: CourseClass): void => {
  formMode.value = 'edit'
  selectedCourseClass.value = courseClass
  isFormOpen.value = true
  void loadFormOptions()
}

const closeForm = (): void => {
  isFormOpen.value = false
  selectedCourseClass.value = null
}

const openDetails = async (courseClass: CourseClass): Promise<void> => {
  selectedCourseClass.value = courseClass
  isDetailsOpen.value = true
  classParticipantsError.value = ''
  detailsParticipants.value = []

  if (courseClass.participantIds.length === 0) {
    isLoadingClassParticipants.value = false
    return
  }

  isLoadingClassParticipants.value = true

  const token = requireToken()
  if (!token) {
    isLoadingClassParticipants.value = false
    return
  }

  try {
    detailsParticipants.value = await participantService.getActive(token)
  } catch (error) {
    classParticipantsError.value = error instanceof Error
      ? error.message
      : 'Não foi possível carregar os nomes dos alunos.'
  } finally {
    isLoadingClassParticipants.value = false
  }
}

const closeDetails = (): void => {
  isDetailsOpen.value = false
  classParticipantsError.value = ''
  detailsParticipants.value = []
  selectedCourseClass.value = null
}

const getParticipantName = (participantId: number): string =>
  detailsParticipants.value.find((participant) => participant.id === participantId)?.name
    ?? activeParticipants.value.find((participant) => participant.id === participantId)?.name
    ?? `Aluno #${participantId}`

const openEnrollmentForm = async (courseClass?: CourseClass): Promise<void> => {
  const token = requireToken()
  if (!token) return

  if (courseClass) closeDetails()
  requiresCourseClassSelection.value = !courseClass
  selectedCourseClassId.value = courseClass ? String(courseClass.id) : ''
  activeParticipants.value = []
  isEnrollmentOpen.value = true
  isLoadingParticipants.value = true

  try {
    activeParticipants.value = await participantService.getActive(token)
  } catch (error) {
    closeEnrollmentModal()
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar os participantes ativos.',
      'error',
    )
  } finally {
    isLoadingParticipants.value = false
  }
}

const closeEnrollmentModal = (): void => {
  isEnrollmentOpen.value = false
  requiresCourseClassSelection.value = false
  selectedCourseClassId.value = ''
  activeParticipants.value = []
}

const handleParticipantSubmit = async (participantId: number): Promise<void> => {
  const token = requireToken()
  const courseClass = selectedEnrollmentCourseClass.value
  if (!token || !courseClass) return

  isEnrollingParticipant.value = true
  try {
    await courseClassService.addParticipant(token, courseClass.id, { participantId })
    courseClasses.value = courseClasses.value.map((item) =>
      item.id === courseClass.id
        ? { ...item, participantIds: [...item.participantIds, participantId] }
        : item,
    )
    closeEnrollmentModal()
    notify('Aluno matriculado na turma com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível matricular o aluno na turma.',
      'error',
    )
  } finally {
    isEnrollingParticipant.value = false
  }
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

const handleFormUpdate = async (payload: CourseClassUpdatePayload): Promise<void> => {
  const token = requireToken()
  const courseClass = selectedCourseClass.value
  if (!token || !courseClass) return

  isSubmitting.value = true
  try {
    await courseClassService.update(token, courseClass.id, payload)
    closeForm()
    await loadCourseClasses()
    notify('Turma atualizada com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível atualizar a turma.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

const openDeleteCourseClass = (courseClass: CourseClass): void => {
  pendingConfirmation.value = { kind: 'courseClass', courseClass }
}

const openRemoveParticipant = (
  courseClass: CourseClass,
  participantId: number,
): void => {
  pendingConfirmation.value = { kind: 'participant', courseClass, participantId }
}

const closeConfirmation = (): void => {
  if (isConfirmingDestructiveAction.value) return
  pendingConfirmation.value = null
}

const confirmDestructiveAction = async (): Promise<void> => {
  const action = pendingConfirmation.value
  const token = requireToken()
  if (!token || !action) return

  isConfirmingDestructiveAction.value = true
  try {
    if (action.kind === 'courseClass') {
      await courseClassService.delete(token, action.courseClass.id)
      courseClasses.value = courseClasses.value.filter(
        (courseClass) => courseClass.id !== action.courseClass.id,
      )
      if (selectedCourseClass.value?.id === action.courseClass.id) {
        closeDetails()
      }
      notify('Turma excluída com sucesso.')
    } else {
      await courseClassService.removeParticipant(
        token,
        action.courseClass.id,
        action.participantId,
      )
      const updatedParticipantIds = action.courseClass.participantIds.filter(
        (participantId) => participantId !== action.participantId,
      )
      courseClasses.value = courseClasses.value.map((item) =>
        item.id === action.courseClass.id
          ? { ...item, participantIds: updatedParticipantIds }
          : item,
      )
      if (selectedCourseClass.value?.id === action.courseClass.id) {
        selectedCourseClass.value = {
          ...selectedCourseClass.value,
          participantIds: updatedParticipantIds,
        }
      }
      notify('Aluno removido da turma com sucesso.')
    }

    pendingConfirmation.value = null
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível concluir a exclusão.',
      'error',
    )
  } finally {
    isConfirmingDestructiveAction.value = false
  }
}

onMounted(loadCourseClasses)
</script>
