import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('@/modules/auth/services/AuthenticatedFetch', () => ({
  authenticatedFetch: vi.fn(),
}))

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import { courseClassService } from './CourseClass.service'

const getRequestCall = () => {
  const call = vi.mocked(authenticatedFetch).mock.calls[0]
  if (!call) throw new Error('Expected authenticatedFetch to be called.')
  return call
}

describe('courseClassService pending endpoint contracts', () => {
  beforeEach(() => {
    vi.mocked(authenticatedFetch).mockReset()
    vi.mocked(authenticatedFetch).mockResolvedValue(
      new Response(null, { status: 204 }),
    )
  })

  it('sends an update payload to the provisional class update route', async () => {
    const payload = { idInstructor: 3, idCourse: 8, isActive: false }

    await courseClassService.update('test-token', 12, payload)

    const [url, options, token] = getRequestCall()
    expect(String(url)).toMatch(/\/courseClass\/12$/)
    expect(options).toMatchObject({
      method: 'PATCH',
      body: JSON.stringify(payload),
    })
    expect(token).toBe('test-token')
  })

  it('sends a permanent class deletion to the provisional route', async () => {
    await courseClassService.delete('test-token', 12)

    const [url, options] = getRequestCall()
    expect(String(url)).toMatch(/\/courseClass\/12$/)
    expect(options).toMatchObject({ method: 'DELETE' })
  })

  it('removes only the participant association using the provisional route', async () => {
    await courseClassService.removeParticipant('test-token', 12, 34)

    const [url, options] = getRequestCall()
    expect(String(url)).toMatch(/\/courseClass\/12\/participants\/34$/)
    expect(options).toMatchObject({ method: 'DELETE' })
  })

  it('surfaces failures from pending endpoints instead of reporting success', async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue(
      new Response(null, { status: 404 }),
    )

    await expect(courseClassService.delete('test-token', 12))
      .rejects.toThrow('O recurso solicitado não foi encontrado.')
  })

  it('reports a conflict when class registration returns status 409', async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue(
      new Response(null, { status: 409 }),
    )

    await expect(
      courseClassService.create('test-token', {
        idInstructor: 3,
        idCourse: 8

      }),
    ).rejects.toThrow(
      'Conflito: verifique se já existe um cadastro com os dados informados.',
    )
  })

  it('prefers the API error message over the status fallback', async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue(
      new Response(JSON.stringify({ message: 'A turma já está cadastrada.' }), {
        status: 409,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await expect(
      courseClassService.create('test-token', {
        idInstructor: 3,
        idCourse: 8,
      }),
    ).rejects.toThrow('A turma já está cadastrada.')
  })
})
