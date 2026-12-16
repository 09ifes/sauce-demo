# Known defects in SauceDemo

Each defect was reproduced in Chrome on 16 December 2026 by the scenario listed. These scenarios assert the correct
behaviour, so they fail today. They are excluded from the regression run and can be run with:

```
mvn clean verify -Pknown-defects
```

The requirements are high level, so "expected" is a QA interpretation that a product owner would confirm.
SauceDemo is a practice site and some of this behaviour may be intentional.

| Defect | Severity | Requirement | Scenario | Steps | Expected | Actual |
|---|---|---|---|---|---|---|
| DEF-001 | Medium | REQ-002 | EH-003 | Open `/inventory-item.html?id=999` | No way to buy a product that does not exist | Item Not Found page offers Add to cart |
| DEF-002 | Medium | REQ-003 | BRV-005 | Add two items, then Reset App State | Buttons return to Add to cart | Badge clears but both buttons still say Remove |
| DEF-003 | High | REQ-003 | BRV-006 | Add two items, log out, log in as another user | The second user has an empty cart | The second user sees the first user's two items |
| DEF-004 | High | REQ-004 | BRV-007 | Click Checkout with an empty cart | Checkout does not start | The customer information page opens |
| DEF-005 | High | REQ-004 | BRV-008 | Open `/checkout-step-two.html` directly | Redirect to customer information | The overview opens without customer details |
| DEF-006 | Medium | REQ-004 | IDV-004 | Submit a first name, last name or postal code of only spaces | The field is rejected as empty | The overview opens |
| DEF-007 | Medium | REQ-004 | BRV-009 | Check out Bike Light, then Fleece Jacket | `Item total: $59.98` | `Item total: $59.980000000000004` |
| DEF-008 | High | REQ-005 | BRV-010 | Log in, open `/checkout-complete.html` directly | No confirmation, as no order exists | "Thank you for your order!" |
