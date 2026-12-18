/*
=========================================================
Projeto.......: ProofChain
Módulo........: Dashboard
Arquivo.......: Dashboard.service.ts
Versão........: 1.0.0

Descrição:
Centraliza o carregamento dos dados do dashboard.
Durante o MVP, fornece dados mock realistas.

Dependências:
- Dashboard.types
=========================================================
*/

import type {
  DashboardData,
  DashboardPeriod,
  MonthlyEmission,
} from '../types/Dashboard.types'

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
    await new Promise((resolve) => window.setTimeout(resolve, 180))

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
        { id: 'participants', label: 'Participantes', value: Math.round(1248 * factor) },
        { id: 'courses', label: 'Cursos', value: Math.round(38 * factor) },
        { id: 'courseClasses', label: 'Turmas', value: Math.round(72 * factor) },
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
      recentCourseClasses: [
        { id: 1, name: 'Segurança da Informação 2026.1', studentCount: 42, status: 'Ativa' },
        { id: 2, name: 'Gestão de Projetos 2026.1', studentCount: 36, status: 'Ativa' },
        { id: 3, name: 'Excel Aplicado 2025.4', studentCount: 28, status: 'Concluída' },
      ],
    }

    return data
  },
}

/*
// TODO: [BACKEND INTEGRATION] Montar integração quando os endpoints do dashboard forem definidos.
// GET /api/v1/dashboard?period={period}
// import axios from 'axios'
//
// async function getDashboard(period: DashboardPeriod): Promise<DashboardData> {
//   const response = await axios.get<DashboardData>(
//     `${import.meta.env.VITE_API_URL}/dashboard`,
//     {
//       params: { period },
//       withCredentials: true,
//     },
//   )
//   return response.data
// }
*/
