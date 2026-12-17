# SauceDemo functional test automation

Functional UI test framework for [SauceDemo](https://www.saucedemo.com/), built with Java, Selenium, Serenity BDD,
Cucumber, JUnit 4 and Maven. The regression suite is 14 end-to-end scenarios across five business requirements,
with 8 further scenarios that document known defects.

- [Traceability matrix](docs/TRACEABILITY.md)
- [Known defects](docs/KNOWN_DEFECTS.md)
- [Test reports](https://09ifes.github.io/sauce-demo/) ([latest on master](https://09ifes.github.io/sauce-demo/latest/))

[![Tests](https://github.com/09ifes/sauce-demo/actions/workflows/tests.yml/badge.svg?branch=master)](https://github.com/09ifes/sauce-demo/actions/workflows/tests.yml)

## Stack

| Tool | Version |
|---|---|
| Java | 21 |
| Maven | 3.8.1 |
| Serenity BDD | 4.1.20 (brings Selenium 4.21.0 and Cucumber 7.17.0) |
| JUnit | 4.13.2 |
| Browsers | Installed Google Chrome (default), Microsoft Edge or Mozilla Firefox; drivers are resolved automatically |

Check that `mvn -v` reports Java 21 before running.

## Running

Quote `-D` arguments in PowerShell.

| Purpose | Command |
|---|---|
| Regression suite | `mvn clean verify` |
| Smoke tests | `mvn clean verify "-Dcucumber.filter.tags=@smoke and not @known-defect"` |
| One requirement | `mvn clean verify "-Dcucumber.filter.tags=@REQ-003 and not @known-defect"` |
| One category | `mvn clean verify "-Dcucumber.filter.tags=@business-rule and not @known-defect"` |
| One scenario | `mvn clean verify "-Dcucumber.filter.tags=@CUJ-005"` |
| Known defects (expected to fail) | `mvn clean verify -Pknown-defects` |
| Without a visible browser (for CI) | `mvn clean verify "-Dheadless.mode=true"` |
| Faster run, without step screenshots | `mvn clean verify "-Dstep.screenshots=false"` |
| Another browser | `mvn clean verify "-Dwebdriver.driver=edge"` (or `firefox`) |
| Test as another user | `mvn clean verify "-Dsauce.user=problem_user"` |

Use `verify`, not `test`: the suite runs in the integration-test phase. The report is written to
`target/site/serenity/index.html`, including when tests fail.

Scenarios and features can also be run from IntelliJ's Cucumber plugin. The browser opens visibly by default and the
console logs `[BROWSER] Started ...` for every scenario. The plugin ignores the runner's tag filter, so running a whole
feature or folder also runs its `@known-defect` scenarios, which fail. To leave them out, add
`--tags "not @known-defect"` to that run configuration's program arguments. For another browser, add
`-Dwebdriver.driver=firefox` to its VM options.

## Continuous integration

The [Tests](.github/workflows/tests.yml) workflow is started manually: Actions > Tests > Run workflow, then pick a
branch and browser, and optionally type tags. Pushes and pull requests do not start it; their triggers are commented out in the file.

| Browser field | Runs on |
|---|---|
| `chrome` (default), `edge` or `firefox` | That browser |
| `all` | All three in parallel, each with its own result and report. One failing does not stop the others |

| Tags field | Runs |
|---|---|
| Empty | Full regression |
| `@smoke` | Scenarios with that tag |
| `@REQ-003 and not @known-defect` | Scenarios matching the expression. `and`, `or`, `not` and brackets are supported |
| A tag not in the feature files, or a malformed expression | Full regression, with a warning on the run |

Tags are case-sensitive. An expression replaces the regression filter, so `@REQ-003` alone includes that requirement's
known defects and will fail. Add `and not @known-defect` to leave them out.

| Job | Runs | Does |
|---|---|---|
| Regression suite | Every run, once per browser | Runs the suite in a headless browser on Ubuntu and uploads the Serenity report, pass or fail |
| Publish to GitHub Pages | After the suite on master, pass or fail | Rebuilds and deploys the report site |

- **One-time setup:** in the repository, set Settings > Pages > Build and deployment > Source to **GitHub Actions**.
- **Other branches:** GitHub only lets master deploy to Pages, so their reports are downloadable from the run straight
  away and join the site at the next master run.
- **History:** the site lists up to the last 20 runs, and holds their newest reports up to the 1 GB Pages limit. Runs on
  all browsers reach that limit about three times as fast. Reports are kept as artifacts for 90 days.
- **Latest:** `/latest/` is the newest master run, which may be a tagged subset. It opens the report, or lists each
  browser if several ran. The run list shows the browser and tags of each report.
- **Edge warm-up:** Edge's first session on a fresh runner can hang, so CI starts and discards one before the tests. A
  warning with the driver log means that session failed. The tests still run and still decide the result.
- **Empty runs:** the job fails if valid tags match no scenario, such as `@CUJ-001 and @BRV-001`. Maven alone would pass.
- **Public:** reports and their screenshots are visible to anyone, so never put real credentials in test data.

## Jenkins

The [Jenkinsfile](Jenkinsfile) is the same manual pipeline for Windows agents, with the same browser and tag rules.

**Agent needs:** JDK 21, Maven and Git on the machine PATH, and the browsers installed for all users. Set `JDK_21_HOME`
in Jenkins if JDK 21 is not under `C:\Program Files\Java` or `C:\Program Files\Eclipse Adoptium`.

**Plugins:** the suggested set is enough.

**Service account:** do not run builds as LocalSystem, the installer's default. Jenkins
[advises against it](https://www.jenkins.io/doc/book/installing/windows/) and Edge
[does not support it](https://github.com/MicrosoftEdge/EdgeWebDriver/issues/100), so Edge builds fail with a message.
To move Jenkins to its own standard account, with no builds running:

1. In PowerShell as administrator, run these as they are, **one line at a time**. Nothing needs replacing: the first
   line asks you to choose a password (pasting all lines at once can feed the next line in as that password). If a line
   fails, stop there. `icacls` has its full path in case System32 is missing from PATH.

   ```powershell
   New-LocalUser jenkins -Password (Read-Host 'Password for the jenkins account' -AsSecureString) -PasswordNeverExpires
   Add-LocalGroupMember -SID S-1-5-32-545 -Member jenkins
   Stop-Service Jenkins
   & "$env:SystemRoot\System32\icacls.exe" C:\ProgramData\Jenkins /setowner jenkins /T /C /Q
   & "$env:SystemRoot\System32\icacls.exe" C:\ProgramData\Jenkins /inheritance:r /grant:r "*S-1-5-18:(OI)(CI)F" "*S-1-5-32-544:(OI)(CI)F" "jenkins:(OI)(CI)F"
   & "$env:SystemRoot\System32\icacls.exe" "C:\Program Files\Jenkins" /grant "jenkins:(OI)(CI)M" /T /C /Q
   ```

   This also stops other local users reading Jenkins' secrets or writing to its plugins.
2. In `services.msc`: Jenkins > Properties > Log On > This account, `.\jenkins` and that password. Windows then grants
   the account "Log on as a service". Start the service. Its first build downloads Maven dependencies and drivers again.

**Create the job:**

1. New Item > Pipeline, named without spaces, for example `sauce-demo`.
2. Definition: Pipeline script from SCM > Git. Repository URL: `https://github.com/09ifes/sauce-demo.git`, no
   credentials needed. Branch: `*/master`. Script Path: `Jenkinsfile`.
3. Build Now once. Jenkins only learns the parameters from a first build, which is a full regression on Chrome.
   From then on use Build with Parameters.

- **Results:** each build shows its browser, tags and test results, and keeps one zipped Serenity report per browser.
  Download and extract it, then open `serenity/index.html`. Jenkins' content security policy breaks the report if it is
  served from Jenkins, so do not relax that policy for it. Jenkins does not publish to GitHub Pages.
- **All browsers:** they run in parallel up to the number of free executors (two by default), so the third waits.
- **Differences from GitHub Actions:** the Edge sandbox repair and warm-up are for GitHub's Linux runners and are left
  out. Tag validation is repeated in the Jenkinsfile, as a Jenkins service has no Python, so change both together.
- **Plugin installation fails on Retry:** on Windows a half-installed plugin's files stay locked until Jenkins restarts.
  Restart the service before installing again.

## Architecture

```
Feature files      src/test/resources/features/<requirement area>   what is tested
  Step definitions src/test/java/saucedemo/steps                    Gherkin to actions and checks
    Step libraries src/test/java/saucedemo/stepLib/actions          what the user does, no assertions
                   src/test/java/saucedemo/stepLib/checks           what should be true, no interactions
      Page objects src/test/java/saucedemo/pages                    @FindBy elements and interactions, no assertions
        Selenium WebDriver, managed by Serenity
```

`src/test/java/common` holds hooks, parameter types and the page registry. `src/test/java/utils` holds configuration,
waits, data table parsing and test data.

## Conventions

| Category | ID | Tag |
|---|---|---|
| Core user journey | `CUJ-nnn` | `@core-user-journey` |
| Business rule validation | `BRV-nnn` | `@business-rule` |
| Input and data validation | `IDV-nnn` | `@input-data-validation` |
| Error handling | `EH-nnn` | `@error-handling` |

To add a scenario:

1. Put it in the feature folder for its requirement. The feature carries the `@REQ-nnn` tag.
2. Give it the next free ID in its category, as a tag and at the start of the title, plus the category tag.
3. Add it to `docs/TRACEABILITY.md`.

Prefer extending an existing journey to adding a scenario, and add variations as data table rows. A known defect gets its
own scenario at the end of that area's feature, tagged `@known-defect` and `@DEF-nnn`, so that it cannot block a journey.

## Design decisions

- **End-to-end flows:** scenarios cover many steps and checks to keep runs short. A scenario stops at its first
  failure, so later checks in it are not evaluated until that is fixed. Table checks name the case that failed.
- **Isolation:** each scenario gets a new browser and profile, so there is no shared cart or session. Within a
  scenario the cart persists on purpose. Consecutive scenarios often add the same product, which can look like a
  carried-over cart when watching a run.
- **Actions and checks:** an action never asserts and a check never changes the application. Step definitions
  combine the two, for example adding a product and then checking that its button changed.
- **Elements:** pages declare `@FindBy` `WebElementFacade` fields and use Serenity's own methods on them.
- **Waiting:** there are no sleeps in page objects. They use Serenity's built-in waits (up to 15 seconds):
  `waitUntilClickable()` before clicks, `waitUntilVisible()` before typing, and `waitUntilNotVisible()` for closing
  panels. `getText()` and `getValue()` already wait for visibility, so they don't need one. Use `isCurrentlyVisible()`
  for absence, as it does not wait. Assertions poll, and "must not happen" checks must hold for a short window.
- **Shared selectors:** SauceDemo reuses selectors across pages, for example product names and Cancel. A page object
  using one first waits for an element that only exists on its page, so it cannot act on the page being navigated
  away from.
- **No silent passes:** Serenity 4.1.20 can swallow a failure inside a step library. `FailurePropagationHooks`
  passes it on to JUnit, and the Maven `serenity-check` goal fails the build as a backstop. Keep both.
- **Navigation:** an action that leaves for a known page waits for that page before returning, because Serenity's
  waits keep the element they first found and would otherwise sit on a stale header for the full timeout.
- **Evidence:** every Gherkin step in the report has a before and an after screenshot, added by `StepScreenshotHooks`.
  Serenity's `BEFORE_AND_AFTER_EACH_STEP` setting drops repeated images, so most steps would have only one. A failure
  also gets a shot at the point it happened. A table step has one pair for the whole table.
- **Money:** test arithmetic uses `BigDecimal`.
- **Known defects:** these tests assert the correct behaviour and are excluded from the regression run, rather than
  being weakened to pass. When one starts passing, remove its `@known-defect` tag.
- **Installed browser:** Selenium 4.21 cannot always read browser versions on Windows 11 builds without `wmic`, so
  `BrowserSetupHooks` stops it downloading a separate browser. Keep browsers up to date, as the driver resolved in that
  case is the latest stable one.
- **Right browser:** every scenario fails if the browser that started is not the one requested. Keep this check, and
  never add `browserName` to `serenity.conf`: with it, Edge and Firefox runs silently used Chrome and passed.
- **Edge driver:** Selenium 4.21 downloads it from a retired Microsoft host, so `BrowserSetupHooks` supplies the current
  one. Set `SE_DRIVER_MIRROR_URL` to use an internal mirror instead.

## Scope

- SauceDemo has no search box. Finding products is covered through browsing and the sort/filter dropdown.
- Cart quantities cannot be edited in the application, so cart editing means adding and removing items.
- The PDF receipt is checked for creation, file type and file name. Its contents are not parsed.
- Browser coverage is desktop Chrome, Edge and Firefox at their installed versions. CI tests the Linux builds. Chrome
  and Edge share the Chromium engine, so this covers two engines. Safari (WebKit) is not covered.
- Out of scope: other browsers and older versions, mobile layouts, visual, accessibility, performance and security testing.
- The target is a public third-party demo, so content changes or outages there can fail the suite.
