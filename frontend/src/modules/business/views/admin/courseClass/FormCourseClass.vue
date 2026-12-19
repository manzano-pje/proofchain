<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: FormCourseClass.vue
Versão........: 1.1.0

Descrição:
Formulário reutilizável para cadastrar e atualizar turmas.

Responsabilidades:
- Selecionar instrutor e curso disponíveis.
- Permitir ativar ou desativar uma turma durante a atualização.
- Validar os campos obrigatórios.
- Emitir o payload correspondente à operação para a página pai.
=========================================================
-->

<template>
  <div class="form-course-class">
    <h2 class="form-course-class__title">
      {{ mode === 'edit' ? 'Atualizar Turma' : 'Nova Turma' }}
    </h2>

    <form class="form-course-class__body" @submit.prevent="handleSubmit">
      <div class="form-course-class__field">
        <label for="course-class-instructor" class="form-course-class__label">
          Instrutor
        </label>
        <select
          id="course-class-instructor"
          v-model.number="form.idInstructor"
          class="form-course-class__select"
          :disabled="submitting"
        >
          <option :value="null">Selecione um instrutor</option>
          <option
            v-for="instructor in instructors"
            :key="instructor.id"
            :value="instructor.id"
          >
            {{ instructor.name }}
          </option>
        </select>
        <span v-if="errors.idInstructor" class="form-course-class__error">
          {{ errors.idInstructor }}
        </span>
      </div>

      <div class="form-course-class__field">
        <label for="course-class-course" class="form-course-class__label">
          Curso
        </label>
        <select
          id="course-class-course"
          v-model.number="form.idCourse"
          class="form-course-class__select"
          :disabled="submitting"
        >
          <option :value="null">Selecione um curso</option>
          <option
            v-for="course in courses"
            :key="course.id"
            :value="course.id"
          >
            {{ course.name }}
          </option>
        </select>
        <span v-if="errors.idCourse" class="form-course-class__error">
          {{ errors.idCourse }}
        </span>
      </div>

      <div v-if="mode === 'edit'" class="form-course-class__field">
        <label class="form-course-class__checkbox-label">
          <input
            v-model="form.isActive"
            type="checkbox"
            :disabled="submitting"
          />
          Turma ativa
        </label>
      </div>

      <div class="form-course-class__actions">
        <BaseButton
          type="button"
          variant="secondary"
          :disabled="submitting"
          @click="emit('cancel')"
        >
          Cancelar
        </BaseButton>
        <BaseButton type="submit" :loading="submitting" :disabled="submitting">
          {{ mode === 'edit' ? 'Confirmar atualização' : 'Salvar' }}
        </BaseButton>
      </div>
    </form>
  </div>
</template>

<script setup lang="ts">
import { reactive, watch } from 'vue'
import './FormCourseClass.css'
import BaseButton from '@/core/components/base/BaseButton/BaseButton.vue'
import type { Course } from '@/modules/business/types/Course.types'
import type { InstructorSummary } from '@/modules/business/types/Instructor.types'
import type {
  CourseClass,
  CourseClassCreatePayload,
  CourseClassUpdatePayload,
} from '@/modules/business/types/CourseClass.types'

const props = withDefaults(defineProps<{
  instructors: InstructorSummary[]
  courses: Course[]
  mode?: 'create' | 'edit'
  initialData?: CourseClass | null
  submitting?: boolean
}>(), {
  mode: 'create',
  initialData: null,
  submitting: false,
})

const emit = defineEmits<{
  (e: 'submit', payload: CourseClassCreatePayload): void
  (e: 'update', payload: CourseClassUpdatePayload): void
  (e: 'cancel'): void
}>()

const form = reactive({
  idInstructor: null as number | null,
  idCourse: null as number | null,
  isActive: true,
})

const errors = reactive({
  idInstructor: '',
  idCourse: '',
})

const validate = (): boolean => {
  errors.idInstructor = form.idInstructor ? '' : 'Selecione um instrutor'
  errors.idCourse = form.idCourse ? '' : 'Selecione um curso'
  return !errors.idInstructor && !errors.idCourse
}

watch(
  () => [props.mode, props.initialData] as const,
  ([mode, initialData]) => {
    form.idInstructor = mode === 'edit' ? initialData?.userId ?? null : null
    form.idCourse = mode === 'edit' ? initialData?.courseId ?? null : null
    form.isActive = mode === 'edit' ? initialData?.isActive ?? true : true
    errors.idInstructor = ''
    errors.idCourse = ''
  },
  { immediate: true },
)

const handleSubmit = () => {
  if (!validate() || form.idInstructor === null || form.idCourse === null) return

  const payload = {
    idInstructor: form.idInstructor,
    idCourse: form.idCourse,
  }

  if (props.mode === 'edit') {
    emit('update', { ...payload, isActive: form.isActive })
    return
  }

  emit('submit', payload)
}
</script>
