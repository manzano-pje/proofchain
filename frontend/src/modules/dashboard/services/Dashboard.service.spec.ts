import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('@/modules/auth/services/AuthenticatedFetch', () => ({
  authenticatedFetch: vi.fn(),
}))

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import { dashboardService } from './Dashboard.service'

describe('dashboardService', () => {
  beforeEach(() => {
    vi.mocked(authenticatedFetch).mockReset()
  })

  it('loads the three API totals for the dashboard statistics', async () => {
    vi.mocked(authenticatedFetch)
      .mockResolvedValueOnce(new Response('1248', { status: 200 }))
      .mockResolvedValueOnce(new Response('38', { status: 200 }))
      .mockResolvedValueOnce(new Response('72', { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify([]), { status: 200 }))

    const dashboard = await dashboardService.getDashboard('30d')

    expect(dashboard.stats).toEqual([
      { id: 'participants', label: 'Participantes', value: 1248 },
      { id: 'courses', label: 'Cursos', value: 38 },
      { id: 'courseClasses', label: 'Turmas', value: 72 },
    ])
    expect(vi.mocked(authenticatedFetch).mock.calls.map(([url]) => String(url))).toEqual([
      expect.stringMatching(/\/participants\/length$/),
      expect.stringMatching(/\/course\/length$/),
      expect.stringMatching(/\/courseClass\/length$/),
      expect.stringMatching(/\/courseClass\/recentClasses$/),
    ])
  })

  it('reports the HTTP status when an API total cannot be loaded', async () => {
    vi.mocked(authenticatedFetch)
      .mockResolvedValueOnce(new Response(null, { status: 503 }))
      .mockResolvedValueOnce(new Response('38', { status: 200 }))
      .mockResolvedValueOnce(new Response('72', { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify([]), { status: 200 }))

    await expect(dashboardService.getDashboard('30d'))
      .rejects.toThrow('Não foi possível carregar o total de participantes (503).')
  })

  it('rejects a response that is not a valid non-negative integer total', async () => {
    vi.mocked(authenticatedFetch)
      .mockResolvedValueOnce(new Response('not-a-number', { status: 200 }))
      .mockResolvedValueOnce(new Response('38', { status: 200 }))
      .mockResolvedValueOnce(new Response('72', { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify([]), { status: 200 }))

    await expect(dashboardService.getDashboard('30d'))
      .rejects.toThrow('A API retornou um total inválido de participantes.')
  })

  it('maps recent classes and derives their status from the provided dates', async () => {
    vi.mocked(authenticatedFetch)
      .mockResolvedValueOnce(new Response('1', { status: 200 }))
      .mockResolvedValueOnce(new Response('2', { status: 200 }))
      .mockResolvedValueOnce(new Response('3', { status: 200 }))
      .mockResolvedValueOnce(new Response(JSON.stringify([
        { id: 10, name: 'Turma aberta', startIn: null, finishIn: null },
        { id: 11, name: 'Turma iniciada', startIn: '2025-01-01T00:00:00Z', finishIn: null },
        { id: 12, name: 'Turma futura', startIn: null, finishIn: '2099-01-01T00:00:00Z' },
        { id: 13, name: 'Turma encerrada', startIn: null, finishIn: '2000-01-01T00:00:00Z' },
      ]), { status: 200 }))

    const dashboard = await dashboardService.getDashboard('30d')

    expect(dashboard.recentCourseClasses).toEqual([
      { id: 10, name: 'Turma aberta', status: 'ATIVA' },
      { id: 11, name: 'Turma iniciada', status: 'EM ANDAMENTO' },
      { id: 12, name: 'Turma futura', status: 'EM ANDAMENTO' },
      { id: 13, name: 'Turma encerrada', status: 'FINALIZADO' },
    ])
  })

  it('reports the HTTP status when recent classes cannot be loaded', async () => {
    vi.mocked(authenticatedFetch)
      .mockResolvedValueOnce(new Response('1', { status: 200 }))
      .mockResolvedValueOnce(new Response('2', { status: 200 }))
      .mockResolvedValueOnce(new Response('3', { status: 200 }))
      .mockResolvedValueOnce(new Response(null, { status: 503 }))

    await expect(dashboardService.getDashboard('30d'))
      .rejects.toThrow('Não foi possível carregar as turmas recentes (503).')
  })
})
