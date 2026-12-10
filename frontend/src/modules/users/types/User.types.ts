/*
=========================================================
Projeto.......: ProofChain
Módulo........: Users / Usuários
Arquivo.......: User.types.ts
Versão........: 1.0.0

Descrição:
Contratos TypeScript alinhados aos DTOs de usuários do backend
(UserRequestDto, UserUpdateDto e UserReturn).

Responsabilidades:
- Tipar os perfis de acesso disponíveis na plataforma.
- Tipar o retorno de listagem e consulta individual (UserReturn).
- Tipar os payloads de cadastro (UserRequestDto) e atualização (UserUpdateDto).
=========================================================
*/

export type UserRole = 'ADMIN' | 'USER'

export type UserRoleBackend = 'SUPER_ADMIN' | UserRole

export interface User {
  id: number
  name: string
  email: string
  role: UserRoleBackend
  active: boolean
  createAt: string | null
}

export interface UserCreatePayload {
  name: string
  email: string
  password: string
  role: UserRole
}

export interface UserUpdatePayload {
  name: string
  role: UserRole
  isActive: boolean
}

export interface UserRoleOption {
  value: UserRole
  label: string
}

export const USER_ROLE_OPTIONS: readonly UserRoleOption[] = [
  { value: 'ADMIN', label: 'Administrador' },
  { value: 'USER', label: 'Usuário' },
] as const

export const USER_ROLE_LABELS: Record<UserRoleBackend, string> = {
  SUPER_ADMIN: 'Super Administrador',
  ADMIN: 'Administrador',
  USER: 'Usuário',
}
