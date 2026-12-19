/*
=========================================================
Projeto.......: ProofChain
Módulo........: Dashboard
Arquivo.......: Dashboard.service.ts
Versão........: 1.0.0

Descrição:
Centraliza o carregamento dos dados do dashboard.
As estatísticas de participantes, cursos e turmas vêm da API.

Dependências:
- Dashboard.types
=========================================================
*/

import type {
  CourseClassStatus,
  DashboardData,
  DashboardPeriod,
  MonthlyEmission,
} from '../types/Dashboard.types'
import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'

const API_URL = import.meta.env.VITE_API_URL.replace(/\/$/, '')

async function getCount(path: string, label: string): Promise<number> {
  const response = await authenticatedFetch(`${API_URL}${path}`, {
    method: 'GET',
    credentials: 'include',
  })

  if (!response.ok) {
    throw new Error(`Não foi possível carregar o total de ${label} (${response.status}).`)
  }

  const body = await response.text()
  const count = Number(body)

  if (!body.trim() || !Number.isSafeInteger(count) || count < 0) {
    throw new Error(`A API retornou um total inválido de ${label}.`)
  }

  return count
}

interface RecentCourseClassResponse {
  id: number
  name: string
  startIn: string | null
  finishIn: string | null
}

function getCourseClassStatus(
  startIn: string | null,
  finishIn: string | null,
  now: number,
): CourseClassStatus {
  const startTime = startIn === null ? null : Date.parse(startIn)
  const finishTime = finishIn === null ? null : Date.parse(finishIn)

  if (startTime !== null && !Number.isFinite(startTime)) {
    throw new Error('A API retornou uma data inicial inválida para uma turma.')
  }
  if (finishTime !== null && !Number.isFinite(finishTime)) {
    throw new Error('A API retornou uma data final inválida para uma turma.')
  }

  if (finishTime !== null && finishTime < now) return 'FINALIZADO'

  return startTime === null && finishTime === null ? 'ATIVA' : 'EM ANDAMENTO'
}

async function getRecentCourseClasses(): Promise<DashboardData['recentCourseClasses']> {
  const response = await authenticatedFetch(`${API_URL}/courseClass/recentClasses`, {
    method: 'GET',
    credentials: 'include',
  })

  if (response.status === 204) return []
  if (!response.ok) {
    throw new Error(`Não foi possível carregar as turmas recentes (${response.status}).`)
  }

  const body: unknown = await response.json()
  if (!Array.isArray(body)) {
    throw new Error('A API retornou uma lista inválida de turmas recentes.')
  }

  const now = Date.now()
  return body.map((item: unknown) => {
    if (
      typeof item !== 'object' ||
      item === null ||
      !('id' in item) ||
      typeof item.id !== 'number' ||
      !Number.isSafeInteger(item.id) ||
      !('name' in item) ||
      typeof item.name !== 'string' ||
      !('startIn' in item) ||
      (item.startIn !== null && typeof item.startIn !== 'string') ||
      !('finishIn' in item) ||
      (item.finishIn !== null && typeof item.finishIn !== 'string')
    ) {
      throw new Error('A API retornou dados inválidos para uma turma recente.')
    }

    const courseClass: RecentCourseClassResponse = {
      id: item.id,
      name: item.name,
      startIn: item.startIn,
      finishIn: item.finishIn,
    }

    return {
      id: courseClass.id,
      name: courseClass.name,
      status: getCourseClassStatus(courseClass.startIn, courseClass.finishIn, now),
    }
  })
}

function getLastTwelveMonths(): MonthlyEmission[] {
  const now = new Date()
  const months = [
    'Jan',
    'Fev',
    'Mar',
    'Abr',
    'Mai',
    'Jun',
    'Jul',
    'Ago',
    'Set',
    'Out',
    'Nov',
    'Dez',
  ]
  const emissions = [18, 24, 21, 32, 29, 38, 42, 35, 48, 52, 46, 58]

  return emissions.map((value, index) => {
    const date = new Date(now.getFullYear(), now.getMonth() - (11 - index), 1)
    return {
      month: months[date.getMonth()] ?? '',
      year: date.getFullYear(),
      value,
    }
  })
}

export const dashboardService = {
  async getDashboard(period: DashboardPeriod): Promise<DashboardData> {
    const [participantCount, courseCount, courseClassCount, recentCourseClasses] = await Promise.all([
      getCount('/participants/length', 'participantes'),
      getCount('/course/length', 'cursos'),
      getCount('/courseClass/length', 'turmas'),
      getRecentCourseClasses(),
    ])

    const periodFactor: Record<DashboardPeriod, number> = {
      '7d': 0.72,
      '30d': 1,
      '90d': 1.18,
      '1y': 1.32,
    }
    const factor = periodFactor[period]
    const used = period === '7d' ? 482 : period === '30d' ? 860 : period === '90d' ? 865 : 960
    const total = 1000

    const data: DashboardData = {
      institutionName: 'Instituto Nacional de Tecnologia',
      planConsumption: {
        planName: 'Plano Profissional',
        used,
        total,
        usagePercentage: Math.round((used / total) * 100),
        available: total - used,
      },
      stats: [
        { id: 'participants', label: 'Participantes', value: participantCount },
        { id: 'courses', label: 'Cursos', value: courseCount },
        { id: 'courseClasses', label: 'Turmas', value: courseClassCount },
      ],
      monthlyEmissions: getLastTwelveMonths(),
      certificateSituation: {
        issued: Math.round(842 * factor),
        cancelled: Math.round(24 * factor),
        expired: Math.round(63 * factor),
      },
      featuredCourses: [
        { id: 1, name: 'Segurança da Informação', enrollments: 248, percentage: 100 },
        { id: 2, name: 'Gestão de Projetos', enrollments: 214, percentage: 86 },
        { id: 3, name: 'Fundamentos de Compliance', enrollments: 188, percentage: 76 },
        { id: 4, name: 'Excel Aplicado', enrollments: 156, percentage: 63 },
        { id: 5, name: 'Liderança e Comunicação', enrollments: 132, percentage: 53 },
      ],
      recentActivities: [
        { id: 1, action: 'Certificado emitido', detail: 'Ana Souza - Segurança da Informação', timestamp: 'há 8 minutos' },
        { id: 2, action: 'Participante matriculado', detail: 'Carlos Lima - Gestão de Projetos', timestamp: 'há 32 minutos' },
        { id: 3, action: 'Certificado cancelado', detail: 'Laura Dias - Excel Aplicado', timestamp: 'há 1 hora' },
        { id: 4, action: 'Turma criada', detail: 'Compliance 2026.2', timestamp: 'há 3 horas' },
      ],
      recentCourseClasses,
    }

    return data
  },
}
