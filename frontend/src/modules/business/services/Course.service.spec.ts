import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('@/modules/auth/services/AuthenticatedFetch', () => ({
  authenticatedFetch: vi.fn(),
}))

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import { courseService } from './Course.service'

describe('courseService.getAll', () => {
  beforeEach(() => {
    vi.mocked(authenticatedFetch).mockReset()
  })

  it('treats a 404 response as an empty course list', async () => {
    vi.mocked(authenticatedFetch).mockResolvedValue(
      new Response(null, { status: 404 }),
    )

    await expect(courseService.getAll('token')).resolves.toEqual([])
  })
})
