# Solvana Pharma – Frontend

React + TypeScript single-page application for the Supply Chain Command Center, built with Vite.

## Requirements

- Node.js 22

## Commands

Run from the `frontend/` folder:

| Command | Description |
|---|---|
| `npm ci` | Install dependencies from `package-lock.json` |
| `npm run dev` | Start the dev server on http://localhost:5173 |
| `npm run lint` | Check the code with ESLint |
| `npm run format` | Format the code with Prettier |
| `npm run build` | Type-check and build into `dist/` |

In development, requests to `/api` are proxied to the backend on http://localhost:8080 (see `vite.config.ts`).

## Structure

```
src/
├── components/   shared UI components
├── features/     one folder per business area
├── layouts/      application shell (navigation + content)
├── routes/       route definitions
├── services/     API client
└── types/        shared TypeScript types
```