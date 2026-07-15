# Git Workflow — UniFinanzas

This project follows a simplified **GitFlow** model across both repositories (`unifinanzas-architecture` and `unifinanzas-mobile`).

## Branches

| Branch | Purpose |
|---|---|
| `main` | Always deployable. Only receives merges from `develop` (or `hotfix/*`), never direct commits. |
| `develop` | Integration branch. Every feature branch merges here first. |
| `feature/HU<id>-<short-description>` | One branch per Jira ticket. Branches off `develop`, merges back into `develop` via Pull Request. |
| `hotfix/<short-description>` | For urgent fixes directly on `main`, when something already deployed is broken. |

## Naming convention

Branch names always start with the Jira ticket key, so any commit or PR can be traced back to a specific backlog item:

```
feature/HU12-jit-provisioning
feature/HU9-logical-delete-goals
feature/HU13-contribution-history-endpoint
```

## Typical flow for a single ticket

```bash
git checkout develop
git pull origin develop
git checkout -b feature/HU12-jit-provisioning

# ... work, commit ...
git add .
git commit -m "HU12: add JIT provisioning to GET /users/me"

git push -u origin feature/HU12-jit-provisioning
```

Then open a **Pull Request** on GitHub: `feature/HU12-jit-provisioning` → `develop`. Even working solo, opening a PR (and merging it yourself) keeps a clean, reviewable history — and is exactly what "proper GitFlow management" (ADSI rubric, 1.2) is checking for.

## Commit message convention

```
HU<id>: <short, imperative description>
```

Examples:
- `HU8: implement GET /admin/users`
- `HU15: add logical delete to TransactionService`
- `HU16: fix nginx missing /admin location block`

## Releases

When `develop` is stable and ready to present:

```bash
git checkout main
git merge develop
git tag -a v1.0 -m "First working version: both microservices, Cognito auth, nginx gateway"
git push origin main --tags
```

## Branch protection (set once, on GitHub)

Repo → **Settings → Branches → Add branch protection rule**:
- Branch name pattern: `main`
- Require a pull request before merging ✅
- (Optional) Require status checks to pass, once a CI pipeline exists

Repeat for `develop` if you want the same discipline there too.
