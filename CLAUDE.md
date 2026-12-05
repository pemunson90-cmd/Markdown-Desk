## Owner directive: delivery-only testing (2026-12-04)

Pat: "I do not want random tests and I must approve any testing before it begins".
Production, content, tweaks, fixes, edits, commits, pushes, merges and branch organization require no tests. Only a real requested deliverable can justify the smallest effective verification scope, with actual Pat approval before execution. A commit, checkpoint or PR is not a deliverable. Approval flags acknowledge existing consent; they never grant consent. Unchanged features and dormant work are excluded. Reuse applicable evidence, fix actual defects rather than stale assertions, and archive obsolete or redundant tests without deleting history. No automatic test execution or permanent regression-test requirement. Production continues while approval is pending. This directive controls conflicting older instructions, including delegated work, release recipes and CI; preserve signing, security and product capabilities.

## November 20 owner operating directive — connected product delivery

**Before new project work, read [AGENTS.md](AGENTS.md) and [Discovery → Delivery](docs/AGENT_DISCOVERY_TO_DELIVERY_PROTOCOL.md).** Their connected-feature contract covers the real user experience, interface, implementation, model/AI where applicable, and outcome. Prioritize useful integrated product and evidence-grounded use over repetitive component tests; preserve observations and handoffs before context resets. These rules extend rather than discard existing project-specific release, safety and continuity requirements. Apply at the next safe boundary; never interrupt another agent's active worktree.

# Required agent guidance

Read [AGENTS.md](AGENTS.md) before starting work. It is the shared contract for Claude and all other agents; delegated agents must receive its testing stop rule.

Read [LIVE_WORK_LEDGER.md](docs/handoffs/LIVE_WORK_LEDGER.md) for current scope, branch, evidence, and next action. The accepted shipping baseline is 2.5.0 / versionCode 39, published as `V2.5.0`. Old M0–M7 and integration handoffs are historical, not automatic task orders.

Every test must answer an unresolved question that could change the next decision. Stop once relevant checks pass; reopen only for affected changes, a failure, or a concrete concern. Documentation-only changes do not warrant application tests or builds. Reuse valid prior evidence, preserve working features/data/signing identity, and do not run GitHub Actions without explicit owner authorization.
