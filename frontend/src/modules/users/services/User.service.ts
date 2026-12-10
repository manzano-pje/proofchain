/*
=========================================================
Projeto.......: ProofChain
Módulo........: Users / Usuários
Arquivo.......: User.service.ts
Versão........: 1.0.0

Descrição:
Centraliza as chamadas HTTP do módulo de usuários, seguindo
os contratos definidos em UserController (/api/v1/user).

Dependências:
- authenticatedFetch
- User.types
=========================================================
*/

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import type {
  User,
  UserCreatePayload,
  UserUpdatePayload,
} from '../types/User.types'

const API_URL = import.meta.env.VITE_API_URL.replace(/\/$/, '')
const USER_URL = `${API_URL}/user`

async function getErrorMessage(
  response: Response,
  defaultMessage: string,
): Promise<string> {
  const body = (await response.json().catch(() => null)) as
    | { message?: string; detail?: string }
    | null

  if (body?.message) return body.message
  if (body?.detail) return body.detail

  const statusMessages: Record<number, string> = {
    400: 'Os dados enviados são inválidos.',
    401: 'Sua sessão expirou. Entre novamente.',
    403: 'Você não tem permissão para realizar esta operação.',
    404: 'O usuário solicitado não foi encontrado.',
    409: 'Já existe um usuário cadastrado com este e-mail.',
    422: 'Os dados informados não puderam ser processados.',
    500: 'Ocorreu um erro interno no servidor.',
    502: 'O servidor está temporariamente indisponível.',
    503: 'O serviço está temporariamente indisponível.',
    504: 'O servidor demorou para responder. Tente novamente.',
  }

  return (
    statusMessages[response.status] ??
    `${defaultMessage} (${response.status}).`
  )
}

export const userService = {
  /** GET /api/v1/user/list */
  async getAll(token: string): Promise<User[]> {
    const response = await authenticatedFetch(
      `${USER_URL}/list`,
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
        await getErrorMessage(response, 'Não foi possível carregar os usuários'),
      )
    }

    return response.json() as Promise<User[]>
  },

  /** GET /api/v1/user/get/{email} */
  async getByEmail(token: string, email: string): Promise<User> {
    const response = await authenticatedFetch(
      `${USER_URL}/get/${encodeURIComponent(email)}`,
      {
        method: 'GET',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
      },
      token,
    )

    if (!response.ok) {
      throw new Error(
        await getErrorMessage(response, 'Não foi possível consultar o usuário'),
      )
    }

    return response.json() as Promise<User>
  },

  /** POST /api/v1/user/register */
  async create(token: string, payload: UserCreatePayload): Promise<void> {
    const response = await authenticatedFetch(
      `${USER_URL}/register`,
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
        await getErrorMessage(response, 'Não foi possível cadastrar o usuário'),
      )
    }
  },

  /** PATCH /api/v1/user/update/{id} */
  async update(
    token: string,
    userId: number,
    payload: UserUpdatePayload,
  ): Promise<User | null> {
    const response = await authenticatedFetch(
      `${USER_URL}/update/${userId}`,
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
        await getErrorMessage(response, 'Não foi possível atualizar o usuário'),
      )
    }

    if (response.status === 204) return null

    const text = await response.text()
    return text ? (JSON.parse(text) as User) : null
  },

  /** DELETE /api/v1/user/delete/{id} */
  async delete(token: string, userId: number): Promise<void> {
    const response = await authenticatedFetch(
      `${USER_URL}/delete/${userId}`,
      {
        method: 'DELETE',
        credentials: 'include',
      },
      token,
    )

    if (!response.ok) {
      throw new Error(
        await getErrorMessage(response, 'Não foi possível desabilitar o usuário'),
      )
    }
  },
}
