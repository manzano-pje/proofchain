/*
=========================================================
Project.......: ProofChain
Module........: Business / Participants
Feature.......: Participant API integration
File..........: Participant.service.ts
Version.......: 1.0.0

Description...:
Encapsula as chamadas HTTP do módulo de participantes.

Responsibilities:
- Integrar resumo, detalhe e cadastro com autenticação Bearer.
- Consultar turmas para obter o curso associado mais recente, se o DTO permitir.
- Tratar resposta vazia como coleção vazia, sem erro de interface.
=========================================================
*/

import type {
  CourseClassAssignment,
  ParticipantOption,
  ParticipantRequest,
  ParticipantResponse,
  ParticipantSummary,
} from '../types/Participant.types'
import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'

const API_URL = import.meta.env.VITE_API_URL.replace(/\/$/, '')
const PARTICIPANT_CREATE_URL = `${API_URL}/participants/register`
const PARTICIPANT_UPDATE_URL = (id: number): string => `${API_URL}/participants/update/${id}`
const PARTICIPANT_DELETE_URL = (id: number): string => `${API_URL}/participants/delete/${id}`
const PARTICIPANT_SUMMARY_URL = `${API_URL}/participants/listSumary`
const PARTICIPANT_DETAILS_URL = (id: number): string => `${API_URL}/participants/listOne/${id}`
const COURSE_CLASS_URL = `${API_URL}/courseClass`

export const participantService = {
  /**
   *
   * GET /api/v1/participantslistSumary
   * 404, 204 e corpo vazio representam a grade sem registros.
   */
  async getAll(token: string): Promise<ParticipantSummary[]> {
    const response = await authenticatedFetch(
      PARTICIPANT_SUMMARY_URL,
      {},
      token,
    )

    if (response.status === 404 || response.status === 204) return []
    if (!response.ok) {
      throw new Error(`Não foi possível carregar participantes (${response.status}).`)
    }
    return readArrayResponse<ParticipantSummary>(response)
  },

  /** GET /api/v1/participants/listActive */
  async getActive(token: string): Promise<ParticipantOption[]> {
    const response = await authenticatedFetch(
      `${API_URL}/participants/listActive`,
      {},
      token,
    )

    if (response.status === 204) return []
    if (!response.ok) {
      throw new Error(`Não foi possível carregar participantes ativos (${response.status}).`)
    }
    return readArrayResponse<ParticipantOption>(response)
  },

  /** GET /api/v1/participantslistOne/{id} */
  async getById(id: number, token: string): Promise<ParticipantResponse> {
    const response = await authenticatedFetch(
      PARTICIPANT_DETAILS_URL(id),
      {},
      token,
    )

    if (!response.ok) {
      throw new Error(`Não foi possível carregar o participante (${response.status}).`)
    }
    return response.json() as Promise<ParticipantResponse>
  },

  /** Lista as associações de turma para identificar o curso mais recente por participante. */
  async getCourseClassAssignments(token: string): Promise<CourseClassAssignment[]> {
    const response = await authenticatedFetch(
      `${COURSE_CLASS_URL}/list`,
      {},
      token,
    )

    if (response.status === 404) return []
    if (!response.ok) {
      throw new Error(`Não foi possível carregar as turmas (${response.status}).`)
    }
    return readArrayResponse<CourseClassAssignment>(response)
  },

  /** Cria participante; telefone opcional é enviado como null quando vazio. */
  async create(token: string, payload: ParticipantRequest): Promise<void> {
    const requestPayload = {
      ...payload,
      phone: payload.phone.replace(/\D/g, '') || null,
    }

    const response = await authenticatedFetch(
      PARTICIPANT_CREATE_URL,
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(requestPayload),
      },
      token,
    )

    if (!response.ok) {
      const errorData = await response.json().catch(() => null)
      throw new Error(errorData?.message ?? `Erro ao cadastrar participante (${response.status})`)
    }
  },

  /** Atualiza participante existente. PATCH /participants/update/{id} */
  async update(token: string, id: number, payload: ParticipantRequest): Promise<void> {
    const requestPayload = {
      ...payload,
      phone: payload.phone.replace(/\D/g, '') || null,
    }

    const response = await authenticatedFetch(
      PARTICIPANT_UPDATE_URL(id),
      {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(requestPayload),
      },
      token,
    )

    if (!response.ok) {
      const errorData = await response.json().catch(() => null)
      throw new Error(errorData?.message ?? `Erro ao atualizar participante (${response.status})`)
    }
  },

  /** Exclui participante. DELETE /participants/delete/{id} */
  async delete(token: string, id: number): Promise<void> {
    const response = await authenticatedFetch(
      PARTICIPANT_DELETE_URL(id),
      {
        method: 'DELETE',
      },
      token,
    )

    if (!response.ok) {
      const errorData = await response.json().catch(() => null)
      throw new Error(errorData?.message ?? `Erro ao excluir participante (${response.status})`)
    }
  },
}

async function readArrayResponse<T>(response: Response): Promise<T[]> {
  if (response.status === 204) return []
  const body = await response.text()
  if (!body.trim()) return []

  const parsedBody: unknown = JSON.parse(body)
  if (Array.isArray(parsedBody)) return parsedBody as T[]

  if (
    typeof parsedBody === 'object' &&
    parsedBody !== null &&
    'content' in parsedBody &&
    Array.isArray(parsedBody.content)
  ) {
    return parsedBody.content as T[]
  }

  return []
}
