import { describe, it, expect } from 'vitest'
import { render, screen } from '@testing-library/react'
import ComingSoon from './ComingSoon'

describe('ComingSoon', () => {
    it('renders the provided title', () => {
        render(<ComingSoon title="Dashboard" />)

        expect(
            screen.getByRole('heading', {
                name: 'Dashboard',
                level: 1,
            }),
        ).toBeInTheDocument()
    })
})