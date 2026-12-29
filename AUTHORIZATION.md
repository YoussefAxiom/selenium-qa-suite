# Authorization: why this project is allowed to run where it runs

Checked on 29 December 2026. Everything below is the site owner's own words, quoted
exactly, with the URL where the wording is published.

## Main target: https://automationexercise.com/

The permission is on the site itself, on its home page: <https://automationexercise.com/>

> Full-Fledged practice website for Automation Engineers
>
> All QA engineers can use this website for automation practice and API testing either
> they are at beginner or advance level. This is for everybody to help them brush up
> their automation skills.

The same page's own metadata says what it is for:

> `<meta name="description" content="This is for automation practice">`

So automated testing is the stated purpose of the site, granted by its owner on the
page itself. No account is needed for anything this suite does, and nothing is bought.

## Optional second target: https://the-internet.herokuapp.com

Only used by the separate, optional suite (`testng-optional.xml`). It is **not** part of
the default run.

Evidence: the owner's repository README, <https://github.com/saucelabs/the-internet>

> An example application that captures prominent and ugly functionality found on the web.
> Perfect for writing automated acceptance tests against.

The same README gives the deployed address:

> Deployed and available at <https://the-internet.herokuapp.com>

## Courtesy check, not authorization

`https://the-internet.herokuapp.com/robots.txt` publishes `User-agent: *` with no
`Disallow` lines, and `automationexercise.com` publishes no `robots.txt` (the path returns
its home page). That is only a politeness check. It is not permission, and nothing in this
project relies on it.

## What this project deliberately does not do

- No registration, no sign-in, no account of any kind.
- No checkout, no order, no payment, no address, no personal data.
- No form submission (the contact form and the newsletter box are never used).
- No vulnerability scanning, no fuzzing, no attempts to bypass anything.
- No load or stress testing: one browser, one user, sequential tests.
- No data sent to any person or service. Nothing is published or deployed.
