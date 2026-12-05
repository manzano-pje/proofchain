/*
=========================================================
Projeto.......: ProofChain
Módulo........: Business / Turmas
Arquivo.......: CourseClass.service.ts
Versão........: 1.0.0

Descrição:
Centraliza as chamadas HTTP do módulo de turmas.

Dependências:
- authenticatedFetch
- CourseClass.types
=========================================================
*/

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import type {
  CourseClass,
  CourseClassCreatePayload,
  CourseClassParticipantPayload,
} from '../types/CourseClass.types'

const API_URL = import.meta.env.VITE_API_URL.replace(/\/$/, '')
const COURSE_CLASS_URL = `${API_URL}/courseClass`

export const courseClassService = {
  /** GET /api/v1/courseClass/list */
  async getAll(token: string): Promise<CourseClass[]> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/list`,
      {
        method: 'GET',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
      },
      token,
    )

    if (response.status === 404 || response.status === 204) return []
    if (!response.ok) {
      throw new Error('Não foi possível carregar as turmas.')
    }

    return response.json() as Promise<CourseClass[]>
  },

  /** POST /api/v1/courseClass/register */
  async create(token: string, payload: CourseClassCreatePayload): Promise<void> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/register`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(payload),
      },
      token,
    )

    if (!response.ok) {
      throw new Error('Não foi possível cadastrar a turma.')
    }
  },

  /** POST /api/v1/courseClass/{courseClassId}/participants */
  async addParticipant(
    token: string,
    courseClassId: number,
    payload: CourseClassParticipantPayload,
  ): Promise<void> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/${courseClassId}/participants`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(payload),
      },
      token,
    )

    if (!response.ok) {
      const error = await response.json().catch(() => null) as
        | { message?: string }
        | null
      throw new Error(
        error?.message
          ?? `Não foi possível matricular o participante (${response.status}).`,
      )
    }
  },
}
