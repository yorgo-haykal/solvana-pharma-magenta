import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it, vi } from 'vitest'
import { ApiError } from '../../services/apiClient'
import { AuthContext, type AuthContextValue } from './AuthContext'
import LoginPage from './LoginPage'

function renderLoginPage(auth: Partial<AuthContextValue> = {}) {
  const value: AuthContextValue = {
    user: null,
    status: 'anonymous',
    sessionExpired: false,
    login: vi.fn(),
    logout: vi.fn(),
    ...auth,
  }

  render(
    <AuthContext.Provider value={value}>
      <MemoryRouter initialEntries={['/login']}>
        <LoginPage />
      </MemoryRouter>
    </AuthContext.Provider>,
  )

  return value
}

async function submitForm(email: string, password: string) {
  const user = userEvent.setup()
  if (email) await user.type(screen.getByLabelText('Email'), email)
  if (password) await user.type(screen.getByLabelText('Password'), password)
  await user.click(screen.getByRole('button', { name: 'Log in' }))
}

describe('LoginPage', () => {
  it('shows field errors and does not call login when the form is empty', async () => {
    const { login } = renderLoginPage()
    await submitForm('', '')
    expect(screen.getByText('Email is required.')).toBeInTheDocument()
    expect(screen.getByText('Password is required.')).toBeInTheDocument()
    expect(login).not.toHaveBeenCalled()
  })

  it('shows an error when the email is not valid', async () => {
    renderLoginPage()
    await submitForm('toto', 'secret')
    expect(screen.getByText('Email is not valid.')).toBeInTheDocument()
  })

  it('shows an error on wrong credentials (401)', async () => {
    renderLoginPage({ login: vi.fn().mockRejectedValue(new ApiError(401, null)) })
    await submitForm('admin@solvana.test', 'wrong')
    expect(await screen.findByText('Incorrect email or password.')).toBeInTheDocument()
  })

  it('shows an error when the account is not active (403)', async () => {
    renderLoginPage({ login: vi.fn().mockRejectedValue(new ApiError(403, null)) })
    await submitForm('admin@solvana.test', 'wrong')
    expect(
      await screen.findByText('Your account is not active. Please contact an administrator.'),
    ).toBeInTheDocument()
  })

  it('shows a generic error when the server cannot be reached', async () => {
    renderLoginPage({ login: vi.fn().mockRejectedValue(new Error('Network error')) })
    await submitForm('admin@solvana.test', 'wrong')
    expect(
      await screen.findByText('Unable to connect at the moment. Please try again later.'),
    ).toBeInTheDocument()
  })

  it('shows a message when the session has expired', () => {
    renderLoginPage({ sessionExpired: true })
    expect(screen.getByText('Your session has expired. Please log in again.')).toBeInTheDocument()
  })
})
