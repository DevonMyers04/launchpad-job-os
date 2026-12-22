export interface UserResponse {
  id: string
  email: string
  displayName: string
}

export interface ApplicationResponse {
  id: string
  company: string
  roleTitle: string
  location: string | null
  jobUrl: string | null
  source: string
  status: string
  processType: string
  salaryRange: string | null
  dateApplied: string | null
  deadlineAt: string | null
  deadlineLabel: string | null
  notes: string | null
  ghosted: boolean
  createdAt: string
  updatedAt: string
}

export interface PagedApplications {
  content: ApplicationResponse[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!res.ok) {
    throw new Error(`Request failed: ${res.status}`)
  }
  if (res.status === 204) {
    return undefined as T
  }
  return (await res.json()) as T
}

export function register(email: string, password: string, displayName: string) {
  return request<UserResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify({ email, password, displayName }),
  })
}

export function login(email: string, password: string) {
  return request<UserResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  })
}

export function me() {
  return request<UserResponse>('/api/auth/me')
}

export function logout() {
  return request<void>('/api/auth/logout', { method: 'POST' })
}

export function listApplications() {
  return request<PagedApplications>('/api/applications?size=50')
}