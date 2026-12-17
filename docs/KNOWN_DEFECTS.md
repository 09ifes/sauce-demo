# Known defects in SauceDemo

These were first identified by reading SauceDemo's shipped JavaScript, then observed in Chrome. On 16 December 2026
each was reproduced twice as `standard_user` with plain Selenium, independently of this framework. On 17 December 2026
their scenarios failed in the same way in Chrome 159, Edge 159 and Firefox 162, so none is specific to one browser.

Their scenarios assert the expected behaviour, so they fail today. Each sits in the feature it covers, is tagged
`@known-defect`, and is excluded from the regression run. To run them:

```
mvn clean verify -Pknown-defects
```

SauceDemo has no specification or back end, and is a practice site, so some of this may be intentional:

- **Clear bug:** wrong under any reasonable specification.
- **Assumed rule:** the behaviour is real, but calling it a defect relies on a rule a product owner would confirm.

Severity is a suggestion, as for a real shop.

| Defect | Basis | Severity | Requirement | Scenario | Steps | Expected | Actual |
|---|---|---|---|---|---|---|---|
| DEF-001 | Clear bug | Medium | REQ-002 | EH-003 | Open `/inventory-item.html?id=999`, click Add to cart, then open `/checkout-step-two.html` | A product that does not exist cannot be added | It is added: the badge counts it, the cart does not list it, and the overview is a blank page (`TypeError` reading `price`), even for valid items in that cart |
| DEF-002 | Clear bug | Medium | REQ-003 | BRV-005 | Add items, then Reset App State | The page reflects the empty cart | The badge clears, but buttons still say Remove, and the cart page still lists the items, until the page is loaded again |
| DEF-003 | Assumed rule | High | REQ-003 | BRV-006 | Add two items, log out, log in as another user in the same browser | The second user has an empty cart | The second user sees both items, as the cart is stored per browser |
| DEF-004 | Assumed rule | High | REQ-004 | BRV-007 | Click Checkout with an empty cart | Checkout does not start | Checkout starts and can be finished as a confirmed $0.00 order |
| DEF-005 | Assumed rule | High | REQ-004 | BRV-008 | Add an item, open `/checkout-step-two.html` directly | Redirect to customer information | The overview opens and the order can be finished without customer details |
| DEF-006 | Assumed rule | Medium | REQ-004 | IDV-004 | Submit a first name, last name or postal code of only a space | The field is rejected as empty | The overview opens |
| DEF-007 | Clear bug | Medium | REQ-004 | BRV-009 | Check out Bike Light and Fleece Jacket | `Item total: $59.98` | `Item total: $59.980000000000004` |
| DEF-008 | Assumed rule | High | REQ-005 | BRV-010 | Log in, open `/checkout-complete.html` directly | No confirmation, as no order exists | "Thank you for your order!" |

## Effect on the regression scenarios

- CUJ-004 passes with the product order it uses. 6 of the 24 possible orders of those products would trigger DEF-007.
- BRV-003 opens the cart again after Reset App State, so it does not see the stale page in DEF-002. BRV-005 does.
