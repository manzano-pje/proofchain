import { beforeEach, describe, expect, it, vi } from 'vitest'

vi.mock('@/modules/auth/services/AuthenticatedFetch', () => ({
  authenticatedFetch: vi.fn(),
}))

import { authenticatedFetch } from '@/modules/auth/services/AuthenticatedFetch'
import { institutionService } from './Institution.service'

describe('institutionService.updateCurrent', () => {
  beforeEach(() => {
    vi.mocked(authenticatedFetch).mockResolvedValue(new Response('', { status: 200 }))
  })

  it('includes the institution name in the JSON data', async () => {
    await institutionService.updateCurrent('token', {
      name: 'Instituto Exemplo',
      postalCode: '01000-000',
      phone: '(11) 99999-9999',
      address: 'Rua Exemplo',
      number: 10,
      complement: '',
      neighborhood: 'Centro',
      city: 'São Paulo',
      state: 'SP',
      logo: null,
      signature: null,
      removeLogo: false,
      removeSignature: false,
    })

    const request = vi.mocked(authenticatedFetch).mock.lastCall?.[1]
    if (!request) throw new Error('Expected authenticated request')

    const body = request.body
    expect(body).toBeInstanceOf(FormData)
    if (!(body instanceof FormData)) throw new Error('Expected multipart form data')

    const data = body.get('data')
    expect(data).toBeInstanceOf(Blob)
    if (!(data instanceof Blob)) throw new Error('Expected JSON data blob')

    await expect(data.text()).resolves.toContain('"name":"Instituto Exemplo"')
  })
})
