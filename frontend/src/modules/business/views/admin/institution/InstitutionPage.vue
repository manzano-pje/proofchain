<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { useAuthStore } from '@/modules/auth/stores/Auth.store'
import { institutionService, type InstitutionRecord } from '@/modules/business/services/Institution.service'
import type { InstitutionUpdatePayload } from './Types'
import InstitutionForm from './InstitutionForm.vue'

const authStore = useAuthStore()
const institution = ref<InstitutionRecord | null>(null)
const isLoading = ref(false)
const isSubmitting = ref(false)
const errorMessage = ref('')
type UpdateFeedback = { message: string; type: 'success' | 'error' }
const updateFeedback = ref<UpdateFeedback | null>(null)

const readonlyData = computed(() => ({
  name: institution.value?.name ?? '',
  cnpj: institution.value?.cnpj ?? '',
  email: institution.value?.email ?? '',
}))

const initialData = computed(() => ({
  postalCode: institution.value?.postalCode ?? '',
  phone: institution.value?.phone ?? '',
  address: institution.value?.address ?? '',
  number: institution.value?.number ?? '',
  complement: institution.value?.complement ?? '',
  neighborhood: institution.value?.neighborhood ?? '',
  city: institution.value?.city ?? '',
  state: institution.value?.state ?? '',
  logoUrl: institution.value?.logoUrl ?? null,
  signatureUrl: institution.value?.signatureUrl ?? null,
}))

async function loadInstitution(): Promise<void> {
  const token = authStore.session?.accessToken
  if (!token) {
    errorMessage.value = 'Sua sessão expirou. Entre novamente para continuar.'
    return
  }

  isLoading.value = true
  errorMessage.value = ''
  try {
    institution.value = await institutionService.getCurrent(token)
  } catch (error) {
    errorMessage.value = error instanceof Error
      ? error.message
      : 'Não foi possível carregar os dados da instituição.'
  } finally {
    isLoading.value = false
  }
}

async function saveInstitution(payload: InstitutionUpdatePayload): Promise<void> {

  const token = authStore.session?.accessToken
  if (!token) {
    updateFeedback.value = {
      message: 'Sua sessão expirou. Entre novamente para continuar.',
      type: 'error',
    }
    return
  }

  isSubmitting.value = true
  errorMessage.value = ''
  updateFeedback.value = null
  try {
    await institutionService.updateCurrent(token, payload)
    if (institution.value) {
      institution.value = {
        ...institution.value,
        postalCode: payload.postalCode,
        phone: payload.phone,
        address: payload.address,
        number: payload.number,
        complement: payload.complement,
        neighborhood: payload.neighborhood,
        city: payload.city,
        state: payload.state,
      }
    }
    updateFeedback.value = {
      message: 'Dados da instituição atualizados.',
      type: 'success',
    }
  } catch (error) {
    updateFeedback.value = {
      message: error instanceof Error
        ? error.message
        : 'Não foi possível atualizar os dados da instituição.',
      type: 'error',
    }
  } finally {
    isSubmitting.value = false
  }
}

function dismissUpdateFeedback(): void {
  updateFeedback.value = null
}

onMounted(loadInstitution)
</script>

<template>
  <section class="institution-page" aria-labelledby="institution-page-title">
    <h1 id="institution-page-title">Instituição</h1>

    <p v-if="isLoading" role="status">Carregando dados da instituição...</p>
    <p v-if="errorMessage" class="institution-page__message institution-page__message--error" role="alert">
      {{ errorMessage }}
    </p>

    <button v-if="errorMessage && !institution" type="button" @click="loadInstitution">
      Tentar novamente
    </button>

    <InstitutionForm
      v-if="institution"
      :readonly-data="readonlyData"
      :initial-data="initialData"
      :submitting="isSubmitting"
      :uploads-enabled="true"
      @submit="saveInstitution"
    />

    <Teleport to="body">
      <div
        v-if="updateFeedback"
        class="institution-page__feedback-backdrop"
        @click.self="dismissUpdateFeedback"
      >
        <section
          class="institution-page__feedback-modal"
          :class="`institution-page__feedback-modal--${updateFeedback.type}`"
          role="alertdialog"
          aria-modal="true"
          aria-labelledby="institution-feedback-title"
          aria-describedby="institution-feedback-message"
        >
          <h2 id="institution-feedback-title">
            {{ updateFeedback.type === 'success' ? 'Atualização concluída' : 'Não foi possível atualizar' }}
          </h2>
          <p id="institution-feedback-message">{{ updateFeedback.message }}</p>
          <button type="button" @click="dismissUpdateFeedback">OK</button>
        </section>
      </div>
    </Teleport>
  </section>
</template>

<style scoped>
.institution-page h1 {
  margin: 0 0 1.5rem;
  font-family: var(--font-heading);
  font-size: var(--heading-2);
  color: var(--brand-light);
}

.institution-page__message {
  margin: 0 0 1rem;
}

.institution-page__message--error {
  color: var(--status-error, #b42318);
}

.institution-page__feedback-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1200;
  display: grid;
  place-items: center;
  padding: var(--space-lg);
  background: var(--overlay-dark);
}

.institution-page__feedback-modal {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
  width: min(100%, 420px);
  padding: var(--space-xl);
  border: 1px solid var(--border-buttom);
  border-radius: var(--radius-md);
  background: var(--background-card-form);
  box-shadow: var(--shadow-xl);
  color: var(--text-inverse);
}

.institution-page__feedback-modal h2,
.institution-page__feedback-modal p {
  margin: 0;
}

.institution-page__feedback-modal h2 {
  color: var(--text-inverse);
  font-size: var(--font-lg);
}

.institution-page__feedback-modal p {
  color: var(--text-disabled);
  font-size: var(--font-sm);
}

.institution-page__feedback-modal--success {
  border-color: var(--success);
}

.institution-page__feedback-modal--error {
  border-color: var(--danger);
}

.institution-page__feedback-modal button {
  align-self: flex-end;
  min-width: 5rem;
  padding: var(--space-sm) var(--space-lg);
  border: 0;
  border-radius: var(--radius-sm);
  background: var(--action);
  color: var(--text-inverse);
  cursor: pointer;
}

.institution-page__feedback-modal button:focus-visible {
  outline: none;
  box-shadow: var(--shadow-focus);
}
</style>
