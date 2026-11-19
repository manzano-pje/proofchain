<!--
=========================================================
Project.......: ProofChain
Module........: Auth
Feature.......: Password Recovery
File..........: ValidateRecoveryCode.vue
Version.......: 1.0.0

Description...:
<<<<<<< HEAD
Valida o código de recuperação recebido pelo usuário.

Responsibilities:
- Validar e enviar o código ao backend.
- Manter o e-mail e o código para a etapa de redefinição.
- Apresentar os resultados pelo Modal global.
=======
Apresenta a etapa de entrada do código recebido por e-mail.

Responsibilities:
- Validar o formato do código informado.
- Orientar o usuário sobre o estado da integração.
- Apresentar mensagens pelo Modal global.
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)

Dependencies..:
- RecoveryLayout
- BaseButton
- Modal
- PasswordRecovery.service

Methodology...:
BEM
=========================================================
-->

<script setup lang="ts">
<<<<<<< HEAD
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
=======
import { computed, ref } from 'vue'
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
import { useRouter } from 'vue-router'

import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import Modal from '@/core/components/ui/Modal/Modal.vue'
import RecoveryLayout from '@/modules/auth/components/RecoveryLayout.vue'
<<<<<<< HEAD
import {
  PasswordRecoveryError,
  passwordRecoveryService,
} from '@/modules/auth/services/PasswordRecovery.service'

defineOptions({ name: 'ValidateRecoveryCodeView' })

const EMAIL_STORAGE_KEY = 'proofchain.password-recovery.email'
const TOKEN_STORAGE_KEY = 'proofchain.password-recovery.token'
const RESEND_AVAILABLE_AT_KEY = 'proofchain.password-recovery.resend-available-at'
const router = useRouter()
const email = ref(sessionStorage.getItem(EMAIL_STORAGE_KEY) ?? '')
const token = ref('')
const tokenError = ref('')
const isSubmitting = ref(false)
const isRequestingAnotherCode = ref(false)
const remainingSeconds = ref(0)
const showCountdown = ref(false)
const showModal = ref(false)
const modalType = ref<'success' | 'error'>('error')
const modalTitle = ref('')
const modalMessage = ref('')
let countdownInterval: ReturnType<typeof setInterval> | undefined
=======
import { RECOVERY_EMAIL_STORAGE_KEY } from '@/modules/auth/services/PasswordRecovery.service'

defineOptions({ name: 'ValidateRecoveryCodeView' })

const router = useRouter()
const email = ref(sessionStorage.getItem(RECOVERY_EMAIL_STORAGE_KEY) ?? '')
const token = ref('')
const tokenError = ref('')
const showModal = ref(false)
const modalType = ref<'success' | 'warning' | 'error'>('warning')
const modalTitle = ref('')
const modalMessage = ref('')
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
const maskedEmail = computed(() => {
  const [name, domain] = email.value.split('@')
  if (!name || !domain) return email.value
  return `${name.slice(0, 2)}***@${domain}`
})
<<<<<<< HEAD
const formattedCountdown = computed(() => {
  const minutes = Math.floor(remainingSeconds.value / 60)
  const seconds = remainingSeconds.value % 60
  return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`
})

onMounted(() => {
  if (!email.value) {
    void router.replace({ name: 'requestPasswordRecovery' })
    return
  }

  const availableAt = Number(sessionStorage.getItem(RESEND_AVAILABLE_AT_KEY))
  if (Number.isFinite(availableAt) && availableAt > Date.now()) {
    showCountdown.value = true
    updateCountdown(availableAt)
  } else {
    sessionStorage.removeItem(RESEND_AVAILABLE_AT_KEY)
  }
})

onBeforeUnmount(() => {
  stopCountdown()
})

function stopCountdown(): void {
  if (countdownInterval !== undefined) {
    clearInterval(countdownInterval)
    countdownInterval = undefined
  }
}

function updateCountdown(availableAt: number): void {
  stopCountdown()

  const update = (): void => {
    remainingSeconds.value = Math.max(0, Math.ceil((availableAt - Date.now()) / 1000))
    if (remainingSeconds.value === 0) {
      stopCountdown()
      sessionStorage.removeItem(RESEND_AVAILABLE_AT_KEY)
    }
  }

  update()
  if (remainingSeconds.value > 0) {
    countdownInterval = setInterval(update, 1000)
  }
}

function setResendCountdown(seconds: number): void {
  showCountdown.value = true
  if (seconds <= 0) {
    remainingSeconds.value = 0
    stopCountdown()
    sessionStorage.removeItem(RESEND_AVAILABLE_AT_KEY)
    return
  }

  const availableAt = Date.now() + seconds * 1000
  sessionStorage.setItem(RESEND_AVAILABLE_AT_KEY, String(availableAt))
  updateCountdown(availableAt)
}

function openModal(type: 'success' | 'error', title: string, message: string): void {
=======

function openModal(type: 'success' | 'warning' | 'error', title: string, message: string): void {
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
  modalType.value = type
  modalTitle.value = title
  modalMessage.value = message
  showModal.value = true
}

function closeModal(): void {
  showModal.value = false
}

<<<<<<< HEAD
function handleTokenInput(): void {
  token.value = token.value.replace(/\D/g, '').slice(0, 6)
  tokenError.value = ''
}

async function handleSubmit(): Promise<void> {
=======
function handleSubmit(): void {
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
  tokenError.value = ''

  if (!/^\d{6}$/.test(token.value)) {
    tokenError.value = 'Informe o código de 6 dígitos recebido por e-mail.'
    return
  }
<<<<<<< HEAD
  if (isSubmitting.value) return

  isSubmitting.value = true
  try {
    await passwordRecoveryService.validateCode(email.value, token.value)
    sessionStorage.setItem(TOKEN_STORAGE_KEY, token.value)
    closeModal()
    void router.push({ name: 'resetPassword' })
  } catch (error) {
    const message =
      error instanceof Error
        ? error.message
        : 'Não foi possível validar o código informado. Tente novamente.'
    openModal('error', 'Código não validado', message)
  } finally {
    isSubmitting.value = false
  }
}

async function requestAnotherCode(): Promise<void> {
  if (remainingSeconds.value > 0 || isRequestingAnotherCode.value) return

  isRequestingAnotherCode.value = true
  try {
    await passwordRecoveryService.requestCode(email.value)
    setResendCountdown(180)
    openModal('success', 'Código enviado', 'Confira seu e-mail para obter o novo código.')
  } catch (error) {
    if (error instanceof PasswordRecoveryError && error.resendTimeSeconds !== undefined) {
      setResendCountdown(error.resendTimeSeconds)
    }

    const message =
      error instanceof Error
        ? error.message
        : 'Não foi possível solicitar um novo código. Tente novamente.'
    openModal('error', 'Não foi possível solicitar outro código', message)
  } finally {
    isRequestingAnotherCode.value = false
  }
=======

  // TODO: Conectar à validação do backend após ela deixar de alterar a senha.
  openModal(
    'warning',
    'Validação indisponível',
    'Não foi possível validar o código neste momento. Tente novamente mais tarde.',
  )
}

function requestAnotherCode(): void {
  closeModal()
  void router.push({ name: 'requestPasswordRecovery' })
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
}
</script>

<template>
  <RecoveryLayout>
    <template #header>
      <header class="login__header">
        <h2 id="recovery-code-title">Confira seu e-mail</h2>
        <p class="recovery__description">
<<<<<<< HEAD
          Informe o código de verificação enviado para
          <strong class="recovery__email">{{ maskedEmail }}</strong
          >.
=======
          Se houver uma conta associada a <strong class="recovery__email">{{ maskedEmail }}</strong>,
          enviaremos um código de recuperação.
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
        </p>
      </header>
    </template>

    <form class="login__form" novalidate @submit.prevent="handleSubmit">
      <div class="login__field">
        <label for="recovery-code">Código de verificação</label>
        <div class="login__input-wrap">
          <input
            id="recovery-code"
            v-model="token"
            type="text"
            inputmode="numeric"
            autocomplete="one-time-code"
            maxlength="6"
            placeholder="000000"
            :aria-invalid="Boolean(tokenError)"
            :aria-describedby="tokenError ? 'recovery-code-error' : undefined"
<<<<<<< HEAD
            @input="handleTokenInput"
=======
            @input="
              token = token.replace(/\D/g, '').slice(0, 6);
              tokenError = ''
            "
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
          />
        </div>
        <p v-if="tokenError" id="recovery-code-error" class="login__error" aria-live="polite">
          {{ tokenError }}
        </p>
      </div>

<<<<<<< HEAD
      <BaseButton
        type="submit"
        variant="primary"
        class="login__buttom"
        size="lg"
        full-width
        :loading="isSubmitting"
      >
        {{ isSubmitting ? 'Validando...' : 'Validar código' }}
      </BaseButton>

      <a
        href="#"
        class="recovery__back-link"
        :aria-disabled="remainingSeconds > 0 || isRequestingAnotherCode"
        :tabindex="remainingSeconds > 0 || isRequestingAnotherCode ? -1 : 0"
        @click.prevent="requestAnotherCode"
      >
        {{ isRequestingAnotherCode ? 'Solicitando...' : 'Solicitar outro código' }}
      </a>
      <p v-if="showCountdown" class="recovery__countdown" aria-live="polite">
        {{
          remainingSeconds > 0
            ? 'Você poderá solicitar outro código em'
            : 'Você já pode solicitar outro código:'
        }}
        {{ formattedCountdown }}
      </p>
=======
      <BaseButton type="submit" variant="primary" class="login__buttom" size="lg" full-width>
        Validar código
      </BaseButton>

      <RouterLink class="recovery__back-link" :to="{ name: 'requestPasswordRecovery' }">
        Solicitar outro código
      </RouterLink>
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
      <RouterLink class="recovery__back-link" :to="{ name: 'login' }">
        Voltar para o login
      </RouterLink>
    </form>

    <Modal :visible="showModal" :type="modalType" :title="modalTitle" @close="closeModal">
      <p>{{ modalMessage }}</p>

      <template #actions>
        <BaseButton
          type="button"
          variant="primary"
          class="modal__button modal__button--primary"
<<<<<<< HEAD
          @click="closeModal"
        >
          {{ modalType === 'error' ? 'Fechar' : 'Continuar' }}
=======
          @click="requestAnotherCode"
        >
          Solicitar novo código
        </BaseButton>
        <BaseButton
          type="button"
          variant="secondary"
          class="modal__button modal__button--secondary"
          @click="closeModal"
        >
          Fechar
>>>>>>> 828db4e (feat: criação de interface e regra de negócios para recuperação de dados)
        </BaseButton>
      </template>
    </Modal>
  </RecoveryLayout>
</template>
