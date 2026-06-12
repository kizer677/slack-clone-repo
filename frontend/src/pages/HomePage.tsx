import { useEffect, useRef, useState } from 'react'
import { getApiHealth } from '../api/client'
import { useAuth } from '../auth/useAuth'

export function HomePage() {
  const { user, logout, updateDisplayName } = useAuth()
  const [apiOnline, setApiOnline] = useState<boolean | null>(null)

  // ── Edit-profile state ──────────────────────────────────────────────────
  const [editing, setEditing] = useState(false)
  const [draft, setDraft] = useState('')
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState<string | null>(null)
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    getApiHealth().then(setApiOnline)
  }, [])

  // Focus the input as soon as the inline form appears
  useEffect(() => {
    if (editing) inputRef.current?.focus()
  }, [editing])

  function startEditing() {
    setDraft(user?.displayName ?? '')
    setSaveError(null)
    setEditing(true)
  }

  function cancelEditing() {
    setEditing(false)
    setSaveError(null)
  }

  async function handleSave() {
    const trimmed = draft.trim()
    if (!trimmed) {
      setSaveError('Display name cannot be blank.')
      return
    }
    if (trimmed.length > 100) {
      setSaveError('Display name must be 100 characters or fewer.')
      return
    }
    setSaving(true)
    setSaveError(null)
    try {
      await updateDisplayName(trimmed)
      setEditing(false)
    } catch (err: unknown) {
      setSaveError(err instanceof Error ? err.message : 'Save failed.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <h1>Slack Clone</h1>
        <nav>
          <ul>
            <li>Channels</li>
            <li>Direct Messages</li>
          </ul>
        </nav>

        <div className="sidebar-footer">
          {editing ? (
            // ── Inline edit form ──────────────────────────────────────────
            <div className="profile-edit">
              <input
                ref={inputRef}
                className="profile-edit__input"
                value={draft}
                onChange={(e) => setDraft(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') handleSave()
                  if (e.key === 'Escape') cancelEditing()
                }}
                disabled={saving}
                maxLength={100}
                aria-label="Display name"
              />
              {saveError && (
                <span className="profile-edit__error">{saveError}</span>
              )}
              <div className="profile-edit__actions">
                <button
                  type="button"
                  className="profile-edit__btn profile-edit__btn--save"
                  onClick={handleSave}
                  disabled={saving}
                >
                  {saving ? 'Saving…' : 'Save'}
                </button>
                <button
                  type="button"
                  className="profile-edit__btn profile-edit__btn--cancel"
                  onClick={cancelEditing}
                  disabled={saving}
                >
                  Cancel
                </button>
              </div>
            </div>
          ) : (
            // ── Normal footer ─────────────────────────────────────────────
            <>
              <button
                type="button"
                className="profile-display-name"
                onClick={startEditing}
                title="Edit display name"
              >
                {user?.displayName}
              </button>
              <button type="button" onClick={logout}>
                Log out
              </button>
            </>
          )}
        </div>
      </aside>

      <main className="main">
        <p>
          API status:{' '}
          {apiOnline === null ? 'checking…' : apiOnline ? 'online' : 'offline'}
        </p>
      </main>
    </div>
  )
}
