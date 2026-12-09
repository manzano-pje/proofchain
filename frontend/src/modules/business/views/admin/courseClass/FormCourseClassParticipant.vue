<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: FormCourseClassParticipant.vue
Versão........: 1.1.0

Descrição:
Formulário para matricular um participante ativo em uma turma.

Responsabilidades:
- Exibir o resumo da turma selecionada (curso e instrutor).
- Listar participantes ativos indicando os já matriculados.
- Validar seleção e emitir o identificador do participante para matrícula.
=========================================================
-->

<template>
  <div class="course-class-participant-form">
    <p class="course-class-participant-form__class">
      <strong>Curso:</strong> {{ courseClass.courseName || '—' }}
      <span aria-hidden="true"> · </span>
      <strong>Instrutor:</strong> {{ courseClass.userName || '—' }}
    </p>

    <form @submit.prevent="handleSubmit">
      <fieldset class="course-class-participant-form__fieldset">
        <legend class="course-class-participant-form__legend">
          Selecione um participante ativo
        </legend>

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
              <small
                v-if="isAlreadyEnrolled(participant.id)"
                class="course-class-participant-form__badge"
              >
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
          Cadastrar aluno
        </BaseButton>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import './FormCourseClassParticipant.css'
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

watch(
  () => props.courseClass.id,
  () => {
    selectedParticipantId.value = null
  },
)

const isAlreadyEnrolled = (participantId: number): boolean =>
  props.courseClass.participantIds.includes(participantId)

const handleSubmit = () => {
  if (selectedParticipantId.value === null) return
  emit('submit', selectedParticipantId.value)
}
</script>
