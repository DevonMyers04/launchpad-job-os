import { useQuery } from '@tanstack/react-query'
import { listApplications } from '../api/client'

export default function BoardPage() {
  const { data, isPending, isError } = useQuery({
    queryKey: ['applications'],
    queryFn: listApplications,
  })

  if (isPending) {
    return (
      <main>
        <h1>My applications</h1>
        <p>Loading…</p>
      </main>
    )
  }

  if (isError) {
    return (
      <main>
        <h1>My applications</h1>
        <p>Could not load your applications. Are you logged in?</p>
      </main>
    )
  }

  return (
    <main>
      <h1>My applications</h1>
      {data.content.length === 0 ? (
        <p>No applications yet.</p>
      ) : (
        <ul>
          {data.content.map((app) => (
            <li key={app.id}>
              <strong>{app.company}</strong> — {app.roleTitle} · {app.status}
              {app.ghosted ? ' · GHOSTED' : ''}
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}