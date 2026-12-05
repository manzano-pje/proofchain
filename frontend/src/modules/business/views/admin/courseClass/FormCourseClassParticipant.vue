<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: FormCourseClassParticipant.vue
Versão........: 1.0.0

Descrição:
Formulário para matricular um participante ativo em uma turma.
=========================================================
-->

<template>
  <div class="course-class-participant-form">
    <h2 id="course-class-participant-title" class="course-class-participant-form__title">
      Cadastrar aluno na turma
    </h2>
    <p class="course-class-participant-form__class">
      <strong>Curso:</strong> {{ courseClass.courseName || '—' }}
      <span aria-hidden="true"> · </span>
      <strong>Instrutor:</strong> {{ courseClass.userName || '—' }}
    </p>

    <form @submit.prevent="handleSubmit">
      <fieldset class="course-class-participant-form__fieldset">
        <legend>Selecione um participante ativo</legend>

        <p v-if="loading" class="course-class-participant-form__state" role="status">
          Carregando participantes ativos...
        </p>
        <p
          v-else-if="participants.length === 0"
          class="course-class-participant-form__state"
        >
          Não há participantes ativos para cadastrar.
        </p>
        <ul v-else class="course-class-participant-form__list">
          <li
            v-for="participant in participants"
            :key="participant.id"
            class="course-class-participant-form__item"
          >
            <label
              class="course-class-participant-form__option"
              :class="{
                'course-class-participant-form__option--disabled':
                  isAlreadyEnrolled(participant.id),
              }"
            >
              <input
                v-model.number="selectedParticipantId"
                type="radio"
                name="course-class-participant"
                :value="participant.id"
                :disabled="isAlreadyEnrolled(participant.id) || submitting"
              />
              <span>{{ participant.name }}</span>
              <small v-if="isAlreadyEnrolled(participant.id)">
                Já cadastrado nesta turma
              </small>
            </label>
          </li>
        </ul>
      </fieldset>

      <div class="course-class-participant-form__actions">
        <BaseButton
          type="button"
          variant="secondary"
          :disabled="submitting"
          @click="emit('cancel')"
        >
          Cancelar
        </BaseButton>
        <BaseButton
          type="submit"
          :loading="submitting"
          :disabled="loading || submitting || selectedParticipantId === null"
        >
          Matricular aluno
        </BaseButton>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import type { CourseClass } from '@/modules/business/types/CourseClass.types'
import type { ParticipantOption } from '@/modules/business/types/Participant.types'

const props = defineProps<{
  courseClass: CourseClass
  participants: ParticipantOption[]
  loading: boolean
  submitting: boolean
}>()

const emit = defineEmits<{
  (e: 'submit', participantId: number): void
  (e: 'cancel'): void
}>()

const selectedParticipantId = ref<number | null>(null)

const isAlreadyEnrolled = (participantId: number): boolean =>
  props.courseClass.participantIds.includes(participantId)

const handleSubmit = () => {
  if (selectedParticipantId.value === null) return
  emit('submit', selectedParticipantId.value)
}
</script>

<style scoped>
.course-class-participant-form__title {
  margin: 0 0 var(--space-sm);
  color: var(--text-primary);
  font-size: var(--font-2xl);
  font-weight: var(--weight-bold);
}

.course-class-participant-form__class {
  margin: 0 0 var(--space-lg);
  color: var(--text-secondary);
  font-size: var(--font-sm);
}

.course-class-participant-form__fieldset {
  min-width: 0;
  margin: 0;
  padding: 0;
  border: 0;
}

.course-class-participant-form__fieldset legend {
  margin-bottom: var(--space-sm);
  color: var(--text-primary);
  font-size: var(--font-sm);
  font-weight: var(--weight-semibold);
}

.course-class-participant-form__list {
  max-height: 48vh;
  margin: 0;
  padding: 0;
  overflow-y: auto;
  list-style: none;
  border: var(--border-width-thin) solid var(--border);
  border-radius: var(--radius-md);
}

.course-class-participant-form__item + .course-class-participant-form__item {
  border-top: var(--border-width-thin) solid var(--border);
}

.course-class-participant-form__option {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-height: 2.75rem;
  padding: var(--space-sm) var(--space-md);
  color: var(--text-primary);
  cursor: pointer;
}

.course-class-participant-form__option--disabled {
  color: var(--text-muted);
  cursor: not-allowed;
}

.course-class-participant-form__option small {
  margin-left: auto;
}

.course-class-participant-form__state {
  padding: var(--space-lg);
  color: var(--text-muted);
  text-align: center;
}

.course-class-participant-form__actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-sm);
  margin-top: var(--space-lg);
}
</style>
