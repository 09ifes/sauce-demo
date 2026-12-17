// Jenkins equivalent of .github/workflows/tests.yml, for Windows agents. Manual only: there are no triggers.
// Uses only plugins from Jenkins' suggested set. The Linux Edge fixes in the workflow are not needed on Windows.

pipeline {
    agent none

    parameters {
        choice(name: 'BROWSER_SELECTION', choices: ['chrome', 'edge', 'firefox', 'all'],
                description: '"all" runs the three browsers, in parallel as far as free executors allow.')
        // Not called TAGS: parameters become environment variables, and Serenity has its own "tags" setting.
        string(name: 'REQUESTED_TAGS', defaultValue: '', trim: true,
                description: 'Tags, e.g. @smoke or @REQ-003 and not @known-defect, without quotes. Empty or invalid runs the full regression.')
    }

    options {
        skipDefaultCheckout(true)
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Check requested tags') {
            agent any
            options { timeout(time: 5, unit: 'MINUTES') }
            steps {
                checkout scm
                script {
                    String tagLines = powershell(returnStdout: true, script: '''
                        $ErrorActionPreference = 'Stop'
                        Get-ChildItem src/test/resources/features -Recurse -Filter *.feature |
                            ForEach-Object { Get-Content -LiteralPath $_.FullName } |
                            Where-Object { $_.Trim().StartsWith('@') }
                    ''')
                    String requested = params.REQUESTED_TAGS ?: ''
                    String expression = resolveTags(requested, tagLines)
                    boolean ignored = requested.trim() && !expression
                    if (ignored) {
                        echo 'WARNING: the requested tags are unknown or malformed, so the full regression is running instead.'
                    }
                    env.TAG_FILTER = expression
                    String browser = params.BROWSER_SELECTION ?: 'chrome'
                    currentBuild.displayName = "#${env.BUILD_NUMBER} ${browser}"
                    currentBuild.description = (expression ?: 'Full regression') + (ignored ? ' (invalid tags ignored)' : '')
                }
            }
        }

        stage('Regression suite') {
            matrix {
                axes {
                    axis {
                        name 'BROWSER_UNDER_TEST'
                        values 'chrome', 'edge', 'firefox'
                    }
                }
                stages {
                    stage('Test') {
                        when {
                            beforeAgent true
                            expression { (params.BROWSER_SELECTION ?: 'chrome') in [env.BROWSER_UNDER_TEST, 'all'] }
                        }
                        agent any
                        steps {
                            deleteDir() // an old report must never pass for this build's
                            checkout scm
                            timeout(time: 30, unit: 'MINUTES') {
                                runTests()
                            }
                        }
                        post {
                            always {
                                junit allowEmptyResults: true, testResults: 'target/failsafe-reports/TEST-*.xml'
                                archiveReport()
                            }
                        }
                    }
                }
            }
        }
    }
}

void runTests() {
    // A Windows service sees only the machine PATH, which can lack System32 (Selenium Manager needs it to find
    // browser versions) and can put another JDK first. Set JDK_21_HOME in Jenkins if JDK 21 is installed elsewhere.
    String jdk = env.JDK_21_HOME ?: powershell(returnStdout: true, script: '''
        Get-ChildItem "$env:ProgramFiles/Java", "$env:ProgramFiles/Eclipse Adoptium" -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue |
            Select-Object -First 1 -ExpandProperty FullName
        exit 0
    ''').trim()
    if (!jdk) {
        error 'JDK 21 was not found. Set JDK_21_HOME under Manage Jenkins > System > Environment variables.'
    }

    // Microsoft does not support Edge as LocalSystem, so say so rather than retrying the launch for every scenario:
    // https://github.com/MicrosoftEdge/EdgeWebDriver/issues/100
    if (env.BROWSER_UNDER_TEST == 'edge') {
        String account = powershell(returnStdout: true,
                script: '[Security.Principal.WindowsIdentity]::GetCurrent().User.Value').trim()
        if (account == 'S-1-5-18') {
            error 'Edge cannot run as LocalSystem. Run Jenkins under a normal Windows account: see "Service account" in the README.'
        }
    }

    // Selenium Manager 4.21 looks up browser versions only in the current user's registry, which is empty for a
    // service account (Firefox then fails as "firefox 0"). Give it the version installed for all users.
    String browserVersion = powershell(returnStdout: true, script: '''
        $name = @{ chrome = 'chrome'; edge = 'msedge'; firefox = 'firefox' }[$env:BROWSER_UNDER_TEST]
        $key = "HKLM:/SOFTWARE/Microsoft/Windows/CurrentVersion/App Paths/$name.exe"
        $exe = (Get-ItemProperty $key -ErrorAction SilentlyContinue).'(default)'
        if ($exe) { (Get-Item -LiteralPath $exe.Trim([char]34)).VersionInfo.ProductVersion }
        exit 0
    ''').trim()

    List<String> settings = [
            "JAVA_HOME=${jdk}",
            'PATH+SYSTEM32=C:\\Windows\\System32',
            // Browsers running in parallel share one Maven repository, so lock it across processes.
            'MAVEN_OPTS=-Daether.syncContext.named.factory=file-lock -Daether.syncContext.named.nameMapper=file-gav']
    if (browserVersion) {
        echo "Installed ${env.BROWSER_UNDER_TEST}: ${browserVersion}"
        settings.add("SE_BROWSER_VERSION=${browserVersion}".toString())
    }

    withEnv(settings) {
        // Typed text never reaches this command, only tags found in the feature files, and, or, not and brackets.
        // With no tags the option is left out, so the regression filter in the pom applies.
        String tagOption = env.TAG_FILTER ? '"-Dcucumber.filter.tags=%TAG_FILTER%"' : ''
        bat """
            @call mvn -B -ntp clean verify -Dheadless.mode=true "-Dwebdriver.driver=%BROWSER_UNDER_TEST%" "-Dserenity.project.name=SauceDemo tests on %BROWSER_UNDER_TEST%" ${tagOption}
        """
    }

    // Maven passes when the tag filter matches nothing, even with -DfailIfNoTests=true.
    powershell '''
        $summary = 'target/failsafe-reports/failsafe-summary.xml'
        if (-not (Test-Path $summary) -or -not (Select-String -Path $summary -Pattern '<completed>[1-9]' -Quiet)) {
            Write-Host 'ERROR: No tests ran. No scenario matches that combination of tags.'
            exit 1
        }
    '''
}

// Zipped, because Jenkins' content security policy breaks Serenity's report when viewed inside Jenkins.
// Do not relax that policy to work around it.
void archiveReport() {
    if (fileExists('target/site/serenity/index.html')) {
        String zip = "serenity-report-${env.BROWSER_UNDER_TEST}.zip"
        bat "@C:\\Windows\\System32\\tar.exe -a -c -f ${zip} -C target\\site serenity"
        archiveArtifacts artifacts: zip
    }
}

// The same rules as .github/scripts/resolve_tags.py, as the Jenkins service has no Python. Keep the two in step.
// Returns the expression to run, or '' for the full regression.
@NonCPS
String resolveTags(String text, String tagLines) {
    List<String> known = []
    for (String line : tagLines.readLines()) {
        for (String tag : line.trim().split(' #')[0].split(/\s+/)) {
            if (tag ==~ /@[A-Za-z0-9_.-]+/) { // nothing with a meaning in cmd
                known.add(tag)
            }
        }
    }

    List<String> tokens = []
    // findAll(regex) would be shorter, but Jenkins' script sandbox does not permit it.
    for (String token : text.replace('(', ' ( ').replace(')', ' ) ').trim().split(/\s+/)) {
        tokens.add(token)
    }
    boolean wantsOperand = true // a tag, not or ( may come next; otherwise and, or or )
    int depth = 0
    for (String token : tokens) {
        if (wantsOperand) {
            if (token == '(') {
                depth++
            } else if (known.contains(token)) {
                wantsOperand = false
            } else if (token != 'not') {
                return ''
            }
        } else if (token == 'and' || token == 'or') {
            wantsOperand = true
        } else if (token == ')' && depth > 0) {
            depth--
        } else {
            return ''
        }
    }
    return (wantsOperand || depth > 0) ? '' : tokens.join(' ').replace('( ', '(').replace(' )', ')')
}
