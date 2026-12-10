<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Users / Usuários
Arquivo.......: FormUser.vue
Versão........: 1.0.0

Descrição:
Formulário reutilizável para cadastro, atualização e visualização
de usuários da instituição.

Responsabilidades:
- Cadastrar novo usuário (nome, e-mail, perfil, senha e confirmar senha).
- Atualizar usuário existente (e-mail somente leitura, nome, perfil e status).
- Exibir dados completos do usuário em modo visualização (incluindo data de criação).
- Validar restrições alinhadas ao UserRequestDto e UserUpdateDto.
=========================================================
-->

<template>
  <div class="form-user">
    <h2 class="form-user__title">
      {{ modalTitle }}
    </h2>

    <form class="form-user__body" novalidate @submit.prevent="handleSubmit">
      <div class="form-user__field">
        <label for="user-name" class="form-user__label">
          Nome completo
        </label>
        <input
          id="user-name"
          v-model="form.name"
          type="text"
          maxlength="150"
          class="form-user__input"
          placeholder="Ex: Paulo Manzano"
          :disabled="isReadOnly || submitting"
        />
        <span v-if="errors.name" class="form-user__error">
          {{ errors.name }}
        </span>
      </div>

      <div class="form-user__field">
        <label for="user-email" class="form-user__label">
          E-mail
        </label>
        <input
          id="user-email"
          v-model="form.email"
          type="email"
          maxlength="150"
          class="form-user__input"
          placeholder="usuario@empresa.com.br"
          :disabled="mode !== 'create' || submitting"
        />
        <span v-if="errors.email" class="form-user__error">
          {{ errors.email }}
        </span>
      </div>

      <div class="form-user__field">
        <label for="user-role" class="form-user__label">
          Perfil de acesso
        </label>
        <select
          id="user-role"
          v-model="form.role"
          class="form-user__select"
          :disabled="isReadOnly || submitting"
        >
          <option value="" disabled>Selecione um perfil</option>
          <option
            v-for="option in roleOptions"
            :key="option.value"
            :value="option.value"
          >
            {{ option.label }}
          </option>
        </select>
        <span v-if="errors.role" class="form-user__error">
          {{ errors.role }}
        </span>
      </div>

      <template v-if="mode === 'create'">
        <div class="form-user__field">
          <label for="user-password" class="form-user__label">
            Senha
          </label>
          <div class="form-user__password-wrapper">
            <input
              id="user-password"
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              maxlength="100"
              autocomplete="new-password"
              class="form-user__input form-user__input--password"
              placeholder="Mínimo 8 caracteres"
              :disabled="submitting"
            />
            <button
              type="button"
              class="form-user__password-toggle"
              :aria-label="showPassword ? 'Ocultar senha' : 'Mostrar senha'"
              :disabled="submitting"
              @click="showPassword = !showPassword"
            >
              <svg class="form-user__toggle-icon" viewBox="0 0 24 24" aria-hidden="true">
                <template v-if="showPassword">
                  <path d="M17.94 17.94A10.9 10.9 0 0 1 12 20c-6.4 0-10-8-10-8a18.5 18.5 0 0 1 5.06-5.94" />
                  <path d="M9.9 4.24A9.1 9.1 0 0 1 12 4c6.4 0 10 8 10 8a18.5 18.5 0 0 1-2.16 3.19" />
                  <path d="M14.12 14.12a3 3 0 1 1-4.24-4.24" />
                  <path d="M1 1l22 22" />
                </template>
                <template v-else>
                  <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
                  <circle cx="12" cy="12" r="3" />
                </template>
              </svg>
            </button>
          </div>
          <span v-if="errors.password" class="form-user__error">
            {{ errors.password }}
          </span>
        </div>

        <div class="form-user__field">
          <label for="user-confirm-password" class="form-user__label">
            Confirmar senha
          </label>
          <div class="form-user__password-wrapper">
            <input
              id="user-confirm-password"
              v-model="form.confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              maxlength="100"
              autocomplete="new-password"
              class="form-user__input form-user__input--password"
              placeholder="Repita a senha"
              :disabled="submitting"
            />
            <button
              type="button"
              class="form-user__password-toggle"
              :aria-label="showConfirmPassword ? 'Ocultar confirmação de senha' : 'Mostrar confirmação de senha'"
              :disabled="submitting"
              @click="showConfirmPassword = !showConfirmPassword"
            >
              <svg class="form-user__toggle-icon" viewBox="0 0 24 24" aria-hidden="true">
                <template v-if="showConfirmPassword">
                  <path d="M17.94 17.94A10.9 10.9 0 0 1 12 20c-6.4 0-10-8-10-8a18.5 18.5 0 0 1 5.06-5.94" />
                  <path d="M9.9 4.24A9.1 9.1 0 0 1 12 4c6.4 0 10 8 10 8a18.5 18.5 0 0 1-2.16 3.19" />
                  <path d="M14.12 14.12a3 3 0 1 1-4.24-4.24" />
                  <path d="M1 1l22 22" />
                </template>
                <template v-else>
                  <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
                  <circle cx="12" cy="12" r="3" />
                </template>
              </svg>
            </button>
          </div>
          <span v-if="errors.confirmPassword" class="form-user__error">
            {{ errors.confirmPassword }}
          </span>
        </div>
      </template>

      <template v-else>
        <div class="form-user__field">
          <label for="user-created-at" class="form-user__label">
            Data de criação
          </label>
          <input
            id="user-created-at"
            type="text"
            class="form-user__input"
            :value="formattedCreateAt"
            disabled
          />
        </div>

        <div class="form-user__field">
          <label class="form-user__checkbox-label">
            <input
              v-model="form.isActive"
              type="checkbox"
              :disabled="isReadOnly || submitting"
            />
            Usuário ativo
          </label>
        </div>
      </template>

      <div class="form-user__actions">
        <BaseButton
          type="button"
          variant="secondary"
          :disabled="submitting"
          @click="emit('cancel')"
        >
          {{ isReadOnly ? 'Fechar' : 'Cancelar' }}
        </BaseButton>
        <BaseButton
          v-if="!isReadOnly"
          type="submit"
          :loading="submitting"
          :disabled="submitting"
        >
          {{ mode === 'edit' ? 'Confirmar atualização' : 'Salvar' }}
        </BaseButton>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import './FormUser.css'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import {
  USER_ROLE_OPTIONS,
  type User,
  type UserCreatePayload,
  type UserRole,
  type UserUpdatePayload,
} from '../types/User.types'

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/

const props = withDefaults(
  defineProps<{
    mode?: 'create' | 'edit' | 'view'
    initialData?: User | null
    submitting?: boolean
  }>(),
  {
    mode: 'create',
    initialData: null,
    submitting: false,
  },
)

const emit = defineEmits<{
  (e: 'submit', payload: UserCreatePayload): void
  (e: 'update', payload: UserUpdatePayload): void
  (e: 'cancel'): void
}>()

const roleOptions = USER_ROLE_OPTIONS
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const form = reactive({
  name: '',
  email: '',
  role: '' as UserRole | '',
  password: '',
  confirmPassword: '',
  isActive: true,
})

const errors = reactive({
  name: '',
  email: '',
  role: '',
  password: '',
  confirmPassword: '',
})

const isReadOnly = computed(() => props.mode === 'view')

const modalTitle = computed(() => {
  if (props.mode === 'view') return 'Visualizar Usuário'
  if (props.mode === 'edit') return 'Atualizar Usuário'
  return 'Novo Usuário'
})

const formattedCreateAt = computed(() => {
  const value = props.initialData?.createAt
  if (!value) return '—'

  const parsed = new Date(value)
  if (Number.isNaN(parsed.getTime())) return '—'

  return new Intl.DateTimeFormat('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  }).format(parsed)
})

const clearErrors = (): void => {
  errors.name = ''
  errors.email = ''
  errors.role = ''
  errors.password = ''
  errors.confirmPassword = ''
}

const normalizeEditableRole = (role?: User['role']): UserRole | '' => {
  if (role === 'ADMIN' || role === 'USER') return role
  return ''
}

watch(
  () => [props.mode, props.initialData] as const,
  ([mode, initialData]) => {
    showPassword.value = false
    showConfirmPassword.value = false
    clearErrors()

    if (mode === 'create' || !initialData) {
      form.name = ''
      form.email = ''
      form.role = ''
      form.password = ''
      form.confirmPassword = ''
      form.isActive = true
      return
    }

    form.name = initialData.name ?? ''
    form.email = initialData.email ?? ''
    form.role = normalizeEditableRole(initialData.role)
    form.password = ''
    form.confirmPassword = ''
    form.isActive = initialData.active ?? true
  },
  { immediate: true },
)

const validate = (): boolean => {
  clearErrors()

  const trimmedName = form.name.trim()
  if (!trimmedName) {
    errors.name = 'O nome é obrigatório.'
  } else if (trimmedName.length > 150) {
    errors.name = 'O nome deve possuir no máximo 150 caracteres.'
  }

  if (props.mode === 'create') {
    const trimmedEmail = form.email.trim()
    if (!trimmedEmail) {
      errors.email = 'O e-mail é obrigatório.'
    } else if (!EMAIL_REGEX.test(trimmedEmail)) {
      errors.email = 'Informe um e-mail válido.'
    } else if (trimmedEmail.length > 150) {
      errors.email = 'O e-mail deve possuir no máximo 150 caracteres.'
    }
  }

  if (!form.role) {
    errors.role = 'O perfil de acesso é obrigatório.'
  }

  if (props.mode === 'create') {
    if (!form.password) {
      errors.password = 'A senha é obrigatória.'
    } else if (form.password.length < 8 || form.password.length > 100) {
      errors.password = 'A senha deve possuir entre 8 e 100 caracteres.'
    }

    if (!form.confirmPassword) {
      errors.confirmPassword = 'A confirmação de senha é obrigatória.'
    } else if (form.confirmPassword !== form.password) {
      errors.confirmPassword = 'As senhas informadas não conferem.'
    }
  }

  return (
    !errors.name &&
    !errors.email &&
    !errors.role &&
    !errors.password &&
    !errors.confirmPassword
  )
}

const handleSubmit = (): void => {
  if (isReadOnly.value || !validate() || !form.role) return

  if (props.mode === 'edit') {
    emit('update', {
      name: form.name.trim(),
      role: form.role,
      isActive: form.isActive,
    })
    return
  }

  emit('submit', {
    name: form.name.trim(),
    email: form.email.trim().toLowerCase(),
    password: form.password,
    role: form.role,
  })
}
</script>
