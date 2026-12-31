<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Instrutores
Funcionalidade: Administração de instrutores
Arquivo.......: InstructorPage.vue
Versão........: 1.0.0

Descrição:
Página administrativa para consulta, cadastro, visualização,
alteração de situação e exclusão de instrutores.

Responsabilidades:
- Consultar instrutores da instituição autenticada.
- Filtrar e paginar a listagem.
- Cadastrar instrutor associando usuário e curso existentes.
- Consultar os dados completos de um instrutor.
- Ativar ou desativar instrutor.
- Excluir instrutor mediante confirmação.
- Exibir feedback de operações.

Dependências:
- Auth.store
- Instructor.service
- Instructor.types
- BaseButton
- InstructorPage.css

Observações:
- A instituição é identificada pelo backend através do token.
- O backend exige os IDs do usuário e do curso no cadastro.
- A listagem do backend deve retornar instrutores ativos e inativos.
- O handler de atualização aplica somente o campo `active`.
=========================================================
-->

<template>
  <main class="instructor-page">
    <!-- Cabeçalho -->
    <header class="instructor-page__header">
      <div>
        <h1 class="instructor-page__title">Instrutores</h1>
        <p class="instructor-page__subtitle">
          Gerencie os instrutores vinculados à sua instituição.
        </p>
      </div>

      <BaseButton type="button" @click="openCreateForm">
        Novo Instrutor
      </BaseButton>
    </header>

    <!-- Pesquisa -->
    <section class="instructor-page__toolbar">
      <input
        v-model="searchTerm"
        class="instructor-page__search"
        type="search"
        placeholder="Buscar por nome ou e-mail..."
        aria-label="Buscar instrutores por nome ou e-mail"
      />
      <span class="instructor-page__counter">
        {{ filteredInstructors.length }}
        {{ filteredInstructors.length === 1 ? 'instrutor' : 'instrutores' }}
      </span>
    </section>

    <!-- Conteúdo -->
    <section class="instructor-page__content" aria-label="Lista de instrutores">
      <div v-if="isLoading" class="instructor-page__state" role="status">
        Carregando instrutores...
      </div>

      <div v-else class="instructor-page__table-wrapper">
        <table class="instructor-page__table">
          <thead>
            <tr>
              <th scope="col">Instrutor</th>
              <th scope="col">E-mail</th>
              <th scope="col">Situação</th>
              <th scope="col" class="instructor-page__actions-heading">
                Ações
              </th>
            </tr>
          </thead>

          <tbody>
            <tr
              v-for="instructor in paginatedInstructors"
              :key="instructor.id"
            >
              <td>
                <span class="instructor-page__person-name">
                  {{ instructor.name }}
                </span>
              </td>
              <td>{{ instructor.email }}</td>
              <td>
                <span
                  class="instructor-page__status"
                  :class="{
                    'instructor-page__status--active': instructor.isActive,
                    'instructor-page__status--inactive': !instructor.isActive,
                  }"
                >
                  {{ instructor.isActive ? 'Ativo' : 'Inativo' }}
                </span>
              </td>
              <td class="instructor-page__actions">
                <button
                  type="button"
                  class="instructor-page__icon-button"
                  title="Visualizar instrutor"
                  :aria-label="`Visualizar ${instructor.name}`"
                  @click="openDetails(instructor)"
                >
                  <BaseIcon name="view" size="md" />
                </button>

                <button
                  type="button"
                  class="instructor-page__icon-button"
                  title="Alterar instrutor"
                  :aria-label="`Alterar ${instructor.name}`"
                  :disabled="isSubmitting"
                  @click="openEdit(instructor)"
                >
                  <BaseIcon name="edit" size="md" />
                </button>

                <button
                  type="button"
                  class="instructor-page__icon-button instructor-page__icon-button--warning"
                  :title="instructor.isActive ? 'Desativar instrutor' : 'Ativar instrutor'"
                  :aria-label="
                    instructor.isActive
                      ? `Desativar ${instructor.name}`
                      : `Ativar ${instructor.name}`
                  "
                  :disabled="isSubmitting"
                  @click="changeStatus(instructor)"
                >
                  <BaseIcon
                    :name="instructor.isActive ? 'disable' : 'enable'"
                    size="md"
                  />
                </button>

                  <button
                  type="button"
                  class="instructor-page__icon-button instructor-page__icon-button--warning"
                  title="Excluir instrutor"
                  :aria-label="`Excluir ${instructor.name}`"
                  :disabled="isSubmitting"
                  @click="openDeleteConfirmation(instructor)"
                >
                  <BaseIcon name="delete" size="md" />
                </button>
              </td>
            </tr>
            <tr v-if="paginatedInstructors.length === 0">
              <td colspan="4" class="instructor-page__empty">
                <strong>Nenhum instrutor encontrado.</strong>
                <br />
                <span v-if="searchTerm">
                  Tente alterar o termo informado na busca.
                </span>
                <span v-else>
                  Cadastre um instrutor para começar.
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- Paginação -->
    <nav
      v-if="!isLoading && totalPages > 1"
      class="instructor-page__pagination"
      aria-label="Paginação de instrutores"
    >
      <button
        type="button"
        :disabled="currentPage === 1"
        @click="currentPage--"
      >
        Anterior
      </button>

      <span>Página {{ currentPage }} de {{ totalPages }}</span>

      <button
        type="button"
        :disabled="currentPage === totalPages"
        @click="currentPage++"
      >
        Próxima
      </button>
    </nav>

    <!-- Modal de cadastro -->
    <Teleport to="body">
      <!-- Modal de feedback -->
      <div
        v-if="feedback"
        class="instructor-page__feedback-backdrop"
      >
        <section
          class="instructor-page__feedback-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="instructor-feedback-title"
        >
          <h2 id="instructor-feedback-title">
            {{ feedback.type === 'error' ? 'Não foi possível concluir' : 'Concluído' }}
          </h2>
          <p>{{ feedback.message }}</p>
          <button
            type="button"
            class="instructor-page__feedback-ok"
            @click="dismissFeedback"
          >
            OK
          </button>
        </section>
      </div>

      <div
        v-if="isFormOpen"
        class="instructor-page__overlay"
        @click.self="closeForm"
      >
        <section
          class="instructor-page__modal"
          role="dialog"
          aria-modal="true"
          aria-labelledby="instructor-form-title"
        >
          <header class="instructor-page__modal-header">
            <div>
              <h2 id="instructor-form-title">Novo Instrutor</h2>
            </div>
          </header>

          <form class="instructor-page__form" @submit.prevent="handleCreate">


            <div
              v-if="isFormOptionsLoading"
              class="instructor-page__state"
              role="status"
            >
              Carregando usuários e cursos...
            </div>

            <div v-else-if="formOptionsError" class="instructor-page__options-error" role="alert">
              <span>{{ formOptionsError }}</span>
              <button type="button" @click="loadFormOptions">
                Tentar novamente
              </button>
            </div>

            <template v-else>
              <div class="instructor-page__field">
                <label for="instructor-user-id">
                  Usuário <span aria-hidden="true">*</span>
                </label>
                <select
                  id="instructor-user-id"
                  v-model.number="form.id_User"
                  required
                  :disabled="availableUsers.length === 0"
                >
                  <option :value="null" disabled>Selecione um usuário</option>
                  <option
                    v-for="user in availableUsers"
                    :key="user.id"
                    :value="user.id"
                  >
                    {{ user.name }}
                  </option>
                </select>
                <small v-if="availableUsers.length === 0">
                  Não há usuários ativos disponíveis para cadastro.
                </small>
              </div>

              <div class="instructor-page__field">
                <label for="instructor-course-id">
                  Curso <span aria-hidden="true">*</span>
                </label>
                <select
                  id="instructor-course-id"
                  v-model.number="form.id_course"
                  required
                  :disabled="courses.length === 0"
                >
                  <option :value="null" disabled>Selecione um curso</option>
                  <option
                    v-for="course in courses"
                    :key="course.id"
                    :value="course.id"
                  >
                    {{ course.name }}
                  </option>
                </select>
                <small v-if="courses.length === 0">
                  Não há cursos disponíveis para cadastro.
                </small>
              </div>
            </template>

            <footer class="instructor-page__form-actions">
              <BaseButton
                type="button"
                variant="secondary"
                :disabled="isSubmitting"
                @click="closeForm"
              >
                Cancelar
              </BaseButton>

              <BaseButton
                type="submit"
                :loading="isSubmitting"
                :disabled="
                  isSubmitting
                  || isFormOptionsLoading
                  || Boolean(formOptionsError)
                  || !isFormValid
                "
              >
                Cadastrar Instrutor
              </BaseButton>
            </footer>
          </form>
        </section>
      </div>

      <!-- Modal de detalhes -->
      <div
        v-if="isDetailsOpen"
        class="instructor-page__overlay"
        @click.self="closeDetails"
      >
        <section
          class="instructor-page__modal"
          role="dialog"
          aria-modal="true"
          aria-labelledby="instructor-details-title"
        >
          <header class="instructor-page__modal-header">
            <div>
              <h2 id="instructor-details-title">Dados do Instrutor</h2>
              <p>Informações retornadas pelo cadastro.</p>
            </div>
          </header>

          <div v-if="isDetailsLoading" class="instructor-page__state">
            Carregando dados...
          </div>

          <form
            v-else-if="selectedInstructor"
            class="instructor-page__form instructor-page__details-form"
            @submit.prevent
          >
            <div class="instructor-page__field">
              <label for="instructor-details-name">Nome</label>
              <input
                id="instructor-details-name"
                type="text"
                class="instructor-page__readonly-input"
                :value="selectedInstructor.name"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-details-email">E-mail</label>
              <input
                id="instructor-details-email"
                type="email"
                class="instructor-page__readonly-input"
                :value="selectedInstructor.email"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-details-course">Curso</label>
              <input
                id="instructor-details-course"
                type="text"
                class="instructor-page__readonly-input"
                :value="selectedInstructor.course || '—'"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-details-status">Situação</label>
              <input
                id="instructor-details-status"
                type="text"
                class="instructor-page__readonly-input"
                :value="selectedInstructor.isActive ? 'Ativo' : 'Inativo'"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-details-created-at">Data de cadastro</label>
              <input
                id="instructor-details-created-at"
                type="text"
                class="instructor-page__readonly-input"
                :value="formatDate(selectedInstructor.creatAt)"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-details-deleted-at">Data de exclusão</label>
              <input
                id="instructor-details-deleted-at"
                type="text"
                class="instructor-page__readonly-input"
                :value="formatDate(selectedInstructor.deletedAt)"
                readonly
                aria-readonly="true"
              />
            </div>
          </form>

          <footer class="instructor-page__form-actions">
            <BaseButton type="button" @click="closeDetails">
              Fechar
            </BaseButton>
          </footer>
        </section>
      </div>

      <!-- Modal de alteração -->
      <div
        v-if="isEditOpen"
        class="instructor-page__overlay"
      >
        <section
          class="instructor-page__modal"
          role="dialog"
          aria-modal="true"
          aria-labelledby="instructor-edit-title"
        >
          <header class="instructor-page__modal-header">
            <div>
              <h2 id="instructor-edit-title">Alterar Instrutor</h2>
            </div>
          </header>

          <div v-if="isEditLoading" class="instructor-page__state">
            Carregando dados...
          </div>

          <form
            v-else-if="selectedInstructor"
            class="instructor-page__form instructor-page__details-form"
            @submit.prevent="confirmEdit"
          >
            <div class="instructor-page__field">
              <label for="instructor-edit-name">Nome do instrutor</label>
              <input
                id="instructor-edit-name"
                type="text"
                class="instructor-page__readonly-input"
                :value="selectedInstructor.name"
                readonly
                aria-readonly="true"
              />
            </div>

            <div class="instructor-page__field">
              <label for="instructor-edit-course">Curso</label>
              <select
                id="instructor-edit-course"
                v-model.number="editCourseId"
                required
                :disabled="isSubmitting || courses.length === 0"
              >
                <option :value="null" disabled>Selecione um curso</option>
                <option
                  v-if="
                    editCourseId !== null
                    && !courses.some((course) => course.id === editCourseId)
                  "
                  :value="editCourseId"
                >
                  {{ selectedInstructor.course }}
                </option>
                <option
                  v-for="course in courses"
                  :key="course.id"
                  :value="course.id"
                >
                  {{ course.name }}
                </option>
              </select>
              <small v-if="courses.length === 0">
                Não há cursos disponíveis para alteração.
              </small>
            </div>

            <div class="instructor-page__field">
              <label for="instructor-active">Situação</label>
              <select
                id="instructor-active"
                v-model="editActive"
                :disabled="isSubmitting"
              >
                <option :value="true">Ativo</option>
                <option :value="false">Inativo</option>
              </select>
            </div>

            <footer class="instructor-page__form-actions">
              <BaseButton
                type="button"
                variant="secondary"
                :disabled="isSubmitting"
                @click="closeEdit"
              >
                Cancelar
              </BaseButton>

              <BaseButton
                type="submit"
                :loading="isSubmitting"
                :disabled="
                  isSubmitting
                  || isEditLoading
                  || editCourseId === null
                  || !courses.some((course) => course.id === editCourseId)
                "
              >
                Confirmar atualização
              </BaseButton>
            </footer>
          </form>

        </section>
      </div>

      <!-- Confirmação de exclusão -->
      <div
        v-if="isDeleteOpen"
        class="instructor-page__overlay"
        @click.self="closeDeleteConfirmation"
      >
        <section
          class="instructor-page__modal instructor-page__modal--compact"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="instructor-delete-title"
          aria-describedby="instructor-delete-description"
        >
          <header class="instructor-page__modal-header">
            <div>
              <h2 id="instructor-delete-title">Excluir instrutor</h2>
            </div>
            <button
              type="button"
              class="instructor-page__modal-close"
              aria-label="Fechar confirmação"
              :disabled="isSubmitting"
              @click="closeDeleteConfirmation"
            >
              ×
            </button>
          </header>

          <p id="instructor-delete-description">
            Tem certeza que deseja excluir
            <strong>{{ instructorToDelete?.name }}</strong>?
            Essa ação não poderá ser desfeita.
          </p>

          <footer class="instructor-page__form-actions">
            <BaseButton
              type="button"
              variant="secondary"
              :disabled="isSubmitting"
              @click="closeDeleteConfirmation"
            >
              Cancelar
            </BaseButton>
            <BaseButton
              type="button"
              variant="danger"
              :loading="isSubmitting"
              :disabled="isSubmitting"
              @click="confirmDelete"
            >
              Excluir
            </BaseButton>
          </footer>
        </section>
      </div>
    </Teleport>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import BaseIcon from '@/core/components/base/BaseIcon/BaseIcon.vue'
import { useAuthStore } from '@/modules/auth/stores/Auth.store'
import { courseService } from '@/modules/business/services/Course.service'
import { instructorService } from '@/modules/business/services/Instructor.service'
import { userService } from '@/modules/business/services/User.service'
import type { Course } from '@/modules/business/types/Course.types'
import type {
  Instructor,
  InstructorCreatePayload,
  InstructorSummary,
} from '@/modules/business/types/Instructor.types'
import type { UserOption } from '@/modules/business/types/User.types'

/* ============================================================
   Dependências
   ============================================================ */
const authStore = useAuthStore()

/* ============================================================
   Estado da página
   ============================================================ */
const instructors = ref<InstructorSummary[]>([])
const users = ref<UserOption[]>([])
const courses = ref<Course[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const isFormOptionsLoading = ref(false)
const formOptionsError = ref('')

const searchTerm = ref('')
const currentPage = ref(1)
const pageSize = 10

const isFormOpen = ref(false)
const isDetailsOpen = ref(false)
const isDetailsLoading = ref(false)
const isEditOpen = ref(false)
const isEditLoading = ref(false)
const editActive = ref(true)
const editCourseId = ref<number | null>(null)
const isDeleteOpen = ref(false)

const selectedInstructor = ref<Instructor | null>(null)
const instructorToDelete = ref<InstructorSummary | null>(null)

const form = ref({
  id_User: null as number | null,
  id_course: null as number | null,
})

type Feedback = {
  message: string
  type: 'success' | 'error'
}
const feedback = ref<Feedback | null>(null)

/* ============================================================
   Computed
   ============================================================ */
const availableUsers = computed(() =>
  users.value.filter((user) =>
    user.active
    && !instructors.value.some(
      (instructor) => instructor.email.toLocaleLowerCase() === user.email.toLocaleLowerCase(),
    ),
  ),
)

const isFormValid = computed(() =>
  availableUsers.value.some((user) => user.id === form.value.id_User)
  && courses.value.some((course) => course.id === form.value.id_course),
)

const filteredInstructors = computed(() => {
  const term = searchTerm.value.trim().toLocaleLowerCase()

  if (!term) return instructors.value

  return instructors.value.filter((instructor) =>
    [instructor.name, instructor.email]
      .some((value) => value.toLocaleLowerCase().includes(term)),
  )
})

const totalPages = computed(() =>
  Math.max(1, Math.ceil(filteredInstructors.value.length / pageSize)),
)

const paginatedInstructors = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredInstructors.value.slice(start, start + pageSize)
})

watch(searchTerm, () => {
  currentPage.value = 1
})

/* ============================================================
   Helpers
   ============================================================ */

/** Exibe uma mensagem de feedback. */
const notify = (
  message: string,
  type: Feedback['type'] = 'success',
): void => {
  feedback.value = { message, type }
}

/** Fecha o feedback e retorna à página principal. */
const dismissFeedback = (): void => {
  feedback.value = null
  isFormOpen.value = false
  isDetailsOpen.value = false
  isEditOpen.value = false
  isDeleteOpen.value = false
  selectedInstructor.value = null
  instructorToDelete.value = null
}

/**
 * Obtém o token da sessão atual.
 * Interrompe a operação quando não existe token.
 */
const getAccessToken = (): string | null => {
  const token = authStore.session?.accessToken

  if (!token) {
    notify('Sua sessão expirou. Entre novamente para continuar.', 'error')
    return null
  }

  return token
}

/** Formata uma data ISO para o padrão brasileiro. */
const formatDate = (value?: string | null): string => {
  if (!value) return '—'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) return '—'

  return new Intl.DateTimeFormat('pt-BR').format(date)
}

/* ============================================================
   Consulta da listagem
   ============================================================ */

/** Carrega os instrutores retornados pelo endpoint de listagem. */
const loadInstructors = async (): Promise<void> => {
  const token = getAccessToken()
  if (!token) return

  isLoading.value = true

  try {
    instructors.value = await instructorService.getAll(token)
    currentPage.value = 1
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar os instrutores.',
      'error',
    )
  } finally {
    isLoading.value = false
  }
}

/* ============================================================
   Cadastro
   ============================================================ */

/** Abre o formulário e limpa os campos. */
const openCreateForm = (): void => {
  form.value = {
    id_User: null,
    id_course: null,
  }
  formOptionsError.value = ''

  dismissFeedback()
  isFormOpen.value = true
  void loadFormOptions()
}

/** Carrega as opções válidas de usuário e curso para o cadastro. */
const loadFormOptions = async (): Promise<void> => {
  const token = getAccessToken()
  if (!token) return

  isFormOptionsLoading.value = true
  formOptionsError.value = ''

  try {
    const [availableUsers, availableCourses] = await Promise.all([
      userService.getAll(token),
      courseService.getAll(token),
    ])

    users.value = availableUsers
    courses.value = availableCourses
  } catch (error) {
    formOptionsError.value = error instanceof Error
      ? error.message
      : 'Não foi possível carregar usuários e cursos.'
  } finally {
    isFormOptionsLoading.value = false
  }
}

/** Fecha o formulário. */
const closeForm = (): void => {
  isFormOpen.value = false
}

/** Valida e envia o cadastro para a API. */
const handleCreate = async (): Promise<void> => {
  if (!isFormValid.value) {
    notify('Selecione um usuário e um curso válidos.', 'error')
    return
  }

  const token = getAccessToken()
  if (!token) return

  const payload: InstructorCreatePayload = {
    id_User: Number(form.value.id_User),
    id_course: Number(form.value.id_course),
  }

  isSubmitting.value = true

  try {
    await instructorService.create(payload, token)
    closeForm()
    await loadInstructors()
    notify('Instrutor cadastrado com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível cadastrar o instrutor.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

/* ============================================================
   Visualização
   ============================================================ */

/** Consulta os dados completos do instrutor selecionado. */
const openDetails = async (
  instructor: InstructorSummary,
): Promise<void> => {
  const token = getAccessToken()
  if (!token) return

  selectedInstructor.value = null
  isDetailsOpen.value = true
  isDetailsLoading.value = true

  try {
    selectedInstructor.value = await instructorService.getById(
      instructor.id,
      token,
    )
  } catch (error) {
    isDetailsOpen.value = false
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível consultar o instrutor.',
      'error',
    )
  } finally {
    isDetailsLoading.value = false
  }
}

/** Fecha o modal de detalhes. */
const closeDetails = (): void => {
  isDetailsOpen.value = false
  selectedInstructor.value = null
}

/* ============================================================
   Alteração
   ============================================================ */

/** Abre o formulário de alteração do instrutor. */
const openEdit = async (
  instructor: InstructorSummary,
): Promise<void> => {
  const token = getAccessToken()
  if (!token) return

  selectedInstructor.value = null
  editActive.value = true
  editCourseId.value = null
  isEditOpen.value = true
  isEditLoading.value = true

  try {
    const [instructorDetails, availableCourses] = await Promise.all([
      instructorService.getById(instructor.id, token),
      courseService.getAll(token),
    ])

    selectedInstructor.value = instructorDetails
    courses.value = availableCourses
    editActive.value = instructorDetails.isActive
    const currentCourse = availableCourses.find(
      (course) => course.id === instructorDetails.idCourse,
    ) ?? availableCourses.find(
      (course) =>
        course.name.trim().toLocaleLowerCase()
        === instructorDetails.course.trim().toLocaleLowerCase(),
    )
    editCourseId.value = currentCourse?.id ?? instructorDetails.idCourse ?? null
  } catch (error) {
    isEditOpen.value = false
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar o instrutor.',
      'error',
    )
  } finally {
    isEditLoading.value = false
  }
}

/** Fecha o formulário de alteração. */
const closeEdit = (): void => {
  if (isSubmitting.value) return
  isEditOpen.value = false
  selectedInstructor.value = null
}

/** Confirma a alteração da situação do instrutor. */
const confirmEdit = async (): Promise<void> => {
  const token = getAccessToken()
  const instructor = selectedInstructor.value
  if (!token || !instructor) return

  if (
    editCourseId.value === null
    || !courses.value.some((course) => course.id === editCourseId.value)
  ) {
    notify('Selecione um curso válido.', 'error')
    return
  }

  isSubmitting.value = true

  try {
    await instructorService.update(
      instructor.idInstructor,
      {
        idCourse: editCourseId.value,
        active: editActive.value,
      },
      token,
    )
    closeEdit()
    await loadInstructors()
    notify('Instrutor atualizado com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível atualizar o instrutor.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

/* ============================================================
   Situação
   ============================================================ */

/**
 * Atualiza a situação do instrutor.
 *
 * O endpoint PATCH recebe o curso selecionado e a situação.
 */
const changeStatus = async (
  instructor: InstructorSummary,
): Promise<void> => {
  const token = getAccessToken()
  if (!token) return

  isSubmitting.value = true

  try {
    const instructorDetails = await instructorService.getById(instructor.id, token)
    const active = !instructorDetails.isActive

    await instructorService.update(
      instructorDetails.idInstructor,
      {
        idCourse: instructorDetails.idCourse,
        active,
      },
      token,
    )

    await loadInstructors()

    notify(
      active
        ? 'Instrutor ativado com sucesso.'
        : 'Instrutor desativado com sucesso.',
    )
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível atualizar a situação do instrutor.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

/* ============================================================
   Exclusão
   ============================================================ */

/** Abre a confirmação de exclusão. */
const openDeleteConfirmation = (
  instructor: InstructorSummary,
): void => {
  instructorToDelete.value = instructor
  isDeleteOpen.value = true
}

/** Fecha a confirmação de exclusão. */
const closeDeleteConfirmation = (): void => {
  isDeleteOpen.value = false
  instructorToDelete.value = null
}

/** Confirma e executa a exclusão do instrutor. */
const confirmDelete = async (): Promise<void> => {
  const token = getAccessToken()
  const instructor = instructorToDelete.value

  if (!token || !instructor) return

  isSubmitting.value = true

  try {
    await instructorService.delete(instructor.id, token)
    closeDeleteConfirmation()
    await loadInstructors()
    notify('Instrutor excluído com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível excluir o instrutor.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

/* ============================================================
   Inicialização
   ============================================================ */
onMounted(loadInstructors)
</script>

<style scoped>
@import './InstructorPage.css';
</style>
