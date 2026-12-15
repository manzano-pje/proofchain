/*
=========================================================
Projeto.......: ProofChain
Módulo........: Dashboard
Arquivo.......: Dashboard.types.ts
Versão........: 1.0.0

Descrição:
Contratos estritos dos dados exibidos no painel geral.

Responsabilidades:
- Tipar consumo do plano e limites de utilização.
- Tipar estatísticas, situação dos certificados e evoluções mensais.
- Tipar listas de cursos, atividades e turmas recentes.
=========================================================
*/

export type DashboardPeriod = '7d' | '30d' | '90d' | '1y'

export type CourseClassStatus = 'Ativa' | 'Concluída'

export interface PlanConsumption {
  planName: string
  used: number
  total: number
  usagePercentage: number
  available: number
}

export interface DashboardStat {
  id: 'participants' | 'courses' | 'courseClasses'
  label: string
  value: number
}

export interface MonthlyEmission {
  month: string
  year: number
  value: number
}

export interface CertificateSituation {
  issued: number
  cancelled: number
  expired: number
}

export interface FeaturedCourse {
  id: number
  name: string
  enrollments: number
  percentage: number
}

export interface RecentActivity {
  id: number
  action: string
  detail: string
  timestamp: string
}

export interface RecentCourseClass {
  id: number
  name: string
  studentCount: number
  status: CourseClassStatus
}

export interface DashboardData {
  institutionName: string
  planConsumption: PlanConsumption
  stats: DashboardStat[]
  monthlyEmissions: MonthlyEmission[]
  certificateSituation: CertificateSituation
  featuredCourses: FeaturedCourse[]
  recentActivities: RecentActivity[]
  recentCourseClasses: RecentCourseClass[]
}
