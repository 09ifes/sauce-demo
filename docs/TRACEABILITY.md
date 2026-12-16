# Requirements traceability matrix

## Requirements

| ID | Requirement |
|---|---|
| REQ-001 | The platform shall restrict protected functionality to authenticated users. |
| REQ-002 | The platform shall present users with accurate product information and product browsing capabilities. |
| REQ-003 | The platform shall allow users to add and manage items within a shopping cart. |
| REQ-004 | The platform shall allow users to successfully complete the checkout process. |
| REQ-005 | The platform shall provide confirmation of successful order completion. |

## Coverage by requirement

Counts are scenarios, including known-defect scenarios.

| Requirement | CUJ | BRV | IDV | EH | Regression | Known defect |
|---|---|---|---|---|---|---|
| REQ-001 | 1 | 1 | 1 | 1 | 4 | 0 |
| REQ-002 | 1 | 1 | 1 | 1 | 3 | 1 |
| REQ-003 | 1 | 3 | 0 | 0 | 2 | 2 |
| REQ-004 | 1 | 4 | 2 | 1 | 4 | 4 |
| REQ-005 | 1 | 1 | 0 | 0 | 1 | 1 |

A scenario is categorised by its main purpose. Because scenarios are end-to-end flows:

- CUJ-005 is a full purchase, so it also exercises REQ-003 and REQ-004.
- REQ-003 data validation is inside BRV-003 (cart data for every product) and its error handling inside CUJ-003
  (empty cart recovery, re-adding a removed item).
- REQ-005 data validation and error handling are inside CUJ-005 (minimal and special customer data, refresh).

## Regression scenarios

| Requirement | Scenario | Category | Title | What it covers | Feature |
|---|---|---|---|---|---|
| REQ-001 | CUJ-001 | Core user journey | A user logs in, keeps the session, logs out and logs back in | Login, masked password, session survives refresh, logout, Back and direct link blocked afterwards, log back in | `authentication/authentication.feature` |
| REQ-001 | BRV-001 | Business rule | Protected pages are only open to active accounts | 9 protected pages blocked with their message, 4 active account types log in and out | `authentication/authentication.feature` |
| REQ-001 | IDV-001 | Input and data validation | Login rejects missing and invalid credentials | 3 empty-field and 6 invalid-credential cases: message, highlighting, stays on login | `authentication/authentication.feature` |
| REQ-001 | EH-001 | Error handling | A user recovers from lockout, bad credentials, expiry and a slow response | Locked-out user, dismiss error, recover from bad password, expired session, slow login | `authentication/authentication.feature` |
| REQ-002 | CUJ-002 | Core user journey | A user browses every catalogue view and adds the cheapest product | Product list, details by name and image, All Items, filter to cheapest and add, spinner, slider and lazy-load views | `product_catalogue/product_catalogue.feature` |
| REQ-002 | BRV-002 | Business rule | Product information is accurate and sorting follows the rules | Name, price, description and image of all 6 products on list and details, all 4 sorts, cart kept when sorting | `product_catalogue/product_catalogue.feature` |
| REQ-002 | IDV-002 | Input and data validation | Product IDs are validated and a user can recover from an invalid one | 5 invalid and 2 boundary product IDs, recovery from Item Not Found | `product_catalogue/product_catalogue.feature` |
| REQ-003 | CUJ-003 | Core user journey | A user builds, edits, revisits and empties a cart | Add and remove from list, details and cart, badge, re-add, continue shopping, persists over refresh and login, empty cart usable | `shopping_cart/shopping_cart.feature` |
| REQ-003 | BRV-003 | Business rule | Every product is held once with correct data until the cart is reset | All 6 products: badge, buttons, quantity, cart data, and Reset App State empties the cart | `shopping_cart/shopping_cart.feature` |
| REQ-004 | CUJ-004 | Core user journey | A user cancels, edits and completes a multi-product checkout | Multi-product checkout, cancel at both stages, payment and shipping, totals recalculated after edit, finish | `checkout/checkout.feature` |
| REQ-004 | BRV-004 | Business rule | Totals include 8% tax for each product and for a full cart | Totals and 8% tax for each product and for a full cart | `checkout/checkout.feature` |
| REQ-004 | IDV-003 | Input and data validation | Customer details are validated | 5 rejected and 6 accepted sets of customer details | `checkout/checkout.feature` |
| REQ-004 | EH-002 | Error handling | A user dismisses and corrects checkout errors | Dismiss a checkout error, correct it and continue | `checkout/checkout.feature` |
| REQ-005 | CUJ-005 | Core user journey | A user buys end to end, receives confirmation and orders again | End-to-end purchase, cancel is not confirmed, confirmation text, PDF receipt, refresh, cart emptied, second order, Back Home | `order_confirmation/order_confirmation.feature` |

## Known-defect scenarios

| Requirement | Scenario | Category | Title | Defect | Feature |
|---|---|---|---|---|---|
| REQ-002 | EH-003 | Error handling | A product that does not exist cannot be purchased | DEF-001 | `product_catalogue/known_defects.feature` |
| REQ-003 | BRV-005 | Business rule | Reset App State also resets the product buttons | DEF-002 | `shopping_cart/known_defects.feature` |
| REQ-003 | BRV-006 | Business rule | A cart is not visible to the next user of the browser | DEF-003 | `shopping_cart/known_defects.feature` |
| REQ-004 | BRV-007 | Business rule | Checkout cannot start with an empty cart | DEF-004 | `checkout/known_defects.feature` |
| REQ-004 | BRV-008 | Business rule | The overview cannot be reached without customer information | DEF-005 | `checkout/known_defects.feature` |
| REQ-004 | BRV-009 | Business rule | The item total is displayed to two decimal places | DEF-007 | `checkout/known_defects.feature` |
| REQ-004 | IDV-004 | Input and data validation | A <field> made only of spaces is rejected | DEF-006 | `checkout/known_defects.feature` |
| REQ-005 | BRV-010 | Business rule | A confirmation is not shown when no order was placed | DEF-008 | `order_confirmation/known_defects.feature` |
