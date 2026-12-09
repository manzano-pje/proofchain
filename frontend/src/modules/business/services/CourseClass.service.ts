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
  CourseClassUpdatePayload,
  CourseClassParticipantPayload,
} from '../types/CourseClass.types'

const API_URL = import.meta.env.VITE_API_URL.replace(/\/$/, '')
const COURSE_CLASS_URL = `${API_URL}/courseClass`

async function getErrorMessage(
  response: Response,
  defaultMessage: string,
): Promise<string> {
  const body = await response.json().catch(() => null) as
    | { message?: string; detail?: string }
    | null

  if (body?.message) return body.message
  if (body?.detail) return body.detail

  const statusMessages: Record<number, string> = {
    400: 'Os dados enviados são inválidos.',
    401: 'Sua sessão expirou. Entre novamente.',
    403: 'Você não tem permissão para realizar esta operação.',
    404: 'O recurso solicitado não foi encontrado.',
    409: 'Conflito: verifique se já existe um cadastro com os dados informados.',
    422: 'Os dados informados não puderam ser processados.',
    500: 'Ocorreu um erro interno no servidor.',
    502: 'O servidor está temporariamente indisponível.',
    503: 'O serviço está temporariamente indisponível.',
    504: 'O servidor demorou para responder. Tente novamente.',
  }

  return statusMessages[response.status]
    ?? `${defaultMessage} (${response.status}).`
}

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
      throw new Error(
        await getErrorMessage(response, 'Não foi possível carregar as turmas'),
      )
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
      throw new Error(
        await getErrorMessage(response, 'Não foi possível cadastrar a turma'),
      )
    }
  },

  /**
   * TODO: Confirmar com o backend o método, a rota e o DTO assim que a
   * operação de atualização/desativação for implementada.
   * Contrato provisório para integração: PATCH /courseClass/{id}.
   */
  async update(
    token: string,
    courseClassId: number,
    payload: CourseClassUpdatePayload,
  ): Promise<void> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/${courseClassId}`,
      {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(payload),
      },
      token,
    )

    if (!response.ok) {
      throw new Error(
        await getErrorMessage(response, 'Não foi possível atualizar a turma'),
      )
    }
  },

  /**
   * TODO: Confirmar a rota com o backend quando a exclusão de turma estiver
   * disponível. Contrato provisório: DELETE /courseClass/{id}.
   */
  async delete(token: string, courseClassId: number): Promise<void> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/${courseClassId}`,
      {
        method: 'DELETE',
        credentials: 'include',
      },
      token,
    )

    if (!response.ok) {
      throw new Error(
        await getErrorMessage(response, 'Não foi possível excluir a turma'),
      )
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
      throw new Error(
        await getErrorMessage(
          response,
          'Não foi possível matricular o participante',
        ),
      )
    }
  },

  /**
   * TODO: Confirmar a rota com o backend quando a remoção de matrícula estiver
   * disponível. Contrato provisório: DELETE /courseClass/{id}/participants/{participantId}.
   */
  async removeParticipant(
    token: string,
    courseClassId: number,
    participantId: number,
  ): Promise<void> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/${courseClassId}/participants/${participantId}`,
      {
        method: 'DELETE',
        credentials: 'include',
      },
      token,
    )

    if (!response.ok) {
      throw new Error(
        await getErrorMessage(response, 'Não foi possível remover o aluno da turma'),
      )
    }
  },
}
