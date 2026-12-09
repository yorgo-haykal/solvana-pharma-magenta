import { describe, it, expect, vi, afterEach } from 'vitest'
import { apiClient, setCsrfToken, setUnauthorizedHandler } from './apiClient'

describe('apiClient', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
    setCsrfToken(null)
    setUnauthorizedHandler(null)
  })
  it('sends the CSRF header on POST requests', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(null, { status: 204 }))
    vi.stubGlobal('fetch', fetchMock)
    setCsrfToken('abc')

    await apiClient.post('/orders', { quantity: 1 })

    const [, options] = fetchMock.mock.calls[0]
    expect(options.headers.get('X-XSRF-TOKEN')).toBe('abc')
  })

  it('does not send the CSRF header on GET requests', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(JSON.stringify([]), { status: 200 }))
    vi.stubGlobal('fetch', fetchMock)
    setCsrfToken('abc')

    await apiClient.get('/orders')

    const [, options] = fetchMock.mock.calls[0]
    expect(options.headers.get('X-XSRF-TOKEN')).toBeNull()
  })

  it('calls the unauthorized handler on a 401 outside /auth', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(null, { status: 401 }))
    vi.stubGlobal('fetch', fetchMock)
    setCsrfToken('abc')

    const handler = vi.fn()
    setUnauthorizedHandler(handler)

    await expect(apiClient.get('/orders')).rejects.toThrow()

    expect(handler).toHaveBeenCalled()
  })

  it('does not call the unauthorized handler on a 401 from /auth', async () => {
    const fetchMock = vi.fn().mockResolvedValue(new Response(null, { status: 401 }))
    vi.stubGlobal('fetch', fetchMock)
    setCsrfToken('abc')

    const handler = vi.fn()
    setUnauthorizedHandler(handler)

    await expect(apiClient.post('/auth/login', { email: 'a@b.c', password: 'x' })).rejects.toThrow()

    expect(handler).not.toHaveBeenCalled()
  })
})
