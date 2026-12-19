/*
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: CourseClass.types.ts
Versão........: 1.0.0

Descrição:
Contratos TypeScript alinhados aos DTOs de turmas do backend.

Responsabilidades:
- Tipar a listagem resumida de turmas.
- Tipar o payload de cadastro.
- Compartilhar a estrutura usada pelo formulário.
=========================================================
*/

export interface CourseClass {
  id: number
  userId: number | null
  userName: string | null
  courseId: number | null
  courseName: string | null
  participantIds: number[]
  createAt: string | null
  updateAt: string | null
  isActive: boolean
}

export interface CourseClassCreatePayload {
  idInstructor: number
  idCourse: number
}

export interface CourseClassUpdatePayload extends CourseClassCreatePayload {
  isActive: boolean
}

export interface CourseClassParticipantPayload {
  participantId: number
}
