# Test plan — sample checkout flow

Built while working through the MaharaTech software-testing courses
(Introduction to Software Testing Concepts & Techniques, ISTQB Foundation Level,
Test Automation Guidelines with Selenium and TestNG).

## Scope
A three-step checkout: add to cart, enter delivery details, confirm the order.

## Risks
1. An order can be confirmed with an empty cart.
2. The delivery form accepts an invalid phone number.
3. The confirmation screen shows a total that differs from the cart total.

## Test cases

| ID | Title | Steps | Expected result | Priority |
|----|-------|-------|-----------------|----------|
| TC-01 | Empty cart blocks checkout | Open checkout with no items | "Your cart is empty" and the confirm button disabled | High |
| TC-02 | Valid delivery details are accepted | Fill name, phone, address, confirm | Order confirmation with an order number | High |
| TC-03 | Invalid phone is rejected | Enter 3 digits as the phone, confirm | Inline error, order not created | High |
| TC-04 | Total matches the cart | Add two items, open the cart | Sum of line totals equals the shown total | Medium |
| TC-05 | Removing the last item empties the cart | Add one item, remove it | Cart shows the empty state | Medium |

## Entry and exit criteria
- Entry: build deployed to staging, test data seeded.
- Exit: TC-01 to TC-05 pass, no open High defects.

## Defect report template
ID, title, environment, steps to reproduce, expected, actual, severity, evidence.
