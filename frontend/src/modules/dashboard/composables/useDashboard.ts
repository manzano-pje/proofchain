/*
=========================================================
Projeto.......: ProofChain
Módulo........: Dashboard
Arquivo.......: useDashboard.ts
Versão........: 1.0.0

Descrição:
Gerencia o estado reativo e o filtro de período do dashboard.
=========================================================
*/

import { computed, onMounted, ref, watch } from 'vue'
import { dashboardService } from '../services/Dashboard.service'
import type {
  DashboardData,
  DashboardPeriod,
  PlanConsumption,
} from '../types/Dashboard.types'

export function useDashboard(): {
  dashboard: import('vue').Ref<DashboardData | null>
  period: import('vue').Ref<DashboardPeriod>
  planConsumption: import('vue').ComputedRef<PlanConsumption | null>
  usagePercentage: import('vue').ComputedRef<number>
  isNearLimit: import('vue').ComputedRef<boolean>
  isCriticalLimit: import('vue').ComputedRef<boolean>
  isLoading: import('vue').Ref<boolean>
  errorMessage: import('vue').Ref<string>
  loadDashboard: () => Promise<void>
} {
  const dashboard = ref<DashboardData | null>(null)
  const period = ref<DashboardPeriod>('30d')
  const isLoading = ref(false)
  const errorMessage = ref('')

  const planConsumption = computed<PlanConsumption | null>(
    () => dashboard.value?.planConsumption ?? null,
  )
  const usagePercentage = computed<number>(
    () => planConsumption.value?.usagePercentage ?? 0,
  )
  const isNearLimit = computed<boolean>(() => usagePercentage.value >= 80)
  const isCriticalLimit = computed<boolean>(() => usagePercentage.value >= 95)

  const loadDashboard = async (): Promise<void> => {
    isLoading.value = true
    errorMessage.value = ''

    try {
      dashboard.value = await dashboardService.getDashboard(period.value)
    } catch (error: unknown) {
      errorMessage.value =
        error instanceof Error
          ? error.message
          : 'Não foi possível carregar os dados do painel.'
    } finally {
      isLoading.value = false
    }
  }

  watch(period, () => {
    void loadDashboard()
  })

  onMounted(loadDashboard)

  return {
    dashboard,
    period,
    planConsumption,
    usagePercentage,
    isNearLimit,
    isCriticalLimit,
    isLoading,
    errorMessage,
    loadDashboard,
  }
}
