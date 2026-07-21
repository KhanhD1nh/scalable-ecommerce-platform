# Agent Instructions

This file is the first operational guide for agents and developers working in this repository.

Before changing code, read the relevant project documentation in `plan/`. If a requested change modifies the project flow, architecture, API, schema, event contract, or verification behavior, update the corresponding documentation in the same change.

## Project documentation map

- `plan/README.md`: documentation index and project baseline decisions.
- `plan/01-project-scope.md`: scope, goals, non-goals, acceptance criteria.
- `plan/02-architecture.md`: architecture, service boundaries, service ownership, event list.
- `plan/03-api-contracts.md`: API endpoints, request/response contracts, error shape.
- `plan/04-data-model.md`: data model, schema ownership, persistence rules.
- `plan/05-workflows.md`: business workflows, Saga, events, idempotency, retry/DLQ, outbox.
- `plan/06-implementation-roadmap.md`: implementation phases.
- `plan/07-verification-plan.md`: tests, manual demo flow, acceptance checklist.
- `plan/08-test-strategy.md`: unit, integration, API automation and CI test strategy.

## Required workflow before edits

1. Identify what the requested change affects:
   - API contract.
   - Database schema.
   - Service boundary.
   - Checkout/payment/inventory workflow.
   - Kafka event.
   - Authentication/authorization.
- Test or verification behavior.

2. Read the related file in `plan/`.

3. Make the code or documentation change.

4. Update every affected document in `plan/`.

5. Verify that code, tests, and documentation describe the same behavior.

## Documentation update rules

When changing project flow, update docs as follows:

- Architecture or service ownership changed: update `plan/02-architecture.md`.
- Endpoint/request/response changed: update `plan/03-api-contracts.md`.
- Entity/table/schema changed: update `plan/04-data-model.md`.
- Saga, event, retry, idempotency, or business workflow changed: update `plan/05-workflows.md`.
- Test expectation or acceptance behavior changed: update `plan/07-verification-plan.md`.
- Test strategy, test tooling, API automation scope or CI test execution changed: update `plan/08-test-strategy.md`.
- Phase ordering or implementation scope changed: update `plan/06-implementation-roadmap.md`.

Examples:

- Adding `RefundRequestedEvent` requires updates to architecture, workflows, and verification plan.
- Moving inventory back into Product Service requires updates to architecture, data model, workflows, and roadmap.
- Changing checkout response shape requires updates to API contracts and verification plan.

Do not leave the repository in a state where:

- Code describes one flow but `plan/05-workflows.md` describes another.
- API code changes but `plan/03-api-contracts.md` is stale.
- Database schema changes but `plan/04-data-model.md` is stale.
- New events are added without updates to architecture/workflow/test documentation.
- API behavior changes without updates to API automation coverage in `plan/08-test-strategy.md`.

## Git commit workflow

Check current workspace state:

```bash
git status
```

Review unstaged changes:

```bash
git diff
```

Review staged changes:

```bash
git diff --staged
```

Run relevant checks before committing. For Maven projects:

```bash
mvn test
```

For a specific module:

```bash
mvn -pl order-service test
```

Stage only related files:

```bash
git add path/to/file plan/related-doc.md
```

Avoid `git add .` when the workspace contains unrelated changes.

Commit with a clear Conventional Commit message:

```bash
git commit -m "docs: add agent workflow instructions"
```

Useful prefixes:

- `feat`: new feature.
- `fix`: bug fix.
- `docs`: documentation only.
- `test`: tests.
- `refactor`: behavior-preserving code change.
- `chore`: build/config/tooling maintenance.
- `ci`: CI/CD pipeline changes.

Examples:

```bash
git commit -m "feat(order): implement checkout saga"
git commit -m "docs(workflow): update payment failure flow"
git commit -m "fix(inventory): prevent negative stock reservation"
```

## Commit checklist

- [ ] The change has a single clear purpose.
- [ ] No unrelated files are staged.
- [ ] Relevant tests were run, or the reason for not running them is documented.
- [ ] API changes are reflected in `plan/03-api-contracts.md`.
- [ ] Schema changes are reflected in `plan/04-data-model.md`.
- [ ] Workflow/event/Saga changes are reflected in `plan/05-workflows.md`.
- [ ] Architecture/service ownership changes are reflected in `plan/02-architecture.md`.
- [ ] Behavior changes are reflected in `plan/07-verification-plan.md`.
- [ ] Test strategy or API automation changes are reflected in `plan/08-test-strategy.md`.
- [ ] Commit message is clear and specific.

## When to split commits

Split commits when:

- Multiple unrelated services are changed.
- Refactor and behavior change can be reviewed independently.
- Documentation updates describe a different feature from the code change.

Keep changes in one commit when:

- Code and documentation describe the same behavior change.
- Schema migration and entity code depend on each other.
- Event contract and producer/consumer implementation change together.
