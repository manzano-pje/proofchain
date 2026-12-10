<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Users / Usuários
Arquivo.......: UsersPage.vue
Versão........: 1.0.0

Descrição:
Página administrativa para consultar, cadastrar, atualizar
e excluir usuários da instituição.

Responsabilidades:
- Carregar, filtrar e paginar usuários via GET /api/v1/user/list.
- Orquestrar criação (POST /register), atualização (PATCH /update/{id})
  e exclusão (DELETE /delete/{id}).
- Exibir modal de visualização/edição com nome, e-mail (somente leitura),
  perfil, status e data de criação.
- Exibir modais de confirmação e feedback no padrão visual da plataforma.
=========================================================
-->

<template>
  <div class="users-page">
    <header class="users-page__header">
      <h1 class="users-page__title">Usuários</h1>
      <div class="users-page__header-actions">
        <BaseButton type="button" @click="openCreateForm">
          Novo Usuário
        </BaseButton>
      </div>
    </header>

    <div class="users-page__filters">
      <input
        v-model="searchTerm"
        type="search"
        class="users-page__search"
        placeholder="Procurar por nome, e-mail ou perfil..."
        aria-label="Pesquisar usuários"
      />
    </div>

    <div v-if="isLoading" class="users-page__loading" role="status">
      Carregando usuários...
    </div>

    <table v-else class="users-page__table">
      <colgroup>
        <col class="users-page__name-column" />
        <col class="users-page__email-column" />
        <col class="users-page__role-column" />
        <col class="users-page__status-column" />
        <col class="users-page__actions-column" />
      </colgroup>
      <thead>
        <tr class="users-page__table-row">
          <th class="users-page__table-head">Nome</th>
          <th class="users-page__table-head">E-mail</th>
          <th class="users-page__table-head">Perfil</th>
          <th class="users-page__table-head">Situação</th>
          <th class="users-page__table-head users-page__table-head--centered">
            Ações
          </th>
        </tr>
      </thead>
      <tbody>
        <tr
          v-for="user in paginatedUsers"
          :key="user.id"
          class="users-page__table-row"
        >
          <td class="users-page__table-cell">{{ user.name || '—' }}</td>
          <td class="users-page__table-cell">{{ user.email || '—' }}</td>
          <td class="users-page__table-cell">{{ formatRole(user.role) }}</td>
          <td class="users-page__table-cell">
            <span
              class="users-page__status"
              :class="{
                'users-page__status--active': user.active,
                'users-page__status--inactive': !user.active,
              }"
            >
              {{ user.active ? 'Ativo' : 'Inativo' }}
            </span>
          </td>
          <td class="users-page__table-cell users-page__actions">
            <button
              type="button"
              class="users-page__action-button"
              :aria-label="`Visualizar usuário ${user.name}`"
              title="Visualizar usuário"
              @click="openViewForm(user)"
            >
              <svg class="users-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
            </button>
            <button
              type="button"
              class="users-page__action-button"
              :aria-label="`Editar usuário ${user.name}`"
              title="Editar usuário"
              @click="openEditForm(user)"
            >
              <svg class="users-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="m14 5 5 5M4 20l4.5-1 11-11a2.1 2.1 0 0 0-3-3l-11 11L4 20Z" />
              </svg>
            </button>
            <button
              type="button"
              class="users-page__action-button users-page__action-button--danger"
              :aria-label="`Excluir usuário ${user.name}`"
              title="Excluir usuário"
              @click="openDeleteConfirmation(user)"
            >
              <svg class="users-page__action-icon" viewBox="0 0 24 24" aria-hidden="true">
                <path d="M3 6h18M8 6V4h8v2m3 0-1 14H6L5 6m4 4v6m6-6v6" />
              </svg>
            </button>
          </td>
        </tr>
        <tr v-if="paginatedUsers.length === 0" class="users-page__table-row">
          <td colspan="5" class="users-page__table-cell users-page__table-cell--empty">
            <strong>Nenhum usuário encontrado.</strong><br />
            <span>Cadastre um usuário para começar.</span>
          </td>
        </tr>
      </tbody>
    </table>

    <nav
      v-if="totalPages > 1"
      class="users-page__pagination"
      aria-label="Paginação de usuários"
    >
      <button
        type="button"
        class="users-page__page-btn"
        :disabled="currentPage === 1"
        @click="currentPage--"
      >
        ‹
      </button>
      <span class="users-page__page-info">
        Página {{ currentPage }} de {{ totalPages }}
      </span>
      <button
        type="button"
        class="users-page__page-btn"
        :disabled="currentPage === totalPages"
        @click="currentPage++"
      >
        ›
      </button>
    </nav>

    <Teleport to="body">
      <div
        v-if="isFormOpen"
        class="users-page__form-overlay"
        @click.self="closeForm"
      >
        <div class="users-page__form-container">
          <FormUser
            :mode="formMode"
            :initial-data="selectedUser"
            :submitting="isSubmitting"
            @submit="handleFormSubmit"
            @update="handleFormUpdate"
            @cancel="closeForm"
          />
        </div>
      </div>

      <div
        v-if="pendingDeletion"
        class="users-page__confirmation-backdrop"
        @click.self="closeConfirmation"
      >
        <section
          class="users-page__confirmation-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="users-confirmation-title"
          aria-describedby="users-confirmation-description"
        >
          <h2 id="users-confirmation-title" class="users-page__confirmation-title">
            Excluir usuário
          </h2>
          <p
            id="users-confirmation-description"
            class="users-page__confirmation-description"
          >
            Tem certeza que deseja excluir o usuário
            <strong>{{ pendingDeletion.name }}</strong>
            ({{ pendingDeletion.email }})?
          </p>
          <p class="users-page__confirmation-warning">
            Essa ação é permanente e não poderá ser desfeita.
          </p>
          <div class="users-page__confirmation-actions">
            <BaseButton
              type="button"
              variant="secondary"
              :disabled="isDeleting"
              @click="closeConfirmation"
            >
              Cancelar
            </BaseButton>
            <BaseButton
              type="button"
              variant="danger"
              :loading="isDeleting"
              :disabled="isDeleting"
              @click="confirmDeleteUser"
            >
              Confirmar exclusão
            </BaseButton>
          </div>
        </section>
      </div>

      <div v-if="feedback" class="users-page__feedback-backdrop">
        <section
          class="users-page__feedback-modal"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="users-feedback-title"
        >
          <h2 id="users-feedback-title" class="users-page__feedback-title">
            {{ feedback.type === 'error' ? 'Não foi possível concluir' : 'Concluído' }}
          </h2>
          <p class="users-page__feedback-message">{{ feedback.message }}</p>
          <div class="users-page__feedback-actions">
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
import './UsersPage.css'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import { useAuthStore } from '@/modules/auth/stores/Auth.store'
import FormUser from './FormUser.vue'
import { userService } from '../services/User.service.ts'
import {
  USER_ROLE_LABELS,
  type User,
  type UserCreatePayload,
  type UserUpdatePayload,
} from '../types/User.types'

const authStore = useAuthStore()

const users = ref<User[]>([])
const isLoading = ref(false)
const isSubmitting = ref(false)
const isDeleting = ref(false)
const isFormOpen = ref(false)
const selectedUser = ref<User | null>(null)
const formMode = ref<'create' | 'edit' | 'view'>('create')
const pendingDeletion = ref<User | null>(null)

const searchTerm = ref('')
const currentPage = ref(1)
const pageSize = 10

type Feedback = { message: string; type: 'success' | 'error' }
const feedback = ref<Feedback | null>(null)

const notify = (message: string, type: Feedback['type'] = 'success'): void => {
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

const formatRole = (role: User['role']): string =>
  USER_ROLE_LABELS[role] ?? role

const filteredUsers = computed(() => {
  const term = searchTerm.value.trim().toLowerCase()
  if (!term) return users.value

  return users.value.filter((user) =>
    [user.name, user.email, formatRole(user.role)].some((value) =>
      value?.toLowerCase().includes(term),
    ),
  )
})

const totalPages = computed(() =>
  Math.max(1, Math.ceil(filteredUsers.value.length / pageSize)),
)

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredUsers.value.slice(start, start + pageSize)
})

watch(searchTerm, () => {
  currentPage.value = 1
})

watch(totalPages, (newTotal) => {
  if (currentPage.value > newTotal) {
    currentPage.value = newTotal
  }
})

const loadUsers = async (): Promise<void> => {
  const token = requireToken()
  if (!token) return

  isLoading.value = true
  try {
    users.value = await userService.getAll(token)
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível carregar os usuários.',
      'error',
    )
  } finally {
    isLoading.value = false
  }
}

const openCreateForm = (): void => {
  formMode.value = 'create'
  selectedUser.value = null
  isFormOpen.value = true
}

const openViewForm = (user: User): void => {
  formMode.value = 'view'
  selectedUser.value = { ...user }
  isFormOpen.value = true
}

const openEditForm = (user: User): void => {
  formMode.value = 'edit'
  selectedUser.value = { ...user }
  isFormOpen.value = true
}

const closeForm = (): void => {
  if (isSubmitting.value) return
  isFormOpen.value = false
  selectedUser.value = null
}

const handleFormSubmit = async (payload: UserCreatePayload): Promise<void> => {
  const token = requireToken()
  if (!token) return

  isSubmitting.value = true
  try {
    await userService.create(token, payload)
    isFormOpen.value = false
    selectedUser.value = null
    searchTerm.value = ''
    currentPage.value = 1
    await loadUsers()
    notify('Usuário cadastrado com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível cadastrar o usuário.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

const handleFormUpdate = async (payload: UserUpdatePayload): Promise<void> => {
  const token = requireToken()
  const targetUser = selectedUser.value
  if (!token || !targetUser) return

  isSubmitting.value = true
  try {
    const updatedUser = await userService.update(token, targetUser.id, payload)
    users.value = users.value.map((item) =>
      item.id === updatedUser.id ? updatedUser : item,
    )
    isFormOpen.value = false
    selectedUser.value = null
    notify('Usuário atualizado com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível atualizar o usuário.',
      'error',
    )
  } finally {
    isSubmitting.value = false
  }
}

const openDeleteConfirmation = (user: User): void => {
  pendingDeletion.value = user
}

const closeConfirmation = (): void => {
  if (isDeleting.value) return
  pendingDeletion.value = null
}

const confirmDeleteUser = async (): Promise<void> => {
  const targetUser = pendingDeletion.value
  const token = requireToken()
  if (!token || !targetUser) return

  isDeleting.value = true
  try {
    await userService.delete(token, targetUser.id)
    users.value = users.value.filter((item) => item.id !== targetUser.id)
    pendingDeletion.value = null
    notify('Usuário excluído com sucesso.')
  } catch (error) {
    notify(
      error instanceof Error
        ? error.message
        : 'Não foi possível excluir o usuário.',
      'error',
    )
  } finally {
    isDeleting.value = false
  }
}

onMounted(loadUsers)
</script>
