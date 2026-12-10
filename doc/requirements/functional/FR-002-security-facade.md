---
id: FR-002
title: Methods to retrieve Security Objects
type: functional
status: implemented
priority: must
depends_on: []
related: []
---

# FR-002: Methods to retrieve Security Objects

## Requirement

`JeeslSecurityFacade.fSecurityActions(JeeslSecurityQuery)` returns each action that is effective for the users
and the roles of the query (AC-002-01).

- An action is effective when a role of a user of the query is assigned to the action (AC-002-01).
- An action is effective when a role of a user of the query is assigned to a usecase and the usecase is
  assigned to the action (AC-002-02).
- An action is effective when a role of a user of the query is assigned to the view of the action (AC-002-03).
- An action that no supported path reaches is not part of the result (AC-002-04).
- Several paths and several roles grant an action once (AC-002-05).
- Every role of the query is handled like a role of a user of the query (AC-002-06).
- The facade obtains the context roles through the query and reads no assignment of a consuming application
  (AC-002-06).
- A query with users and without roles selects through the roles of the users (AC-002-07).
- A query without users and without roles returns the actions that its filters allow (AC-002-10).
- The view of the query restricts the result (AC-002-08).
- The action code of the query restricts the result (AC-002-09).
- The action of the query restricts the result (AC-002-11).

`JeeslSecurityFacade.fSecurityMenus(JeeslSecurityQuery)` returns each menu entry whose view is effective for
the users and the roles of the query (AC-002-12).

- A menu entry is effective when a role of a user of the query is assigned to the view of the menu
  (AC-002-12).
- A menu entry is effective when a role of a user of the query is assigned to a usecase and the usecase is
  assigned to the view of the menu (AC-002-13).
- A menu entry that no supported path reaches is not part of the result (AC-002-14).
- The access flag and the visibility flag of the view do not restrict the result (AC-002-15).
- Several paths and several roles grant a menu entry once (AC-002-16).
- Every role of the query is handled like a role of a user of the query (AC-002-17).
- A query with users and without roles selects through the roles of the users (AC-002-18).
- A query without users and without roles returns the menu entries that its filters allow (AC-002-19).
- The context of the query restricts the result of the selection (AC-002-20).
- The result limit of the query restricts the result of the selection (AC-002-21).

## Rationale

- A security handler of a consuming application needs the actions of a view for the roles of a user and for
  the roles that a business context contributes.
- A menu of a consuming application must offer only the entries that the roles of the user reach.
- A single database-side selection keeps the assignment paths in one place instead of in every consumer.

## Scope

In scope:

- The effective action selection of `fSecurityActions` for the users and the roles of the query.
- The assignment paths role to action, role to usecase to action and role to view to action.
- The effective menu selection of `fSecurityMenus` for the users and the roles of the query.
- The assignment paths role to view of the menu and role to usecase to view of the menu.
- The duplicate-free result and the existing filters of the query.

Out of scope:

- Project, cost unit, location and company assignments of a consuming application.
- The staff relation, the role lookup of a domain and the resolution of context roles.
- The access flag and the visibility flag of a view; they remain with the consuming application.
- The ancestors of a menu entry that the selection does not reach.
- Ordering, pagination and the return type of the method.
- The facade variant in the `jakarta` namespace, whose methods are not implemented.

## Assumptions

1. The selection is one criteria query on the action entity with `EXISTS` predicates.
2. The role, usecase and action graphs are not loaded and filtered in Java.
3. The context roles reach the facade through `JeeslSecurityQuery.getSecurityRole()`.
4. The view, category, code and visibility filters of `pAction(...)` are retained.
5. The result keeps the return type `List<A>`, the pagination and the ordering rule of the method.
6. The verification is `EffectiveSecurityActionsIT` on an in-memory database.
7. The verification runs explicitly and is no test program of ADR-0003.
8. The action of the query is a filter of `pAction(...)`.
9. The menu selection is one criteria query on the menu entity with `EXISTS` predicates.
10. The path over a usecase ends at the view of the usecase; an action of the usecase is no path of the menu
    selection.
11. A menu entry has exactly one view.
12. The access flag and the visibility flag of the view are not evaluated (AC-002-15).
13. The roles of the query reach the view of the menu without the path over a usecase of a user (AC-002-17).
14. The result keeps the return type `List<M>`, the pagination and the ordering rule of the method.
15. The verification of the menu selection is `EffectiveSecurityMenusIT` on an in-memory database.
16. The verification of the menu selection runs explicitly and is no test program of ADR-0003.

## Open Questions

None.

## Decided Questions

None.

## Acceptance Criteria

### AC-002-01: A role of the user is assigned to the action

Given:

- a user with the role `r1`
- the role `r1` is assigned to the action `a1`

When:

- the facade selects the actions with a query that carries the user

Then:

- the result contains `a1`

### AC-002-02: A role of the user reaches the action through a usecase

Given:

- a user with the role `r1`
- the role `r1` is assigned to the usecase `u1`
- the usecase `u1` is assigned to the action `a1`

When:

- the facade selects the actions with a query that carries the user

Then:

- the result contains `a1`

### AC-002-03: A role of the user is assigned to the view of the action

Given:

- a user with the role `r1`
- the role `r1` is assigned to the view `v1`
- the action `a1` belongs to the view `v1`
- no role is assigned to the action `a1`

When:

- the facade selects the actions with a query that carries the user

Then:

- the result contains `a1`

### AC-002-04: An action without a supported path is absent

Given:

- a user with the role `r1`
- the action `a2` is assigned to no role of the user
- the action `a2` belongs to no view of the role `r1`
- the action `a2` is assigned to no usecase of the role `r1`

When:

- the facade selects the actions with a query that carries the user

Then:

- the result contains no `a2`

### AC-002-05: Several paths grant the action once

Given:

- a user with the roles `r1` and `r2`
- the role `r1` is assigned to the action `a1`
- the role `r2` reaches the action `a1` through a usecase

When:

- the facade selects the actions with a query that carries the user

Then:

- the result contains `a1` exactly once

### AC-002-06: The roles of the query contribute the assignment paths

Given:

- the query carries the role `r1` and no user
- the role `r1` is assigned to the action `a1`
- the role `r1` is assigned to the usecase `u1` and the usecase `u1` is assigned to the action `a2`

When:

- the facade selects the actions with this query

Then:

- the result contains `a1`
- the result contains `a2`

### AC-002-07: An absent role list adds no path

Given:

- a user with the role `r1`
- the role `r1` is assigned to the action `a1`
- the action `a2` is assigned to no role of the user

When:

- the facade selects the actions with a query that carries the user and no role

Then:

- the result contains `a1`
- the result contains no `a2`

### AC-002-08: The view filter remains effective

Given:

- a user with the role `r1`
- the role `r1` is assigned to the actions `a1` and `a2`
- `a1` belongs to the view `v1` and `a2` belongs to the view `v2`

When:

- the facade selects the actions with a query that carries the user and the view `v1`

Then:

- the result contains `a1`
- the result contains no `a2`

### AC-002-09: The action code filter remains effective

Given:

- a user with the role `r1`
- the role `r1` is assigned to the actions `a1` and `a2`

When:

- the facade selects the actions with a query that carries the user and the action code of `a1`

Then:

- the result contains `a1`
- the result contains no `a2`

### AC-002-10: A query without users and without roles applies the filters only

Given:

- the query carries no user and no role
- the action `a1` belongs to the view `v1`
- the action `a2` belongs to the view `v2`

When:

- the facade selects the actions with the view `v1`

Then:

- the result contains `a1`
- the result contains no `a2`

### AC-002-11: The action of the query restricts the result

Given:

- a user with the role `r1`
- the role `r1` is assigned to the actions `a1` and `a2`
- the query carries the user and the action `a1`

When:

- the facade selects the actions with a maximum of five results

Then:

- the result contains one action
- the action is `a1`

### AC-002-12: A role of the user is assigned to the view of the menu

Given:

- a user with the role `r1`
- the role `r1` is assigned to the view `v1`
- the menu `m1` carries the view `v1`

When:

- the facade selects the menu entries with a query that carries the user

Then:

- the result contains `m1`

### AC-002-13: A role of the user reaches the view of the menu through a usecase

Given:

- a user with the role `r1`
- the role `r1` is assigned to the usecase `u1`
- the usecase `u1` is assigned to the view `v1`
- the menu `m1` carries the view `v1`
- no role is assigned to the view `v1`

When:

- the facade selects the menu entries with a query that carries the user

Then:

- the result contains `m1`

### AC-002-14: A menu entry without a supported path is absent

Given:

- a user with the role `r1`
- the view `v2` is assigned to no role of the user
- the view `v2` is assigned to no usecase of a role of the user
- the menu `m2` carries the view `v2`

When:

- the facade selects the menu entries with a query that carries the user

Then:

- the result contains no `m2`

### AC-002-15: The flags of the view do not restrict the menu entries

Given:

- a user with the role `r1`
- the view `v1` is public and assigned to no role of the user
- the menu `m1` carries the view `v1`
- the view `v2` is not visible and assigned to the role `r1`
- the menu `m2` carries the view `v2`

When:

- the facade selects the menu entries with a query that carries the user

Then:

- the result contains no `m1`
- the result contains `m2`

### AC-002-16: Several paths grant the menu entry once

Given:

- a user with the roles `r1` and `r2`
- the role `r1` is assigned to the view `v1`
- the role `r2` reaches the view `v1` through a usecase
- the menu `m1` carries the view `v1`

When:

- the facade selects the menu entries with a query that carries the user

Then:

- the result contains `m1` exactly once

### AC-002-17: The roles of the query contribute the assignment paths

Given:

- the query carries the role `r1` and no user
- the role `r1` is assigned to the view `v1`
- the menu `m1` carries the view `v1`
- the role `r1` is assigned to the usecase `u1` and the usecase `u1` is assigned to the view `v2`
- the menu `m2` carries the view `v2`

When:

- the facade selects the menu entries with this query

Then:

- the result contains `m1`
- the result contains `m2`

### AC-002-18: An absent role list adds no path

Given:

- a user with the role `r1`
- the role `r1` is assigned to the view `v1`
- the menu `m1` carries the view `v1`
- the view `v2` is assigned to no role of the user
- the menu `m2` carries the view `v2`

When:

- the facade selects the menu entries with a query that carries the user and no role

Then:

- the result contains `m1`
- the result contains no `m2`

### AC-002-19: A query without users and without roles applies the filters only

Given:

- the query carries no user and no role
- the menu `m1` belongs to the context `c1`
- the menu `m2` belongs to the context `c2`

When:

- the facade selects the menu entries with this query

Then:

- the result contains `m1`
- the result contains `m2`

### AC-002-20: The context filter remains effective

Given:

- a user with the role `r1`
- the role `r1` is assigned to the views `v1` and `v2`
- the menu `m1` carries the view `v1` and belongs to the context `c1`
- the menu `m2` carries the view `v2` and belongs to the context `c2`

When:

- the facade selects the menu entries with a query that carries the user and the context `c1`

Then:

- the result contains `m1`
- the result contains no `m2`

### AC-002-21: The result limit remains effective

Given:

- a user with a role that reaches more than two menu entries

When:

- the facade selects the menu entries with a query that carries the user and a maximum of two results

Then:

- the result contains two menu entries

## Dependencies

None.

## Evidence

### Implementation

- `ejb/src/main/java/org/jeesl/controller/facade/jx/system/JeeslSecurityFacadeBean.java` – `fSecurityActions(...)`,
  `pEffective(...)`, the six path predicates and the action filter select the effective actions
  (AC-002-01, AC-002-02, AC-002-03, AC-002-04, AC-002-05, AC-002-06, AC-002-07, AC-002-08, AC-002-09,
  AC-002-10, AC-002-11)
- `ejb/src/main/java/org/jeesl/controller/facade/jx/system/JeeslSecurityFacadeBean.java` – `fSecurityMenus(...)`,
  `pEffectiveMenu(...)` and the four path predicates select the effective menu entries (AC-002-12, AC-002-13,
  AC-002-14, AC-002-15, AC-002-16, AC-002-17, AC-002-18, AC-002-19, AC-002-20, AC-002-21)
- `interfaces/src/main/java/org/jeesl/interfaces/model/system/security/access/JeeslSecurityUsecase.java` –
  `Attributes.views` names the join from the usecase to the view of the menu (AC-002-13)
- `system-security/src/test/java/org/jeesl/model/ejb/system/security/user/SecurityTestUser.java` – the roles of
  a user for the verification (AC-002-01)
- `system-security/src/test/java/org/jeesl/controller/facade/jx/system/EffectiveSecurityMenusIT.java` – the menu
  entries of a user and of a role for the verification (AC-002-12, AC-002-17)

### Tests

- `mvn -o -pl system-security test -Dtest=EffectiveSecurityActionsIT` – 11 tests, 0 failures
  (AC-002-01 to AC-002-11)
- `mvn -o -pl system-security test -Dtest=EffectiveSecurityMenusIT` – 10 tests, 0 failures
  (AC-002-12 to AC-002-21)
