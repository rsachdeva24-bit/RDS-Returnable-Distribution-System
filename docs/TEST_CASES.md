# Test cases

| Case | Expected outcome | Status |
|---|---|---|
| Initial stock plus dispatch | available falls; outstanding rises | covered by `ApplicationServiceTest` |
| Partial usable return | available rises; outstanding falls | covered by `ApplicationServiceTest` |
| Damaged return | damaged rises; not dispatchable | covered by service logic review |
| Oversized dispatch / return / write-off | rejected before movement persisted | covered by service validation |
| Non-admin write-off | rejected | covered by service authorization |
| Deadline monitor rerun | one notification per event | database uniqueness + existence check |

Execution is pending in this workspace because JDK and Maven are unavailable (`java` and `mvn` commands were not found). Run `mvn test` after installing JDK 21 and Maven; update this table with observed results.
