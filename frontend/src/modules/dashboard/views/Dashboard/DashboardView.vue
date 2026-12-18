<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Dashboard
Arquivo.......: DashboardView.vue
Versão........: 1.1.0

Descrição:
Painel geral com consumo do plano, estatísticas, emissões,
situação dos certificados e atividades recentes.
=========================================================
-->

<template>
  <div class="dashboard-view">
    <Section spacing="lg">
      <Container size="xl">
        <header class="dashboard-view__header">
          <div class="dashboard-view__header-copy">
            <nav class="dashboard-view__breadcrumb" aria-label="Navegação estrutural">
              Dashboard / Visão Geral
            </nav>
            <h1 class="dashboard-view__title">Painel Geral</h1>
            <p class="dashboard-view__institution">
              {{ dashboard?.institutionName || 'Instituição' }}
            </p>
          </div>

          <div class="dashboard-view__header-actions">
            <label class="dashboard-view__period">
              <span class="dashboard-view__period-label">Período</span>
              <select
                v-model="period"
                class="dashboard-view__period-select"
                aria-label="Selecionar período do dashboard"
              >
                <option value="7d">7d</option>
                <option value="30d">30d</option>
                <option value="90d">90d</option>
                <option value="1y">1y</option>
              </select>
            </label>
            <button type="button" class="dashboard-view__issue-button">
              + Emitir Certificado
            </button>
          </div>
        </header>

        <p v-if="isLoading" class="dashboard-view__loading" role="status">
          Carregando painel...
        </p>
        <p v-else-if="errorMessage" class="dashboard-view__error" role="alert">
          {{ errorMessage }}
        </p>

        <template v-else-if="dashboard">
          <section
            class="dashboard-view__consumption"
            :class="{ 'dashboard-view__consumption--with-alert': isNearLimit }"
            aria-label="Consumo do plano"
          >
            <article class="dashboard-view__card dashboard-view__plan-card">
              <div class="dashboard-view__plan-heading">
                <div class="dashboard-view__plan-copy">
                  <p class="dashboard-view__section-kicker">Consumo do Plano</p>
                  <h2 class="dashboard-view__section-title">
                    {{ planConsumption?.planName }}
                  </h2>
                </div>
                <strong class="dashboard-view__usage">
                  {{ usagePercentage }}%
                </strong>
              </div>

              <div
                class="dashboard-view__progress"
                role="progressbar"
                :aria-valuenow="usagePercentage"
                aria-valuemin="0"
                aria-valuemax="100"
              >
                <span
                  class="dashboard-view__progress-bar"
                  :class="{
                    'dashboard-view__progress-bar--near-limit': isNearLimit,
                  }"
                  :style="{ width: `${usagePercentage}%` }"
                />
              </div>

              <div class="dashboard-view__plan-meta">
                <span>{{ planConsumption?.used }} / {{ planConsumption?.total }} utilizados</span>
                <span>{{ usagePercentage }}% utilizado</span>
                <span>{{ planConsumption?.available }} disponíveis</span>
              </div>
            </article>

            <aside
              v-if="isNearLimit"
              class="dashboard-view__limit-alert"
              :class="{
                'dashboard-view__limit-alert--critical': isCriticalLimit,
              }"
            >
              <strong class="dashboard-view__limit-title">
                Seu plano está próximo do limite
              </strong>
              <button type="button" class="dashboard-view__plan-button">
                Conhecer planos disponíveis
              </button>
            </aside>
          </section>

          <section class="dashboard-view__stats" aria-label="Estatísticas gerais">
            <article
              v-for="stat in dashboard.stats"
              :key="stat.id"
              class="dashboard-view__stat-card"
            >
              <span class="dashboard-view__stat-icon">
                <svg
                  v-if="stat.id === 'participants'"
                  class="dashboard-view__stat-svg"
                  viewBox="0 0 24 24"
                  aria-hidden="true"
                  fill="currentColor"
                >
                  <path d="M16 11a4 4 0 1 0-3.8-5.2A5.9 5.9 0 0 1 13 9.5c0 .5-.1 1-.2 1.5H16Zm-8 0a4 4 0 1 1 3.8-5.2A5.9 5.9 0 0 0 11 9.5c0 .5.1 1 .2 1.5H8Zm8.5 2H15.7a5.9 5.9 0 0 1-7.4 0H7.5A4.5 4.5 0 0 0 3 17.5V20h18v-2.5A4.5 4.5 0 0 0 16.5 13ZM12 13a5 5 0 0 0-5 5h10a5 5 0 0 0-5-5Z" />
                </svg>
                <svg
                  v-else-if="stat.id === 'courses'"
                  class="dashboard-view__stat-svg"
                  viewBox="0 0 24 24"
                  aria-hidden="true"
                  fill="currentColor"
                >
                  <path d="M3 5.5A2.5 2.5 0 0 1 5.5 3H11v16H5.5A2.5 2.5 0 0 0 3 21.5v-16Zm18 0A2.5 2.5 0 0 0 18.5 3H13v16h5.5A2.5 2.5 0 0 1 21 21.5v-16Z" />
                </svg>
                <svg
                  v-else
                  class="dashboard-view__stat-svg"
                  viewBox="0 0 24 24"
                  aria-hidden="true"
                  fill="currentColor"
                >
                  <path d="M4 3h16v18H4V3Zm3 4v2h10V7H7Zm0 5v2h10v-2H7Zm0 5v2h10v-2H7Z" />
                </svg>
              </span>
              <div class="dashboard-view__stat-copy">
                <span class="dashboard-view__stat-label">{{ stat.label }}</span>
                <strong class="dashboard-view__stat-value">{{ stat.value }}</strong>
              </div>
            </article>
          </section>

          <section class="dashboard-view__chart-card" aria-labelledby="dashboard-emissions-title">
            <header class="dashboard-view__chart-header">
              <div class="dashboard-view__chart-copy">
                <p class="dashboard-view__section-kicker">Evolução mensal</p>
                <h2 id="dashboard-emissions-title" class="dashboard-view__section-title">
                  Emissões de certificados
                </h2>
              </div>
            </header>

            <div class="dashboard-view__chart" role="img" aria-label="Gráfico dos últimos 12 meses">
              <div
                v-for="emission in dashboard.monthlyEmissions"
                :key="`${emission.year}-${emission.month}`"
                class="dashboard-view__chart-column"
              >
                <span class="dashboard-view__chart-value">{{ emission.value }}</span>
                <span class="dashboard-view__chart-bar-track">
                  <span
                    class="dashboard-view__chart-bar"
                    :style="{ height: `${(emission.value / chartMaximum) * 100}%` }"
                  />
                </span>
                <span class="dashboard-view__chart-label">{{ emission.month }}</span>
              </div>
            </div>
          </section>

          <section class="dashboard-view__situation" aria-label="Situação dos certificados">
            <article class="dashboard-view__situation-card dashboard-view__situation-card--issued">
              <span class="dashboard-view__situation-dot" />
              <div class="dashboard-view__situation-copy">
                <span class="dashboard-view__situation-label">Emitidos</span>
                <strong class="dashboard-view__situation-value">
                  {{ dashboard.certificateSituation.issued }}
                </strong>
              </div>
            </article>
            <article class="dashboard-view__situation-card dashboard-view__situation-card--cancelled">
              <span class="dashboard-view__situation-dot" />
              <div class="dashboard-view__situation-copy">
                <span class="dashboard-view__situation-label">Cancelados</span>
                <strong class="dashboard-view__situation-value">
                  {{ dashboard.certificateSituation.cancelled }}
                </strong>
              </div>
            </article>
            <article class="dashboard-view__situation-card dashboard-view__situation-card--expired">
              <span class="dashboard-view__situation-dot" />
              <div class="dashboard-view__situation-copy">
                <span class="dashboard-view__situation-label">Expirados</span>
                <strong class="dashboard-view__situation-value">
                  {{ dashboard.certificateSituation.expired }}
                </strong>
              </div>
            </article>
          </section>

          <section class="dashboard-view__lower-grid" aria-label="Detalhes recentes">
            <article class="dashboard-view__card dashboard-view__lower-card">
              <h2 class="dashboard-view__section-title">Cursos em destaque</h2>
              <div class="dashboard-view__featured-list">
                <div
                  v-for="course in dashboard.featuredCourses"
                  :key="course.id"
                  class="dashboard-view__featured-item"
                >
                  <div class="dashboard-view__featured-meta">
                    <span class="dashboard-view__featured-name">{{ course.name }}</span>
                    <strong class="dashboard-view__featured-count">
                      {{ course.enrollments }} matrículas
                    </strong>
                  </div>
                  <span class="dashboard-view__featured-track">
                    <span
                      class="dashboard-view__featured-bar"
                      :style="{ width: `${course.percentage}%` }"
                    />
                  </span>
                </div>
              </div>
            </article>

            <article class="dashboard-view__card dashboard-view__lower-card">
              <h2 class="dashboard-view__section-title">Atividades recentes</h2>
              <div class="dashboard-view__activity-list">
                <div
                  v-for="activity in dashboard.recentActivities"
                  :key="activity.id"
                  class="dashboard-view__activity-item"
                >
                  <div class="dashboard-view__activity-copy">
                    <strong class="dashboard-view__activity-action">{{ activity.action }}</strong>
                    <span class="dashboard-view__activity-detail">{{ activity.detail }}</span>
                  </div>
                  <time class="dashboard-view__activity-time">{{ activity.timestamp }}</time>
                </div>
              </div>
            </article>

            <article class="dashboard-view__card dashboard-view__lower-card dashboard-view__lower-card--classes">
              <h2 class="dashboard-view__section-title">Turmas recentes</h2>
              <div class="dashboard-view__class-list">
                <div
                  v-for="courseClass in dashboard.recentCourseClasses"
                  :key="courseClass.id"
                  class="dashboard-view__class-item"
                >
                  <div class="dashboard-view__class-copy">
                    <strong class="dashboard-view__class-name">{{ courseClass.name }}</strong>
                    <span class="dashboard-view__class-count">
                      {{ courseClass.studentCount }} alunos
                    </span>
                  </div>
                  <span
                    class="dashboard-view__class-badge"
                    :class="{
                      'dashboard-view__class-badge--active': courseClass.status === 'Ativa',
                      'dashboard-view__class-badge--completed': courseClass.status === 'Concluída',
                    }"
                  >
                    {{ courseClass.status }}
                  </span>
                </div>
              </div>
            </article>
          </section>
        </template>
      </Container>
    </Section>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import Section from '@/core/components/ui/Section/Section.vue'
import Container from '@/core/components/ui/Container/Container.vue'
import { useDashboard } from '../../composables/useDashboard'

const {
  dashboard,
  period,
  planConsumption,
  usagePercentage,
  isNearLimit,
  isCriticalLimit,
  isLoading,
  errorMessage,
} = useDashboard()

const chartMaximum = computed(() =>
  dashboard.value
    ? Math.max(...dashboard.value.monthlyEmissions.map((emission) => emission.value), 1)
    : 1,
)
</script>

<style scoped src="./DashboardView.css"></style>
