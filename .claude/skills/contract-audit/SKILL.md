# Contract audit

More expensive than the review skill: it requires reading full method bodies branch-by-branch, not just diffing against the README. Run it once per feature, before considering that feature fully done — not after every commit.

- [ ] Enumerate every distinct exception-throwing branch in the actual implementation (from the code, not the README). Confirm each has a matching row in the README contract — flag any code branch with no documented counterpart.
- [ ] For methods with multiple sequential checks on the same input, confirm check order is intentional and documented when two conditions could both apply to the same input — flag any case where behavior depends on incidental code ordering rather than a stated precedence rule.
